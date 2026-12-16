## pnifox v3.2.1 — Proton Stealth via OpenRung, Wi-Fi MTU 1280, OpenRung Auto-Failover & Extra Countries, Global Country Flags & Android QS Tile Jump

### تغییرات نسخه ۳.۲.۱ (فارسی)

#### بهینه‌سازی کامل Proton VPN (بدون نیاز به WARP، سازگار با وای‌فای و موبایل)
- **جدا شدن کامل پروتون از WARP:** اضافه شدن ۳ حالت اتصال قابل انتخاب در دسکتاپ و اندروید (`Stealth روی OpenRung`، `Stealth مستقیم TLS 443` و `WARP ← WG`).
- **پیش‌فرض پایدار برای اینترنت خانگی ایران:** تنظیم خودکار حالت پیش‌فرض پروتون روی **`Stealth via OpenRung`** و **`MTU 1280`** (به‌همراه محدودسازی خودکار MTU روی ۱۲۸۰ در زمان اتصال به پروتون برای جلوگیری از قطعی و کندی روی خطوط PPPoE وای‌فای).
- **رفع باگ فریز شدن پروتون در اندروید:** تخلیه مداوم بافر خروجی پروسس‌های `libxray.so` و `libopenrung.so` برای جلوگیری از deadlock در اتصالات طولانی.

#### ارتقای OpenRung (سرور آمریکا، اسکن رله‌ها و کشورهای جدید)
- **جایگزینی خودکار رله‌های کند/قطع (Auto-Failover):** تغییر بالانسر استخر رله‌ها از `roundRobin` به `leastPing` همراه با بررسی سلامت فعال (`observatory`) برای پایداری روی سرویس‌هایی مثل Gemini.
- **اصلاح اسکن رله‌ها و اضافه شدن کشورهای جدید:** پشتیبانی از فیلتر `--country` در اسکن رله‌ها، رفع تداخل `relay_id` و `country` در بروکر، و اضافه شدن لوکیشن‌های **ژاپن (`JP`)**، **کره جنوبی (`KR`)**، **استرالیا (`AU`)** و **بلغارستان (`BG`)** در دسکتاپ و اندروید.
- **رفع تایم‌اوت DNS پورت ۵۳ در WinTUN:** ارتقای خودکار DNSهای استاندارد (`1.1.1.1`، `8.8.8.8`، `9.9.9.9`) روی WinTUN به DoH روی پورت `443` و بایپس خودکار پروسس‌های `openrung-bridge` و `proton-bridge`.

#### نمایش پرچم کشور سراسری و بهبود تایل نوتیفیکیشن‌بار اندروید
- **نمایش پرچم کشور خروجی در تمام بخش‌ها:** نمایش پرچم کشور متصل‌شده در هدر، وضعیت اتصال، و هنگام جابه‌جایی بین تب‌ها در دسکتاپ و اندروید.
- **اصلاح نگه‌داشتن تایل Quick Settings در اندروید:** نگه‌داشتن روی تایل نوتیفیکیشن‌بار به‌جای باز کردن صفحه App Info سیستم، مستقیماً PNIFOX را روی آخرین هسته یا بخش فعال باز می‌کند.

---

### What's New in v3.2.1 (English)

- **Proton VPN Decoupled from WARP (Desktop & Android):** Added 3 selectable transport modes (`Stealth via OpenRung`, `Stealth Direct TLS 443`, `WARP UDP -> WG`), defaulting to **`Stealth via OpenRung`** with **`MTU 1280`** auto-capping for reliable Iranian home Wi-Fi (PPPoE) & mobile performance, plus fixed an Android stdout pipe deadlock in `libxray.so` / `libopenrung.so`.
- **OpenRung Polish & Extra Countries:** Switched multi-relay balancing from `roundRobin` to `leastPing` with active HTTPS `observatory` failover, added `--country` support to Scan Relays, fixed broker `limit` / `relay_id` rules, and added **Japan (`JP`)**, **South Korea (`KR`)**, **Australia (`AU`)**, and **Bulgaria (`BG`)** to Desktop & Android UI.
- **WinTUN DoH Upgrade:** Automatically upgrades standard DNS resolvers (`1.1.1.1`, `8.8.8.8`, `9.9.9.9`) over WinTUN to DoH (`:443`) to eliminate port-53 timeouts on volunteer relays, and bypasses bridge executables.
- **Global Country Flags & Android QS Tile Long-Press:** Country flags now render consistently across all connected and cross-tab states on Desktop & Android, and long-pressing the Android Quick Settings tile opens PNIFOX directly on the active or last-connected engine instead of system App Info.
