## 🚀 نسخه 2.9.21 (۲.۹.۲۱) — رفع کامل گیر کردن ثبت‌نام Opera VPN روی اندروید و دسکتاپ

### ✨ تغییرات کلیدی
- **حل DNS پیش‌راه‌اندازی از داخل تونل (رفع کامل `[::1]:53` روی اندروید):** پیش از اجرای `opera-proxy`، آی‌پی `api2.sec-tunnel.com` به‌صورت مستقیم از داخل تونلِ فعال WARP / Psiphon (با DNS-over-TCP و DoH روی IP خالص) پیدا شده و با فلگ `-api-address` به `opera-proxy` داده می‌شود؛ بنابراین دیگر به رزولور محلی اندروید یا DoHهای فیلترشده وابسته نیست.
- **لیست Bootstrap DNS تماماً IP-محور:** در صورت نیاز به fallback، `opera-proxy` فقط از سرورهای DoH/DoT با آی‌پی خالص (`1.1.1.1`، `1.0.0.1`، `8.8.8.8`، `8.8.4.4`، `9.9.9.9`) استفاده می‌کند تا خطای `lookup ... on [::1]:53: connection refused` برای همیشه حذف شود.
- **افزایش مهلت ثبت‌نام (`-timeout 20s`):** برای جلوگیری از `context deadline exceeded` در زمان شلوغی یا پینگ بالای مسیر سایفون، مهلت عملیات شبکه `opera-proxy` از ۱۰ ثانیه به ۲۰ ثانیه افزایش یافت.
- **یکپارچه روی اندروید، ویندوز و لینوکس** با تست واحد اختصاصی برای RFC 1928 SOCKS5 + RFC 1035 TCP DNS.

---

### English Summary (v2.9.21)
- **In-Tunnel Pre-Resolution for Opera API (`-api-address`):** Resolves `api2.sec-tunnel.com` through the already-active WARP FastLane / Psiphon CleanExit SOCKS5 tunnels (RFC 1035 TCP DNS + IP-literal RFC 8484 DoH) before launching `opera-proxy`, eliminating Android `[::1]:53 connection refused` and filtered ISP DoH timeouts during anonymous registration.
- **IP-Only `-bootstrap-dns` Fallback & `-timeout 20s`:** Strips hostname-based DoH servers from `opera-proxy` bootstrap DNS and raises network timeout from `10s` to `20s` for resilient registration over higher-latency exit nodes.
- Synced across Android (`versionCode 320`), Windows/Linux Desktop, and docs.
