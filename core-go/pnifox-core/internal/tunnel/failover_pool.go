package tunnel

import (
	"context"
	"errors"
	"net"
	"sync"
	"time"
)

// EndpointPool manages a ranked list of clean edge endpoints with automatic stall blacklisting
// and Happy-Eyeballs parallel racing so frozen ISP TCP flows fail over instantaneously.
type EndpointPool struct {
	mu           sync.Mutex
	endpoints    []string
	cooldowns    map[string]time.Time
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
		cooldownDur:  cooldown,
		staggerDelay: 120 * time.Millisecond,
	}
}

// MarkStalled places a stalled/frozen endpoint on cooldown so subsequent dials skip it.
func (p *EndpointPool) MarkStalled(addr string) {
	p.mu.Lock()
	defer p.mu.Unlock()
	p.cooldowns[addr] = time.Now().Add(p.cooldownDur)
}

// ActiveCandidates returns up to maxCount endpoints not currently on stall cooldown.
// If all endpoints are on cooldown, it resets cooldowns and returns all endpoints.
func (p *EndpointPool) ActiveCandidates(maxCount int) []string {
	p.mu.Lock()
	defer p.mu.Unlock()

	now := time.Now()
	out := make([]string, 0, len(p.endpoints))
	for _, ep := range p.endpoints {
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

// RaceDial dials up to 3 active endpoints in staggered parallel and returns the first healthy connection.
func (p *EndpointPool) RaceDial(
	ctx context.Context,
	dialOne func(ctx context.Context, addr string) (net.Conn, error),
) (net.Conn, string, error) {
	cands := p.ActiveCandidates(3)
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

	ch := make(chan result, len(cands))
	for i, ep := range cands {
		delay := time.Duration(i) * p.staggerDelay
		go func(target string, wait time.Duration) {
			if wait > 0 {
				t := time.NewTimer(wait)
				select {
				case <-raceCtx.Done():
					t.Stop()
					return
				case <-t.C:
				}
			}
			conn, err := dialOne(raceCtx, target)
			if err != nil {
				p.MarkStalled(target)
			}
			select {
			case ch <- result{conn: conn, addr: target, err: err}:
			case <-raceCtx.Done():
				if conn != nil {
					_ = conn.Close()
				}
			}
		}(ep, delay)
	}

	var lastErr error
	for i := 0; i < len(cands); i++ {
		select {
		case <-ctx.Done():
			return nil, "", ctx.Err()
		case res := <-ch:
			if res.err == nil && res.conn != nil {
				cancel()
				return res.conn, res.addr, nil
			}
			lastErr = res.err
		}
	}
	if lastErr == nil {
		lastErr = errors.New("all raced endpoints failed")
	}
	return nil, "", lastErr
}
