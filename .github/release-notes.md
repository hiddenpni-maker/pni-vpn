## 🚀 نسخه 2.9.22 (۲.۹.۲۲) — قفل امنیتی Localhost با رمز تصادفی هر نشست + هسته pnifox-core v0.6.1

### 🔒 امنیت و معماری
- **احراز هویت تصادفی ۱۲۸ بیتی در هر نشست (RFC 1929):** هنگام اتصال روی اندروید، یک نام کاربری و رمز تصادفی جدید با `SecureRandom` تولید شده و **فقط از طریق متغیر محیطی (`env`)** (هرگز از طریق `argv`) به `pnifox-core` داده می‌شود؛ زنجیره `hev-socks5-tunnel` ← `TcpOnlySocks5Sanitizer` ← `pnifox-core` (`10820`) با مقایسه زمان‌ثابت (`crypto/subtle` / `MessageDigest.isEqual`) محافظت شده و در قطع اتصال پاک می‌شود.
- **هسته `pnifox-core v0.6.1` (Go 1.24 صفر-وابستگی):** شامل ماشین‌حالت Readiness (`STARTING/READY/DEGRADED`)، رأی سه‌حالته (`PASS`/`BLOCKED`/`INCONCLUSIVE`)، کلید کش `/24`، پروب Lazy بدون پروب خودکار برای `finance_strict`، اندپوینت کنترل محلی احرازهویت‌شده (`/status` و `/override` با TTL)، و دستورهای مستقل `check` و `why`.

---

### English Summary (v2.9.22)
- **Per-Session 128-bit Localhost SOCKS5 Auth (RFC 1929):** Generates fresh `SecureRandom` credentials per VPN session on Android, passes them exclusively via process environment (`PNIFOX_SOCKS_USER` / `PNIFOX_SOCKS_PASS`, never `argv`), and secures the full `hev-socks5-tunnel -> TcpOnlySocks5Sanitizer -> pnifox-core` chain with constant-time verification.
- **Bundles `pnifox-core v0.6.1` (zero-dep Go 1.24):** Adds exit readiness state machine, 3-state verdicts, `/24` cache keying, Lazy probing (zero probing for `finance_strict`), Bearer-authenticated `/status` & `/override` control API, and calibrated `check`/`why` CLI commands.
