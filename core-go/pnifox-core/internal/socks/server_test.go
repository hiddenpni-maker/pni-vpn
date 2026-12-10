package socks

import (
	"context"
	"io"
	"net"
	"testing"
	"time"
)

func TestSocks5ServerAndClientEcho(t *testing.T) {
	// Echo target server
	echoLn, err := net.Listen("tcp", "127.0.0.1:0")
	if err != nil {
		t.Fatalf("echo listen: %v", err)
	}
	defer echoLn.Close()
	go func() {
		for {
			c, err := echoLn.Accept()
			if err != nil {
				return
			}
			go func(conn net.Conn) {
				defer conn.Close()
				_, _ = io.Copy(conn, conn)
			}(c)
		}
	}()

	ctx, cancel := context.WithCancel(context.Background())
	defer cancel()

	readyCh := make(chan string, 1)
	srv := &Server{BindAddr: "127.0.0.1:0"}
	go func() {
		_ = srv.ListenAndServe(ctx, func(addr string) {
			readyCh <- addr
		})
	}()

	var proxyAddr string
	select {
	case proxyAddr = <-readyCh:
	case <-time.After(3 * time.Second):
		t.Fatalf("socks5 server did not start in time")
	}

	conn, err := DialViaSocks5(ctx, proxyAddr, echoLn.Addr().String())
	if err != nil {
		t.Fatalf("DialViaSocks5 failed: %v", err)
	}
	defer conn.Close()

	msg := "hello-pnifox-core"
	if _, err := conn.Write([]byte(msg)); err != nil {
		t.Fatalf("write failed: %v", err)
	}
	buf := make([]byte, len(msg))
	if _, err := io.ReadFull(conn, buf); err != nil {
		t.Fatalf("read failed: %v", err)
	}
	if string(buf) != msg {
		t.Fatalf("expected %q, got %q", msg, string(buf))
	}
}

func TestDialViaHTTPConnectHonorsContextTimeout(t *testing.T) {
	// Upstream accepts TCP immediately but never sends HTTP/1.1 200.
	ln, err := net.Listen("tcp", "127.0.0.1:0")
	if err != nil {
		t.Fatalf("listen: %v", err)
	}
	defer ln.Close()

	accepted := make(chan net.Conn, 4)
	go func() {
		for {
			c, err := ln.Accept()
			if err != nil {
				return
			}
			accepted <- c
		}
	}()
	defer func() {
		for {
			select {
			case c := <-accepted:
				_ = c.Close()
			default:
				return
			}
		}
	}()

	start := time.Now()
	ctx, cancel := context.WithTimeout(context.Background(), 300*time.Millisecond)
	defer cancel()

	conn, err := DialViaHTTPConnect(ctx, ln.Addr().String(), "example.com:443")
	elapsed := time.Since(start)
	if err == nil {
		_ = conn.Close()
		t.Fatalf("expected timeout error from hung HTTP CONNECT upstream, got nil")
	}
	if elapsed > 1500*time.Millisecond {
		t.Fatalf("DialViaHTTPConnect ignored ctx timeout: took %v (expected ~300ms)", elapsed)
	}
}
