## pnifox v3.2.2 — Proton Login via Active Tunnel/OpenRung & Complete Android Country Flags

### تغییرات نسخه ۳.۲.۲ (فارسی)

#### رفع کامل مشکل لاگین اکانت Proton در ایران (اندروید و دسکتاپ)
- **استفاده خودکار از تونل فعال برای لاگین:** اگر به هر بخشی از PNIFOX (`OpenRung`، `Unblock`، `PNIFOX Core`، `Firefox VPN`، سرور شخصی یا `MHR`) متصل باشید، لاگین حساب پروتون به‌صورت خودکار از پورت SOCKS5 همان تونل فعال عبور می‌کند و دیگر به فیلتر شدن `vpn-api.proton.me` یا قطعی WARP نمی‌خورد.
- **رله موقت OpenRung بدون نیاز به اتصال قبلی:** اگر هنوز به هیچ هسته‌ای وصل نشده باشید، هنگام لاگین به‌طور خودکار یک رله موقت OpenRung (و در صورت نیاز فالبک WARP) بالا می‌آید تا لاگین بدون خطا انجام شود.

#### تکمیل پرچم وکتور کشورها در اندروید
- **چیپ‌های انتخاب کشور در تب Proton:** جایگزینی کدهای دوحرفی خالی (`NL`، `US`، `JP`، `SG`، `RO`، `NO`، `PL`، `CH`، `CA`، `MX`...) با **پرچم وکتور + نام فارسی/انگلیسی کشور**.
- **لیست رله‌های OpenRung:** اضافه شدن پرچم وکتور کشور کنار هر رله در `Signed Relay Explorer`.

*(شامل تمام قابلیت‌های نسخه ۳.۲.۱: پیش‌فرض `Stealth via OpenRung` و `MTU 1280`، رفع deadlock اندروید، بالانسر `leastPing + observatory` و کشورهای `JP/KR/AU/BG` در OpenRung، ارتقای DoH در WinTUN، پرچم سراسری و اصلاح نگه‌داشتن تایل نوتیفیکیشن‌بار اندروید.)*

---

### What's New in v3.2.2 (English)

- **Proton Login via Active Tunnel / OpenRung (Desktop & Android):** `loginProtonAccount` now routes through any currently connected PNIFOX tunnel's local SOCKS5 proxy first (OpenRung, Unblock, PNIFOX Core, Firefox VPN, Servers, MHR), and automatically spins up a temporary OpenRung relay (with WARP fallback) when disconnected — eliminating Iran login blocks.
- **Complete Android Vector Country Flags:** Replaced bare 2-letter country codes on Android Proton country chips with crisp vector flags + localized country names, and added vector country flags to every scanned relay row in OpenRung's Signed Relay Explorer.
