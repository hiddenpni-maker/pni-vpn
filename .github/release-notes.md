## PNIFOX v2.9.26 — Zero-Leak Fail-Closed MASQUE, IPv6 Protection & Aether v2.5.0

### Security & Leak Prevention Fixes
- **Fail-Closed Fast Tunnel & Opera Bridge (`pnifox-core`)**: Removed direct ISP fallback from `dialFast` and `operaBridgeDial` whenever native MASQUE or an upstream tunnel is active — traffic can never leak via the user's real IP if the tunnel is starting or reconnecting.
- **Windows WinTUN IPv6 Leak Prevention (`WindowsTunConfigBuilder.kt`)**: Added IPv6 TUN address (`fdfe:dcba:9876::1/126`) and split routes (`::/1`, `8000::/1`) with automatic rejection when IPv6 tunneling is off, eliminating direct IPv6 leaks on dual-stack ISPs.
- **WinTUN Route Exclusion for WARP Endpoints (`162.159.192/193/198/199.0/24`)**: Keeps native MASQUE QUIC UDP sockets pinned to the physical NIC so WinTUN activation never drops or re-NATs the active session.

### Reliability & Core Upgrades
- **False-Positive-Free Liveness Probing (`manager.go`, `tunnel.go`, `tunnel_h2.go`)**: Tracks live `LastRxTime` per datagram and only reconnects on timeout when idle AND a dual-target probe (`1.1.1.1:443` + `8.8.8.8:443`) both fail, plus initial data-plane verification to catch revoked identities.
- **Idempotent MASQUE Enrollment (`identity.go`, `masque_enroll.go`)**: Saves Step-1 registration immediately before Step-2 `PATCH`, honors `Retry-After`, uses jittered backoff up to 3m, races Cloudflare API IPs with full TLS verification, and falls back to local Psiphon SOCKS5 if blocked on the ISP.
- **Aether v2.5.0 Official Release (`CluvexStudio/Aether`)**: Updated Windows, Linux, and Android core fetch scripts to `CluvexStudio/Aether` `v2.5.0`.
