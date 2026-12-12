# PNIFOX v2.9.24 (Aether v2.5.0 + pnifox-core v0.6.3)

### What's New & Fixed
- **Aether v2.5.0 Upgrade (Android, Windows & Linux)**:
  - Automatic **STUN preamble on HTTP/3 (QUIC)** to bypass ISP ~15-packet UDP blocks.
  - Added support for **HTTP/3 QUIC Connection Migration** (`--h3 --handshake-via <CC|proxy>`) and **Gool NAT64 exit country selection** (`--gool --nat64 NL|GB|FI|US`) in `AetherSettings` and `AetherArgBuilder`.
  - Faster endpoint scan, multi-SNI support, and fixed UDP on `0.0.0.0` (LAN share).
- **Fixed `--peer` Forced Cached IP Bug**: Only explicit manual Endpoint IPs pass `--peer`, so Aether now verifies and automatically rescans if a cached gateway stalls or returns HTTP 400.
- **Standalone Opera VPN Clean Exit (Windows & Android)**: Turning off WARP Turbo no longer disables `Opera VPN` Clean Exit — `pnifox-core` now keeps an encrypted Clean Exit tunnel active even on ISPs that block Cloudflare WARP.
- **Windows WinTUN Latency & Port 10820 Fixes**:
  - Moved `process_name` bypass **before** `action: sniff` in `WindowsTunConfigBuilder`, eliminating the 300ms artificial sniff delay on every `pnifox-core.exe` / `opera-proxy.exe` / `aether.exe` outbound connection.
  - Auto-stops leftover `firefox-vpn-core` on port `10820` before connecting other engines.
- **pnifox-core v0.6.3**: Prevents raw-IP `:53` DNS queries from failing closed behind `--global-clean-exit=true` during Clean Exit warmup.
- **Service Exit Switcher UI Polish (Android & Desktop)**: Fixed Refresh icon clipping on RTL screens (`Modifier.weight(1f)`) and added automatic 7s post-connect status refresh so `STARTING` chips flip to `READY` automatically.
