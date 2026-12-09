package autopilot

import (
	"context"
	"crypto/tls"
	"fmt"
	"net"
	"sync"
	"time"

	"ir.pnifox/pnifox-core/internal/antidpi"
)

// Strategy represents the automatically selected anti-DPI profile for the active ISP.
type Strategy string

const (
	StrategyDirectFast        Strategy = "DIRECT_FAST"
	StrategyRecordSplitLight  Strategy = "TLS_RECORD_SPLIT_LIGHT"
	StrategyRecordSplitStrong Strategy = "TLS_RECORD_SPLIT_AGGRESSIVE"
	StrategyPreFreezeRotate   Strategy = "PRE_FREEZE_ROTATION"
)

// Diagnosis holds the live ISP fingerprint and recommended pnifox-core anti-DPI configuration.
type Diagnosis struct {
	Strategy      Strategy
	DirectTLSOK   bool
	SplitTLSOK    bool
	UDPOpen       bool
	DirectRTT     time.Duration
	SplitRTT      time.Duration
	FragConfig    antidpi.FragmentConfig
	PreWarmTTL    time.Duration
	SummaryEn     string
	SummaryFa     string
}

// ProbeNetwork fingerprints the current ISP in ~3 seconds by racing plain TLS vs.
// True TLS Record-Layer Splitting and testing UDP reachability.
func ProbeNetwork(ctx context.Context, targetHostPort, sni string) Diagnosis {
	if targetHostPort == "" {
		targetHostPort = "162.159.198.1:443"
	}
	if sni == "" {
		sni = "cloudflareaccess.com"
	}

	probeCtx, cancel := context.WithTimeout(ctx, 4*time.Second)
	defer cancel()

	var (
		directOK, splitOK, udpOK bool
		directRTT, splitRTT      time.Duration
		wg                       sync.WaitGroup
	)

	wg.Add(3)
	go func() {
		defer wg.Done()
		directRTT, directOK = probeTLSMode(probeCtx, targetHostPort, sni, antidpi.FragmentConfig{Enabled: false})
	}()
	go func() {
		defer wg.Done()
		splitRTT, splitOK = probeTLSMode(probeCtx, targetHostPort, sni, antidpi.DefaultFragmentConfig())
	}()
	go func() {
		defer wg.Done()
		udpOK = probeUDPReachable(probeCtx, "1.1.1.1:53")
	}()
	wg.Wait()

	return SelectStrategy(directOK, splitOK, udpOK, directRTT, splitRTT)
}

// SelectStrategy chooses the optimal anti-DPI + Pre-Freeze Rotation configuration from probe signals.
func SelectStrategy(directOK, splitOK, udpOK bool, directRTT, splitRTT time.Duration) Diagnosis {
	switch {
	case !directOK && splitOK:
		return Diagnosis{
			Strategy:    StrategyRecordSplitStrong,
			DirectTLSOK: directOK,
			SplitTLSOK:  splitOK,
			UDPOpen:     udpOK,
			DirectRTT:   directRTT,
			SplitRTT:    splitRTT,
			FragConfig: antidpi.FragmentConfig{
				Enabled:        true,
				TLSRecordSplit: true,
				MinBytes:       8,
				MaxBytes:       24,
				DelayMin:       4 * time.Millisecond,
				DelayMax:       14 * time.Millisecond,
			},
			PreWarmTTL: 9 * time.Second,
			SummaryEn:  fmt.Sprintf("SNI DPI detected (plain TLS blocked, TLS Record Split OK in %s) -> Aggressive Record Split + 9s Pre-Freeze Rotation", splitRTT.Round(time.Millisecond)),
			SummaryFa:  fmt.Sprintf("فیلتر SNI شناسایی شد (TLS عادی بسته، شکست رکورد TLS سالم با %s) ← حالت ضد-DPI قوی + چرخش ۹ ثانیه‌ای", splitRTT.Round(time.Millisecond)),
		}
	case directOK && splitOK && !udpOK:
		return Diagnosis{
			Strategy:    StrategyPreFreezeRotate,
			DirectTLSOK: directOK,
			SplitTLSOK:  splitOK,
			UDPOpen:     udpOK,
			DirectRTT:   directRTT,
			SplitRTT:    splitRTT,
			FragConfig:  antidpi.DefaultFragmentConfig(),
			PreWarmTTL:  9 * time.Second,
			SummaryEn:   fmt.Sprintf("UDP restricted on this ISP -> TLS Record Split + 9s Proactive Pre-Freeze Rotation (RTT %s)", splitRTT.Round(time.Millisecond)),
			SummaryFa:   fmt.Sprintf("روی این اپراتور UDP محدود است ← شکست رکورد TLS + چرخش پیش‌گیرانه ۹ ثانیه‌ای (پینگ %s)", splitRTT.Round(time.Millisecond)),
		}
	case directOK && splitOK:
		return Diagnosis{
			Strategy:    StrategyRecordSplitLight,
			DirectTLSOK: directOK,
			SplitTLSOK:  splitOK,
			UDPOpen:     udpOK,
			DirectRTT:   directRTT,
			SplitRTT:    splitRTT,
			FragConfig:  antidpi.DefaultFragmentConfig(),
			PreWarmTTL:  12 * time.Second,
			SummaryEn:   fmt.Sprintf("Healthy network (UDP open, TLS %s) -> Light TLS Record Split + 12s Pre-Warmed Pool", splitRTT.Round(time.Millisecond)),
			SummaryFa:   fmt.Sprintf("شبکه پایدار (UDP باز، TLS %s) ← شکست رکورد TLS سبک + استخر اتصال گرم ۱۲ ثانیه‌ای", splitRTT.Round(time.Millisecond)),
		}
	default:
		return Diagnosis{
			Strategy:    StrategyRecordSplitStrong,
			DirectTLSOK: directOK,
			SplitTLSOK:  splitOK,
			UDPOpen:     udpOK,
			DirectRTT:   directRTT,
			SplitRTT:    splitRTT,
			FragConfig: antidpi.FragmentConfig{
				Enabled:        true,
				TLSRecordSplit: true,
				MinBytes:       8,
				MaxBytes:       20,
				DelayMin:       5 * time.Millisecond,
				DelayMax:       16 * time.Millisecond,
			},
			PreWarmTTL: 8 * time.Second,
			SummaryEn:  "Heavy filtering detected -> Maximum TLS Record Split + 8s Pre-Freeze Rotation + Edge Rescan",
			SummaryFa:  "فیلترینگ شدید شناسایی شد ← حداکثر شکست رکورد TLS + چرخش ۸ ثانیه‌ای + اسکن تازه آی‌پی",
		}
	}
}

func probeTLSMode(ctx context.Context, addr, sni string, frag antidpi.FragmentConfig) (time.Duration, bool) {
	d := &net.Dialer{Timeout: 3 * time.Second}
	start := time.Now()
	raw, err := d.DialContext(ctx, "tcp", addr)
	if err != nil {
		return 0, false
	}
	defer raw.Close()
	_ = raw.SetDeadline(time.Now().Add(3 * time.Second))

	wrapped := antidpi.WrapFragmentConn(raw, frag)
	tc := tls.Client(wrapped, &tls.Config{
		ServerName:         sni,
		InsecureSkipVerify: true,
		NextProtos:         []string{"h2", "http/1.1"},
		MinVersion:         tls.VersionTLS12,
	})
	if err := tc.HandshakeContext(ctx); err != nil {
		return 0, false
	}
	return time.Since(start), true
}

func probeUDPReachable(ctx context.Context, addr string) bool {
	d := &net.Dialer{Timeout: 2 * time.Second}
	c, err := d.DialContext(ctx, "udp", addr)
	if err != nil {
		return false
	}
	defer c.Close()
	_ = c.SetDeadline(time.Now().Add(1800 * time.Millisecond))
	// Minimal DNS A query for one.one.one.one
	dnsQuery := []byte{
		0x12, 0x34, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
		0x03, 'o', 'n', 'e', 0x03, 'o', 'n', 'e', 0x03, 'o', 'n', 'e', 0x03, 'o', 'n', 'e', 0x00,
		0x00, 0x01, 0x00, 0x01,
	}
	if _, err := c.Write(dnsQuery); err != nil {
		return false
	}
	buf := make([]byte, 128)
	n, err := c.Read(buf)
	return err == nil && n >= 12
}
