package masque

import (
	"encoding/json"
	"os"
	"path/filepath"
	"strings"
	"time"
)

const (
	// DefaultGatewayCachePath stores the last fast-working Cloudflare MASQUE edge+port
	// so subsequent startups skip full multi-port scanning and reconnect in <500ms.
	DefaultGatewayCachePath = "pnifox-gateway-cache.json"
	// DefaultGatewayCacheTTL expires cached endpoints after 7 days.
	DefaultGatewayCacheTTL = 7 * 24 * time.Hour
)

// GatewayCacheEntry persists the last verified working MASQUE endpoint and transport.
type GatewayCacheEntry struct {
	Endpoint  string    `json:"endpoint"`
	Transport string    `json:"transport"`
	UpdatedAt time.Time `json:"updated_at"`
}

// LoadGatewayCache reads a cached gateway entry if present and newer than maxAge.
func LoadGatewayCache(path string, maxAge time.Duration) (*GatewayCacheEntry, bool) {
	p := strings.TrimSpace(path)
	if p == "" {
		return nil, false
	}
	raw, err := os.ReadFile(p)
	if err != nil {
		return nil, false
	}
	var entry GatewayCacheEntry
	if err := json.Unmarshal(raw, &entry); err != nil {
		return nil, false
	}
	entry.Endpoint = strings.TrimSpace(entry.Endpoint)
	if entry.Endpoint == "" {
		return nil, false
	}
	if maxAge > 0 && !entry.UpdatedAt.IsZero() && time.Since(entry.UpdatedAt) > maxAge {
		return nil, false
	}
	return &entry, true
}

// SaveGatewayCache atomically persists the verified working MASQUE endpoint and transport.
func SaveGatewayCache(path, endpoint, transport string) error {
	p := strings.TrimSpace(path)
	ep := strings.TrimSpace(endpoint)
	if p == "" || ep == "" {
		return nil
	}
	if dir := filepath.Dir(p); dir != "" && dir != "." {
		_ = os.MkdirAll(dir, 0o700)
	}
	entry := GatewayCacheEntry{
		Endpoint:  ep,
		Transport: strings.ToLower(strings.TrimSpace(transport)),
		UpdatedAt: time.Now().UTC(),
	}
	data, err := json.MarshalIndent(entry, "", "  ")
	if err != nil {
		return err
	}
	tmp := p + ".tmp"
	if err := os.WriteFile(tmp, data, 0o600); err != nil {
		return err
	}
	return os.Rename(tmp, p)
}
