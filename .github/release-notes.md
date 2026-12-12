## PNIFOX v2.9.27 — Mobile CleanExit Auto-Rescan & Windows WinTUN IPv4/IPv6 Stability

### Fixes & Improvements
- **Fix CleanExit Stuck on `h2 connect-ip 400` (Android & Desktop):** `PNIFOX-CleanExit` no longer inherits stale manual/cached peers or custom SNIs from the Aether tab. When a cached gateway fails or returns `400` on mobile networks (e.g. Irancell/RightTel), CleanExit now automatically rescans and switches to a working edge instead of looping on a forced peer.
- **Windows WinTUN IPv4/IPv6 & DNS Leak Fix (`sing-box 1.14`):** Enabled `strict_route: true` with IPv4-only TUN addressing when IPv6 is disabled, plus `dns.strategy = "ipv4_only"` and `AAAA -> NOERROR` suppression so browsers never stall on rejected IPv6 connections while guaranteeing zero IPv6/DNS leaks.
- **Native Go MASQUE (H3+STUN) & Fail-Closed Security:** Includes all `v2.9.26` hardening — fail-closed default (`--allow-direct-fallback=false`), ISP-DNS-free resumable Cloudflare WARP enrollment, dual-target liveness probing, and Aether `v2.5.0`.
