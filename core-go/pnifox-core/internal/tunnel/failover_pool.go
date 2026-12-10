package tunnel

import (
	"context"
	"errors"
	"net"
	"sync"
	"sync/atomic"
	"time"
)

// EndpointPool manages a ranked list of clean edge endpoints with automatic stall blacklisting,
// per-network winner caching, and staggered handshake-verified racing (RFC 8305 style).
type EndpointPool struct {
	mu           sync.Mutex
	endpoints    []string
	cooldowns    map[string]time.Time
	winners      map[string]string
	networkKey   string
	cooldownDur  time.Duration
	staggerDelay time.Duration
}

// NewEndpointPool initializes a failover pool from ranked host:port endpoints.
func NewEndpointPool(endpoints []string, cooldown time.Duration) *EndpointPool {
	if cooldown <= 0 {
		cooldown = 3 * time.Minute
	}
	cp := make([]string, 0, len(endpoints))
	for _, ep := range endpoints {
		if ep != "" {
			cp = append(cp, ep)
		}
	}
	return &EndpointPool{
		endpoints:    cp,
		cooldowns:    make(map[string]time.Time),
		winners:      make(map[string]string),
		networkKey:   "default",
		cooldownDur:  cooldown,
		staggerDelay: 250 * time.Millisecond,
	}
}

// SetNetworkKey updates the active network identifier (e.g. wifi/cellular/subnet) for per-network winner caching.
func (p *EndpointPool) SetNetworkKey(key string) {
	if key == "" {
		key = "default"
	}
	p.mu.Lock()
	p.networkKey = key
	p.mu.Unlock()
}

// MarkStalled places a stalled/frozen endpoint on cooldown so subsequent dials skip it.
func (p *EndpointPool) MarkStalled(addr string) {
	p.mu.Lock()
	defer p.mu.Unlock()
	p.cooldowns[addr] = time.Now().Add(p.cooldownDur)
	if p.winners[p.networkKey] == addr {
		delete(p.winners, p.networkKey)
	}
}

func (p *EndpointPool) recordWinner(addr string) {
	p.mu.Lock()
	p.winners[p.networkKey] = addr
	delete(p.cooldowns, addr)
	p.mu.Unlock()
}

// ActiveCandidates returns up to maxCount endpoints not currently on stall cooldown,
// prioritizing the cached winning endpoint for the current network.
func (p *EndpointPool) ActiveCandidates(maxCount int) []string {
	p.mu.Lock()
	defer p.mu.Unlock()

	now := time.Now()
	out := make([]string, 0, len(p.endpoints))
	preferred := p.winners[p.networkKey]
	if preferred != "" {
		if until, ok := p.cooldowns[preferred]; !ok || !now.Before(until) {
			out = append(out, preferred)
		}
	}

	for _, ep := range p.endpoints {
		if ep == preferred && len(out) > 0 && out[0] == preferred {
			continue
		}
		if until, ok := p.cooldowns[ep]; ok && now.Before(until) {
			continue
		}
		out = append(out, ep)
		if maxCount > 0 && len(out) >= maxCount {
			break
		}
	}
	if len(out) == 0 && len(p.endpoints) > 0 {
		p.cooldowns = make(map[string]time.Time)
		for _, ep := range p.endpoints {
			out = append(out, ep)
			if maxCount > 0 && len(out) >= maxCount {
				break
			}
		}
	}
	return out
}

// RaceDial dials up to 4 active endpoints in staggered parallel (250ms apart) and returns the first
// handshake-verified connection, guaranteeing every losing connection is closed (zero FD leaks)
// and never blacklisting candidates that only failed because another candidate won first.
func (p *EndpointPool) RaceDial(
	ctx context.Context,
	dialOne func(ctx context.Context, addr string) (net.Conn, error),
) (net.Conn, string, error) {
	cands := p.ActiveCandidates(4)
	if len(cands) == 0 {
		return nil, "", errors.New("endpoint pool is empty")
	}

	type result struct {
		conn net.Conn
		addr string
		err  error
	}

	raceCtx, cancel := context.WithCancel(ctx)
	defer cancel()

	var won atomic.Bool
	ch := make(chan result, len(cands))
	for i, ep := range cands {
		delay := time.Duration(i) * p.staggerDelay
		go func(target string, wait time.Duration) {
			if wait > 0 {
				t := time.NewTimer(wait)
				select {
				case <-raceCtx.Done():
					t.Stop()
					ch <- result{addr: target, err: raceCtx.Err()}
					return
				case <-t.C:
				}
			}
			conn, err := dialOne(raceCtx, target)
			if err != nil {
				// Only blacklist genuinely failed/timed-out endpoints, never losers cancelled after a winner is picked.
				if raceCtx.Err() == nil && !errors.Is(err, context.Canceled) {
					p.MarkStalled(target)
				}
				ch <- result{addr: target, err: err}
				return
			}
			if conn == nil {
				ch <- result{addr: target, err: errors.New("nil connection returned")}
				return
			}
			// Atomic winner claim: guarantees at most ONE connection is delivered and all others are closed immediately.
			if !won.CompareAndSwap(false, true) {
				_ = conn.Close()
				ch <- result{addr: target, err: context.Canceled}
				return
			}
			cancel()
			p.recordWinner(target)
			ch <- result{conn: conn, addr: target, err: nil}
		}(ep, delay)
	}

	var lastErr error
	for i := 0; i < len(cands); i++ {
		select {
		case <-ctx.Done():
			return nil, "", ctx.Err()
		case res := <-ch:
			if res.err == nil && res.conn != nil {
				return res.conn, res.addr, nil
			}
			if res.err != nil && !errors.Is(res.err, context.Canceled) {
				lastErr = res.err
			}
		}
	}
	if lastErr == nil {
		lastErr = errors.New("all raced endpoints failed")
	}
	return nil, "", lastErr
}
