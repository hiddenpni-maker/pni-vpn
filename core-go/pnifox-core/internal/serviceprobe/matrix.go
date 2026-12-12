package serviceprobe

import (
	"context"
	"crypto/tls"
	"errors"
	"fmt"
	"io"
	"log"
	"net"
	"net/http"
	"strings"
	"sync"
	"time"
)

const (
	ModeOff    = "off"
	ModeShadow = "shadow"
	ModeActive = "active"

	chromeProbeUA = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
)

var (
	ErrFailClosed   = errors.New("service-probe: all exits failed (fail-closed)")
	ErrFallbackFast = errors.New("service-probe: all exits failed (fallback-fast)")
)

type ExitSpec struct {
	Name string
	Dial func(ctx context.Context, network, addr string) (net.Conn, error)
}

type ProbeResult struct {
	Passed     bool
	StatusCode int
	RTT        time.Duration
	Reason     string
	CheckedAt  time.Time
}

type serviceState struct {
	currentExit       string
	stuckSince        time.Time
	consecutivePasses map[string]int
	results           map[string]ProbeResult

	pinnedExit string
	pinUntil   time.Time

	shortBursts []time.Time
}

type Engine struct {
	Catalog *ProbeCatalog
	Mode    string // "off" | "shadow" | "active"
	Now     func() time.Time

	mu     sync.RWMutex
	exits  map[string]ExitSpec
	states map[string]*serviceState
}

func NewEngine(cat *ProbeCatalog, mode string, exits []ExitSpec) *Engine {
	m := strings.ToLower(strings.TrimSpace(mode))
	switch m {
	case ModeOff, ModeShadow, ModeActive:
	default:
		m = ModeShadow
	}
	exMap := make(map[string]ExitSpec, len(exits))
	for _, ex := range exits {
		if ex.Name != "" && ex.Dial != nil {
			exMap[ex.Name] = ex
		}
	}
	return &Engine{
		Catalog: cat,
		Mode:    m,
		Now:     time.Now,
		exits:   exMap,
		states:  make(map[string]*serviceState),
	}
}

func (e *Engine) now() time.Time {
	if e.Now != nil {
		return e.Now()
	}
	return time.Now()
}

func (e *Engine) getOrCreateStateLocked(serviceID string) *serviceState {
	st, ok := e.states[serviceID]
	if !ok {
		st = &serviceState{
			consecutivePasses: make(map[string]int),
			results:           make(map[string]ProbeResult),
		}
		e.states[serviceID] = st
	}
	return st
}

// PinServiceExit manually pins a service to a specific named exit for ttl
// (backs the one-tap "This service isn't working -> next exit" button).
func (e *Engine) PinServiceExit(serviceID, exitName string, ttl time.Duration) error {
	e.mu.Lock()
	defer e.mu.Unlock()
	if _, ok := e.exits[exitName]; !ok {
		return fmt.Errorf("unknown exit %q", exitName)
	}
	st := e.getOrCreateStateLocked(serviceID)
	now := e.now()
	st.pinnedExit = exitName
	st.pinUntil = now.Add(ttl)
	st.currentExit = exitName
	st.stuckSince = now
	return nil
}

// RecordProbeOutcome updates the capability matrix with anti-flapping hysteresis.
func (e *Engine) RecordProbeOutcome(serviceID, exitName string, res ProbeResult) {
	svc := e.Catalog.ServiceByID(serviceID)
	if svc == nil {
		return
	}
	e.mu.Lock()
	defer e.mu.Unlock()

	now := res.CheckedAt
	if now.IsZero() {
		now = e.now()
		res.CheckedAt = now
	}
	st := e.getOrCreateStateLocked(serviceID)
	st.results[exitName] = res
	if res.Passed {
		st.consecutivePasses[exitName]++
	} else {
		st.consecutivePasses[exitName] = 0
	}

	// Respect active manual pin.
	if st.pinnedExit != "" && now.Before(st.pinUntil) {
		return
	}

	// Initialize sticky exit if unset.
	if st.currentExit == "" {
		if res.Passed {
			st.currentExit = exitName
			st.stuckSince = now
		}
		return
	}

	// If current exit failed, switch immediately to best passing exit (unless disable_auto_switch).
	if st.currentExit == exitName && !res.Passed {
		if svc.DisableAutoSwitch {
			return
		}
		for _, cand := range svc.PreferExits {
			if cand == exitName {
				continue
			}
			if _, exists := e.exits[cand]; !exists {
				continue
			}
			if r, ok := st.results[cand]; ok && r.Passed {
				st.currentExit = cand
				st.stuckSince = now
				return
			}
		}
		st.currentExit = ""
		return
	}

	// Anti-flapping promotion: only move to a higher-priority exit if:
	// 1. Auto-switch is allowed
	// 2. MinStickSec has elapsed on currentExit
	// 3. Candidate has >= PromoteConsecutivePasses consecutive passes
	if svc.DisableAutoSwitch || !res.Passed || st.currentExit == exitName {
		return
	}
	curIdx := exitPriorityIndex(svc.PreferExits, st.currentExit)
	candIdx := exitPriorityIndex(svc.PreferExits, exitName)
	if candIdx < 0 || (curIdx >= 0 && candIdx >= curIdx) {
		return
	}
	minStick := time.Duration(e.Catalog.MinStickSec) * time.Second
	if now.Sub(st.stuckSince) < minStick {
		return
	}
	if st.consecutivePasses[exitName] < e.Catalog.PromoteConsecutivePasses {
		return
	}
	st.currentExit = exitName
	st.stuckSince = now
}

// SelectExit returns the chosen named exit for a matched service according to
// manual pins, sticky state, bootstrap fallback, and fail-closed policy.
func (e *Engine) SelectExit(serviceID string) (string, error) {
	svc := e.Catalog.ServiceByID(serviceID)
	if svc == nil {
		return "", fmt.Errorf("unknown service %q", serviceID)
	}
	e.mu.RLock()
	defer e.mu.RUnlock()

	now := e.now()
	st := e.states[serviceID]

	// 1. Active manual pin always wins.
	if st != nil && st.pinnedExit != "" && now.Before(st.pinUntil) {
		if _, ok := e.exits[st.pinnedExit]; ok {
			return st.pinnedExit, nil
		}
	}

	// 2. Current sticky exit if still valid.
	if st != nil && st.currentExit != "" {
		if _, ok := e.exits[st.currentExit]; ok {
			if r, hasRes := st.results[st.currentExit]; !hasRes || r.Passed || svc.DisableAutoSwitch {
				return st.currentExit, nil
			}
		}
	}

	// 3. If no probe results exist yet, use safe bootstrap_exit without blocking startup.
	if st == nil || len(st.results) == 0 {
		if svc.BootstrapExit != "" {
			if _, ok := e.exits[svc.BootstrapExit]; ok {
				return svc.BootstrapExit, nil
			}
		}
		for _, cand := range svc.PreferExits {
			if _, ok := e.exits[cand]; ok {
				return cand, nil
			}
		}
	}

	// 4. Pick first passing exit in prefer_exits order.
	if st != nil {
		for _, cand := range svc.PreferExits {
			if _, ok := e.exits[cand]; !ok {
				continue
			}
			if r, ok := st.results[cand]; ok && r.Passed {
				return cand, nil
			}
		}
	}

	if svc.OnAllFail == "fallback_fast" {
		return "", ErrFallbackFast
	}
	return "", ErrFailClosed
}

// RecordShortBurst observes completed connections to detect TLS-opaque geo-blocks
// (e.g. >= 4 short-lived connections receiving < 4KB within 30s).
// Returns true when a burst hint fires.
func (e *Engine) RecordShortBurst(serviceID, exitName string, rxBytes int64) bool {
	if rxBytes >= 4096 {
		return false
	}
	e.mu.Lock()
	defer e.mu.Unlock()
	st := e.getOrCreateStateLocked(serviceID)
	now := e.now()
	cutoff := now.Add(-30 * time.Second)
	kept := st.shortBursts[:0]
	for _, ts := range st.shortBursts {
		if ts.After(cutoff) {
			kept = append(kept, ts)
		}
	}
	kept = append(kept, now)
	st.shortBursts = kept
	if len(kept) >= 4 {
		st.shortBursts = nil
		log.Printf("[service-probe][%s] burst-hint service=%s exit=%s (4+ low-rx connections in 30s)", e.Mode, serviceID, exitName)
		return true
	}
	return false
}

// ProbeServiceOnExit executes a single lightweight HTTP or TCP capability probe through exit.
func ProbeServiceOnExit(ctx context.Context, svc *ServiceRule, exit ExitSpec) ProbeResult {
	start := time.Now()
	timeout := time.Duration(svc.Probe.TimeoutMs) * time.Millisecond
	if timeout <= 0 {
		timeout = 5 * time.Second
	}
	pctx, cancel := context.WithTimeout(ctx, timeout)
	defer cancel()

	if strings.EqualFold(svc.Probe.Type, "tcp") {
		conn, err := exit.Dial(pctx, "tcp", svc.Probe.Target)
		rtt := time.Since(start)
		if err != nil {
			return ProbeResult{Passed: false, RTT: rtt, Reason: err.Error(), CheckedAt: time.Now()}
		}
		_ = conn.Close()
		return ProbeResult{Passed: true, RTT: rtt, Reason: "tcp_ok", CheckedAt: time.Now()}
	}

	// HTTP probe without auto-following redirects so 302 Location headers can be inspected.
	tr := &http.Transport{
		DialContext: func(dctx context.Context, network, addr string) (net.Conn, error) {
			return exit.Dial(dctx, network, addr)
		},
		TLSClientConfig:   &tls.Config{MinVersion: tls.VersionTLS12},
		DisableKeepAlives: true,
	}
	defer tr.CloseIdleConnections()

	client := &http.Client{
		Transport: tr,
		Timeout:   timeout,
		CheckRedirect: func(req *http.Request, via []*http.Request) error {
			return http.ErrUseLastResponse
		},
	}

	method := strings.ToUpper(strings.TrimSpace(svc.Probe.Method))
	if method == "" {
		method = http.MethodGet
	}
	req, err := http.NewRequestWithContext(pctx, method, svc.Probe.URL, nil)
	if err != nil {
		return ProbeResult{Passed: false, RTT: time.Since(start), Reason: err.Error(), CheckedAt: time.Now()}
	}
	req.Header.Set("User-Agent", chromeProbeUA)
	req.Header.Set("Accept-Language", "en-US,en;q=0.9")

	resp, err := client.Do(req)
	rtt := time.Since(start)
	if err != nil {
		return ProbeResult{Passed: false, RTT: rtt, Reason: err.Error(), CheckedAt: time.Now()}
	}
	defer resp.Body.Close()

	code := resp.StatusCode
	for _, rej := range svc.Probe.RejectStatus {
		if code == rej {
			return ProbeResult{Passed: false, StatusCode: code, RTT: rtt, Reason: fmt.Sprintf("reject_status_%d", code), CheckedAt: time.Now()}
		}
	}

	loc := strings.ToLower(resp.Header.Get("Location"))
	if loc != "" {
		for _, needle := range svc.Probe.RejectLocationContains {
			if needle != "" && strings.Contains(loc, strings.ToLower(needle)) {
				return ProbeResult{Passed: false, StatusCode: code, RTT: rtt, Reason: "reject_location:" + needle, CheckedAt: time.Now()}
			}
		}
	}

	if method != http.MethodHead && len(svc.Probe.RejectBodyContains) > 0 {
		limit := int64(svc.Probe.MaxBodyBytes)
		if limit <= 0 {
			limit = 8192
		}
		bodyBytes, _ := io.ReadAll(io.LimitReader(resp.Body, limit))
		bodyLower := strings.ToLower(string(bodyBytes))
		for _, needle := range svc.Probe.RejectBodyContains {
			if needle != "" && strings.Contains(bodyLower, strings.ToLower(needle)) {
				return ProbeResult{Passed: false, StatusCode: code, RTT: rtt, Reason: "reject_body:" + needle, CheckedAt: time.Now()}
			}
		}
	}

	if len(svc.Probe.ExpectStatus) > 0 {
		matched := false
		for _, exp := range svc.Probe.ExpectStatus {
			if code == exp {
				matched = true
				break
			}
		}
		if !matched {
			return ProbeResult{Passed: false, StatusCode: code, RTT: rtt, Reason: fmt.Sprintf("unexpected_status_%d", code), CheckedAt: time.Now()}
		}
	}

	return ProbeResult{Passed: true, StatusCode: code, RTT: rtt, Reason: "ok", CheckedAt: time.Now()}
}

// RunBackgroundLoop runs low-concurrency service probes after warmup and refreshes every CacheTTLSec.
func (e *Engine) RunBackgroundLoop(ctx context.Context) {
	if e == nil || e.Catalog == nil || e.Mode == ModeOff || len(e.exits) == 0 {
		return
	}
	go func() {
		// Give upstream tunnels (WARP/Psiphon/Opera) time to settle before probing.
		select {
		case <-ctx.Done():
			return
		case <-time.After(12 * time.Second):
		}

		interval := time.Duration(e.Catalog.CacheTTLSec) * time.Second
		if interval < 15*time.Minute {
			interval = 15 * time.Minute
		}
		e.runProbePass(ctx)

		ticker := time.NewTicker(interval)
		defer ticker.Stop()
		for {
			select {
			case <-ctx.Done():
				return
			case <-ticker.C:
				e.runProbePass(ctx)
			}
		}
	}()
}

func (e *Engine) runProbePass(ctx context.Context) {
	sem := make(chan struct{}, 2)
	var wg sync.WaitGroup

	e.mu.RLock()
	exitList := make([]ExitSpec, 0, len(e.exits))
	for _, ex := range e.exits {
		exitList = append(exitList, ex)
	}
	e.mu.RUnlock()

	for i := range e.Catalog.Services {
		svc := &e.Catalog.Services[i]
		for _, ex := range exitList {
			if exitPriorityIndex(svc.PreferExits, ex.Name) < 0 {
				continue
			}
			wg.Add(1)
			go func(s *ServiceRule, exit ExitSpec) {
				defer wg.Done()
				select {
				case sem <- struct{}{}:
					defer func() { <-sem }()
				case <-ctx.Done():
					return
				}
				res := ProbeServiceOnExit(ctx, s, exit)
				e.RecordProbeOutcome(s.ID, exit.Name, res)
				verdict := "FAIL"
				if res.Passed {
					verdict = "PASS"
				}
				log.Printf("[service-probe][%s] service=%s exit=%s verdict=%s code=%d rtt=%dms reason=%s",
					e.Mode, s.ID, exit.Name, verdict, res.StatusCode, res.RTT.Milliseconds(), res.Reason)
			}(svc, ex)
		}
	}
	wg.Wait()
}

func exitPriorityIndex(prefer []string, name string) int {
	for i, p := range prefer {
		if p == name {
			return i
		}
	}
	return -1
}
