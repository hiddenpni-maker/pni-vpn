<div align="center">

<img src="app/src/main/res/drawable-nodpi/pni_fox_logo.png" alt="pnifox Logo" width="136" />

<h1>pnifox — Persian Network Intelligence</h1>

<p>
<strong>کلاینت بومی و جعبه‌ابزار جامع اندروید و ویندوز برای عبور از محدودیت‌های شبکه، بهینه‌سازی گیمینگ و اسکن IP تمیز</strong><br/>
<em>All-in-One Native Android &amp; Windows Multi-Core Anti-Censorship Client, Gaming DNS Optimizer &amp; Clean-IP Scanner</em>
</p>

<p>
<a href="#downloads"><strong>⬇️ دانلود (Android &amp; Windows)</strong></a> •
<a href="#features-fa"><strong>🇮🇷 معرفی فارسی</strong></a> •
<a href="#features-en"><strong>🇬🇧 English Guide</strong></a> •
<a href="#architecture"><strong>🏗️ معماری</strong></a> •
<a href="https://github.com/hiddenpni-maker/pni-vpn/issues/new/choose"><strong>🐛 گزارش باگ</strong></a> •
<a href="https://t.me/otaqe_pni"><strong>📢 تلگرام @otaqe_pni</strong></a> •
<a href="#donate"><strong>💛 حمایت مالی / Donate</strong></a>
</p>

<p>
<a href="https://github.com/hiddenpni-maker/pni-vpn/actions/workflows/build-pni.yml">
  <img alt="Build &amp; Release pnifox (Android + Windows)" src="https://github.com/hiddenpni-maker/pni-vpn/actions/workflows/build-pni.yml/badge.svg" />
</a>
<a href="https://github.com/hiddenpni-maker/pni-vpn/releases/latest">
  <img alt="Latest Release" src="https://img.shields.io/github/v/release/hiddenpni-maker/pni-vpn?style=flat-square&color=10b981&label=Release" />
</a>
<a href="https://github.com/hiddenpni-maker/pni-vpn/releases">
  <img alt="Total Downloads" src="https://img.shields.io/github/downloads/hiddenpni-maker/pni-vpn/total?style=flat-square&color=278CFF&label=Downloads" />
</a>
<a href="https://github.com/hiddenpni-maker/pni-vpn/stargazers">
  <img alt="GitHub Stars" src="https://img.shields.io/github/stars/hiddenpni-maker/pni-vpn?style=flat-square&color=eab308" />
</a>
<a href="LICENSE">
  <img alt="License: GPL-3.0" src="https://img.shields.io/github/license/hiddenpni-maker/pni-vpn?style=flat-square&color=6366f1" />
</a>
</p>

<p>
<img alt="Android 7.0+" src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024%2B)-34d399?style=flat-square&logo=android&logoColor=white" />
<img alt="Windows 10/11" src="https://img.shields.io/badge/Windows-10%20%2F%2011%20(x64)-0078D6?style=flat-square&logo=windows&logoColor=white" />
<img alt="Kotlin & Compose" src="https://img.shields.io/badge/Kotlin%20%2B%20Compose-Material%203-7F52FF?style=flat-square&logo=kotlin&logoColor=white" />
<a href="https://t.me/otaqe_pni">
  <img alt="Telegram Channel" src="https://img.shields.io/badge/Telegram-@otaqe__pni-26A5E4?style=flat-square&logo=telegram&logoColor=white" />
</a>
</p>

</div>

---

<a name="downloads"></a>

## ⬇️ دانلود آخرین نسخه / Download Latest Release

تمام فایل‌های نصبی مستقیماً از طریق GitHub Actions بیلد و همراه با فایل‌های هش `SHA-256` منتشر می‌شوند (و از داخل خود برنامه نیز به‌صورت درون‌برنامه‌ای با بررسی خودکار ABI و SHA-256 قابل دریافت و نصب هستند):

| پلتفرم / Platform | معماری / Variant | فایل ریلیز / Release Asset | لینک دانلود مستقیم / Direct Download |
| :--- | :--- | :--- | :--- |
| **Android (پیشنهادی)** | `arm64-v8a` (گوشی‌های مدرن ۶۴ بیتی) | `pnifox-arm64-v8a.apk` | [**⬇️ دانلود APK**](https://github.com/hiddenpni-maker/pni-vpn/releases/latest/download/pnifox-arm64-v8a.apk) |
| **Android (۳۲ بیتی)** | `armeabi-v7a` (گوشی‌های قدیمی‌تر) | `pnifox-armeabi-v7a.apk` | [**⬇️ دانلود APK**](https://github.com/hiddenpni-maker/pni-vpn/releases/latest/download/pnifox-armeabi-v7a.apk) |
| **Android (همه‌کاره)** | `universal` (تمام معماری‌ها) | `pnifox-universal.apk` | [**⬇️ دانلود Universal**](https://github.com/hiddenpni-maker/pni-vpn/releases/latest/download/pnifox-universal.apk) |
| **Android (شبیه‌ساز / x64)** | `x86_64` | `pnifox-x86_64.apk` | [**⬇️ دانلود APK**](https://github.com/hiddenpni-maker/pni-vpn/releases/latest/download/pnifox-x86_64.apk) |
| **Windows 10 / 11 (نصاب)** | `x64 Installer` | `pnifox-windows-x64-setup.exe` | [**⬇️ دانلود نصاب EXE**](https://github.com/hiddenpni-maker/pni-vpn/releases/latest/download/pnifox-windows-x64-setup.exe) |
| **Windows 10 / 11 (پرتابل)** | `x64 Portable` | `pnifox-windows-x64-portable.zip` | [**⬇️ دانلود نسخه پرتابل**](https://github.com/hiddenpni-maker/pni-vpn/releases/latest/download/pnifox-windows-x64-portable.zip) |

<details>
<summary><strong>🔐 بررسی صحت فایل‌ها با SHA-256 / Verify Release Checksums</strong></summary>

* Android checksums: [`SHA256SUMS.txt`](https://github.com/hiddenpni-maker/pni-vpn/releases/latest/download/SHA256SUMS.txt)
* Windows checksums: [`SHA256SUMS-windows.txt`](https://github.com/hiddenpni-maker/pni-vpn/releases/latest/download/SHA256SUMS-windows.txt)

```powershell
# Windows PowerShell
Get-FileHash .\pnifox-windows-x64-setup.exe -Algorithm SHA256
```

```bash
# Linux / macOS / Termux
sha256sum -c SHA256SUMS.txt
```

</details>

---

## ⚡ مقایسه سریع هسته‌ها و حالت‌های اتصال / Core Engines Matrix

| بخش / Section | هسته زیرین / Backend Engine | بدون سرور؟ (Zero-Server) | پلتفرم‌ها / Platforms | توضیح کاربرد / Best Use Case |
| :--- | :--- | :---: | :---: | :--- |
| **Unblock (AETHER)** | MASQUE (HTTP/2 & H3) · WARP · Psiphon · Tor | ✅ بله | Android · Windows | رابط ساده هدف‌محور + پرچم ۳۶ کشور + ذخیره هوشمند Endpoint |
| **Firefox VPN** | Mozilla IP Protection (Fastly HTTP/2-3 + پل ایرانسل) | ✅ با اکانت رایگان موزیلا | Android · Windows | ۵۰ گیگ سهمیه ماهانه رایگان + مدیریت چند اکانت |
| **Custom Servers** | Xray-core & sing-box 1.14+ | ❌ کانفیگ شخصی/ساب | Android · Windows | `VLESS`، `Reality`، `Hy2`، `TUIC v5`، `WG` + بکاپ QR + تست ۲۰۴ |
| **DNS & Blackout** | `dnstt-client` · اسکن نشتی ۵۳ · `tg://socks` · پروکسی `ee` | ✅ / لینک `slipnet://` | Android · Windows | نجات در قطعی شدید، تست FakeTLS، اسکن پورت ۵۳ و هات‌اسپات QR |
| **MasterHttpRelay** | `mhrv-rs` (Apps Script / SNI Front) | رله شخصی گوگل | Android · Windows | رله امن روی زیرساخت Google Apps Script و SNI Front |
| **Gaming & DPI** | Local TLS Desync + DNS Spy + Game Catalog | ✅ بله | Android · Windows | کاهش پینگ، تشخیص جعل DNS (`10.10.34.x`) و رفع تحریم بازی |

---

<a name="features-fa"></a>

## 🇮🇷 معرفی امکانات کلیدی (فارسی)

**pnifox** یک کلاینت بومی و یکپارچه برای **اندروید** (Jetpack Compose Material 3) و **ویندوز** (Compose Multiplatform + WinTUN / System Proxy) است که ابزارهای عبور از فیلترینگ، بهینه‌سازی گیمینگ، تونل DNS و اسکن چندشبکه‌ای IP تمیز را در یک رابط کاربری دوزبانه (فارسی/انگلیسی) گرد هم آورده است:

* **🛡️ رفع فیلتر ساده و مدرن برای همه (`Unblock v2.8`):**
  * **طراحی هدف‌محور بدون سردرگمی** (۴ کارت روشن برای اتصال سریع، رفع تحریم + کشور، آی‌پی ثابت و ضدفیلتر شدید) همراه با مسکات روباه نارنجی انیمیشنی، دکمه قرمز/سبز راداری و **پرچم‌های وکتوری ۳۶+ کشور** (و جمع‌شدن ابزارهای حرفه‌ای و کنسول لاگ).
  * ذخیره هوشمند آخرین IP اسکن‌شده (**Endpoint Cache**) برای اتصال‌های بعدی بدون انتظار + نمایش **Exit IP** و پینگ واقعی HTTP 204.
* **🆘 بسته نجات قطعی و تلگرام (`DNS & Blackout Rescue`):**
  * **اسکنر نشتی پورت ۵۳ بدون ICMP** برای DNSهای داخلی (مخابرات، شاتل، رادار، الکترو...) با تشخیص وضعیت مسمومیت (`10.10.34.x`) و نشتی واقعی `NS/TXT`.
  * واردکننده لینک‌های **`slipnet://`** و **`dnstt://`**، دکمه یک‌کلیکی **`tg://socks`**، **تستر واقعی FakeTLS پروکسی‌های `ee`**، اشتراک هات‌اسپات **`Allow LAN (0.0.0.0)` با کد QR** و راهنمای قدم‌به‌قدم فارسی.
* **🦊 بخش اختصاصی Firefox VPN:**
  * پشتیبانی از زیرساخت Fastly HTTP/2 و HTTP/3 با ۵۰ گیگابایت ترافیک رایگان ماهانه، مدیریت چند اکانت و سهمیه زنده، رله شخصی Cloudflare Worker/PHP، تنظیم دستی Edge IP و **پل داخلی Aether/WARP برای ایرانسل**.
* **🎮 گیمینگ و بهینه‌ساز DNS Spy:**
  * **تشخیص مسموم‌سازی DNS (`10.10.34.x`)** و تست هم‌زمان DNSهای ضدتحریم (شکن، الکترو، رادار، ۴۰۳، بگذر، کلودفلر، گوگل، ادگارد).
  * **تست پینگ واقعی TLS سرورهای بازی** (COD Mobile، Valorant، Steam، PUBG، Fortnite، EA/FC) + حالت **ضدDPI محلی (بدون سرور)**.
* **🌐 پشتیبانی کامل از سرورها، بکاپ و تست ۲۰۴ (`Servers`):**
  * پشتیبانی از `VLESS`، `VMess`، `Trojan`، `Shadowsocks`، `Hysteria2`، `TUIC v5`، `AnyTLS`، `WireGuard` (`endpoints` استاندارد sing-box 1.14+)، `Reality`، `XHTTP/SplitHTTP`، `WS`، `gRPC` و `HTTPUpgrade`.
  * **انتقال بین اندروید و ویندوز** با بکاپ کامل **JSON / QR** (`pnifox://backup/v1/...`)، **تست گروهی Real HTTP Delay 204**، مرتب‌سازی خودکار سریع‌ترین‌ها و **حذف یک‌کلیکی سرورهای خراب**.
  * **TLS Fragment**، **UDP Noise**، موتور **SNI Spoof (`127.0.0.1:40443`)**، ویرایشگر بصری/JSON و همگام‌سازی اشتراک با **دور زدن مسمومیت DNS از طریق DoH**.
* **🛰️ اسکنر حرفه‌ای چندشبکه‌ای IP تمیز (`Scanner`):**
  * اسکن **Cloudflare**، **Akamai**، **Fastly**، **Gcore**، **WARP/MASQUE** و رنج‌های دلخواه (IP/CIDR/`start-end`) با حالت ملایم **Gentle ISP Mode**، محاسبه پینگ، جیتر، پکت‌لاس، سرعت دانلود و خروجی `TXT / CSV`.
* **🔒 امنیت، آپدیت درون‌برنامه‌ای و امکانات سیستمی:**
  * دریافت خودکار آپدیت متناسب با معماری پردازنده (ABI) همراه با **راستی‌آزمایی اجباری هش SHA-256**.
  * قوانین بایپس سایت‌های ایرانی (`.ir` + دامنه و DNS مستقیم)، مسدودسازی تبلیغات (AdBlock)، تفکیک برنامه‌ها (**Per-App Proxy**)، اشتراک‌گذاری VPN روی هات‌اسپات/LAN و **کپی گزارش عیب‌یابی سانسورشده** (بدون کلید و توکن) برای گزارش باگ در گیتهاب.

---

<a name="features-en"></a>

## 🇬🇧 Key Features (English)

**pnifox** is a native **Android & Windows** multi-core censorship circumvention client built with **Kotlin & Jetpack Compose (Material 3)**:

* **Beginner-Friendly Spatial UI (v2.8):** 4 plain-language goal cards, animated orange fox mascot, red/blue/green radar power orb, 36+ crisp Canvas vector country flags, and progressive disclosure with collapsible advanced tools & live log console.
* **Blackout & Telegram Rescue Toolkit:** Zero-ICMP Port-53 DNS leak scanner (domestic Iranian ISPs + Global + NS/TXT forwarding check), `slipnet://` & `dnstt://` config importer, 1-tap `tg://socks`, real MTProto `ee` FakeTLS proxy prober, and `Allow LAN (0.0.0.0)` Hotspot sharing with scannable QR code.
* **Zero-Server Connectivity Hub:** One-tap **MASQUE over HTTP/2 + Psiphon Chain**, Akamai/CDN fronting, **WireGuard-over-MASQUE**, **Tor**, smart endpoint IP caching, live Exit IP lookup, and automated connection recovery actions.
* **Cross-Device Sync & Batch Probing:** Full JSON/QR backup & restore between Windows and Android (`pnifox://backup/v1/...`), concurrent Real HTTP Delay 204 batch tests, fastest-first sorting, and 1-click dead-server pruning.
* **Firefox VPN Integration:** Native `libfirefoxvpn.so` / `firefox-vpn-core.exe` integration with multi-account switching, live quota refresh, personal/shared relay + ECH support, and an internal **Irancell Aether Bridge**.
* **Gaming & DNS Hijacking Guard:** Simultaneous Port-53 DNS poisoning detector (`10.10.34.x`), private anti-sanction DNS switching, real TLS latency catalog for major games, and server-less Local TLS Desync.
* **Full Modern Protocol Suite:** `VLESS`, `VMess`, `Trojan`, `Shadowsocks`, `Hysteria2`, `TUIC v5`, `AnyTLS`, `WireGuard` (`sing-box` 1.14+ `endpoints`), `Reality`, `XHTTP`, `WS`, `gRPC`, **TLS Fragment**, **UDP Noise**, local **SNI Spoof (`40443`)**, and DoH-resilient subscription fetching.
* **Multi-CDN Clean IP Scanner:** Probes **Cloudflare**, **Akamai**, **Fastly**, **Gcore**, **WARP**, and custom IP/CIDR ranges with latency, jitter, loss, TLS handshake, throughput measurement, and TXT/CSV export.
* **Security-First Engineering:** ABI-aware SHA-256 verified in-app updates, strict localhost bindings (unless LAN sharing is enabled), per-session random Clash API secrets on Windows, user-only `%APPDATA%` NTFS ACLs, zero-byte temp file cleanup on disconnect, Iran DNS/route bypass, Per-App Proxy, and redacted GitHub diagnostic export.

---

<a name="architecture"></a>

## 🏗️ معماری ماژول‌ها / Architecture

```mermaid
flowchart TB
    UI["app (Android Jetpack Compose)  |  desktop (Compose Multiplatform Win)"]
    Features["feature/*: home · servers · dns · mhr · scanner · stats · settings"]
    Shared["core:model & core:shared (ConfigBuilders, AetherArgBuilder, Parsers, Updater, Diagnostics)"]
    Platform["core:vpn / core:database / core:network (Android VpnService & TUN)  |  desktop.core (WinTUN & SysProxy)"]
    Cores["Native Engines: Aether · Xray-core · sing-box 1.14+ · mhrv-rs · dnstt · Psiphon · Tor · Firefox VPN · hev-socks5-tunnel"]

    UI --> Features
    Features --> Shared
    Features --> Platform
    Platform --> Shared
    Platform --> Cores
```

<details>
<summary><strong>📁 ساختار پوشه‌های مخزن / Repository Layout</strong></summary>

```text
pni-vpn/
├── app/                   # Android Jetpack Compose client, QS Tile, deep-link schemes, FileProvider updater
├── desktop/               # Windows Compose Desktop client, WinTUN TUN bridge, System Proxy & unit tests
├── core/
│   ├── model/             # Shared Kotlin data models & enums
│   ├── shared/            # Config builders, Aether CLI builder, ShareLinkParser, Updater, DiagnosticReportBuilder
│   ├── database/          # Android Room DB + DataStore repositories
│   ├── network/           # Network utilities & tests
│   ├── ui/                # Shared Compose theme, Vazirmatn fonts, mascot, log & telemetry widgets
│   └── vpn/               # Android VpnService, TProxyService (hev-socks5-tunnel), NativeProcessManager
├── feature/               # Modular UI & ViewModels (home, servers, mhr, dns, scanner, stats, settings)
├── core-go/               # Go sidecar cores (singbox-lantern, xray-scanner)
├── scripts/               # Core asset fetchers & cross-compile scripts (Android NDK & Windows)
└── .github/               # Issue/PR forms, release notes & CI/CD build workflows
```

</details>

---

<a name="build"></a>

## 🛠️ ساخت از سورس / Build from Source

<details>
<summary><strong>پیش‌نیازها و دستورات بیلد و تست / Prerequisites, Build &amp; Test Commands</strong></summary>

* **JDK 17** · **Android SDK (API 35)** + NDK (for native Android binaries) · **Go 1.22+** (optional for `core-go`)

```bash
# Run JVM shared & desktop unit tests
./gradlew :core:model:test :core:shared:test :desktop:test

# Run Android module unit tests & compile debug APK
./gradlew :core:network:testDebugUnitTest :core:vpn:testDebugUnitTest :app:compileDebugKotlin
```

```powershell
# Windows: fetch native core executables & run desktop tests
powershell -ExecutionPolicy Bypass -File scripts/fetch-windows-cores.ps1
.\gradlew.bat :desktop:test :desktop:packageReleaseExe
```

مشارکت در کدنویسی آزاد است! پیش از ارسال Pull Request لطفاً [CONTRIBUTING.md](CONTRIBUTING.md) و [SECURITY.md](SECURITY.md) را مطالعه کنید.

</details>

---

<a name="donate"></a>

## 💛 حمایت مالی / Support & Donate

توسعه، نگهداری سرورهای تست و زیرساخت آینه‌ها کاملاً رایگان و متن‌باز انجام می‌شود. در صورت تمایل می‌توانید از طریق شبکه‌های زیر از پروژه حمایت کنید *(هنگام ارسال حتماً شبکه انتخابی را دقیقاً مطابق جدول وارد کنید)*:

| ارز / Asset | شبکه / Network | آدرس کیف‌پول / Wallet Address | نکته / Note |
| :--- | :--- | :--- | :--- |
| **Tether (`USDT`)** | **`BNB Smart Chain (BEP-20)`** | `0x7e694537a9C4dD8BBC96595b565d01F0bB09dCc5` | کمترین کارمزد (~۵ سنت) / Lowest fee |
| **Tether (`USDT`) / `TRX`** | **`TRON (TRC-20)`** | `TCuD7E935AWL88gT1yq2J4mYWZF68B4dBr` | پشتیبانی در تمام صرافی‌های ایرانی و جهانی |
| **Monero (`XMR`)** | **`Monero Mainnet`** *(Subaddress)* | `86zNpdtxmsRDooZYp9DzANWUuQp3bYwY333fCVn5WXqMRH9xxCD7pfUaWsd9DBfu7uLLSn85RBZu6d8uGE3Fo6tEHcMXYUK` | کاملاً خصوصی و ضدردیابی / Private & untraceable |

---

## 📄 مجوز و جامعه کاربری / License & Community

* منتشرشده تحت مجوز [**GNU General Public License v3.0 (GPL-3.0)**](LICENSE) — مشاهده لیست کامپوننت‌های متن‌باز: [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md).
* ⚠️ استفاده مسئولانه و مطابق با قوانین محلی بر عهده کاربر است.

<div align="center">

📢 **کانال رسمی تلگرام / Official Telegram Channel:** [**`t.me/otaqe_pni`**](https://t.me/otaqe_pni)

اگر این پروژه برای شما مفید بود، با ثبت ستاره (⭐️ Star) در گیتهاب از توسعه آن حمایت کنید!

</div>
