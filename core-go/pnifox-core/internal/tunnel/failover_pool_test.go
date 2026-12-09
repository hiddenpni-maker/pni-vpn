package tunnel

import (
	"context"
	"errors"
	"net"
	"testing"
	"time"
)

func TestEndpointPoolRaceDialFailover(t *testing.T) {
	ln, err := net.Listen("tcp", "127.0.0.1:0")
	if err != nil {
		t.Fatalf("listen: %v", err)
	}
	defer ln.Close()
	go func() {
		for {
			c, err := ln.Accept()
			if err != nil {
				return
			}
			_ = c.Close()
		}
	}()

	goodAddr := ln.Addr().String()
	pool := NewEndpointPool([]string{"stalled-1:443", goodAddr, "stalled-2:443"}, time.Minute)
	pool.staggerDelay = 10 * time.Millisecond

	ctx, cancel := context.WithTimeout(context.Background(), 3*time.Second)
	defer cancel()

	conn, winner, err := pool.RaceDial(ctx, func(dctx context.Context, addr string) (net.Conn, error) {
		if addr != goodAddr {
			return nil, errors.New("simulated DPI stall")
		}
		var d net.Dialer
		return d.DialContext(dctx, "tcp", addr)
	})
	if err != nil {
		t.Fatalf("RaceDial failed: %v", err)
	}
	_ = conn.Close()
	if winner != goodAddr {
		t.Fatalf("expected winner %s, got %s", goodAddr, winner)
	}

	// Verify stalled-1 is now on cooldown and goodAddr is first.
	active := pool.ActiveCandidates(3)
	if len(active) == 0 || active[0] != goodAddr {
		t.Fatalf("expected %s to lead active candidates after failover, got %v", goodAddr, active)
	}
}
