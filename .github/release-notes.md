# pnifox v2.6.13

### تغییرات این نسخه (اندروید و ویندوز)
- **افزودن کتابخانه رسمی اندرویدی Psiphon (`ca.psiphon.aar v2.0.42`)**:
  - دانلود و باندل خودکار `ca.psiphon.aar` از ریلیز رسمی `Psiphon-Labs/psiphon-tunnel-core` در بیلد گیت‌هاب.
  - اتصال مستقل `Akamai / CDN` از طریق `OfficialPsiphonTunnelManager.kt` با **DNS بومی اندروید** (`ConnectivityManager`) و بدون نیاز به Aether/WARP، همراه با fallback هوشمند به `CDN-Auto` در صورت نیاز.
- شامل تمام قابلیت‌های `v2.6.12` (Per-App Proxy با جستجو در اندروید و ویندوز، اسکن واقعی IPv6، فرکانس‌بندی واقعی DNSTT و Speedtest دقیق).
