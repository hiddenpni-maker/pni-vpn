package socks

import (
	"bufio"
	"context"
	"fmt"
	"io"
	"net"
	"net/http"
	"strings"
	"sync"
	"time"
)

// HTTPProxyServer is a lightweight zero-dependency HTTP/HTTPS CONNECT proxy server
// sharing the same 3-lane DialFunc as the SOCKS5 server (ideal for Android/iOS Wi-Fi Allow LAN).
type HTTPProxyServer struct {
	BindAddr string
	Dial     DialFunc

	mu       sync.Mutex
	listener net.Listener
}

// ListenAndServe binds the HTTP proxy listener and serves connections until ctx is cancelled.
func (s *HTTPProxyServer) ListenAndServe(ctx context.Context, onReady func(addr string)) error {
	ln, err := net.Listen("tcp", s.BindAddr)
	if err != nil {
		return err
	}
	s.mu.Lock()
	s.listener = ln
	s.mu.Unlock()

	if onReady != nil {
		onReady(ln.Addr().String())
	}

	go func() {
		<-ctx.Done()
		_ = ln.Close()
	}()

	for {
		conn, err := ln.Accept()
		if err != nil {
			select {
			case <-ctx.Done():
				return nil
			default:
				return err
			}
		}
		go s.handleConn(ctx, conn)
	}
}

func (s *HTTPProxyServer) dialUpstream(ctx context.Context, target string) (net.Conn, error) {
	dialFn := s.Dial
	if dialFn == nil {
		d := &net.Dialer{Timeout: 12 * time.Second}
		dialFn = d.DialContext
	}
	upCtx, cancel := context.WithTimeout(ctx, 15*time.Second)
	defer cancel()
	return dialFn(upCtx, "tcp", target)
}

func (s *HTTPProxyServer) handleConn(ctx context.Context, c net.Conn) {
	defer c.Close()
	_ = c.SetDeadline(time.Now().Add(20 * time.Second))

	br := bufio.NewReader(c)
	req, err := http.ReadRequest(br)
	if err != nil {
		return
	}

	if strings.EqualFold(req.Method, http.MethodConnect) {
		target := ensurePort(req.Host, "443")
		up, err := s.dialUpstream(ctx, target)
		if err != nil {
			_, _ = io.WriteString(c, "HTTP/1.1 502 Bad Gateway\r\nContent-Length: 0\r\nConnection: close\r\n\r\n")
			return
		}
		defer up.Close()

		_ = c.SetDeadline(time.Time{})
		_ = up.SetDeadline(time.Time{})
		tuneTCP(c)
		tuneTCP(up)

		if _, err := io.WriteString(c, "HTTP/1.1 200 Connection Established\r\n\r\n"); err != nil {
			return
		}
		relayBidirectional(c, br, up)
		return
	}

	// Plain HTTP proxy request (used by Android/iOS Wi-Fi connectivity checks like generate_204).
	host := req.URL.Host
	if host == "" {
		host = req.Host
	}
	if host == "" {
		_, _ = io.WriteString(c, "HTTP/1.1 400 Bad Request\r\nContent-Length: 0\r\nConnection: close\r\n\r\n")
		return
	}
	target := ensurePort(host, "80")
	up, err := s.dialUpstream(ctx, target)
	if err != nil {
		_, _ = io.WriteString(c, "HTTP/1.1 502 Bad Gateway\r\nContent-Length: 0\r\nConnection: close\r\n\r\n")
		return
	}
	defer up.Close()

	_ = c.SetDeadline(time.Time{})
	_ = up.SetDeadline(time.Time{})
	tuneTCP(c)
	tuneTCP(up)

	req.Header.Del("Proxy-Connection")
	req.Header.Del("Proxy-Authorization")
	req.Header.Set("Connection", "close")
	req.RequestURI = ""
	if req.URL.Scheme != "" {
		req.URL.Scheme = ""
		req.URL.Host = ""
	}
	if req.Host == "" {
		req.Host = host
	}
	if err := req.Write(up); err != nil {
		return
	}

	bufPtr := relayBufPool.Get().(*[]byte)
	defer relayBufPool.Put(bufPtr)
	_, _ = io.CopyBuffer(c, up, *bufPtr)
}

func ensurePort(host, defaultPort string) string {
	if _, _, err := net.SplitHostPort(host); err == nil {
		return host
	}
	return fmt.Sprintf("%s:%s", strings.Trim(host, "[]"), defaultPort)
}

func tuneTCP(conn net.Conn) {
	if tc, ok := conn.(*net.TCPConn); ok {
		_ = tc.SetNoDelay(true)
		_ = tc.SetKeepAlive(true)
		_ = tc.SetKeepAlivePeriod(30 * time.Second)
	}
}

func relayBidirectional(c net.Conn, br *bufio.Reader, up net.Conn) {
	var wg sync.WaitGroup
	wg.Add(2)
	go func() {
		defer wg.Done()
		bufPtr := relayBufPool.Get().(*[]byte)
		defer relayBufPool.Put(bufPtr)
		_, _ = io.CopyBuffer(up, br, *bufPtr)
		if tc, ok := up.(*net.TCPConn); ok {
			_ = tc.CloseWrite()
		}
	}()
	go func() {
		defer wg.Done()
		bufPtr := relayBufPool.Get().(*[]byte)
		defer relayBufPool.Put(bufPtr)
		_, _ = io.CopyBuffer(c, up, *bufPtr)
		if tc, ok := c.(*net.TCPConn); ok {
			_ = tc.CloseWrite()
		}
	}()
	wg.Wait()
}
