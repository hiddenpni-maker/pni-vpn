# 🚀 pnifox v2.9.13 (نسخه ۲.۹.۱۳) — رفع کامل مسیر آی‌پی خارجی (Clean Exit) و SNI Sniffing بومی

### تغییرات کلیدی این نسخه
- **رفع کرش مسیر `PNIFOX-CleanExit` در ویندوز و لینوکس**: اصلاح آرگومان‌های اجرای `WARP → Psiphon` در حالت توربو ۳-مسیره و پشتیبانی کامل از نام باینری‌های لینوکس (`psiphon-tunnel-core` و `lyrebird`).
- **SNI و HTTP Host Sniffing بومی در هسته `pnifox-core`**: تشخیص دقیق دامنه‌های تحریمی و حساس به آی‌پی (`gemini.google.com`، `chatgpt.com`، `browserleaks.com` و دامنه‌های بک‌اند Google AI) حتی زمانی که TUN (Wintun ویندوز یا `hev-socks5-tunnel` اندروید) فقط آی‌پی خام ارسال کند.
- **سازگاری کامل با `sing-box` 1.14+ در حالت Wintun**: حذف فیلد ناسازگار از قانون `sniff`، مسدودسازی هوشمند QUIC در حالت `PNIFOX-Core` برای جلوگیری از دور زدن SNI و اضافه شدن `pnifox-core.exe` / `pnifox-core` به لیست Process Bypass.
- **بهبود سرعت بازیابی Clean Exit**: کاهش زمان cooldown مسیر آی‌پی خارجی از ۲۰ به ۵ ثانیه و افزایش timeout اتصال به ۸ ثانیه.
