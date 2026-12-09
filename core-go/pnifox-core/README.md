# pnifox-core (v0.3.0)

هسته اختصاصی و مستقل **pnifox** به زبان Go خالص با قابلیت بیلد روی **اندروید (`libpnifoxcore.so`)**، **ویندوز (`pnifox-core.exe`)** و **لینوکس (`pnifox-core`)**.

## قابلیت‌های اختصاصی (فراتر از هسته‌های معمول)
- **PNIFOX Auto-Pilot (`--mode autopilot`):** تشخیص زنده الگوی فیلترینگ اپراتور در ۳ ثانیه (تست همزمان TLS عادی، شکست رکورد TLS و وضعیت UDP) و انتخاب خودکار بهترین استراتژی ضد-DPI.
- **True TLS Record-Layer Splitting (`--tls-record-split`):** شکستن واقعی رکورد `TLS ClientHello` به چند رکورد معتبر TLS 1.2/1.3 با طول و تاخیر تصادفی برای عبور از دستگاه‌های DPI پیشرفته.
- **چرخش پیش‌گیرانه ضد-فریز (`PreWarmPool` / `--prewarm-ttl`):** نگهداشتن اتصال‌های از پیش گرم‌شده و چرخش آن‌ها قبل از رسیدن به نقطه فریز ۱۲–۱۵ ثانیه‌ای اپراتورها.
- **UDP Noise Obfuscation (`internal/antidpi/udp_noise.go`):** تزریق پکت‌های فریب تصادفی قبل از هندشیک UDP (WireGuard / QUIC).
- **مدیریت هویت WARP / MASQUE و Cloudflare Zero Trust (`--mode register`):** تولید کلیدهای `X25519` و `ECDSA P-256`، ثبت رایگان یا سازمانی با `--zerotrust-jwt` و ریست کلید خراب (`--reset-identity`).
- **اسکنر واقعی TLS ALPN `h2` (`--mode scan`) + مسابقه موازی Failover (`--upstream-socks`):** یافتن سریع‌ترین آی‌پی کلودفلر بدون پینگ کاذب ۱ms روی WinTUN و جابه‌جایی آنی هنگام فریز شدن مسیر.

## آموزش سریع استفاده (CLI)

### ۱. تشخیص خودکار فیلترینگ اپراتور (Auto-Pilot)
```bash
pnifox-core --mode autopilot --sni cloudflareaccess.com
```

### ۲. ساخت یا ریست کلید WARP / MASQUE (رایگان یا Zero Trust)
```bash
pnifox-core --mode register --identity pnifox-identity.json
pnifox-core --mode register --reset-identity --identity pnifox-identity.json
pnifox-core --mode register --zerotrust-jwt "<YOUR_CF_ACCESS_JWT>" --identity pnifox-identity.json
```

### ۳. اسکن سریع آی‌پی سالم کلودفلر با TLS Record Split
```bash
pnifox-core --mode scan --sni cloudflareaccess.com --scan-probes 48 --tls-record-split=true
```

### ۴. اجرای پروکسی محلی SOCKS5 با ضد-DPI و Failover موازی
```bash
pnifox-core --mode proxy --bind 127.0.0.1:10820 --tls-record-split=true --prewarm-ttl 9
pnifox-core --mode proxy --bind 127.0.0.1:10820 --upstream-socks "127.0.0.1:10822,127.0.0.1:10823"
```

## بیلد و تست محلی
```bash
cd core-go/pnifox-core
go test -v ./...
go build -o pnifox-core ./cmd/pnifox-core
```
