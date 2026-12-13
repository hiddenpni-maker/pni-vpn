package main

import (
	"context"
	"flag"
	"fmt"
	"log"
	"net"
	"os"
	"os/signal"
	"sort"
	"strings"
	"sync"
	"sync/atomic"
	"syscall"
	"time"

	"ir.pnifox/pnifox-core/internal/antidpi"
	"ir.pnifox/pnifox-core/internal/autopilot"
	"ir.pnifox/pnifox-core/internal/identity"
	"ir.pnifox/pnifox-core/internal/masque"
	"ir.pnifox/pnifox-core/internal/router"
	"ir.pnifox/pnifox-core/internal/scanner"
	"ir.pnifox/pnifox-core/internal/serviceprobe"
	"ir.pnifox/pnifox-core/internal/socks"
	"ir.pnifox/pnifox-core/internal/tunnel"
)

const CoreVersion = "pnifox-core v0.7.0"

type exitFlagList []string

func (e *exitFlagList) String() string { return strings.Join(*e, ",") }
func (e *exitFlagList) Set(v string) error {
	if trimmed := strings.TrimSpace(v); trimmed != "" {
		*e = append(*e, trimmed)
	}
	return nil
}

func parseList(csv string) []string {
	var out []string
	for _, part := range strings.Split(csv, ",") {
		if p := strings.TrimSpace(part); p != "" {
			out = append(out, p)
		}
	}
	return out
}

func main() {
	log.SetFlags(log.LstdFlags | log.Lmicroseconds)

	showVersion := flag.Bool("version", false, "Print pnifox-core version and exit")
	mode := flag.String("mode", "proxy", "Run mode: autopilot | register | scan | proxy | check | why | masque-test")
	allowDirectFallback := flag.Bool("allow-direct-fallback", false, "Allow direct anti-DPI fallback when no tunnel is active (off by default: fail-closed)")
	nativeMasque := flag.Bool("native-masque", false, "Enable native Go Cloudflare WARP MASQUE HTTP/3 + STUN engine (zero Aether dependency)")
	masqueEndpoint := flag.String("masque-endpoint", "", "Optional manual Cloudflare MASQUE UDP endpoint (e.g. 162.159.198.1:443)")
	masqueSNI := flag.String("masque-sni", identity.DefaultMasqueSNI, "SNI host for native MASQUE handshake")
	masqueTransport := flag.String("masque-transport", "auto", "Native MASQUE transport: auto (H3->H2 fallback) | h3 | h2")
	stunPreamble := flag.Bool("stun-preamble", true, "Send RFC 5389 STUN Binding Requests before QUIC Initial packets to bypass UDP DPI")
	handshakeVia := flag.String("handshake-via", "", "Optional SOCKS5 UDP proxy (host:port) for initial QUIC handshake before migrating to direct internet")
	bindAddr := flag.String("bind", "127.0.0.1:10820", "Local SOCKS5 bind address")
	httpBindAddr := flag.String("http-bind", "", "Optional local HTTP/HTTPS CONNECT proxy bind address (e.g. 0.0.0.0:10821 for Allow LAN)")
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
	bypassIran := flag.Bool("bypass-iran", true, "Bypass .ir & private LAN traffic directly at full speed")
	upstreamSocks := flag.String("upstream-socks", "", "Comma-separated high-speed upstream SOCKS5 proxies (Fast Lane)")
	cleanExitSocks := flag.String("clean-exit-socks", "", "Comma-separated clean foreign-IP SOCKS5 proxies for IP-sensitive & sanctioned sites")
	globalCleanExit := flag.Bool("global-clean-exit", false, "Route ALL non-Iran traffic through clean foreign-IP exit")
	operaBridgeBind := flag.String("opera-bridge-bind", "", "Optional local SOCKS5 bridge for opera-proxy (routes only SurfEasy discover API via clean IP, all data via Fast Lane)")
	operaApiSocks := flag.String("opera-api-socks", "", "Clean foreign-IP SOCKS5 proxy used ONLY for Opera SurfEasy discover API (bypasses IR code=801 geo-block)")
	strictCleanSocks := flag.String("strict-clean-socks", "", "Dedicated non-Opera clean foreign-IP SOCKS5 proxy (Psiphon) for geo-strict services like Gemini and raw IPs")
	strictCleanDomains := flag.String("strict-clean-domains", "", "Optional comma-separated extra domains routed to strict-clean-socks (remote-updatable)")
	serviceProbesPath := flag.String("service-probes", "", "Optional path to custom service-probes.json catalog (defaults to embedded catalog)")
	serviceProbesMode := flag.String("service-probes-mode", serviceprobe.ModeShadow, "Service-aware probing mode: off | shadow | active")
	var namedExits exitFlagList
	flag.Var(&namedExits, "exit", "Named exit for check/proxy mode, repeatable: name=socks5://host:port or name=http://host:port")
	controlNegative := flag.String("control-negative", "", "Exit name used as negative control (e.g. Iran IP) in --mode check")
	whyDomain := flag.String("domain", "", "Target domain or IP to inspect in --mode why")
	controlBind := flag.String("control-bind", "", "Optional localhost authenticated HTTP control API (e.g. 127.0.0.1:10830) for /status and /override")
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

	log.Printf("[+] %s starting (mode=%s, autopilot=%v, tlsRecordSplit=%v, prewarmTTL=%ds, bypassIran=%v)",
		CoreVersion, *mode, *autoPilotOnStart, fragCfg.TLSRecordSplit, *prewarmTTLSec, *bypassIran)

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

	case "check":
		cat, err := serviceprobe.LoadDefaultCatalog()
		if p := strings.TrimSpace(*serviceProbesPath); p != "" {
			cat, err = serviceprobe.LoadCatalogFromFile(p)
		}
		if err != nil {
			log.Fatalf("[-] failed to load service probes catalog: %v", err)
		}
		var specs []serviceprobe.ExitSpec
		for _, item := range namedExits {
			parts := strings.SplitN(item, "=", 2)
			if len(parts) != 2 {
				log.Fatalf("[-] invalid --exit %q (expected name=url)", item)
			}
			exName := strings.TrimSpace(parts[0])
			exAddr := strings.TrimSpace(parts[1])
			exAddrClean := strings.TrimPrefix(exAddr, "socks5://")
			addrCopy := exAddrClean
			specs = append(specs, serviceprobe.ExitSpec{
				Name: exName,
				Dial: func(dctx context.Context, network, target string) (net.Conn, error) {
					return socks.DialViaUpstream(dctx, addrCopy, target)
				},
			})
		}
		if len(specs) == 0 {
			log.Fatalf("[-] --mode check requires at least one --exit name=url (e.g. --exit opera=http://127.0.0.1:10828 --exit psiphon=socks5://127.0.0.1:10826)")
		}
		eng := serviceprobe.NewEngine(cat, serviceprobe.ModeShadow, specs)
		healthMap, rows := eng.RunCheckMatrix(ctx)
		fmt.Println("=== EXIT READINESS (cdn-cgi/trace) ===")
		for _, sp := range specs {
			h := healthMap[sp.Name]
			fmt.Printf("  %-12s state=%-8s ip=%-15s slash24=%-18s loc=%-4s rtt=%dms %s\n",
				sp.Name, h.State, h.ExitIP, h.ExitSlash24, h.ExitLoc, h.RTT.Milliseconds(), h.LastError)
		}
		fmt.Println("\n=== SERVICE x EXIT CAPABILITY MATRIX ===")
		svcOrder := make(map[string]int, len(cat.Services))
		for i, s := range cat.Services {
			svcOrder[s.ID] = i
		}
		exitOrder := make(map[string]int, len(specs))
		for i, sp := range specs {
			exitOrder[sp.Name] = i
		}
		sort.Slice(rows, func(i, j int) bool {
			if svcOrder[rows[i].ServiceID] != svcOrder[rows[j].ServiceID] {
				return svcOrder[rows[i].ServiceID] < svcOrder[rows[j].ServiceID]
			}
			return exitOrder[rows[i].ExitName] < exitOrder[rows[j].ExitName]
		})
		negCtrl := strings.TrimSpace(*controlNegative)
		lastSvc := ""
		for _, r := range rows {
			if lastSvc != "" && lastSvc != r.ServiceID {
				fmt.Println()
			}
			lastSvc = r.ServiceID
			note := ""
			if negCtrl != "" && r.ExitName == negCtrl && r.Result.Verdict == serviceprobe.VerdictPass {
				if svc := cat.ServiceByID(r.ServiceID); svc != nil && svc.OnAllFail == "fallback_fast" {
					note = "  (expected: non-sanctioned)"
				} else {
					note = "  [! BROKEN PROBE: passed on negative control]"
				}
			}
			fmt.Printf("  %-16s %-10s %-12s code=%-3d rtt=%4dms  %s%s\n",
				r.ServiceID, r.ExitName, r.Result.Verdict, r.Result.StatusCode, r.Result.RTT.Milliseconds(), r.Result.Reason, note)
		}

	case "why":
		target := strings.TrimSpace(*whyDomain)
		if target == "" {
			log.Fatalf("[-] --mode why requires --domain <host-or-ip>")
		}
		cat, err := serviceprobe.LoadDefaultCatalog()
		if p := strings.TrimSpace(*serviceProbesPath); p != "" {
			cat, err = serviceprobe.LoadCatalogFromFile(p)
		}
		if err != nil {
			log.Fatalf("[-] failed to load service probes catalog: %v", err)
		}
		sr := &router.SmartRouter{
			BypassIran:      *bypassIran,
			HasCleanExit:    true,
			GlobalCleanExit: *globalCleanExit,
		}
		lane := sr.Classify(target)
		svc := cat.MatchService(target)
		fmt.Printf("Target:          %s\n", target)
		fmt.Printf("Router Lane:     %v\n", lane)
		fmt.Printf("Strict Clean:    %v\n", sr.IsStrictCleanExit(target))
		if svc != nil {
			fmt.Printf("Service Group:   %s\n", svc.ID)
			fmt.Printf("Prefer Exits:    %v\n", svc.PreferExits)
			fmt.Printf("Bootstrap Exit:  %s\n", svc.BootstrapExit)
			fmt.Printf("On All Fail:     %s\n", svc.OnAllFail)
			fmt.Printf("Auto-Switch:     %v\n", !svc.DisableAutoSwitch)
			fmt.Printf("Probe Type:      %s\n", svc.Probe.Type)
		} else {
			fmt.Printf("Service Group:   (none - uses default clean/fast lane policy)\n")
		}

	case "masque-test":
		if *resetIdentity {
			_ = identity.Reset(*identityPath)
			log.Printf("[*] cleared existing identity at %s", *identityPath)
		}
		log.Printf("[*] ensuring Cloudflare WARP MASQUE secp256r1 identity at %s...", *identityPath)
		id, err := identity.EnsureMasqueEnrolled(ctx, *identityPath, *zeroTrustJWT, fragCfg)
		if err != nil {
			log.Fatalf("[-] MASQUE enrollment failed: %v", err)
		}
		log.Printf("[+] identity ready: device=%s ipv4=%s masqueEndpoint=%s", id.DeviceID, id.IPv4, id.MasqueEndpoint)
		mCfg := masque.DefaultConfig(id, *masqueEndpoint, *masqueSNI, *masqueTransport, *stunPreamble, fragCfg, log.Printf)
		mCfg.HandshakeVia = strings.TrimSpace(*handshakeVia)
		mt, err := masque.NewManagedTunnel(ctx, mCfg)
		if err != nil {
			log.Fatalf("[-] native MASQUE H3 connect failed: %v", err)
		}
		defer mt.Close()
		log.Printf("[*] probing https://1.1.1.1/cdn-cgi/trace through native Go MASQUE H3 + gVisor tunnel...")
		traceRes, err := mt.ProbeTrace(ctx)
		if err != nil {
			log.Fatalf("[-] trace probe failed: %v", err)
		}
		fmt.Printf("=== NATIVE PNIFOX MASQUE (%s) RESULT ===\n", strings.ToUpper(mt.ActiveTransport()))
		fmt.Printf("  warp=%s  ip=%s  colo=%s  loc=%s  rtt=%dms\n",
			traceRes.Warp, traceRes.IP, traceRes.Colo, traceRes.Loc, traceRes.RTT.Milliseconds())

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

		fastList := parseList(*upstreamSocks)
		cleanList := parseList(*cleanExitSocks)

		var fastPool *tunnel.EndpointPool
		if len(fastList) > 0 {
			fastPool = tunnel.NewEndpointPool(fastList, 45*time.Second)
			log.Printf("[+] Fast Lane upstreams: %v", fastList)
		}
		var cleanPool *tunnel.EndpointPool
		if len(cleanList) > 0 {
			cleanPool = tunnel.NewEndpointPool(cleanList, 30*time.Second)
			log.Printf("[+] Clean Foreign-IP Anti-Sanction upstreams (strict priority): %v", cleanList)
		}

		strictCleanAddr := strings.TrimSpace(*strictCleanSocks)
		extraStrictDomains := parseList(*strictCleanDomains)
		if strictCleanAddr != "" {
			log.Printf("[+] Strict Geo-Clean Exit (Gemini/AI & raw IPs): %s", strictCleanAddr)
		}
		operaIsPrimary := len(cleanList) > 0 && strings.HasPrefix(strings.TrimSpace(cleanList[0]), "http://")

		smartRouter := &router.SmartRouter{
			BypassIran:            *bypassIran,
			HasCleanExit:          cleanPool != nil || strictCleanAddr != "",
			GlobalCleanExit:       *globalCleanExit,
			ExtraCleanHosts:       extraStrictDomains,
			ExtraStrictCleanHosts: extraStrictDomains,
		}

		var directCount, fastCount, cleanCount, udpCount atomic.Int64
		var lastCleanWinner atomic.Value
		isConnRefused := func(err error) bool {
			if err == nil {
				return false
			}
			msg := strings.ToLower(err.Error())
			return strings.Contains(msg, "connection refused") || strings.Contains(msg, "actively refused")
		}
		dialer := &net.Dialer{Timeout: 10 * time.Second, KeepAlive: 30 * time.Second}

		dialDirectAntiDPI := func(dctx context.Context, addr string) (net.Conn, error) {
			c, err := dialer.DialContext(dctx, "tcp", addr)
			if err != nil {
				return nil, err
			}
			return antidpi.WrapFragmentConn(c, fragCfg), nil
		}

		var nativeMasquePtr atomic.Pointer[masque.ManagedTunnel]
		defer func() {
			if mt := nativeMasquePtr.Load(); mt != nil {
				_ = mt.Close()
			}
		}()
		if *nativeMasque {
			readyCh := make(chan struct{})
			var readyOnce sync.Once
			signalReady := func() { readyOnce.Do(func() { close(readyCh) }) }
			go func() {
				defer signalReady()
				if *resetIdentity {
					_ = identity.Reset(*identityPath)
				}
				backoff := 3 * time.Second
				for attempt := 1; ctx.Err() == nil; attempt++ {
					var regProxyDial identity.DialContextFunc
					regUpstreams := make([]string, 0, len(fastList)+1)
					if strictCleanAddr != "" {
						regUpstreams = append(regUpstreams, strictCleanAddr)
					}
					regUpstreams = append(regUpstreams, fastList...)
					if len(regUpstreams) > 0 {
						regProxyDial = func(dctx context.Context, network, addr string) (net.Conn, error) {
							var lastErr error
							for _, up := range regUpstreams {
								if c, err := socks.DialViaUpstream(dctx, up, addr); err == nil {
									return c, nil
								} else {
									lastErr = err
								}
							}
							if lastErr == nil {
								lastErr = fmt.Errorf("no registration proxy upstream ready")
							}
							return nil, lastErr
						}
					}
					id, idErr := identity.EnsureMasqueEnrolledWithProxy(ctx, *identityPath, *zeroTrustJWT, fragCfg, regProxyDial)
					if idErr != nil {
						log.Printf("[-] native MASQUE enrollment failed (attempt %d): %v", attempt, idErr)
						signalReady()
					} else {
						mCfg := masque.DefaultConfig(id, *masqueEndpoint, *masqueSNI, *masqueTransport, *stunPreamble, fragCfg, log.Printf)
						mCfg.HandshakeVia = strings.TrimSpace(*handshakeVia)
						mt, mErr := masque.NewManagedTunnel(ctx, mCfg)
						if mErr == nil {
							nativeMasquePtr.Store(mt)
							log.Printf("[+] native Go MASQUE (%s) + STUN engine ACTIVE (zero Aether dependency)", strings.ToUpper(mt.ActiveTransport()))
							return
						}
						log.Printf("[-] native MASQUE connect failed (attempt %d): %v (retrying in %s)", attempt, mErr, backoff)
						signalReady()
					}
					// Exponential backoff with deterministic ±20% jitter up to 3 minutes.
					jitterFrac := float64(time.Now().UnixNano()%400-200) / 1000.0
					waitDur := time.Duration(float64(backoff) * (1.0 + jitterFrac))
					if waitDur < time.Second {
						waitDur = time.Second
					}
					select {
					case <-ctx.Done():
						return
					case <-time.After(waitDur):
					}
					if backoff < 180*time.Second {
						backoff *= 2
						if backoff > 180*time.Second {
							backoff = 180 * time.Second
						}
					}
				}
			}()
			// Wait up to 4s so normal ~450ms H3+STUN connects before first client packet, without blocking SOCKS5 startup.
			select {
			case <-readyCh:
			case <-time.After(4 * time.Second):
				log.Printf("[*] native Go MASQUE warming up in background; SOCKS5 listener starting immediately")
			case <-ctx.Done():
			}
		}

		var lastMasqueErrLog atomic.Int64
		tunnelRequired := !*allowDirectFallback
		dialFast := func(dctx context.Context, addr string) (net.Conn, error) {
			if strings.HasPrefix(addr, "198.18.") || strings.HasPrefix(addr, "198.19.") {
				return nil, fmt.Errorf("unroutable mapdns fake-ip target: %s", addr)
			}
			var lastErr error
			if *nativeMasque {
				mt := nativeMasquePtr.Load()
				if mt == nil {
					// Wait briefly for initial MASQUE connect rather than failing immediately during startup.
					waitDeadline := time.Now().Add(3 * time.Second)
					for mt == nil && time.Now().Before(waitDeadline) && dctx.Err() == nil {
						select {
						case <-dctx.Done():
							return nil, dctx.Err()
						case <-time.After(150 * time.Millisecond):
							mt = nativeMasquePtr.Load()
						}
					}
				}
				if mt != nil {
					conn, err := mt.DialContext(dctx, "tcp", addr)
					if err == nil {
						return conn, nil
					}
					lastErr = err
					nowSec := time.Now().Unix()
					if prev := lastMasqueErrLog.Load(); nowSec-prev >= 10 && lastMasqueErrLog.CompareAndSwap(prev, nowSec) {
						log.Printf("[!] native MASQUE dial failed for %s (%v)", addr, err)
					}
				} else {
					lastErr = fmt.Errorf("native MASQUE tunnel not ready yet")
				}
			}
			if fastPool != nil {
				conn, _, err := fastPool.RaceDial(dctx, func(rctx context.Context, proxyAddr string) (net.Conn, error) {
					return socks.DialViaUpstream(rctx, proxyAddr, addr)
				})
				if err == nil {
					return conn, nil
				}
				lastErr = err
			}
			if tunnelRequired {
				// FAIL CLOSED: Never leak real user IP via direct dial when a VPN tunnel is configured.
				return nil, fmt.Errorf("fast tunnel unavailable (fail-closed, no direct IP leak): %w", lastErr)
			}
			return dialDirectAntiDPI(dctx, addr)
		}

		dialFastUDP := func(dctx context.Context, addr string) (net.Conn, error) {
			if strings.HasPrefix(addr, "198.18.") || strings.HasPrefix(addr, "198.19.") {
				return nil, fmt.Errorf("unroutable mapdns fake-ip udp target: %s", addr)
			}
			if smartRouter.Classify(addr) == router.LaneDirectIR {
				directCount.Add(1)
				d := &net.Dialer{Timeout: 5 * time.Second}
				return d.DialContext(dctx, "udp", addr)
			}
			// Reject browser QUIC (UDP/443) when Clean Foreign Exit is active so Chrome/YouTube/AI
			// fall back to TCP/443 over Opera/Psiphon Clean Exit (no WARP IR IP leak),
			// while allowing all VoIP/WebRTC/Telegram Voice Call/Gaming UDP ports through MASQUE.
			if _, portStr, err := net.SplitHostPort(addr); err == nil && portStr == "443" {
				if (cleanPool != nil || strictCleanAddr != "") &&
					(*globalCleanExit || smartRouter.IsExplicitCleanExit(addr) || smartRouter.IsStrictCleanExit(addr)) {
					return nil, fmt.Errorf("udp/443 quic blocked to preserve clean foreign tcp exit")
				}
			}
			if *nativeMasque {
				if mt := nativeMasquePtr.Load(); mt != nil {
					conn, err := mt.DialContext(dctx, "udp", addr)
					if err == nil {
						udpCount.Add(1)
						return conn, nil
					}
					return nil, err
				}
			}
			if tunnelRequired {
				return nil, fmt.Errorf("udp tunnel unavailable (fail-closed, no direct IP leak)")
			}
			d := &net.Dialer{Timeout: 5 * time.Second}
			return d.DialContext(dctx, "udp", addr)
		}

		var spEngine *serviceprobe.Engine
		var spExitDialers map[string]func(context.Context, string) (net.Conn, error)
		if !strings.EqualFold(strings.TrimSpace(*serviceProbesMode), serviceprobe.ModeOff) {
			var cat *serviceprobe.ProbeCatalog
			var catErr error
			if p := strings.TrimSpace(*serviceProbesPath); p != "" {
				cat, catErr = serviceprobe.LoadCatalogFromFile(p)
			} else {
				cat, catErr = serviceprobe.LoadDefaultCatalog()
			}
			if catErr != nil {
				log.Printf("[!] service-probe catalog load failed: %v", catErr)
			} else {
				spExitDialers = make(map[string]func(context.Context, string) (net.Conn, error))
				var specs []serviceprobe.ExitSpec
				if operaIsPrimary {
					opAddr := strings.TrimSpace(cleanList[0])
					opDial := func(dctx context.Context, target string) (net.Conn, error) {
						return socks.DialViaUpstream(dctx, opAddr, target)
					}
					spExitDialers["opera"] = opDial
					specs = append(specs, serviceprobe.ExitSpec{
						Name: "opera",
						Dial: func(dctx context.Context, network, target string) (net.Conn, error) {
							return opDial(dctx, target)
						},
					})
				}
				psiphonAddr := strictCleanAddr
				if psiphonAddr == "" {
					for _, c := range cleanList {
						if !strings.HasPrefix(strings.TrimSpace(c), "http://") {
							psiphonAddr = strings.TrimSpace(c)
							break
						}
					}
				}
				if psiphonAddr != "" {
					psAddr := psiphonAddr
					psDial := func(dctx context.Context, target string) (net.Conn, error) {
						return socks.DialViaUpstream(dctx, psAddr, target)
					}
					spExitDialers["psiphon"] = psDial
					specs = append(specs, serviceprobe.ExitSpec{
						Name: "psiphon",
						Dial: func(dctx context.Context, network, target string) (net.Conn, error) {
							return psDial(dctx, target)
						},
					})
				}
				if len(specs) > 0 {
					spEngine = serviceprobe.NewEngine(cat, *serviceProbesMode, specs)
					spEngine.StartReadinessWatcher(ctx)
					log.Printf("[+] service-probe engine initialized (mode=%s, services=%d, exits=%d)",
						spEngine.Mode, len(cat.Services), len(specs))
				}
			}
		}

		smartDial := func(dctx context.Context, network, addr string) (net.Conn, error) {
			lane := smartRouter.Classify(addr)
			switch lane {
			case router.LaneDirectIR:
				directCount.Add(1)
				return dialer.DialContext(dctx, "tcp", addr)

			case router.LaneCleanExit:
				if spEngine != nil {
					if svc := spEngine.Catalog.MatchService(addr); svc != nil {
						spEngine.NotifyServiceAccess(ctx, svc.ID)
						if spEngine.Mode == serviceprobe.ModeActive {
						chosen, selErr := spEngine.SelectExit(svc.ID)
						if selErr == nil {
							if dialFn, ok := spExitDialers[chosen]; ok {
								cleanCount.Add(1)
								return dialFn(dctx, addr)
							}
						} else if selErr == serviceprobe.ErrFailClosed {
							return nil, selErr
						} else if selErr == serviceprobe.ErrFallbackFast {
							fastCount.Add(1)
							return dialFast(dctx, addr)
						}
						}
					}
				}
				targetHost := addr
				if h, _, err := net.SplitHostPort(addr); err == nil {
					targetHost = h
				}
				isRawIPTarget := net.ParseIP(strings.Trim(targetHost, "[]")) != nil

				// 1. Geo-strict services (Gemini / Google AI) and raw IPs when Opera is primary
				//    always route through dedicated non-Opera Clean Exit (Psiphon) — NEVER leak to WARP IR IP.
				isStrictTarget := smartRouter.IsStrictCleanExit(addr)
				if strictCleanAddr != "" && (isStrictTarget || (operaIsPrimary && isRawIPTarget)) {
					deadline := time.Now().Add(6 * time.Second)
					attemptTimeout := 4 * time.Second
					if !isStrictTarget {
						attemptTimeout = 1500 * time.Millisecond
					}
					var lastErr error
					for {
						attemptCtx, cancel := context.WithTimeout(dctx, attemptTimeout)
						conn, err := socks.DialViaUpstream(attemptCtx, strictCleanAddr, addr)
						cancel()
						if err == nil && conn != nil {
							cleanCount.Add(1)
							return conn, nil
						}
						lastErr = err
						if !isStrictTarget || !isConnRefused(err) || time.Now().After(deadline) || dctx.Err() != nil {
							break
						}
						select {
						case <-dctx.Done():
							return nil, dctx.Err()
						case <-time.After(350 * time.Millisecond):
						}
					}
					if isStrictTarget {
						return nil, fmt.Errorf("strict clean exit failed (fail-closed, no WARP IR leak): %w", lastErr)
					}
					// Raw IP (e.g. Telegram DC) when CleanExit is still warming up or stalled:
					// fall back immediately to Fast Lane (Native MASQUE) instead of blocking connectivity.
					fastCount.Add(1)
					return dialFast(dctx, addr)
				}

				if cleanPool != nil {
					// 2. General Clean Exit (Opera primary in AUTO/OPERA, Psiphon in PSIPHON).
					//    Wait up to 6s during startup warmup ONLY for explicitly sanctioned domains;
					//    general web traffic falls back immediately (<1ms on ECONNREFUSED) to Fast Lane.
					isExplicitClean := smartRouter.IsExplicitCleanExit(addr)
					warmupDeadline := time.Now().Add(6 * time.Second)
					cleanAttemptTimeout := 7 * time.Second
					primaryTimeout := 3500 * time.Millisecond
					fallbackTimeout := 3 * time.Second
					if !isExplicitClean {
						if *globalCleanExit {
							// When Global Clean Exit is enabled, ensure primary + fallback budget
							// never starves Psiphon fallback and leaks a WARP IR IP.
							cleanAttemptTimeout = 6 * time.Second
							primaryTimeout = 2 * time.Second
							fallbackTimeout = 3500 * time.Millisecond
						} else {
							cleanAttemptTimeout = 4 * time.Second
							primaryTimeout = 1500 * time.Millisecond
							fallbackTimeout = 2 * time.Second
						}
					}
					var lastErr error
					for {
						cleanCtx, cancel := context.WithTimeout(dctx, cleanAttemptTimeout)
						conn, winner, err := cleanPool.PriorityDialForHost(
							cleanCtx,
							ctx,
							addr,
							primaryTimeout,
							fallbackTimeout,
							isConnRefused,
							func(rctx context.Context, proxyAddr string) (net.Conn, error) {
								return socks.DialViaUpstream(rctx, proxyAddr, addr)
							},
							func(pctx context.Context, primaryAddr string) error {
								pc, perr := socks.DialViaUpstream(pctx, primaryAddr, "cloudflare.com:443")
								if perr == nil && pc != nil {
									_ = pc.Close()
								}
								return perr
							},
							func(primaryAddr string) {
								log.Printf("[+] clean-exit primary recovered (background probe): %s", primaryAddr)
							},
						)
						cancel()
						if err == nil {
							if prev, _ := lastCleanWinner.Swap(winner).(string); prev != winner {
								log.Printf("[+] clean-exit active: %s", winner)
							}
							cleanCount.Add(1)
							return conn, nil
						}
						lastErr = err
						if isExplicitClean && len(cleanList) == 1 && isConnRefused(err) && time.Now().Before(warmupDeadline) && dctx.Err() == nil {
							select {
							case <-dctx.Done():
								return nil, dctx.Err()
							case <-time.After(350 * time.Millisecond):
								continue
							}
						}
						break
					}
					// Fail closed ONLY for explicitly sanctioned/IP-sensitive services (AI, banking, leak checkers).
					// For general web traffic routed here solely by GlobalCleanExit, fall back to Fast Lane
					// (Native MASQUE) so internet works immediately while Clean Exit warms up or recovers.
					if isExplicitClean {
						return nil, fmt.Errorf("clean exit unavailable (fail-closed, no WARP IR leak): %w", lastErr)
					}
					fastCount.Add(1)
					return dialFast(dctx, addr)
				}
				fastCount.Add(1)
				return dialFast(dctx, addr)

			default:
				fastCount.Add(1)
				return dialFast(dctx, addr)
			}
		}

		if ob := strings.TrimSpace(*operaBridgeBind); ob != "" {
			apiUpstream := strings.TrimSpace(*operaApiSocks)
			operaBridgeDial := func(dctx context.Context, network, addr string) (net.Conn, error) {
				// opera-proxy chains -api-proxy (127.0.0.1:10826) through -proxy (this bridge) ONLY for SurfEasy API calls.
				// Forward that exact loopback target directly to Psiphon (clean IP), and route ALL Opera data tunnels via WARP Fast Lane.
				if apiUpstream != "" && strings.EqualFold(strings.TrimSpace(addr), apiUpstream) {
					return dialer.DialContext(dctx, "tcp", apiUpstream)
				}
				return dialFast(dctx, addr)
			}
			bridgeSrv := &socks.Server{
				BindAddr:   ob,
				Dial:       operaBridgeDial,
				SniffRawIP: false,
				AuthUser:   os.Getenv("PNIFOX_BRIDGE_USER"),
				AuthPass:   os.Getenv("PNIFOX_BRIDGE_PASS"),
			}
			go func() {
				if err := bridgeSrv.ListenAndServe(ctx, func(addr string) {
					log.Printf("[+] opera-vpn split-API bridge listening on %s (api=%s, data=WARP FastLane)", addr, apiUpstream)
				}); err != nil {
					log.Printf("[!] opera-vpn bridge error on %s: %v", ob, err)
				}
			}()
		}

		if hb := strings.TrimSpace(*httpBindAddr); hb != "" {
			httpSrv := &socks.HTTPProxyServer{
				BindAddr: hb,
				Dial:     smartDial,
			}
			go func() {
				if err := httpSrv.ListenAndServe(ctx, func(addr string) {
					log.Printf("[+] http/connect 3-lane proxy listening on %s", addr)
				}); err != nil {
					log.Printf("[!] http/connect proxy error on %s: %v", hb, err)
				}
			}()
		}

		socksUser := os.Getenv("PNIFOX_SOCKS_USER")
		socksPass := os.Getenv("PNIFOX_SOCKS_PASS")
		if socksUser != "" || socksPass != "" {
			log.Printf("[+] localhost SOCKS5 RFC 1929 auth enabled (env credentials)")
		}
		controlToken := os.Getenv("PNIFOX_CONTROL_TOKEN")
		if controlToken == "" {
			controlToken = socksPass
		}
		if cb := strings.TrimSpace(*controlBind); cb != "" && spEngine != nil {
			go func() {
				if err := spEngine.ServeControl(ctx, cb, controlToken, func(addr string) {
					log.Printf("[+] authenticated control API listening on http://%s (/status, /override)", addr)
				}); err != nil {
					log.Printf("[!] control API error on %s: %v", cb, err)
				}
			}()
		}

		srv := &socks.Server{
			BindAddr:   *bindAddr,
			Dial:       smartDial,
			DialUDP:    dialFastUDP,
			SniffRawIP: true,
			AuthUser:   socksUser,
			AuthPass:   socksPass,
		}

		go func() {
			ticker := time.NewTicker(45 * time.Second)
			defer ticker.Stop()
			for {
				select {
				case <-ctx.Done():
					return
				case <-ticker.C:
					log.Printf("[stats] lanes: fast=%d clean_exit=%d direct_ir=%d udp=%d",
						fastCount.Load(), cleanCount.Load(), directCount.Load(), udpCount.Load())
				}
			}
		}()

		err := srv.ListenAndServe(ctx, func(addr string) {
			log.Printf("[+] socks5 3-lane smart server listening on %s (TCP + UDP ASSOCIATE)", addr)
		})
		if err != nil {
			log.Fatalf("[-] socks5 server stopped: %v", err)
		}
	}
}
