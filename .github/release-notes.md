# PNIFOX v2.9.25 (Native Go MASQUE Engine — pnifox-core v0.7.0)

### What's New
- **100% Native Go WARP MASQUE Engine inside `pnifox-core v0.7.0` (Zero Aether Dependency on Fast Lane)**:
  - Native two-step Cloudflare WARP `secp256r1` MASQUE enrollment (`v0a4471`) over fragmented anti-DPI HTTPS.
  - Native **HTTP/3 (QUIC) + RFC 5389 STUN Preamble** across all 7 Cloudflare MASQUE UDP ports (`1701`, `4500`, `500`, `443`, `4443`, `8443`, `8095`) with Cloudflare `cf-connect-ip` + userspace **gVisor netstack** (connects in ~450ms!).
  - Automatic **HTTP/2 (TCP + TLS Record-Split Fragment)** RFC 9484 DATAGRAM capsule fallback (`--masque-transport auto`) for ISPs that block UDP/QUIC.
  - Native **QUIC Connection Migration (`--handshake-via`)** via RFC 1928 SOCKS5 UDP ASSOCIATE + `quic-go` `AddPath -> Probe -> Switch`.
- **Android & Windows Integration**:
  - `PNIFOX Core` mode on both Android (`NativeProcessManager.kt`) and Windows/Linux (`WindowsVpnController.kt`) now runs Lane 1 Fast Tunnel natively inside `pnifox-core v0.7.0` without spawning a separate `aether` Fast Lane process — cutting connect time and RAM usage in half.
- **Version Sync**: Synced Android (`versionCode = 324`), Windows/Linux Desktop, Inno Setup, and web portal to `v2.9.25`.
