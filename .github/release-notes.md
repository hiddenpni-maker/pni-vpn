## pnifox v3.2.0 — Global & Per-Engine DNS, 3-Step MHR Wizard, Real 5-Stage MASQUE-H2 Probe & Smart Error Diagnostics

### تغییرات نسخه ۳.۲.۰ (فارسی)

#### تنظیمات DNS سراسری و اختصاصی هر هسته (اندروید و دسکتاپ)
- **پریست‌های آماده DNS خارجی (IP و DoH):** انتخاب سریع Cloudflare، AdGuard، Google و Quad9 به صورت سراسری برای کل هسته‌ها.
- **پریست‌های DNS داخلی ایران:** انتخاب یک‌کلیکی شکن، رادار، 403، الکترو و بگذر برای سرویس‌های تحریمی و داخلی.
- **تنظیم DNS اختصاصی برای هر هسته:** امکان تعیین DNS جداگانه برای هر یک از ۷ هسته (`AETHER`، `PNIFOX Core`، `OpenRung`، `Firefox VPN`، `Proton VPN`، سرورهای شخصی و `MHR`) با تبدیل خودکار DoH به IP تمیز در APIهای صرفاً IP.

#### راه‌اندازی ساده ۳ مرحله‌ای MHR + کلید امن رندوم خودکار
- **ویزارد ۳ مرحله‌ای MHR (اندروید و دسکتاپ):** کپی کد با یک کلیک، دکمه مستقیم باز کردن `script.google.com` و پیست لینک Web App.
- **تولید خودکار `AUTH_KEY` رندوم رمزنگاری‌شده:** با هر بار کلیک روی کپی `Code.gs` یا `CodeFull.gs`، یک کلید امن ۲۸ کاراکتری (`pnx_...`) با `SecureRandom` تولید شده، مستقیماً داخل کد تزریق می‌شود و همزمان در تنظیمات برنامه ذخیره می‌گردد.

#### اسکنر واقعی ۵ مرحله‌ای MASQUE-H2 SNI
- **حذف پینگ‌های فیک DPI:** جایگزینی تست ساده TLS با پروب واقعی ۵ مرحله‌ای شامل `TLS 1.3 + ALPN h2`، ارسال HTTP/2 Client Preface، دریافت `SETTINGS` سرور، اولویت‌دهی به پشتیبانی RFC 8441 (`ENABLE_CONNECT_PROTOCOL`) و دو مرحله `HTTP/2 PING / PING ACK` با فاصله ۱۲۰ میلی‌ثانیه.
- **اولویت `grok.com` و نمایش شفاف وضعیت:** قرارگیری `grok.com` به عنوان SNI پیش‌فرض و نمایش وضعیت دقیق هر دامنه (`✓` تأیید کامل MASQUE-H2، `⚠ فقط TLS` یا `✕`).

#### تشخیص هوشمند خطای اتصال + کپی گزارش کامل خطا و لاگ
- **تحلیل خودکار علت قرمز شدن اتصال از روی لاگ واقعی:** هنگام خطا در هر هسته‌ای (اندروید و دسکتاپ)، ۴۵ خط آخر لاگ اتصال تحلیل شده و علت دقیق خطا به همراه مرحله توقف نمایش داده می‌شود.
- **دکمه «کپی گزارش کامل خطا به همراه لاگ اتصال»:** کپی یک‌کلیکی گزارش ساختاریافته (علت، مرحله خطا، پلتفرم، هسته و لاگ‌های اخیر) برای عیب‌یابی سریع و ارسال به پشتیبانی.
- **بهبود تجربه کاربری دسکتاپ:** بسته شدن خودکار بنرهای اطلاع‌رسانی پس از ۶ ثانیه به همراه دکمه بستن (`×`).

---

### What's New in v3.2.0 (English)

- **Global & Per-Engine DNS (Android & Desktop):** One-tap Foreign DoH/IP presets (Cloudflare, AdGuard, Google, Quad9), Domestic Iran presets (Shecan, Radar, 403, Electro, Begzar), and per-engine DNS overrides across all 7 cores with automatic IP fallback for plain-IP-only APIs.
- **3-Step MHR Quick-Setup Wizard + Cryptographic Auto-Random `AUTH_KEY`:** Copying `Code.gs` or `CodeFull.gs` automatically generates a 28-char `SecureRandom` `pnx_...` key, injects it into the script, and fills `auth_key` in settings, alongside a direct `script.google.com` launcher.
- **Real 5-Stage MASQUE-H2 E2E SNI Probe:** Replaces plain TLS handshakes with TLS 1.3 + ALPN `h2` + HTTP/2 Preface + server `SETTINGS` + RFC 8441 priority + double `HTTP/2 PING/ACK` (120ms apart) with `grok.com` as default SNI and clear verified (`✓`) vs TLS-only (`⚠`) badges.
- **Smart Log-Based Error Diagnosis + 1-Tap Copy Full Error Report:** Automatically diagnoses red connection failures from the last 45 log lines on both Android and Desktop, showing the failed stage and a one-tap button to copy the complete diagnostic report + logs.
- **Desktop UX Polish:** Status notification banners now auto-dismiss cleanly after 6 seconds and include a quick close (`×`) button.