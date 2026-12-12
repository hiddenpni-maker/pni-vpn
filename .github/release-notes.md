# PNIFOX v2.9.23 (pnifox-core v0.6.2)

### One-Tap Service Exit Switcher (Android & Desktop)
- **Service Exit Switcher UI Card**: Added an interactive live card in both Android (`PnifoxCoreScreen`) and Desktop (`PnifoxCoreDesktopTab`) showing real-time exit readiness (`Psiphon`, `Opera VPN`, `WARP Fast` with country codes) and each service group's active exit.
- **One-Tap "Next Exit" Override (2h TTL)**: When a service (Gemini, ChatGPT, Claude, Spotify, Steam, Dev Tools, etc.) is blocked or slow on its current exit, tap **Next Exit / خروجی بعدی** to immediately pin it to the next clean exit for 2 hours (capped at 24h) via the authenticated localhost control API (`POST http://127.0.0.1:10830/override`). `finance_strict` remains safely locked (`no_probe_policy`).
- **Dedicated `PNIFOX_CONTROL_TOKEN` (env-only)**: `pnifox-core v0.6.2` now reads `PNIFOX_CONTROL_TOKEN` (falling back to `PNIFOX_SOCKS_PASS`), enabling constant-time Bearer-authenticated localhost control across Android (including LAN share mode) and Windows/Linux Desktop without exposing credentials in `argv`.
- **Direct Loopback Client (`Proxy.NO_PROXY`)**: New shared `PnifoxCoreControlClient` bypasses system/VPN proxies so control calls always reach `127.0.0.1:10830` directly.
- **Speedtest & DNS-over-SOCKS RFC 1929 Auth Fix**: Updated `RealSpeedTestEngine` (`Socks5HostnameSocket`) and `DnsWireCodec` to negotiate per-session RFC 1929 SOCKS5 auth via `LocalSocksSessionAuth.performClientGreetingAndAuth`, fixing speed test rejections on authenticated `127.0.0.1:10820`.
