package antidpi

import (
	"crypto/rand"
	"net"
	"sync"
	"time"
)

// UDPNoiseConfig configures pre-handshake decoy UDP junk packets to bypass UDP DPI.
type UDPNoiseConfig struct {
	Enabled      bool
	JunkCount    int
	JunkMinBytes int
	JunkMaxBytes int
	JunkDelay    time.Duration
}

// DefaultUDPNoiseConfig returns Iran-ISP-tuned UDP obfuscation defaults.
func DefaultUDPNoiseConfig() UDPNoiseConfig {
	return UDPNoiseConfig{
		Enabled:      true,
		JunkCount:    5,
		JunkMinBytes: 48,
		JunkMaxBytes: 128,
		JunkDelay:    4 * time.Millisecond,
	}
}

// NoisePacketConn wraps a net.PacketConn and injects randomized decoy UDP datagrams
// to each new peer address before the first real handshake packet (WireGuard / QUIC).
type NoisePacketConn struct {
	net.PacketConn
	cfg   UDPNoiseConfig
	mu    sync.Mutex
	warm  map[string]time.Time
}

// WrapUDPNoise wraps pc with pre-handshake decoy UDP noise injection.
func WrapUDPNoise(pc net.PacketConn, cfg UDPNoiseConfig) net.PacketConn {
	if !cfg.Enabled || pc == nil {
		return pc
	}
	if cfg.JunkCount <= 0 {
		cfg.JunkCount = 4
	}
	if cfg.JunkMinBytes <= 0 {
		cfg.JunkMinBytes = 40
	}
	if cfg.JunkMaxBytes < cfg.JunkMinBytes {
		cfg.JunkMaxBytes = cfg.JunkMinBytes + 64
	}
	return &NoisePacketConn{
		PacketConn: pc,
		cfg:        cfg,
		warm:       make(map[string]time.Time),
	}
}

func (n *NoisePacketConn) WriteTo(p []byte, addr net.Addr) (int, error) {
	if addr != nil {
		key := addr.String()
		n.mu.Lock()
		now := time.Now()
		if len(n.warm) > 128 {
			for k, ts := range n.warm {
				if now.Sub(ts) > 2*time.Minute {
					delete(n.warm, k)
				}
			}
		}
		lastWarm, ok := n.warm[key]
		needNoise := !ok || now.Sub(lastWarm) > 45*time.Second
		if needNoise {
			n.warm[key] = now
		}
		n.mu.Unlock()

		if needNoise {
			for i := 0; i < n.cfg.JunkCount; i++ {
				sz := randomIntRange(n.cfg.JunkMinBytes, n.cfg.JunkMaxBytes)
				junk := make([]byte, sz)
				_, _ = rand.Read(junk)
				// Ensure first byte is not a standard WireGuard type (1..4) so peer drops it cleanly.
				if junk[0] >= 1 && junk[0] <= 4 {
					junk[0] ^= 0xA0
				}
				_, _ = n.PacketConn.WriteTo(junk, addr)
				if n.cfg.JunkDelay > 0 {
					time.Sleep(n.cfg.JunkDelay)
				}
			}
		}
	}
	return n.PacketConn.WriteTo(p, addr)
}
