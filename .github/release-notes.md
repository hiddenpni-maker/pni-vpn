## pnifox v3.0.0 (نسخه ۳.۰.۰)

- **pnifox-core v1.0.1 Integration**: Upgraded embedded Go engine with Gateway Cache (sub-second reconnect), Layer-3 Psiphon Fallback (--psiphon-fallback=true), and Native Go TUN support.
- **Stability & CI**: Upgraded Go toolchain to 1.26 with -tags PSIPHON_DISABLE_QUIC across Android, Windows, and Linux builds.

## pnifox v2.9.27 — Telegram Voice/UDP over PNIFOX Core, Fast CleanExit (Opera + Psiphon) & Background Stability

### تغییرات نسخه ۲.۹.۲۷ (فارسی)

#### هسته اختصاصی PNIFOX Core v0.7.0 و تماس صوتی تلگرام (UDP)
- **پشتیبانی کامل از `SOCKS5 UDP ASSOCIATE` (RFC 1928):** امکان برقراری **تماس صوتی، ویس چت و تماس ویدیویی تلگرام** و ترافیک VoIP/WebRTC مستقیم از طریق هسته PNIFOX (حتی در حالت خروج خارجی اپرا/سایفون)، همراه با بلاک هوشمند QUIC (`UDP/443`) برای جلوگیری از نشت آی‌پی در مرورگر و سرویس‌های هوش مصنوعی.
- **سوییچ خودکار H3 به H2 روی وای‌فای و شبکه‌های محدودکننده UDP:** در صورت تایم‌اوت واقعی روی HTTP/3، هسته به صورت خودکار به مسیر TCP/H2 منتقل می‌شود و Fake-IPهای بدون روت (`198.18.0.0/15`) را بلافاصله رد می‌کند تا اتصال قفل نشود.

#### آی‌پی خارجی تمیز (Opera VPN + Psiphon CleanExit)
- **اتصال ۲ ثانیه‌ای سایفون و ثبت‌نام فوری اپرا (اندروید و دسکتاپ):** اشتراک‌گذاری کش گرم `aether/psiphon-cache` و ایج تأییدشده Aether در `PNIFOX-CleanExit` همراه با پاکسازی پروسس‌های یتیم `libpsiphon.so` و انتظار هوشمند در حالت «خودکار (اپرا + سایفون)».
- **رفع گیر کردن وضعیت `Opera VPN: STARTING`:** تغییر پروب سلامت و بازیابی اپرا از آی‌پی خام (`1.1.1.1`) به دامنه (`cloudflare.com`) تا وضعیت `READY` به‌درستی گزارش شود.
- **رفع نشت آی‌پی ایران در حالت «آی‌پی خارجی برای همه سایت‌ها»:** اصلاح بودجه تایم‌اوت مسیر اصلی و جایگزین CleanExit تا هنگام فعال بودن خروج خارجی سراسری، ترافیک عمومی و سرویس‌های تحریمی (ChatGPT، Gemini، Claude و...) بدون نشت به آی‌پی ایران عبور کنند.

#### پایداری اندروید، دسکتاپ و رفع اشکالات گیت‌هاب
- **رفع بسته‌شدن پورت پروکسی در پس‌زمینه اندروید (#1):** افزودن `PARTIAL_WAKE_LOCK`، محافظت `onTaskRemoved` و `android:stopWithTask="false"` برای جلوگیری از قطع سرویس پروکسی هنگام خاموش شدن صفحه یا بستن اپ از لیست اخیر.
- **بایپس خودکار Captive Portal و پکیج‌های سیستمی شبکه در اندروید (#4):** مستثنی کردن خودکار پکیج‌های سیستمی لاگین وای‌فای و `NetworkStack` به همراه برچسب `سیستمی / SYS` در صفحه انتخاب برنامه‌ها.
- **پایداری WinTUN ویندوز (`sing-box 1.14`) و لینوکس:** فعال‌سازی `strict_route: true` و جلوگیری از نشت IPv6/DNS با سرکوب `AAAA` هنگام غیرفعال بودن IPv6.
- **ارتقا و ممیزی هسته‌ها:** هماهنگ‌سازی کامل با Aether v2.5.0، بهبودهای Firefox VPN و دقت بالاتر تست سرعت واقعی داخل تانل.

---

### What's New in v2.9.27 (English)

- **RFC 1928 SOCKS5 UDP ASSOCIATE in PNIFOX Core v0.7.0:** Full UDP forwarding over Native Go MASQUE (H3+STUN / H2) enabling Telegram Voice/Video Chats and WebRTC calls while keeping `UDP/443` (QUIC) blocked when CleanExit is active so browsers and AI services never leak WARP IPs.
- **Adaptive Wi-Fi H3 -> H2 Fallback:** Automatically demotes stalled HTTP/3 transports to HTTP/2 TCP after consecutive real timeouts and fast-fails unroutable MapDNS Fake-IPs (`198.18.0.0/15`).
- **Fast CleanExit Startup & Opera VPN Readiness (Android & Desktop):** `PNIFOX-CleanExit` now shares the warm `aether/psiphon-cache` and verified MASQUE gateway (with orphan `libpsiphon.so` cleanup), switches Opera VPN canary/recovery probes from raw IP `1.1.1.1` to `cloudflare.com`, and fixes `GlobalCleanExit` fallback timeout budgets to prevent WARP IR IP leaks.
- **Android Background Proxy Hardening (Issue #1):** Hardened `PniProxyService` with `PARTIAL_WAKE_LOCK`, `onTaskRemoved` keep-alive, and `android:stopWithTask="false"`.
- **Automatic Captive Portal System Bypass (Issue #4):** Automatically excludes Android/OEM Captive Portal & `NetworkStack` packages in VPN routing and labels system packages (`SYS`) in Per-App Proxy.
- **Windows WinTUN IPv4/IPv6 & Core Audits:** `sing-box 1.14` `strict_route: true` with zero IPv6/DNS leaks, plus Aether v2.5.0, Firefox VPN, and Real SpeedTest refinements.
