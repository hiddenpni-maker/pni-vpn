//go:build linux

package tun

import (
	"fmt"
	"os/exec"
	"strings"
	"syscall"
)

var cloudflareBypassCIDRs = []string{
	"162.159.192.0/18",
	"162.159.128.0/19",
	"104.16.0.0/12",
	"188.114.96.0/20",
}

// RouteGuard tracks added Linux routes and physical interface so DIRECT traffic bypasses TUN.
type RouteGuard struct {
	tunName     string
	physDev     string
	addedBypass []string
	splitAdded  bool
	logf        func(format string, args ...any)
}

func wrapCreateTUNError(err error) error {
	return fmt.Errorf("tun: create Linux TUN device (requires root or CAP_NET_ADMIN): %w", err)
}

func runQuiet(name string, args ...string) error {
	cmd := exec.Command(name, args...)
	out, err := cmd.CombinedOutput()
	if err != nil {
		return fmt.Errorf("%s %s: %v (%s)", name, strings.Join(args, " "), err, strings.TrimSpace(string(out)))
	}
	return nil
}

func detectLinuxDefaultGateway() (gw, dev string, err error) {
	out, err := exec.Command("ip", "route", "show", "default").Output()
	if err != nil {
		return "", "", err
	}
	fields := strings.Fields(string(out))
	for i := 0; i < len(fields)-1; i++ {
		if fields[i] == "via" && gw == "" {
			gw = fields[i+1]
		}
		if fields[i] == "dev" && dev == "" {
			dev = fields[i+1]
		}
	}
	if gw == "" || dev == "" {
		return "", "", fmt.Errorf("no default IPv4 gateway found")
	}
	return gw, dev, nil
}

func setupOSRoutes(tunName string, mtu int, logf func(format string, args ...any)) (*RouteGuard, error) {
	gw, physDev, err := detectLinuxDefaultGateway()
	if err != nil {
		return nil, fmt.Errorf("tun: detect Linux gateway: %w", err)
	}
	if err := runQuiet("ip", "addr", "replace", fmt.Sprintf("%s/%d", DefaultTunIP, DefaultPrefix), "dev", tunName); err != nil {
		return nil, fmt.Errorf("tun: assign IP on %s: %w", tunName, err)
	}
	if err := runQuiet("ip", "link", "set", "dev", tunName, "up", "mtu", fmt.Sprintf("%d", mtu)); err != nil {
		return nil, fmt.Errorf("tun: bring up %s: %w", tunName, err)
	}

	rg := &RouteGuard{tunName: tunName, physDev: physDev, logf: logf}
	for _, cidr := range cloudflareBypassCIDRs {
		if rErr := runQuiet("ip", "route", "replace", cidr, "via", gw, "dev", physDev); rErr == nil {
			rg.addedBypass = append(rg.addedBypass, cidr)
		}
	}
	if err := runQuiet("ip", "route", "replace", "0.0.0.0/1", "dev", tunName); err != nil {
		rg.Restore()
		return nil, fmt.Errorf("tun: add 0.0.0.0/1: %w", err)
	}
	if err := runQuiet("ip", "route", "replace", "128.0.0.0/1", "dev", tunName); err != nil {
		rg.Restore()
		return nil, fmt.Errorf("tun: add 128.0.0.0/1: %w", err)
	}
	rg.splitAdded = true
	logf("[+] Linux TUN routes active (physical gw=%s dev=%s -> tun=%s)", gw, physDev, tunName)
	return rg, nil
}

// DirectControl returns a net.Dialer.Control function binding DIRECT sockets to physDev via SO_BINDTODEVICE.
func (rg *RouteGuard) DirectControl() func(network, address string, c syscall.RawConn) error {
	if rg == nil || rg.physDev == "" {
		return nil
	}
	dev := rg.physDev
	return func(network, address string, c syscall.RawConn) error {
		var setErr error
		ctrlErr := c.Control(func(fd uintptr) {
			setErr = syscall.SetsockoptString(int(fd), syscall.SOL_SOCKET, syscall.SO_BINDTODEVICE, dev)
		})
		if ctrlErr != nil {
			return ctrlErr
		}
		return setErr
	}
}

// Restore removes added Linux routes cleanly.
func (rg *RouteGuard) Restore() {
	if rg == nil {
		return
	}
	if rg.splitAdded {
		_ = runQuiet("ip", "route", "del", "0.0.0.0/1", "dev", rg.tunName)
		_ = runQuiet("ip", "route", "del", "128.0.0.0/1", "dev", rg.tunName)
		rg.splitAdded = false
	}
	for _, cidr := range rg.addedBypass {
		_ = runQuiet("ip", "route", "del", cidr)
	}
	rg.addedBypass = nil
	if rg.logf != nil {
		rg.logf("[+] Linux TUN routes cleanly restored")
	}
}
