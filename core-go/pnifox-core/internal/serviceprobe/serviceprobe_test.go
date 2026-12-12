package serviceprobe

import (
	"context"
	"net"
	"net/http"
	"net/http/httptest"
	"testing"
	"time"
)

func TestDefaultCatalogLoadsAndMatchesServices(t *testing.T) {
	cat, err := LoadDefaultCatalog()
	if err != nil {
		t.Fatalf("LoadDefaultCatalog failed: %v", err)
	}
	if svc := cat.MatchService("robinfrontend-pa.googleapis.com:443"); svc == nil || svc.ID != "ai_google" {
		t.Fatalf("expected ai_google for robinfrontend, got %+v", svc)
	}
	if svc := cat.MatchService("sub.claude.ai:443"); svc == nil || svc.ID != "ai_anthropic" {
		t.Fatalf("expected ai_anthropic for claude.ai, got %+v", svc)
	}
	if svc := cat.MatchService("api.binance.com:443"); svc == nil || svc.ID != "finance_strict" || !svc.DisableAutoSwitch {
		t.Fatalf("expected finance_strict with DisableAutoSwitch for binance, got %+v", svc)
	}
	if svc := cat.MatchService("149.154.167.91:443"); svc == nil || svc.ID != "telegram_raw" || svc.OnAllFail != "fallback_fast" {
		t.Fatalf("expected telegram_raw with fallback_fast for 149.154.167.91, got %+v", svc)
	}
	if svc := cat.MatchService("example.com:443"); svc != nil {
		t.Fatalf("expected nil for unmatched host, got %+v", svc)
	}
}

func TestCatalogRejectsURLInExitNames(t *testing.T) {
	badJSON := []byte(`{
		"version": 1,
		"services": [{
			"id": "ai_google",
			"domain_suffixes": ["gemini.google.com"],
			"probe": {"type": "tcp", "target": "1.1.1.1:443"},
			"prefer_exits": ["http://127.0.0.1:9999"],
			"bootstrap_exit": "psiphon",
			"on_all_fail": "fail_closed"
		}]
	}`)
	if _, err := ParseCatalog(badJSON); err == nil {
		t.Fatal("expected ParseCatalog to reject URL in prefer_exits")
	}
}

func TestHTTPProbeRejectsLocationAndBody(t *testing.T) {
	directDial := func(ctx context.Context, network, addr string) (net.Conn, error) {
		var d net.Dialer
		return d.DialContext(ctx, network, addr)
	}

	// 302 redirect to unsupported region
	redirSrv := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("Location", "https://gemini.google.com/faq#availability")
		w.WriteHeader(http.StatusFound)
	}))
	defer redirSrv.Close()

	svc := &ServiceRule{
		ID: "test_redir",
		Probe: ProbeSpec{
			Type:                   "http",
			Method:                 "GET",
			URL:                    redirSrv.URL,
			TimeoutMs:              2000,
			ExpectStatus:           []int{200, 302},
			RejectLocationContains: []string{"faq#availability"},
		},
	}
	res := ProbeServiceOnExit(context.Background(), svc, ExitSpec{Name: "opera", Dial: directDial})
	if res.Passed {
		t.Fatalf("expected redirect to unsupported region to FAIL, got %+v", res)
	}

	// 200 with geo-block body
	bodySrv := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		w.WriteHeader(http.StatusOK)
		_, _ = w.Write([]byte("fl=123\nloc=IR\n"))
	}))
	defer bodySrv.Close()

	svc2 := &ServiceRule{
		ID: "test_body",
		Probe: ProbeSpec{
			Type:               "http",
			Method:             "GET",
			URL:                bodySrv.URL,
			TimeoutMs:          2000,
			MaxBodyBytes:       4096,
			ExpectStatus:       []int{200},
			RejectBodyContains: []string{"loc=IR"},
		},
	}
	res2 := ProbeServiceOnExit(context.Background(), svc2, ExitSpec{Name: "opera", Dial: directDial})
	if res2.Passed {
		t.Fatalf("expected loc=IR body to FAIL, got %+v", res2)
	}
}

func TestAntiFlappingHysteresisAndManualPin(t *testing.T) {
	cat, err := LoadDefaultCatalog()
	if err != nil {
		t.Fatal(err)
	}
	fakeNow := time.Date(2026, 12, 12, 12, 0, 0, 0, time.UTC)
	noopDial := func(ctx context.Context, network, addr string) (net.Conn, error) { return nil, nil }

	eng := NewEngine(cat, ModeActive, []ExitSpec{
		{Name: "opera", Dial: noopDial},
		{Name: "psiphon", Dial: noopDial},
	})
	eng.Now = func() time.Time { return fakeNow }

	// dev_sanctioned prefers ["opera", "psiphon"]. Suppose opera fails initially, psiphon passes.
	eng.RecordProbeOutcome("dev_sanctioned", "opera", ProbeResult{Passed: false, CheckedAt: fakeNow})
	eng.RecordProbeOutcome("dev_sanctioned", "psiphon", ProbeResult{Passed: true, CheckedAt: fakeNow})
	ex, err := eng.SelectExit("dev_sanctioned")
	if err != nil || ex != "psiphon" {
		t.Fatalf("expected psiphon, got %q err=%v", ex, err)
	}

	// Opera passes 3 times, but min_stick_sec (1800s) has NOT elapsed -> must stay sticky on psiphon!
	for i := 0; i < 3; i++ {
		eng.RecordProbeOutcome("dev_sanctioned", "opera", ProbeResult{Passed: true, CheckedAt: fakeNow.Add(5 * time.Minute)})
	}
	ex, _ = eng.SelectExit("dev_sanctioned")
	if ex != "psiphon" {
		t.Fatalf("expected sticky psiphon before min_stick_sec, got %q", ex)
	}

	// Advance past min_stick_sec (31m) and record 1 more pass (total >= 3) -> promotes cleanly to opera!
	fakeNow = fakeNow.Add(31 * time.Minute)
	eng.RecordProbeOutcome("dev_sanctioned", "opera", ProbeResult{Passed: true, CheckedAt: fakeNow})
	ex, _ = eng.SelectExit("dev_sanctioned")
	if ex != "opera" {
		t.Fatalf("expected promotion to opera after hysteresis, got %q", ex)
	}

	// Manual pin overrides immediately to psiphon
	if err := eng.PinServiceExit("dev_sanctioned", "psiphon", 2*time.Hour); err != nil {
		t.Fatal(err)
	}
	ex, _ = eng.SelectExit("dev_sanctioned")
	if ex != "psiphon" {
		t.Fatalf("expected manual pin psiphon, got %q", ex)
	}
}

func TestShortBurstDetector(t *testing.T) {
	cat, _ := LoadDefaultCatalog()
	fakeNow := time.Date(2026, 12, 12, 12, 0, 0, 0, time.UTC)
	eng := NewEngine(cat, ModeShadow, nil)
	eng.Now = func() time.Time { return fakeNow }

	for i := 0; i < 3; i++ {
		if eng.RecordShortBurst("ai_google", "opera", 512) {
			t.Fatalf("burst should not fire on attempt %d", i+1)
		}
	}
	if !eng.RecordShortBurst("ai_google", "opera", 512) {
		t.Fatal("expected burst hint on 4th low-rx connection within 30s")
	}
}
