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
