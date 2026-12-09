package main

import (
	"context"
	"flag"
	"fmt"
	"log"
	"net"
	"os"
	"os/signal"
	"strings"
	"syscall"
	"time"

	"ir.pnifox/pnifox-core/internal/antidpi"
	"ir.pnifox/pnifox-core/internal/autopilot"
	"ir.pnifox/pnifox-core/internal/identity"
	"ir.pnifox/pnifox-core/internal/scanner"
	"ir.pnifox/pnifox-core/internal/socks"
	"ir.pnifox/pnifox-core/internal/tunnel"
)

const CoreVersion = "pnifox-core v0.3.1"

func main() {
	log.SetFlags(log.LstdFlags | log.Lmicroseconds)

	showVersion := flag.Bool("version", false, "Print pnifox-core version and exit")
	mode := flag.String("mode", "proxy", "Run mode: autopilot | register | scan | proxy")
	bindAddr := flag.String("bind", "127.0.0.1:10820", "Local SOCKS5 bind address")
	identityPath := flag.String("identity", "pnifox-identity.json", "Path to WARP/MASQUE/ZeroTrust identity JSON")
	zeroTrustJWT := flag.String("zerotrust-jwt", "", "Optional Cloudflare Zero Trust (Teams) JWT for registration")
	resetIdentity := flag.Bool("reset-identity", false, "Delete existing identity before registering")
	sni := flag.String("sni", "cloudflareaccess.com", "SNI host for edge probing")
	scanCount := flag.Int("scan-probes", 48, "Max IPs to probe in scan mode")
	fragment := flag.Bool("fragment", true, "Enable TLS ClientHello fragmentation")
	tlsRecordSplit := flag.Bool("tls-record-split", true, "Enable true multi-record TLS ClientHello splitting")
	fragMin := flag.Int("frag-min", 12, "Minimum fragment chunk bytes")
	fragMax := flag.Int("frag-max", 36, "Maximum fragment chunk bytes")
	fragDelayMs := flag.Int("frag-delay-ms", 8, "Max inter-chunk delay in milliseconds")
	prewarmTTLSec := flag.Int("prewarm-ttl", 9, "Proactive pre-freeze rotation TTL in seconds")
	autoPilotOnStart := flag.Bool("autopilot", false, "Run 3-second ISP DPI Auto-Pilot before starting proxy mode")
	upstreamSocks := flag.String("upstream-socks", "", "Comma-separated upstream SOCKS5 proxies for Happy-Eyeballs failover chaining")
	flag.Parse()

	if *showVersion {
		fmt.Println(CoreVersion)
		return
	}

	ctx, stop := signal.NotifyContext(context.Background(), os.Interrupt, syscall.SIGTERM)
	defer stop()

	fragCfg := antidpi.FragmentConfig{
		Enabled:        *fragment,
		TLSRecordSplit: *tlsRecordSplit,
		MinBytes:       *fragMin,
		MaxBytes:       *fragMax,
		DelayMin:       2 * time.Millisecond,
		DelayMax:       time.Duration(*fragDelayMs) * time.Millisecond,
	}

	log.Printf("[+] %s starting (mode=%s, autopilot=%v, fragment=%v, tlsRecordSplit=%v, prewarmTTL=%ds)",
		CoreVersion, *mode, *autoPilotOnStart, fragCfg.Enabled, fragCfg.TLSRecordSplit, *prewarmTTLSec)

	switch strings.ToLower(strings.TrimSpace(*mode)) {
	case "autopilot":
		diag := autopilot.ProbeNetwork(ctx, "162.159.198.1:443", *sni)
		log.Printf("[+] Auto-Pilot Strategy: %s", diag.Strategy)
		log.Printf("[+] EN: %s", diag.SummaryEn)
		log.Printf("[+] FA: %s", diag.SummaryFa)

	case "register":
		if *resetIdentity {
			_ = identity.Reset(*identityPath)
			log.Printf("[*] cleared existing identity at %s", *identityPath)
		}
		id, err := identity.RegisterFresh(ctx, identity.DefaultWarpAPIBase, *zeroTrustJWT, fragCfg)
		if err != nil {
			log.Fatalf("[-] registration failed: %v", err)
		}
		if err := identity.Save(*identityPath, id); err != nil {
			log.Fatalf("[-] failed to save identity: %v", err)
		}
		log.Printf("[+] identity ready: device=%s type=%s ipv4=%s endpoint=%s", id.DeviceID, id.AccountType, id.IPv4, id.EndpointHost)

	case "scan":
		cands := scanner.ScanEndpoints(ctx, scanner.ScanOptions{
			SNI:         *sni,
			Port:        443,
			MaxProbes:   *scanCount,
			TargetCount: 6,
			Concurrency: 16,
			Timeout:     3500 * time.Millisecond,
			FragConfig:  fragCfg,
		})
		if len(cands) == 0 {
			log.Fatalf("[-] no reachable Cloudflare edge found")
		}
		for i, c := range cands {
			log.Printf("[+] candidate #%d %s rtt=%s alpn=%s", i+1, c.Address(), c.RTT.Round(time.Millisecond), c.ALPN)
		}
		log.Printf("[+] best gateway %s rtt=%s", cands[0].Address(), cands[0].RTT.Round(time.Millisecond))

	default:
		if *autoPilotOnStart {
			diag := autopilot.ProbeNetwork(ctx, "162.159.198.1:443", *sni)
			log.Printf("[+] Auto-Pilot Strategy: %s", diag.Strategy)
			log.Printf("[+] EN: %s", diag.SummaryEn)
			log.Printf("[+] FA: %s", diag.SummaryFa)
			if diag.FragConfig.Enabled {
				fragCfg = diag.FragConfig
				if !*tlsRecordSplit {
					fragCfg.TLSRecordSplit = false
				}
			}
		}

		var upstreamList []string
		for _, part := range strings.Split(*upstreamSocks, ",") {
			if p := strings.TrimSpace(part); p != "" {
				upstreamList = append(upstreamList, p)
			}
		}
		var pool *tunnel.EndpointPool
		if len(upstreamList) > 0 {
			pool = tunnel.NewEndpointPool(upstreamList, 2*time.Minute)
		}

		dialer := &net.Dialer{Timeout: 12 * time.Second}
		srv := &socks.Server{
			BindAddr: *bindAddr,
			Dial: func(dctx context.Context, network, addr string) (net.Conn, error) {
				if pool != nil {
					conn, _, err := pool.RaceDial(dctx, func(rctx context.Context, proxyAddr string) (net.Conn, error) {
						return socks.DialViaSocks5(rctx, proxyAddr, addr)
					})
					return conn, err
				}
				c, err := dialer.DialContext(dctx, network, addr)
				if err != nil {
					return nil, err
				}
				return antidpi.WrapFragmentConn(c, fragCfg), nil
			},
		}
		err := srv.ListenAndServe(ctx, func(addr string) {
			log.Printf("[+] socks5 server listening on %s", addr)
		})
		if err != nil {
			log.Fatalf("[-] socks5 server stopped: %v", err)
		}
	}
}
