package main

import (
	"context"
	"crypto/ecdsa"
	"crypto/elliptic"
	"crypto/rand"
	"crypto/x509"
	"encoding/hex"
	"encoding/json"
	"encoding/pem"
	"errors"
	"flag"
	"fmt"
	"net"
	"os"
	"os/signal"
	"path/filepath"
	"sort"
	"strconv"
	"strings"
	"sync"
	"syscall"
	"time"

	"github.com/openrung/openrung/brokerapi"
	"github.com/openrung/openrung/wsscore"
)

const bridgeVersion = "1.0.2"

type relaySummary struct {
	ID          string `json:"id"`
	Label       string `json:"label"`
	Country     string `json:"country"`
	CountryCode string `json:"country_code"`
	City        string `json:"city,omitempty"`
	NodeClass   string `json:"node_class"`
	LatencyMs   int    `json:"latency_ms"`
	HasWSS      bool   `json:"has_wss"`
}

type listOutput struct {
	BrokerURL string         `json:"broker_url"`
	Count     int            `json:"count"`
	Relays    []relaySummary `json:"relays"`
}

type connectOutput struct {
	Status         string `json:"status"`
	Transport      string `json:"transport"`
	BrokerURL      string `json:"broker_url"`
	RelayID        string `json:"relay_id"`
	RelayLabel     string `json:"relay_label"`
	Country        string `json:"country"`
	CountryCode    string `json:"country_code"`
	NodeClass      string `json:"node_class"`
	Address        string `json:"address"`
	Port           int    `json:"port"`
	ServerName     string `json:"server_name"`
	LatencyMs      int    `json:"latency_ms"`
	LeaseExpiresAt string `json:"lease_expires_at,omitempty"`
	XrayConfigPath string `json:"xray_config_path,omitempty"`
	Note           string `json:"note"`
}

func main() {
	if len(os.Args) < 2 {
		usage()
		os.Exit(2)
	}

	switch os.Args[1] {
	case "version", "-v", "--version":
		fmt.Printf("openrung-bridge/%s (brokerapi/0.13.1 wsscore/0.9.0)\n", bridgeVersion)
	case "list":
		if err := runList(os.Args[2:]); err != nil {
			emitError(err)
			os.Exit(1)
		}
	case "connect":
		if err := runConnect(os.Args[2:]); err != nil {
			emitError(err)
			os.Exit(1)
		}
	default:
		usage()
		os.Exit(2)
	}
}

func usage() {
	fmt.Fprintln(os.Stderr, "Usage: openrung-bridge <version|list|connect> [flags]")
}

func emitError(err error) {
	b, _ := json.Marshal(map[string]string{
		"status": "error",
		"error":  err.Error(),
	})
	fmt.Println(string(b))
}

func newBrokerClient() *brokerapi.Client {
	return brokerapi.NewClient(brokerapi.NewHTTPClient(20*time.Second), brokerapi.Options{
		AppVersion: "pnifox-3.1.0",
	})
}

func discoverBroker(ctx context.Context, client *brokerapi.Client, brokerOverride string, limit int) (brokerapi.Fetch, brokerapi.Candidates, error) {
	candidates := brokerapi.BrokerCandidates(brokerOverride)
	var lastErr error
	for attempt := 0; attempt < 2; attempt++ {
		tryCtx, cancel := context.WithTimeout(ctx, 20*time.Second)
		fetch, err := client.FirstReachable(tryCtx, candidates, brokerapi.ListOptions{
			Limit:   limit,
			Stagger: 500 * time.Millisecond,
		})
		cancel()
		if err == nil {
			return fetch, candidates, nil
		}
		lastErr = err
		time.Sleep(300 * time.Millisecond)
	}
	return brokerapi.Fetch{}, candidates, lastErr
}

func runList(args []string) error {
	fs := flag.NewFlagSet("list", flag.ContinueOnError)
	limit := fs.Int("limit", 20, "maximum relays to fetch")
	probe := fs.Bool("probe", true, "probe TCP latency for top relays")
	brokerOverride := fs.String("broker", "", "optional broker URL override")
	timeoutSec := fs.Int("timeout", 30, "overall discovery timeout in seconds")
	if err := fs.Parse(args); err != nil {
		return err
	}

	ctx, cancel := context.WithTimeout(context.Background(), time.Duration(*timeoutSec)*time.Second)
	defer cancel()

	client := newBrokerClient()
	fetch, _, err := discoverBroker(ctx, client, *brokerOverride, *limit)
	if err != nil {
		return fmt.Errorf("broker discovery failed: %w", err)
	}

	var decoded brokerapi.RelayListResponse
	if err := json.Unmarshal(fetch.RelayList.JSON(), &decoded); err != nil {
		return fmt.Errorf("decode relay list: %w", err)
	}

	summaries := make([]relaySummary, len(decoded.Relays))
	for i, r := range decoded.Relays {
		label := r.Label
		if label == "" {
			label = r.ID
		}
		summaries[i] = relaySummary{
			ID:          r.ID,
			Label:       label,
			Country:     r.Country,
			CountryCode: r.CountryCode,
			City:        r.City,
			NodeClass:   r.NodeClass,
			LatencyMs:   -1,
			HasWSS:      len(r.WSSFronts) > 0,
		}
	}

	if *probe && len(decoded.Relays) > 0 {
		maxProbe := len(decoded.Relays)
		if maxProbe > 16 {
			maxProbe = 16
		}
		var wg sync.WaitGroup
		for i := 0; i < maxProbe; i++ {
			wg.Add(1)
			go func(idx int, rel brokerapi.RelayDescriptor) {
				defer wg.Done()
				if ms := probeTCP(rel.PublicHost, rel.PublicPort, 2*time.Second); ms >= 0 {
					summaries[idx].LatencyMs = ms
				}
			}(i, decoded.Relays[i])
		}
		wg.Wait()

		sort.SliceStable(summaries, func(i, j int) bool {
			li, lj := summaries[i].LatencyMs, summaries[j].LatencyMs
			if li >= 0 && lj >= 0 {
				return li < lj
			}
			return li >= 0
		})
	}

	out := listOutput{
		BrokerURL: fetch.BrokerURL,
		Count:     len(summaries),
		Relays:    summaries,
	}
	b, err := json.MarshalIndent(out, "", "  ")
	if err != nil {
		return err
	}
	fmt.Println(string(b))
	return nil
}

func filterRelays(relays []brokerapi.RelayDescriptor, relayID, country string) []brokerapi.RelayDescriptor {
	rid := strings.TrimSpace(relayID)
	cc := strings.ToUpper(strings.TrimSpace(country))
	if rid == "" && cc == "" {
		return relays
	}
	var filtered []brokerapi.RelayDescriptor
	for _, r := range relays {
		if rid != "" && r.ID != rid && !strings.EqualFold(r.Label, rid) {
			continue
		}
		if cc != "" && !strings.EqualFold(r.CountryCode, cc) {
			continue
		}
		filtered = append(filtered, r)
	}
	return filtered
}

func hasUsableClientID(relays []brokerapi.RelayDescriptor) bool {
	for _, r := range relays {
		if strings.TrimSpace(r.ClientID) != "" {
			return true
		}
	}
	return false
}

func runConnect(args []string) error {
	fs := flag.NewFlagSet("connect", flag.ContinueOnError)
	relayID := fs.String("relay-id", "", "specific relay ID or label to connect to")
	country := fs.String("country", "", "optional ISO-2 country code (e.g. DE, FI, US)")
	mode := fs.String("mode", "auto", "transport mode: auto, direct, or wss")
	stateDir := fs.String("state-dir", "", "directory for persistent anonymous device key")
	socksPort := fs.Int("socks-port", 10820, "local SOCKS5 port for generated Xray config")
	httpPort := fs.Int("http-port", 0, "optional local HTTP proxy port (0 = disabled)")
	xrayConfigPath := fs.String("xray-config", "", "path to write generated Xray VLESS+REALITY JSON config")
	brokerOverride := fs.String("broker", "", "optional broker URL override")
	keepAlive := fs.Bool("keep-alive", false, "stay running even in direct mode until SIGTERM")
	if err := fs.Parse(args); err != nil {
		return err
	}

	normalizedMode := strings.ToLower(strings.TrimSpace(*mode))
	if normalizedMode != "auto" && normalizedMode != "direct" && normalizedMode != "wss" {
		return fmt.Errorf("invalid mode %q (want auto, direct, or wss)", *mode)
	}

	ctx, stop := signal.NotifyContext(context.Background(), os.Interrupt, syscall.SIGTERM)
	defer stop()

	client := newBrokerClient()
	fetch, candidates, err := discoverBroker(ctx, client, *brokerOverride, 20)
	if err != nil {
		return fmt.Errorf("broker discovery failed: %w", err)
	}
	brokerURL := fetch.BrokerURL
	useAzureSNI := fetch.AzureSNI

	var decoded brokerapi.RelayListResponse
	if err := json.Unmarshal(fetch.RelayList.JSON(), &decoded); err != nil {
		return fmt.Errorf("decode relay list: %w", err)
	}

	relays := filterRelays(decoded.Relays, *relayID, *country)
	leaseExpiresAt := ""
	clientIdentityID := "pnifox-" + randomHex(6)

	// If directory descriptors omit client_id (per-user lease mode), perform anonymous ECDSA auth + RequestAccess
	if !hasUsableClientID(relays) {
		dir := *stateDir
		if dir == "" {
			if cfgDir, err := os.UserConfigDir(); err == nil {
				dir = filepath.Join(cfgDir, "pnifox", "openrung")
			} else {
				dir = os.TempDir()
			}
		}
		privKey, kErr := loadOrCreateDeviceKey(filepath.Join(dir, "openrung_device_key.pem"))
		if kErr != nil {
			return fmt.Errorf("device key: %w", kErr)
		}

		authURLs := []string{brokerURL}
		for _, u := range candidates.URLs {
			if u != brokerURL {
				authURLs = append(authURLs, u)
			}
		}
		var lastAuthErr error
		for _, u := range authURLs {
			trySNI := true
			if u == brokerURL && !brokerapi.EndpointUnboundBrokerFront(u) {
				trySNI = useAzureSNI
			}
			authCtx := brokerapi.WithAzureSNI(ctx, trySNI)
			cCtx, cCancel := context.WithTimeout(authCtx, 12*time.Second)
			challenge, cErr := client.RequestUserChallenge(cCtx, u)
			cCancel()
			if cErr != nil {
				lastAuthErr = cErr
				continue
			}
			authReq, sErr := brokerapi.SignUserAuth(privKey, challenge.Challenge)
			if sErr != nil {
				return fmt.Errorf("sign user auth: %w", sErr)
			}
			aCtx, aCancel := context.WithTimeout(authCtx, 12*time.Second)
			aResp, aErr := client.AuthenticateUser(aCtx, u, authReq)
			aCancel()
			if aErr != nil {
				lastAuthErr = aErr
				continue
			}
			rCtx, rCancel := context.WithTimeout(authCtx, 12*time.Second)
			accResp, accErr := client.RequestAccess(rCtx, u, brokerapi.AccessRequest{
				Limit:       12,
				RelayID:     strings.TrimSpace(*relayID),
				Country:     strings.ToUpper(strings.TrimSpace(*country)),
				AccessToken: aResp.AccessToken,
			})
			rCancel()
			if accErr != nil {
				lastAuthErr = accErr
				continue
			}
			relays = accResp.Relays
			brokerURL = u
			useAzureSNI = trySNI
			clientIdentityID = aResp.UserID
			if !accResp.LeaseExpiresAt.IsZero() {
				leaseExpiresAt = accResp.LeaseExpiresAt.UTC().Format(time.RFC3339)
			}
			lastAuthErr = nil
			break
		}
		if lastAuthErr != nil {
			return fmt.Errorf("relay access auth failed: %w", lastAuthErr)
		}
	}

	if len(relays) == 0 {
		return errors.New("no matching OpenRung relays found")
	}

	var chosen brokerapi.RelayDescriptor
	chosenLatency := -1
	transport := "direct"
	targetHost := ""
	targetPort := 0
	var wssClient *wsscore.Client

	if normalizedMode == "auto" || normalizedMode == "direct" {
		if rel, ms, ok := pickFastestDirectRelay(relays); ok {
			chosen = rel
			chosenLatency = ms
			transport = "direct"
			targetHost = rel.PublicHost
			targetPort = rel.PublicPort
		} else if normalizedMode == "direct" {
			return errors.New("no OpenRung relay reachable via direct TCP")
		}
	}

	if targetHost == "" {
		// Fall back to WSS/CDN (CloudFront/Bunny no-SNI) via wsscore
		sessionID := randomHex(8)
		var lastWSSErr error
		for _, rel := range relays {
			if len(rel.WSSFronts) == 0 {
				continue
			}
			for _, front := range rel.WSSFronts {
				wssCtx, wssCancel := context.WithTimeout(brokerapi.WithAzureSNI(ctx, useAzureSNI), 18*time.Second)
				ticket, tErr := client.RequestWSSTicket(wssCtx, brokerURL, brokerapi.WSSTicketRequest{
					RelayID: rel.ID,
					FrontID: front.ID,
					Identity: brokerapi.Identity{
						ClientID:  clientIdentityID,
						SessionID: sessionID,
					},
				})
				if tErr != nil {
					wssCancel()
					lastWSSErr = tErr
					continue
				}
				wc, dErr := wsscore.DialClient(wssCtx, wsscore.ClientOptions{
					URL:              ticket.URL,
					Ticket:           ticket.Ticket,
					NativeFrontNoSNI: true,
					HandshakeTimeout: 12 * time.Second,
				})
				wssCancel()
				if dErr != nil {
					lastWSSErr = dErr
					continue
				}
				h, p := wc.Endpoint()
				chosen = rel
				wssClient = wc
				transport = "wss"
				targetHost = h
				targetPort = p
				break
			}
			if wssClient != nil {
				break
			}
		}
		if wssClient == nil {
			if lastWSSErr != nil {
				return fmt.Errorf("direct and WSS fallback both failed: %w", lastWSSErr)
			}
			return errors.New("no direct relay reachable and no WSS-capable relay available")
		}
	}

	if *xrayConfigPath != "" {
		cfgBytes, err := buildXrayConfig(chosen, targetHost, targetPort, *socksPort, *httpPort)
		if err != nil {
			if wssClient != nil {
				_ = wssClient.Close()
			}
			return fmt.Errorf("build xray config: %w", err)
		}
		if err := os.MkdirAll(filepath.Dir(*xrayConfigPath), 0o755); err != nil {
			if wssClient != nil {
				_ = wssClient.Close()
			}
			return err
		}
		if err := os.WriteFile(*xrayConfigPath, cfgBytes, 0o600); err != nil {
			if wssClient != nil {
				_ = wssClient.Close()
			}
			return err
		}
	}

	label := chosen.Label
	if label == "" {
		label = chosen.ID
	}
	out := connectOutput{
		Status:         "ready",
		Transport:      transport,
		BrokerURL:      brokerURL,
		RelayID:        chosen.ID,
		RelayLabel:     label,
		Country:        chosen.Country,
		CountryCode:    chosen.CountryCode,
		NodeClass:      chosen.NodeClass,
		Address:        targetHost,
		Port:           targetPort,
		ServerName:     chosen.ServerName,
		LatencyMs:      chosenLatency,
		LeaseExpiresAt: leaseExpiresAt,
		XrayConfigPath: *xrayConfigPath,
		Note:           "TCP/Web/YouTube/Telegram chat ready (UDP/Voice calls are blocked by OpenRung relays)",
	}
	b, _ := json.Marshal(out)
	fmt.Println(string(b))

	if wssClient != nil {
		defer wssClient.Close()
		err := wssClient.Serve(ctx)
		if err != nil && !errors.Is(err, context.Canceled) {
			return err
		}
		return nil
	}

	if *keepAlive {
		<-ctx.Done()
	}
	return nil
}

func pickFastestDirectRelay(relays []brokerapi.RelayDescriptor) (brokerapi.RelayDescriptor, int, bool) {
	type result struct {
		idx int
		ms  int
	}
	maxCheck := len(relays)
	if maxCheck > 10 {
		maxCheck = 10
	}
	ch := make(chan result, maxCheck)
	var wg sync.WaitGroup
	for i := 0; i < maxCheck; i++ {
		wg.Add(1)
		go func(idx int, r brokerapi.RelayDescriptor) {
			defer wg.Done()
			if ms := probeTCP(r.PublicHost, r.PublicPort, 2500*time.Millisecond); ms >= 0 {
				ch <- result{idx: idx, ms: ms}
			}
		}(i, relays[i])
	}
	go func() {
		wg.Wait()
		close(ch)
	}()

	bestIdx := -1
	bestMs := 1 << 30
	for res := range ch {
		if res.ms < bestMs {
			bestMs = res.ms
			bestIdx = res.idx
		}
	}
	if bestIdx < 0 {
		return brokerapi.RelayDescriptor{}, -1, false
	}
	return relays[bestIdx], bestMs, true
}

func probeTCP(host string, port int, timeout time.Duration) int {
	if host == "" || port <= 0 {
		return -1
	}
	addr := net.JoinHostPort(host, strconv.Itoa(port))
	start := time.Now()
	conn, err := net.DialTimeout("tcp", addr, timeout)
	if err != nil {
		return -1
	}
	_ = conn.Close()
	return int(time.Since(start).Milliseconds())
}

func loadOrCreateDeviceKey(path string) (*ecdsa.PrivateKey, error) {
	if raw, err := os.ReadFile(path); err == nil {
		if block, _ := pem.Decode(raw); block != nil {
			if key, err := x509.ParseECPrivateKey(block.Bytes); err == nil {
				return key, nil
			}
		}
	}
	key, err := ecdsa.GenerateKey(elliptic.P256(), rand.Reader)
	if err != nil {
		return nil, err
	}
	der, err := x509.MarshalECPrivateKey(key)
	if err != nil {
		return nil, err
	}
	pemBytes := pem.EncodeToMemory(&pem.Block{Type: "EC PRIVATE KEY", Bytes: der})
	if err := os.MkdirAll(filepath.Dir(path), 0o700); err == nil {
		_ = os.WriteFile(path, pemBytes, 0o600)
	}
	return key, nil
}

func randomHex(n int) string {
	b := make([]byte, n)
	_, _ = rand.Read(b)
	return hex.EncodeToString(b)
}

func buildXrayConfig(relay brokerapi.RelayDescriptor, targetHost string, targetPort, socksPort, httpPort int) ([]byte, error) {
	flow := relay.Flow
	if flow == "" {
		flow = brokerapi.FlowVision
	}
	inbounds := []map[string]any{
		{
			"tag":      "socks-in",
			"listen":   "127.0.0.1",
			"port":     socksPort,
			"protocol": "socks",
			"settings": map[string]any{
				"auth": "noauth",
				"udp":  true,
			},
			"sniffing": map[string]any{
				"enabled":      true,
				"destOverride": []string{"http", "tls", "quic"},
			},
		},
	}
	if httpPort > 0 {
		inbounds = append(inbounds, map[string]any{
			"tag":      "http-in",
			"listen":   "127.0.0.1",
			"port":     httpPort,
			"protocol": "http",
			"settings": map[string]any{},
			"sniffing": map[string]any{
				"enabled":      true,
				"destOverride": []string{"http", "tls"},
			},
		})
	}

	cfg := map[string]any{
		"log": map[string]any{
			"loglevel": "warning",
		},
		"inbounds": inbounds,
		"outbounds": []map[string]any{
			{
				"tag":      "openrung-out",
				"protocol": "vless",
				"settings": map[string]any{
					"vnext": []map[string]any{
						{
							"address": targetHost,
							"port":    targetPort,
							"users": []map[string]any{
								{
									"id":         relay.ClientID,
									"encryption": "none",
									"flow":       flow,
								},
							},
						},
					},
				},
				"streamSettings": map[string]any{
					"network":  "tcp",
					"security": "reality",
					"realitySettings": map[string]any{
						"serverName":  relay.ServerName,
						"fingerprint": "chrome",
						"publicKey":   relay.RealityPublicKey,
						"shortId":     relay.ShortID,
						"spiderX":     "/",
					},
				},
			},
			{
				"tag":      "direct",
				"protocol": "freedom",
			},
		},
		"routing": map[string]any{
			"domainStrategy": "AsIs",
			"rules": []map[string]any{
				{
					"type":        "field",
					"ip":          []string{"127.0.0.0/8", "10.0.0.0/8", "172.16.0.0/12", "192.168.0.0/16", "::1/128", "fc00::/7"},
					"outboundTag": "direct",
				},
			},
		},
	}
	return json.MarshalIndent(cfg, "", "  ")
}