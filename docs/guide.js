(() => {
  const APPS = {
  "pnifox": {
    "modules": [
      {
        "id": "aether",
        "pillFa": "۱. هاب AETHER",
        "pillEn": "1. AETHER Hub",
        "tag": "5 PROTOCOLS • 6 PSIPHON CHAINS • TOR • NOIZE • ECH",
        "accent": "#ff6a1a",
        "accent2": "#10b981",
        "titleFa": "هاب رفع فیلتر AETHER (۵ پروتکل + سایفون + Tor + تنظیمات ضدDPI)",
        "titleEn": "AETHER Unblock Hub (5 Protocols + Psiphon + Tor + Anti-DPI)",
        "bestForFa": "اتصال رایگان و هوشمند بدون نیاز به خرید سرور، با ده‌ها حالت تخصصی برای هر اپراتور",
        "bestForEn": "Free zero-server smart connection with granular protocols for every ISP",
        "descFa": "AETHER فقط یک دکمه ساده نیست؛ یک موتور چندپروتکله است که ۵ روش تونل‌سازی (MASQUE، WireGuard، WG روی MASQUE، دو لایه MASQUE و WARP-in-WARP)، ۶ حالت زنجیره‌سازی سایفون (حتی با فرانتینگ Akamai و Cloudflare)، پل‌های Tor و ابزارهای پیشرفته ضدDPI (Noize، Fragment، ECH و تغییر اثرانگشت TLS) را یک‌جا دارد.",
        "descEn": "AETHER unites 5 tunnel protocols (MASQUE, WireGuard, WG-over-MASQUE, MASQUE-in-MASQUE, WARP-in-WARP), 6 Psiphon chain/CDN fronting modes, Tor obfs4 bridges, and advanced anti-DPI controls (Noize, Fragment, ECH, TLS Fingerprints).",
        "whenFa": "چه زمانی استفاده کنم؟ هر وقت سرور شخصی ندارید یا می‌خواهید روی نت همراه و خانگی با یک کلیک (یا با تنظیم دقیق پروتکل) وصل شوید.",
        "whenEn": "When to use: Anytime you want free, resilient connectivity without renting a VPS.",
        "meters": [
          {
            "fa": "سرعت و پایداری",
            "en": "Speed & Stability",
            "val": 88
          },
          {
            "fa": "تنوع حالت‌های ضدسانسور",
            "en": "Anti-Censorship Variety",
            "val": 98
          },
          {
            "fa": "مناسب گیمینگ",
            "en": "Gaming Suitability",
            "val": 68
          },
          {
            "fa": "سادگی شروع سریع",
            "en": "Quick-Start Ease",
            "val": 96
          }
        ],
        "submodes": [
          {
            "nameFa": "MASQUE (HTTP/2 یا HTTP/3)",
            "nameEn": "MASQUE (H2 / H3)",
            "tag": "پیشنهادی",
            "descFa": "سریع‌ترین تونل HTTPS روی پورت ۴۴۳. می‌توانید بین HTTP/2 (روی TCP، مقاوم‌تر در برابر بستن UDP) و HTTP/3 (روی QUIC، سریع‌تر) انتخاب کنید.",
            "descEn": "Fast HTTPS tunnel on port 443. Toggle between HTTP/2 (TCP, immune to UDP throttling) and HTTP/3 (QUIC, faster).",
            "whenFa": "اولین انتخاب روی همراه اول، ایرانسل و وای‌فای.",
            "whenEn": "Default first choice on mobile & Wi-Fi."
          },
          {
            "nameFa": "WG over MASQUE (--gool)",
            "nameEn": "WG over MASQUE",
            "tag": "پرتقاضا",
            "descFa": "وایرگارد را داخل تونل MASQUE می‌پیچد تا هم سرعت وایرگارد را بگیرید و هم از فیلترینگ UDP عبور کنید.",
            "descEn": "Wraps WireGuard inside MASQUE so UDP filters cannot detect or throttle WireGuard.",
            "whenFa": "وقتی WireGuard مستقیم یا MASQUE ساده کند می‌شود.",
            "whenEn": "Use when plain WireGuard or MASQUE is throttled."
          },
          {
            "nameFa": "MASQUE-in-MASQUE و WARP-in-WARP",
            "nameEn": "Dual-Hop (--mim / --gool-classic)",
            "tag": "دولایه",
            "descFa": "دو لایه تونل تو در تو ایجاد می‌کند تا IP خروجی شما عوض شود و ردیابی یا محدودیت IP تک‌لایه دور زده شود.",
            "descEn": "Nested dual-hop tunnels that rotate your exit IP and bypass single-hop IP restrictions.",
            "whenFa": "وقتی سایت‌ها به IP معمولی WARP گیر می‌دهند.",
            "whenEn": "When websites block standard WARP exit IPs."
          },
          {
            "nameFa": "زنجیره‌سازی سایفون (۶ حالت + ۸ CDN)",
            "nameEn": "Psiphon Chains (6 Modes)",
            "tag": "Psiphon + CDN",
            "descFa": "شامل: WARP→سایفون، WARP→فرانتینگ CDN، سایفون مستقل، فرانتینگ Akamai/Cloudflare/Fastly/Bunny/Vercel، سایفون مستقیم و حالت معکوس (سایفون←WARP) + انتخاب کشور خروجی.",
            "descEn": "Includes WARP→Psiphon, WARP→CDN Fronting, Standalone, Akamai/Cloudflare/Fastly/Vercel CDN Fronting, Direct, and Reverse Psiphon→WARP + exit country picker.",
            "whenFa": "وقتی می‌خواهید کشور خاصی انتخاب کنید یا روی خطوط سخت فقط CDN باز است.",
            "whenEn": "When you need a specific country or CDN fronting."
          },
          {
            "nameFa": "پروفایل نویز (Noize) و اثرانگشت TLS",
            "nameEn": "Noize & TLS Fingerprint",
            "tag": "ضدDPI",
            "descFa": "Noize (حالت‌های Off، Light، Firewall، Balanced، GFW، Aggressive) بسته‌های گمراه‌کننده می‌فرستد. TLS Fingerprint اتصال شما را شبیه Chrome، Firefox، Safari یا iOS می‌کند.",
            "descEn": "Noize profiles (Light/Firewall/Balanced/GFW/Aggressive) confuse DPI; TLS Fingerprint mimics Chrome, Firefox, Safari, iOS, or Android.",
            "whenFa": "اگر اتصال بعد از چند ثانیه قطع می‌شود، Noize را روی Firewall یا GFW بگذارید.",
            "whenEn": "If connections drop after seconds, try Firewall or GFW profile."
          },
          {
            "nameFa": "Fragment، ECH، QUIC v2 و Scan Mode",
            "nameEn": "Fragment, ECH & Scan Mode",
            "tag": "پیشرفته",
            "descFa": "Fragment بسته TLS را خرد می‌کند (مثلاً ۸-۱۶ بایت)؛ ECH نام سایت را رمزنگاری می‌کند؛ و Scan Mode (از Turbo سریع تا Ironclad عمیق) بهترین IP تمیز را پیدا می‌کند.",
            "descEn": "Fragment splits TLS handshakes; ECH encrypts SNI; Scan Mode (Turbo to Ironclad) controls endpoint discovery depth.",
            "whenFa": "وقتی اپراتور SNI را می‌بندد یا به دنبال پایدارترین IP هستید.",
            "whenEn": "Use when ISP blocks SNI or drops endpoints."
          },
          {
            "nameFa": "شبکه Tor (با پل‌های obfs4)",
            "nameEn": "Tor + obfs4 Bridges",
            "tag": "ناشناس",
            "descFa": "اتصال امن از طریق شبکه Tor همراه با گزینه «استفاده فوری از پل‌ها» و امکان وارد کردن پل اختصاصی obfs4.",
            "descEn": "Routes traffic through Tor with Use Bridges Immediately and custom obfs4 bridge lines.",
            "whenFa": "برای حداکثر ناشناس بودن یا زمانی که سایر مسیرها بسته شده‌اند.",
            "whenEn": "For maximum anonymity or fallback resilience."
          }
        ],
        "prosFa": [
          "کاملاً رایگان و بدون نیاز به سرور شخصی",
          "۵ پروتکل + ۶ حالت سایفون + Tor در یک تب",
          "تنظیمات کامل ضدDPI (Noize، Fragment، ECH، Fingerprint)",
          "بایپس خودکار سایت‌های ایرانی و بانکی"
        ],
        "prosEn": [
          "100% free with zero VPS needed",
          "5 protocols + 6 Psiphon chains + Tor in one tab",
          "Full anti-DPI suite (Noize, Fragment, ECH, Fingerprint)",
          "Automatic Iran & banking bypass"
        ],
        "consFa": [
          "در ساعات شلوغی ممکن است از سرور اختصاصی VLESS کندتر باشد",
          "تغییر هم‌زمان چند تنظیم پیشرفته بدون تست ممکن است سرعت را کم کند"
        ],
        "consEn": [
          "Peak-hour speeds can trail a dedicated private VLESS server",
          "Enabling too many heavy anti-DPI flags at once can add overhead"
        ],
        "stepsFa": [
          "وارد تب AETHER شوید و پروتکل را روی MASQUE (با HTTP/2) بگذارید.",
          "دکمه اتصال را بزنید؛ اسکنر Turbo خودش بهترین IP را پیدا و وصل می‌کند.",
          "اگر وصل نشد یا کند بود، پروتکل را به WG over MASQUE تغییر دهید یا Psiphon (حالت WARP→سایفون یا فرانتینگ CDN) را روشن کنید.",
          "در تنظیمات پیشرفته می‌توانید Noize را روی Firewall/GFW بگذارید یا Fragment را فعال کنید."
        ],
        "stepsEn": [
          "Open the AETHER tab and start with MASQUE (HTTP/2).",
          "Tap Connect—Turbo scanner finds a clean endpoint automatically.",
          "If blocked or slow, switch to WG over MASQUE or enable Psiphon (WARP→Psiphon or CDN Fronting).",
          "In Advanced AETHER settings, try Noize=Firewall/GFW or toggle Fragment."
        ],
        "tipFa": "نکته طلایی: همیشه از ساده‌ترین حالت (MASQUE + HTTP/2) شروع کنید؛ اگر روی نت شما اختلال بود مرحله‌به‌مرحله سراغ WG over MASQUE، فرانتینگ CDN سایفون و Noize=GFW بروید.",
        "tipEn": "Pro Tip: Always start simple (MASQUE + HTTP/2) and step up to WG over MASQUE, Psiphon CDN Fronting, or Noize=GFW only if your ISP throttles.",
        "nodesFa": [
          "دستگاه شما",
          "Noize / Fragment / TLS",
          "MASQUE / WG / Psiphon",
          "اینترنت آزاد"
        ],
        "nodesEn": [
          "Your Device",
          "Noize / Fragment / TLS",
          "MASQUE / WG / Psiphon",
          "Open Internet"
        ],
        "flowLabel": "Multi-Protocol AETHER + Anti-DPI"
      },
      {
        "id": "firefox",
        "pillFa": "۲. Firefox VPN",
        "pillEn": "2. Firefox VPN",
        "tag": "FASTLY EDGE • 50GB/MO • H3/H2/H1 • IRANCELL BRIDGE",
        "accent": "#fb923c",
        "accent2": "#a855f7",
        "titleFa": "Firefox VPN (موزیلا + Fastly با تمام حالت‌ها و پل ایرانسل)",
        "titleEn": "Firefox VPN (Mozilla + Fastly Modes & Auto Bridge)",
        "bestForFa": "۵۰ گیگ رایگان ماهانه با IP فوق‌العاده تمیز (بدون کپچا) و قابلیت پل خودکار برای خطوط محدود",
        "bestForEn": "50 GB/mo free clean Fastly IPs + auto Aether bridge for restricted ISPs",
        "descFa": "این بخش شما را مستقیم به زیرساخت رسمی پروکسی موزیلا روی شبکه Fastly وصل می‌کند. هر اکانت رایگان ۵۰ گیگابایت ترافیک ماهانه دارد (و طبق پروموشن موزیلا تا ۳۱ ژانویه ۲۰۲۷ موقتاً نامحدود است!). تمام مراحل ورود، انتخاب کشور، چرخش چنداکانته، تغییر پروتکل و پل ایرانسل داخل خود pnifox انجام می‌شود.",
        "descEn": "Connects directly to Mozilla's official Fastly proxy edge. Each free account includes 50 GB/month (promo unlimited until Jan 31, 2027), with built-in login, country pinging, multi-account rotation, protocol switching, and an automatic Aether bridge for restricted lines.",
        "whenFa": "چه زمانی استفاده کنم؟ وقتی برای کارهای روزمره، هوش مصنوعی (ChatGPT/Gemini)، ترید یا وب‌گردی به IP خیلی تمیز و پرسرعت رایگان نیاز دارید.",
        "whenEn": "When to use: When you want ultra-clean, low-captcha IPs for daily browsing, AI tools, and work.",
        "meters": [
          {
            "fa": "سرعت و تمیزی IP",
            "en": "Speed & Clean IP",
            "val": 94
          },
          {
            "fa": "مقاومت (با پل Aether)",
            "en": "Resilience (w/ Bridge)",
            "val": 88
          },
          {
            "fa": "مناسب گیمینگ",
            "en": "Gaming Suitability",
            "val": 60
          },
          {
            "fa": "سادگی استفاده",
            "en": "Ease of Use",
            "val": 86
          }
        ],
        "submodes": [
          {
            "nameFa": "ورود مستقیم vs پنل مرورگر جایگزین",
            "nameEn": "In-App vs Browser Fallback Login",
            "tag": "ورود",
            "descFa": "ایمیل و رمز حساب رایگان موزیلا را مستقیم داخل اپ می‌زنید. اگر سیستم ضدربات Fastly کپچا نشان داد، دکمه «ورود جایگزین از طریق پنل مرورگر» مشکل را حل می‌کند.",
            "descEn": "Sign in right inside pnifox. If Fastly's bot check triggers a captcha, tap 'Fallback: Sign In via Local Browser Panel'.",
            "whenFa": "فقط یک‌بار برای هر اکانت انجام می‌شود.",
            "whenEn": "Only needed once per Mozilla account."
          },
          {
            "nameFa": "مدیریت چنداکانته و چرخش خودکار",
            "nameEn": "Multi-Account Rotation",
            "tag": "۵۰ گیگ × N",
            "descFa": "می‌توانید چند اکانت رایگان موزیلا اضافه کنید تا حجم مصرفی هرکدام نمایش داده شود و هنگام پر شدن سهمیه، خودکار روی اکانت بعدی برود.",
            "descEn": "Add multiple free Mozilla accounts; pnifox tracks quota and rotates automatically.",
            "whenFa": "برای استفاده سنگین ماهانه بدون قطعی.",
            "whenEn": "For heavy monthly usage without interruption."
          },
          {
            "nameFa": "۳ پروتکل انتقال (HTTP/3، HTTP/2، HTTP/1.1)",
            "nameEn": "Transport: H3 / H2 / H1",
            "tag": "پروتکل",
            "descFa": "HTTP/3 (QUIC) سریع‌ترین است، HTTP/2 (TCP) برای خطوطی که UDP را محدود می‌کنند پایدارتر است، و HTTP/1.1 گزینه سازگار برای شبکه‌های خیلی سخت است.",
            "descEn": "HTTP/3 (QUIC) is fastest, HTTP/2 (TCP) avoids UDP throttling, and HTTP/1.1 is the fallback for strict proxies.",
            "whenFa": "اگر روی H3 پینگ نداد، سریع روی HTTP/2 بگذارید.",
            "whenEn": "Switch to HTTP/2 if UDP/H3 is throttled."
          },
          {
            "nameFa": "حالت ایرانسل و خطوط محدود (پل خودکار Aether)",
            "nameEn": "Irancell / Restricted Auto-Bridge",
            "tag": "حیاتی",
            "descFa": "اگر بعد از تست پینگ کشورها هیچ کشوری مستقیم جواب نداد، این کلید را روشن کنید تا ترافیک فایرفاکس از داخل پل Aether عبور کند و باز شود!",
            "descEn": "If country pings time out directly on Irancell or restricted ISPs, toggle this on to bridge Firefox VPN cleanly through Aether.",
            "whenFa": "وقتی روی ایرانسل یا نت محدود کشورها مستقیم وصل نمی‌شوند.",
            "whenEn": "Enable whenever direct country ping fails."
          },
          {
            "nameFa": "آی‌پی تمیز Fastly (Edge IP / CIDR)",
            "nameEn": "Clean Fastly Edge IP",
            "tag": "اختیاری",
            "descFa": "در حالت عادی خالی بگذارید؛ اگر IP تمیز اختصاصی Fastly دارید می‌توانید اینجا وارد کنید تا جایگزین IP پیش‌فرض شود و سرعت بیشتر شود.",
            "descEn": "Leave blank normally; enter a clean Fastly IP/CIDR to override default endpoints for extra speed.",
            "whenFa": "برای کاربران حرفه‌ای که IP تمیز Fastly اسکن می‌کنند.",
            "whenEn": "Optional boost if you have a clean Fastly IP."
          },
          {
            "nameFa": "تست پینگ زنده و انتخاب کشور",
            "nameEn": "Live Country Ping & Picker",
            "tag": "لوکیشن",
            "descFa": "همه کشورهای پشتیبانی‌شده را همزمان پینگ می‌گیرد تا سریع‌ترین لوکیشن روی خط خودتان را انتخاب کنید.",
            "descEn": "Pings all available exit countries simultaneously so you can pick the fastest location.",
            "whenFa": "قبل از اتصال اول برای پیدا کردن کم‌پینگ‌ترین کشور.",
            "whenEn": "Run once to pick the fastest country."
          }
        ],
        "prosFa": [
          "۵۰ گیگ رایگان ماهانه به ازای هر اکانت (و پروموشن نامحدود موقت)",
          "IP بسیار تمیز شبکه Fastly بدون کپچاهای آزاردهنده",
          "دارای پل خودکار Aether برای باز شدن روی ایرانسل و خطوط محدود",
          "انتخاب کشور دلخواه و پشتیبانی از HTTP/3 و HTTP/2"
        ],
        "prosEn": [
          "50 GB/mo free per account (promo unlimited until Jan 2027)",
          "Ultra-clean Fastly edge IPs with rare captchas",
          "Built-in Aether auto-bridge for Irancell & restricted ISPs",
          "Country picker + HTTP/3, HTTP/2, HTTP/1.1 support"
        ],
        "consFa": [
          "نیازمند ساخت یا ورود با اکانت رایگان موزیلا (ایمیل ساده)",
          "برای بازی‌های آنلاین UDP محور گزینه اول نیست (برای بازی از بخش گیمینگ استفاده کنید)"
        ],
        "consEn": [
          "Requires a free Mozilla account sign-in",
          "Designed for HTTP/TCP speed rather than UDP online gaming"
        ],
        "stepsFa": [
          "وارد تب Firefox VPN شوید و با ایمیل/رمز حساب رایگان موزیلا وارد شوید (اگر کپچا داد از ورود جایگزین مرورگر استفاده کنید).",
          "روی تست پینگ کشورها بزنید؛ اگر کشوری مستقیم جواب نداد، کلید «حالت ایرانسل (پل خودکار Aether)» را روشن کنید.",
          "در بخش تنظیمات پروتکل، HTTP/2 (یا HTTP/3) و کشور دلخواهتان را انتخاب کنید.",
          "دکمه اتصال را بزنید و از اینترنت تمیز و پرسرعت لذت ببرید."
        ],
        "stepsEn": [
          "Open Firefox VPN and sign in with your free Mozilla account (use Browser Fallback if bot check appears).",
          "Ping countries; if none reply directly, toggle 'Irancell & Restricted ISP Mode (Auto Aether Bridge)'.",
          "Pick HTTP/2 or HTTP/3 and your preferred country.",
          "Tap Connect and enjoy clean Fastly bandwidth."
        ],
        "tipFa": "نکته طلایی: روی خط ایرانسل حتماً «حالت ایرانسل (پل خودکار Aether)» + پروتکل «HTTP/2» را امتحان کنید؛ ترکیب فوق‌العاده پایداری می‌سازد!",
        "tipEn": "Pro Tip: On Irancell or strict mobile networks, combining 'Auto Aether Bridge' with 'HTTP/2' delivers rock-solid stability!",
        "nodesFa": [
          "حساب موزیلا (چنداکانته)",
          "پل Aether / Fastly IP",
          "Fastly H2/H3 Edge",
          "اینترنت تمیز بدون کپچا"
        ],
        "nodesEn": [
          "Mozilla Multi-Account",
          "Aether Bridge / Edge IP",
          "Fastly H2/H3 Edge",
          "Clean Low-Captcha Web"
        ],
        "flowLabel": "50GB/mo Fastly • Auto Aether Bridge"
      },
      {
        "id": "gaming",
        "pillFa": "۳. بهینه‌ساز گیمینگ",
        "pillEn": "3. Gaming Optimizer",
        "tag": "4 MODES • DNS SPY • REAL TLS PING • PS5/XBOX",
        "accent": "#10b981",
        "accent2": "#38bdf8",
        "titleFa": "بهینه‌ساز گیمینگ (۴ روش تخصصی + DNS Spy + پینگ واقعی + کنسول)",
        "titleEn": "Gaming Optimizer (4 Modes + DNS Spy + Real Ping + Consoles)",
        "bestForFa": "رفع تحریم بازی‌های آنلاین (ولورانت، وارزون، EA، سوپرسل، فورتنایت) با کمترین پینگ واقعی",
        "bestForEn": "Unlocking sanctioned games (Valorant, CoD, EA, Fortnite) at original ISP ping",
        "descFa": "بهینه‌ساز گیمینگ pnifox چهار روش از سبک‌ترین (۰ میلی‌ثانیه اضافه پینگ) تا قوی‌ترین (تونل کامل UDP) را کنار اسکنر DNS Spy، تست پینگ واقعی ۱x (با جیتر و Packet Loss) و راهنمای اشتراک با PS5/Xbox در اختیار شما می‌گذارد.",
        "descEn": "Gaming Optimizer gives you 4 escalating methods—from 0ms Anti-Sanction DNS and Local DPI Desync up to full UDP WARP or private gaming servers—plus DNS Spy, real 1x RTT/jitter/loss probes, and PS5/Xbox sharing.",
        "whenFa": "چه زمانی استفاده کنم؟ وقتی بازی ارور تحریم/لاگین می‌دهد، پکت‌لاس دارید، یا می‌خواهید بدون افزایش پینگ بازی کنید.",
        "whenEn": "When to use: When a game blocks login/matchmaking or you want the lowest possible ping.",
        "meters": [
          {
            "fa": "حفظ پینگ پایین",
            "en": "Low Ping Preservation",
            "val": 99
          },
          {
            "fa": "رفع تحریم بازی‌ها",
            "en": "Game Sanction Unlock",
            "val": 97
          },
          {
            "fa": "تست پینگ و جیتر واقعی",
            "en": "Real RTT & Jitter",
            "val": 98
          },
          {
            "fa": "سازگاری با کنسول",
            "en": "PS5/Xbox Support",
            "val": 92
          }
        ],
        "submodes": [
          {
            "nameFa": "۱. DNS گیمینگ ضدتحریم (0ms اضافه پینگ)",
            "nameEn": "1. Anti-Sanction DNS (0ms)",
            "tag": "اولین تست",
            "descFa": "با DNSهای ضدتحریم (Electro، Radar، 403، Shecan، Begzar، DoQ) فقط تحریم لاگین و سرور بازی را باز می‌کند و هیچ پروکسی روی بسته‌های بازی نمی‌اندازد.",
            "descEn": "Uses Electro/Radar/403/Shecan/Begzar DNS to unlock games with zero proxying overhead.",
            "whenFa": "اولین گزینه برای Valorant، Warzone، EA و Supercell.",
            "whenEn": "Always try this first for 0ms extra ping."
          },
          {
            "nameFa": "۲. دورزدن محلی DPI (بدون سرور، پینگ اصلی)",
            "nameEn": "2. Local DPI Desync",
            "tag": "ضدDPI محلی",
            "descFa": "بسته TLS ClientHello را روی خود دستگاه خرد می‌کند (قابل تنظیم در desyncChunkLen و fakeSniHost) بدون عبور از سرور خارجی!",
            "descEn": "Splits TLS ClientHello locally on-device (configurable chunk length & fake SNI) with zero remote server hop.",
            "whenFa": "وقتی اپراتور اتصال TLS بازی یا استور را وسط راه قطع می‌کند.",
            "whenEn": "When ISP drops game/store TLS handshakes."
          },
          {
            "nameFa": "۳. تونل گیمینگ WARP (UDP / QUIC v2)",
            "nameEn": "3. AETHER Gaming UDP",
            "tag": "تونل کامل UDP",
            "descFa": "کل ترافیک UDP بازی را از کم‌جیترترین IP کلودفلر با تنظیم MTU (پیش‌فرض ۱۳۸۰) و سوییچ خودکار ۱۵ ثانیه‌ای H3→H2 عبور می‌دهد.",
            "descEn": "Full UDP tunneling over low-jitter Cloudflare endpoints with MTU 1380 tuning and 15s H3→H2 failover.",
            "whenFa": "وقتی پورت بازی، لابی یا ویس‌چت کاملاً فیلتر است.",
            "whenEn": "When game UDP ports or voice chat are fully blocked."
          },
          {
            "nameFa": "۴. سرور گیمینگ اختصاصی",
            "nameEn": "4. Low-Ping Personal Server",
            "tag": "WG / Hy2 / TUIC",
            "descFa": "کم‌پینگ‌ترین سرور شخصی واردشده در تب سرورها (مخصوصاً WireGuard، Hysteria2، TUIC v5 یا VLESS) را بهینه برای بازی وصل می‌کند.",
            "descEn": "Routes games through your lowest-latency personal WireGuard, Hysteria2, TUIC v5, or VLESS node.",
            "whenFa": "اگر سرور اختصاصی نزدیک (مثل امارات/ترکیه/آلمان) دارید.",
            "whenEn": "When you own a nearby low-ping private VPS."
          },
          {
            "nameFa": "اسکنر DNS Spy (تفاوت رنگ سبز و زرد!)",
            "nameEn": "DNS Spy (Green vs Amber)",
            "tag": "مهم",
            "descFa": "سبز (بازگشایی تحریم ✓ مثل Electro/Radar/Shecan) تحریم بازی را باز می‌کند. زرد (سالم جهانی مثل 1.1.1.1 یا 8.8.8.8) فقط پینگ خام دارد و تحریم بازی (مثل Battle.net) را باز نمی‌کند!",
            "descEn": "Green ('Sanction Unlock ✓') actually unblocks games. Amber ('Healthy Global' like 1.1.1.1) only shows raw ping and does NOT bypass game sanctions!",
            "whenFa": "همیشه قبل از اتصال، یک بار DNS Spy بزنید و گزینه سبز انتخاب کنید.",
            "whenEn": "Always run DNS Spy first and pick a Green entry."
          },
          {
            "nameFa": "بایپس گیم داخلی + تست واقعی بازی‌ها + PS5/Xbox",
            "nameEn": "Iran Game Bypass & Consoles",
            "tag": "ابزارها",
            "descFa": "سرورهای گیم داخل ایران را مستقیم رد می‌کند؛ پینگ ۱x، جیتر (±ms) و Packet Loss واقعی را می‌سنجد؛ و تنظیمات آماده برای اشتراک به PS5 و Xbox دارد.",
            "descEn": "Bypasses Iranian game servers, measures true 1x RTT/jitter/packet loss, and includes PS5/Xbox setup.",
            "whenFa": "تیک بایپس گیم داخلی را همیشه روشن نگه دارید.",
            "whenEn": "Keep Iran Game Bypass on for local servers."
          }
        ],
        "prosFa": [
          "۰ میلی‌ثانیه اضافه پینگ در حالت‌های DNS ضدتحریم و DPI محلی",
          "تشخیص واقعی پینگ ۱x، جیتر و Packet Loss (نه پینگ فیک!)",
          "سوییچ خودکار H3→H2 در WARP Gaming هنگام اختلال UDP",
          "آموزش و اشتراک مستقیم برای کنسول‌های PS5 و Xbox"
        ],
        "prosEn": [
          "0ms overhead in Anti-Sanction DNS & Local DPI Desync",
          "Real 1x RTT, jitter & packet loss verification",
          "Auto H3→H2 failover in WARP Gaming",
          "Direct PS5 & Xbox console sharing support"
        ],
        "consFa": [
          "حالت DNS ضدتحریم سایت‌های فیلترشده معمولی را باز نمی‌کند (فقط ضدتحریم است)",
          "در ویندوز و لینوکس برای پوشش کامل بازی‌ها، حالت TUN (Admin / sudo -E) لازم است"
        ],
        "consEn": [
          "Anti-Sanction DNS unlocks sanctions, not full DPI-blocked websites",
          "Desktop games require WinTUN / Linux TUN mode"
        ],
        "stepsFa": [
          "در دسکتاپ حالت اتصال را روی TUN بگذارید و وارد تب «بهینه‌ساز گیمینگ» شوید.",
          "ابتدا «اسکن DNS Spy» بزنید و یک DNS سبز (بازگشایی تحریم ✓) انتخاب کنید.",
          "روش را ابتدا روی «DNS ضدتحریم» بگذارید و دکمه اتصال بالای صفحه را بزنید؛ اگر بازی باز نشد، به ترتیب «دورزدن محلی DPI» و سپس «تونل گیمینگ WARP» را انتخاب کنید.",
          "دکمه «تست بازی‌ها و سرورها» را بزنید تا پینگ واقعی و Packet Loss را ببینید و وارد بازی شوید."
        ],
        "stepsEn": [
          "Enable TUN mode on desktop and open Gaming Optimizer.",
          "Run DNS Spy and choose a Green (Sanction Unlock ✓) resolver.",
          "Start with Anti-Sanction DNS and connect; escalate to Local DPI Desync or WARP UDP only if needed.",
          "Run 'Test Games & Regions' to verify real RTT and Packet Loss."
        ],
        "tipFa": "نکته طلایی: اگر روی 1.1.1.1 بازی ارور تحریم می‌دهد عجیب نیست! حتماً از لیست سبزهای DNS Spy (مثل Electro، Radar یا 403) استفاده کنید.",
        "tipEn": "Pro Tip: Global resolvers like 1.1.1.1 won't unlock Battle.net or EA—always pick a Green resolver from DNS Spy.",
        "nodesFa": [
          "بازی / PS5 / Xbox",
          "DNS Spy / SNI Desync",
          "TUN + MTU 1380",
          "سرور بازی (پینگ اصلی)"
        ],
        "nodesEn": [
          "Game / PS5 / Xbox",
          "DNS Spy / SNI Desync",
          "TUN + MTU 1380",
          "Game Server (Low Ping)"
        ],
        "flowLabel": "0ms Anti-Sanction • Real 1x RTT"
      },
      {
        "id": "personal",
        "pillFa": "۴. سرور شخصی و ساب",
        "pillEn": "4. Personal & Subs",
        "tag": "XRAY-CORE • SING-BOX • REALITY • HY2 • WG • SSH",
        "accent": "#f59e0b",
        "accent2": "#ff6a1a",
        "titleFa": "سرورهای شخصی و سابسکریپشن (Xray-core و Sing-box)",
        "titleEn": "Personal Servers & Subscriptions (Xray & Sing-box)",
        "bestForFa": "حداکثر سرعت دانلود، استریم 4K و اتصال کاملاً اختصاصی با لینک‌های خودتان",
        "bestForEn": "Maximum download speed, 4K streaming & dedicated private nodes",
        "descFa": "اگر کانفیگ شخصی یا لینک سابسکریپشن دارید، pnifox هر دو هسته Xray-core و Sing-box را به‌صورت بومی اجرا می‌کند و تمام پروتکل‌های مدرن را بدون نیاز به اپ جداگانه پوشش می‌دهد.",
        "descEn": "Import any config URI or subscription URL—pnifox runs native Xray-core and Sing-box side by side for all modern protocols.",
        "whenFa": "چه زمانی استفاده کنم؟ وقتی سرور یا سابسکریپشن شخصی دارید و بالاترین سرعت و پایداری ممکن را می‌خواهید.",
        "whenEn": "When to use: Whenever you have a private server or subscription and want full line-rate bandwidth.",
        "meters": [
          {
            "fa": "حداکثر سرعت واقعی",
            "en": "Peak Throughput",
            "val": 99
          },
          {
            "fa": "مقاومت در فیلترینگ",
            "en": "Anti-DPI Strength",
            "val": 96
          },
          {
            "fa": "مناسب گیمینگ",
            "en": "Gaming Ready",
            "val": 91
          },
          {
            "fa": "سادگی مدیریت ساب",
            "en": "Subscription UX",
            "val": 88
          }
        ],
        "submodes": [
          {
            "nameFa": "VLESS Reality / VMess / Trojan",
            "nameEn": "VLESS Reality / VMess / Trojan",
            "tag": "Xray-core",
            "descFa": "بهترین پروتکل‌های ضدDPI روی TCP/gRPC/WebSocket با شبیه‌سازی کامل TLS 1.3 سایت‌های واقعی.",
            "descEn": "Top anti-DPI protocols over TCP/gRPC/WS with full TLS 1.3 Reality camouflage.",
            "whenFa": "بهترین انتخاب برای اتصال روزمره پایدار و دانلود سریع.",
            "whenEn": "Best all-round choice for stability & speed."
          },
          {
            "nameFa": "Hysteria2 / TUIC v5 / WireGuard",
            "nameEn": "Hysteria2 / TUIC / WireGuard",
            "tag": "Sing-box",
            "descFa": "پروتکل‌های فوق‌سریع مبتنی بر QUIC/UDP با تاخیر بسیار کم برای استریم و بازی.",
            "descEn": "Ultra-fast QUIC/UDP protocols with minimal handshake latency.",
            "whenFa": "وقتی UDP روی اینترنت شما باز است و حداکثر سرعت می‌خواهید.",
            "whenEn": "When UDP is open and you want peak speed."
          },
          {
            "nameFa": "مدیریت سابسکریپشن و تست پینگ گروهی",
            "nameEn": "Subscriptions & Batch Ping",
            "tag": "هوشمند",
            "descFa": "لینک سابسکریپشن را اضافه کنید تا همه سرورها خودکار آپدیت شوند و با یک کلیک پینگ واقعی همه گرفته و مرتب شود.",
            "descEn": "Add subscription URLs for auto-refreshing server lists and one-tap batch real-delay testing.",
            "whenFa": "برای مدیریت ده‌ها سرور بدون سردرگمی.",
            "whenEn": "Ideal for managing multiple nodes effortlessly."
          },
          {
            "nameFa": "انتقال فوری با QR کد + بایپس ایران",
            "nameEn": "QR Transfer & Iran Bypass",
            "tag": "یکپارچه",
            "descFa": "کانفیگ را با QR بین گوشی و ویندوز/لینوکس جابه‌جا کنید در حالی که سایت‌های .ir و بانکی مستقیم باز می‌مانند.",
            "descEn": "Sync configs across phone and desktop via QR while domestic & banking sites stay direct.",
            "whenFa": "برای هماهنگی سریع بین موبایل و کامپیوتر.",
            "whenEn": "For instant phone-to-desktop sharing."
          }
        ],
        "prosFa": [
          "حداکثر سرعت واقعی خط اینترنت شما",
          "پشتیبانی همزمان از Xray و Sing-box بدون نصب دو برنامه",
          "آپدیت خودکار سابسکریپشن و تست پینگ گروهی",
          "بایپس خودکار سایت‌های ایرانی و بانکی"
        ],
        "prosEn": [
          "Full line-rate bandwidth",
          "Native Xray & Sing-box inside one client",
          "Auto-updating subscriptions & batch ping",
          "Automatic Iran & banking bypass"
        ],
        "consFa": [
          "نیازمند داشتن کانفیگ یا سرور شخصی",
          "سرعت و قطعی به کیفیت سرور ارائه‌دهنده بستگی دارد"
        ],
        "consEn": [
          "Requires your own config or subscription",
          "Speed depends on your server provider"
        ],
        "stepsFa": [
          "لینک کانفیگ یا سابسکریپشن را کپی کنید.",
          "در تب سرورها روی «+ افزودن از کلیپ‌بورد» یا اسکن QR بزنید.",
          "دکمه «تست پینگ همه» را بزنید تا سریع‌ترین سرور سبز شود.",
          "سرور انتخابی را لمس کنید و دکمه اتصال را بزنید."
        ],
        "stepsEn": [
          "Copy your config link or subscription URL.",
          "Tap + Import from Clipboard or Scan QR in Servers.",
          "Run Batch Ping to sort fastest nodes.",
          "Select the green node and press Connect."
        ],
        "tipFa": "نکته طلایی: اگر روی یک پروتکل سرعت افت کرد، از سرورهایی با VLESS Reality (TCP/gRPC) یا Hysteria2 استفاده کنید.",
        "tipEn": "Pro Tip: VLESS Reality and Hysteria2 consistently offer the best resilience and speed.",
        "nodesFa": [
          "کلیپ‌بورد / ساب / QR",
          "Xray / Sing-box",
          "VLESS Reality / Hy2",
          "سرور اختصاصی شما"
        ],
        "nodesEn": [
          "Clipboard / Sub / QR",
          "Xray / Sing-box",
          "VLESS Reality / Hy2",
          "Your Private Server"
        ],
        "flowLabel": "Native Xray & Sing-box Full Speed"
      },
      {
        "id": "dnstt",
        "pillFa": "۵. DNSTT (نت ملی)",
        "pillEn": "5. DNSTT Rescue",
        "tag": "PORT 53 DNS TUNNEL • RESOLVER SCANNER • TELEGRAM PROXY",
        "accent": "#ef4444",
        "accent2": "#f59e0b",
        "titleFa": "تونل DNS (DNSTT) و جعبه نجات در شرایط نت ملی",
        "titleEn": "DNSTT Tunnel & Blackout Rescue Toolkit",
        "bestForFa": "شرایط بحرانی، قطع سراسری اینترنت بین‌الملل و وقتی فقط پورت ۵۳ باز است",
        "bestForEn": "Emergency blackouts when only Port-53 DNS survives",
        "descFa": "وقتی تمام پروتکل‌های عادی بسته می‌شوند، DNSTT ترافیک شما را داخل بسته‌های استاندارد DNS (پورت ۵۳) رمزنگاری و ارسال می‌کند. pnifox اسکنر رزالور ضد‌مسموم‌سازی، حالت چندفرکانسه و مدیر پراکسی تلگرام را هم همراه آن دارد.",
        "descEn": "Encapsulates encrypted traffic inside Port-53 DNS queries during total blackouts, paired with a poisoning-aware resolver scanner, multi-channel striping, and Telegram proxy tools.",
        "whenFa": "چه زمانی استفاده کنم؟ فقط در اختلال خیلی شدید یا نت ملی برای باز کردن تلگرام، پیام‌رسان‌ها و خبرها.",
        "whenEn": "When to use: During extreme blackouts for messaging and text browsing.",
        "meters": [
          {
            "fa": "سرعت (مناسب پیام/متن)",
            "en": "Speed (Text/Chat)",
            "val": 34
          },
          {
            "fa": "بقا در نت ملی",
            "en": "Blackout Survival",
            "val": 99
          },
          {
            "fa": "مناسب گیمینگ",
            "en": "Gaming Suitability",
            "val": 10
          },
          {
            "fa": "آمادگی اضطراری",
            "en": "Rescue Readiness",
            "val": 95
          }
        ],
        "submodes": [
          {
            "nameFa": "اسکنر رزالورهای تمیز (تشخیص مسموم‌سازی)",
            "nameEn": "Clean Resolver Scanner",
            "tag": "گام اول",
            "descFa": "رزالورهای پورت ۵۳ اپراتور شما را تست می‌کند و آن‌هایی که ISP مسموم (Poison) کرده حذف می‌کند.",
            "descEn": "Scans Port-53 resolvers on your ISP and filters out poisoned/hijacked endpoints.",
            "whenFa": "قبل از اتصال DNSTT و حتی قبل از قطعی نت ذخیره کنید.",
            "whenEn": "Scan & save ahead of time for your ISP."
          },
          {
            "nameFa": "تونل چندفرکانسه (Multi-Channel)",
            "nameEn": "Multi-Channel DNSTT",
            "tag": "پایداری",
            "descFa": "ترافیک را همزمان بین چند رزالور سالم پخش می‌کند تا قطعی و کندی کمتر شود.",
            "descEn": "Stripes DNS tunnel traffic across multiple healthy resolvers simultaneously.",
            "whenFa": "وقتی تک‌رزالور سرعت خیلی پایینی دارد.",
            "whenEn": "Enable when a single resolver is too slow."
          },
          {
            "nameFa": "مدیریت و تست پراکسی تلگرام",
            "nameEn": "Telegram Proxy Manager",
            "tag": "تلگرام",
            "descFa": "پینگ واقعی پراکسی‌های MTProto تلگرام را می‌سنجد تا در شرایط اضطراری سریع‌ترین پراکسی آماده باشد.",
            "descEn": "Tests live MTProto Telegram proxies for instant fallback messaging.",
            "whenFa": "وقتی فقط به باز شدن سریع تلگرام نیاز دارید.",
            "whenEn": "Quickest way to keep Telegram alive."
          }
        ],
        "prosFa": [
          "آخرین خط دفاعی روی پورت ۵۳ در نت ملی",
          "تشخیص خودکار رزالورهای مسموم‌شده توسط ISP",
          "پشتیبانی از حالت چندفرکانسه و پراکسی تلگرام"
        ],
        "prosEn": [
          "Works over Port 53 when all else fails",
          "Detects ISP DNS poisoning automatically",
          "Multi-channel mode + Telegram proxy toolkit"
        ],
        "consFa": [
          "سرعت به ذات DNS محدود است (مناسب متن و پیام، نه ویدیو و دانلود)",
          "نیاز به ۳۰ ثانیه اسکن اولیه برای یافتن رزالور سالم دارد"
        ],
        "consEn": [
          "Bandwidth is limited by DNS packet size (chat/text only)",
          "Needs a quick initial resolver scan"
        ],
        "stepsFa": [
          "بخش DNSTT / نت ملی را باز کنید.",
          "دکمه «اسکن رزالورهای تمیز» را بزنید و ۳۰ ثانیه صبر کنید.",
          "بهترین رزالورهای سبز را انتخاب (یا حالت چندفرکانسه را روشن) کنید.",
          "اتصال را بزنید تا پیام‌رسان‌ها و وب سبک باز شوند."
        ],
        "stepsEn": [
          "Open DNSTT / Blackout Rescue.",
          "Tap Scan Clean Resolvers and wait ~30 seconds.",
          "Select top green resolvers (or Multi-Channel).",
          "Press Connect for emergency chat & web access."
        ],
        "tipFa": "نکته طلایی: همین امروز که اینترنت وصل است یک بار رزالورهای تمیز نت خودتان را اسکن و ذخیره کنید تا در روز اضطراری معطل نشوید.",
        "tipEn": "Pro Tip: Scan and save clean resolvers today while online so they're ready offline in an emergency.",
        "nodesFa": [
          "دستگاه شما",
          "اسکنر رزالور ۵۳",
          "تونل چندفرکانسه DNSTT",
          "پیام‌رسان و نت آزاد"
        ],
        "nodesEn": [
          "Your Device",
          "Port-53 Scanner",
          "Multi-Channel DNSTT",
          "Open Chat & Web"
        ],
        "flowLabel": "Stealth Port-53 Emergency Rescue"
      },
      {
        "id": "mhr",
        "pillFa": "۶. رله MHR",
        "pillEn": "6. MHR Relay",
        "tag": "APPS SCRIPT MITM • DIRECT SNI • FULL TUNNEL (NO CERT)",
        "accent": "#38bdf8",
        "accent2": "#10b981",
        "titleFa": "رله MHR (۳ حالت روی Google Apps Script و SNI Fronting)",
        "titleEn": "MHR Relay (3 Modes on Google Apps Script & SNI Fronting)",
        "bestForFa": "عبور رایگان از فایروال‌های سخت روی زیرساخت گوگل با ۲۰٬۰۰۰ درخواست رایگان روزانه",
        "bestForEn": "Free firewall bypass over Google infrastructure (20,000 daily calls/script)",
        "descFa": "MHR سه حالت دقیق دارد: حالت «Direct» برای باز کردن script.google.com و ساخت رله شخصی، حالت «Apps Script MITM» برای عبور کامل از DPI با رله شخصی، و حالت «Full Tunnel» که بدون نیاز به نصب گواهی CA کل ترافیک را از CodeFull.gs رد می‌کند!",
        "descEn": "MHR offers 3 distinct modes: Direct (SNI Front) to bootstrap script.google.com, Apps Script (MITM) for full DPI bypass via your own deployment, and Full Tunnel (CodeFull.gs) requiring zero CA certificate installation.",
        "whenFa": "چه زمانی استفاده کنم؟ وقتی پروتکل‌های VPN کاملاً بسته‌اند اما دامنه‌های گوگل (مثل drive/scholar/play.google.com) باز هستند.",
        "whenEn": "When to use: When standard VPN protocols are blocked but Google HTTPS domains remain reachable.",
        "meters": [
          {
            "fa": "سرعت وب‌گردی و پیام",
            "en": "Browsing Speed",
            "val": 70
          },
          {
            "fa": "عبور از فایروال سخت",
            "en": "Strict Firewall Bypass",
            "val": 94
          },
          {
            "fa": "مناسب گیمینگ",
            "en": "Gaming Suitability",
            "val": 24
          },
          {
            "fa": "رایگان بدون VPS",
            "en": "Free Without VPS",
            "val": 100
          }
        ],
        "submodes": [
          {
            "nameFa": "۱. مستقیم — Direct (SNI Front)",
            "nameEn": "1. Direct (SNI Front)",
            "tag": "قدم اول ساخت رله",
            "descFa": "بدون نیاز به رله؛ با SNI Fronting روی دامنه‌های گوگل کمک می‌کند خود سایت script.google.com را باز کنید و اسکریپت شخصی بسازید.",
            "descEn": "SNI fronting without Apps Script—ideal bootstrap to open script.google.com and deploy your script.",
            "whenFa": "برای راه‌اندازی اولیه رله شخصی بدون فیلترشکن دیگر.",
            "whenEn": "Use first to deploy your own Google script."
          },
          {
            "nameFa": "۲. اپس‌اسکریپت — Apps Script (MITM)",
            "nameEn": "2. Apps Script (MITM)",
            "tag": "۲۰٬۰۰۰ درخواست/روز",
            "descFa": "عبور کامل از فیلترینگ از طریق شناسه Deployment شخصی شما در Google Apps Script (نیاز به نصب گواهی CA و Deployment ID).",
            "descEn": "Full DPI bypass via your personal Google Apps Script Deployment ID (uses local CA cert).",
            "whenFa": "برای حداکثر سازگاری روی سایت‌های فیلترشده.",
            "whenEn": "Best compatibility for strict DPI bypass."
          },
          {
            "nameFa": "۳. تونل کامل — Full Tunnel (بدون گواهی CA)",
            "nameEn": "3. Full Tunnel (No Cert)",
            "tag": "راحت‌ترین",
            "descFa": "کل ترافیک را از طریق رله CodeFull.gs به‌صورت سرتاسری عبور می‌دهد بدون اینکه نیاز باشد گواهی CA روی سیستم نصب کنید!",
            "descEn": "End-to-end tunnel via CodeFull.gs with zero MITM CA certificate required.",
            "whenFa": "وقتی نمی‌خواهید گواهی CA روی گوشی یا سیستم نصب کنید.",
            "whenEn": "Best when you prefer zero certificate setup."
          },
          {
            "nameFa": "تستر ۱۳ دامنه SNI گوگل + Parallel Relay",
            "nameEn": "SNI Pool Tester & Parallel",
            "tag": "تنظیمات",
            "descFa": "۱۳ دامنه گوگل (drive، scholar، play، docs و...) را پینگ می‌گیرد تا سریع‌ترین Front Domain را پیدا کند؛ با تنظیم Parallel Relay (پیش‌فرض ۲) و YouTube via Relay.",
            "descEn": "Tests 13 Google SNI hosts to find the fastest front domain, plus Parallel Relay, Block QUIC/STUN, and Share on LAN.",
            "whenFa": "اگر سرعت کم بود، تستر SNI را بزنید و دامنه سبز را انتخاب کنید.",
            "whenEn": "Run SNI Tester whenever throughput drops."
          }
        ],
        "prosFa": [
          "۱۰۰٪ رایگان روی Google Apps Script (۲۰٬۰۰۰ درخواست روزانه برای هر اسکریپت)",
          "حالت Full Tunnel بدون نیاز به نصب گواهی CA",
          "قابلیت اضافه کردن چند اسکریپت همزمان برای افزایش سهمیه و سرعت"
        ],
        "prosEn": [
          "100% free on Google Apps Script (20,000 calls/day per script)",
          "Full Tunnel mode works without installing a CA cert",
          "Supports multiple Script IDs for higher quota & speed"
        ],
        "consFa": [
          "مناسب دانلود چندگیگابایتی یا بازی آنلاین نیست",
          "محدود به سهمیه رایگان روزانه Google Apps Script (قابل افزایش با چند اسکریپت)"
        ],
        "consEn": [
          "Not built for multi-GB downloads or online gaming",
          "Subject to daily Google Apps Script quota (expandable with multiple IDs)"
        ],
        "stepsFa": [
          "اگر اسکریپت ندارید، حالت Direct را وصل کنید و در script.google.com اسکریپت CodeFull.gs (یا Code.gs) را Deploy کنید.",
          "لینک Deployment را در بخش MHR پیست کنید (برنامه خودش Deployment ID را استخراج می‌کند).",
          "حالت Full Tunnel (بدون گواهی) یا Apps Script (MITM) را انتخاب کرده و تستر SNI را بزنید.",
          "اتصال را بزنید و میزان مصرف روزانه را زنده روی صفحه ببینید."
        ],
        "stepsEn": [
          "Use Direct mode if needed to open script.google.com and deploy CodeFull.gs (or Code.gs).",
          "Paste the Web App URL into MHR (pnifox extracts the Deployment ID automatically).",
          "Choose Full Tunnel (No Cert) or Apps Script (MITM) and run SNI Test.",
          "Press Connect and monitor live daily quota."
        ],
        "tipFa": "نکته طلایی: با چند جیمیل ۲ یا ۳ اسکریپت بسازید و همه را در لیست Script IDs وارد کنید تا سهمیه روزانه‌تان به ۶۰٬۰۰۰ درخواست برسد!",
        "tipEn": "Pro Tip: Add 2–3 Deployment IDs to multiply your daily free quota and parallel speed!",
        "nodesFa": [
          "دستگاه شما",
          "SNI Front (دامنه گوگل)",
          "Google Apps Script",
          "اینترنت آزاد"
        ],
        "nodesEn": [
          "Your Device",
          "Google SNI Front",
          "Google Apps Script",
          "Open Internet"
        ],
        "flowLabel": "3 Modes • 20k Free Calls/Day"
      },
      {
        "id": "desktop",
        "pillFa": "۷. Proxy در برابر TUN",
        "pillEn": "7. Proxy vs TUN",
        "tag": "SYSTEM PROXY • WINTUN • LINUX TUN",
        "accent": "#a855f7",
        "accent2": "#ff6a1a",
        "titleFa": "تفاوت System Proxy و WinTUN / Linux TUN در ویندوز و لینوکس",
        "titleEn": "Desktop Modes: System Proxy vs WinTUN / Linux TUN",
        "bestForFa": "انتخاب درست بین مرورگر تنها (Proxy) یا کل سیستم، بازی‌ها و ترمینال (TUN)",
        "bestForEn": "Choosing browser-only (Proxy) vs full system, games & CLI (TUN)",
        "descFa": "بسیاری از کاربران دسکتاپ نمی‌دانند چرا تلگرام یا بازی وصل نمی‌شود در حالی که کروم باز است! تفاوت دقیقاً در انتخاب بین System Proxy و TUN است.",
        "descEn": "If Chrome works while Steam, games, or Terminal don't, you're in System Proxy mode—switching to WinTUN / Linux TUN captures 100% of system traffic.",
        "whenFa": "چه زمانی کدام را بزنم؟ فقط مرورگر ← System Proxy. بازی، استیم، دیسکورد، تلگرام و کل سیستم ← TUN.",
        "whenEn": "When to pick which: Browser-only → System Proxy. Games, Steam, Discord, Terminal → TUN.",
        "meters": [
          {
            "fa": "پوشش کل برنامه‌ها (TUN)",
            "en": "Full App Coverage (TUN)",
            "val": 100
          },
          {
            "fa": "سبکی بدون Admin (Proxy)",
            "en": "No-Admin Ease (Proxy)",
            "val": 96
          },
          {
            "fa": "مناسب گیمینگ (TUN)",
            "en": "Gaming Support (TUN)",
            "val": 99
          },
          {
            "fa": "پاک‌سازی خودکار شبکه",
            "en": "Clean Disconnect",
            "val": 98
          }
        ],
        "submodes": [
          {
            "nameFa": "System Proxy (پروکسی سیستم)",
            "nameEn": "System Proxy",
            "tag": "سبک و سریع",
            "descFa": "فقط تنظیمات پروکسی مرورگرها و سیستم‌عامل (ویندوز / GNOME / KDE) را عوض می‌کند؛ نیاز به Admin یا sudo ندارد.",
            "descEn": "Sets OS proxy for browsers (Windows / GNOME / KDE) without needing admin/root elevation.",
            "whenFa": "برای وب‌گردی سریع وقتی دسترسی Admin ندارید.",
            "whenEn": "Quick browser sessions with zero elevation."
          },
          {
            "nameFa": "WinTUN (ویندوز ۱۰ و ۱۱)",
            "nameEn": "WinTUN (Windows)",
            "tag": "کل سیستم",
            "descFa": "کارت شبکه مجازی لایه ۳ می‌سازد و تمام بازی‌ها، UDP، استیم، دیسکورد و نرم‌افزارها را کامل عبور می‌دهد (در نسخه Setup.exe خودکار Admin باز می‌شود).",
            "descEn": "Creates a Layer-3 virtual NIC capturing all games, UDP, Steam, Discord & apps (auto-elevates in Setup.exe).",
            "whenFa": "برای گیمینگ، تلگرام دسکتاپ و کار حرفه‌ای روی ویندوز.",
            "whenEn": "Recommended daily mode on Windows."
          },
          {
            "nameFa": "Linux TUN (اوبونتو، دبیان، آرچ...)",
            "nameEn": "Linux TUN",
            "tag": "sudo -E",
            "descFa": "با دستور sudo -E /opt/pnifox/bin/pnifox کارت شبکه TUN لینوکس را فعال می‌کند و خودش فرآیندهای داخلی هسته را بایپس می‌کند تا لوپ نشود.",
            "descEn": "Run with sudo -E /opt/pnifox/bin/pnifox for full Linux TUN with automatic core process bypass.",
            "whenFa": "برای کل سیستم، داکر، ترمینال و بازی در لینوکس.",
            "whenEn": "Full system, Docker, CLI & games on Linux."
          }
        ],
        "prosFa": [
          "حالت TUN تمام بازی‌ها، UDP و ترمینال را بی‌نقص پوشش می‌دهد",
          "حالت System Proxy بدون نیاز به Admin/sudo کار می‌کند",
          "بایپس سایت‌های ایرانی در هر دو حالت فعال است"
        ],
        "prosEn": [
          "TUN captures 100% of games, UDP & CLI tools",
          "System Proxy requires zero admin privileges",
          "Iran bypass works in both modes"
        ],
        "consFa": [
          "System Proxy روی بازی‌های آنلاین و بسیاری از ابزارهای ترمینال اثر ندارد",
          "Linux TUN نیازمند اجرای برنامه با sudo -E است"
        ],
        "consEn": [
          "System Proxy skips most games & CLI apps",
          "Linux TUN requires launching via sudo -E"
        ],
        "stepsFa": [
          "از نوار بالای pnifox دسکتاپ، سوییچ بین Proxy و TUN را انتخاب کنید.",
          "در ویندوز برای TUN بهتر است نسخه Setup.exe را نصب کنید تا دسترسی Admin خودکار باشد.",
          "در لینوکس برای TUN ترمینال را باز کرده و دستور sudo -E /opt/pnifox/bin/pnifox را بزنید.",
          "پس از اتمام کار، با زدن Disconnect تمام تنظیمات شبکه سیستم خودکار به حالت عادی برمی‌گردد."
        ],
        "stepsEn": [
          "Toggle Proxy / TUN at the top of pnifox Desktop.",
          "On Windows, use Setup.exe for automatic UAC & WinTUN.",
          "On Linux, run sudo -E /opt/pnifox/bin/pnifox for TUN.",
          "Click Disconnect to cleanly restore OS network state."
        ],
        "tipFa": "نکته طلایی: اگر در لینوکس فقط مرورگر می‌خواهید از منوی برنامه‌ها باز کنید (System Proxy)، ولی برای کل سیستم همیشه sudo -E بزنید.",
        "tipEn": "Pro Tip: Launch from the Linux app menu for quick System Proxy, or via sudo -E for full-system TUN.",
        "nodesFa": [
          "مرورگر / بازی / ترمینال",
          "انتخاب Proxy یا TUN",
          "بایپس خودکار ایران",
          "اینترنت آزاد + داخلی"
        ],
        "nodesEn": [
          "Browser / Game / CLI",
          "Proxy or TUN Layer",
          "Auto Iran Split",
          "Open Web + Local Direct"
        ],
        "flowLabel": "Layer-3 TUN vs Lightweight Proxy"
      },
      {
        "id": "utilities",
        "pillFa": "۸. ابزارهای هوشمند",
        "pillEn": "8. Smart Tools",
        "tag": "CLEAN IP • SPEEDTEST • ALLOW LAN • IRAN BYPASS • AUTO-UPDATE",
        "accent": "#10b981",
        "accent2": "#fbbf24",
        "titleFa": "ابزارهای هوشمند داخلی (اسکنر، اسپیدتست، Allow LAN، بایپس و آپدیت)",
        "titleEn": "Built-In Smart Utilities (Scanner, Speedtest, LAN, Bypass, Updates)",
        "bestForFa": "اشتراک فیلترشکن با آیفون/کنسول، تست سرعت واقعی تونل و باز ماندن بانک‌ها",
        "bestForEn": "Sharing VPN to iPhone/PS5, real tunnel speedtests & seamless banking",
        "descFa": "پشت صحنه pnifox پنج ابزار کلیدی دارد که کار شما را فوق‌العاده راحت می‌کند: اسکنر IP تمیز کلودفلر، اسپیدتست واقعی چنداستریمه، اشتراک VPN روی وای‌فای (Allow LAN)، بایپس سایت‌های ایرانی و آپدیت خودکار قابل ادامه.",
        "descEn": "Five everyday utilities built right in: Cloudflare Clean IP Scanner, real in-tunnel multi-stream Speedtest, Allow LAN Wi-Fi sharing, Iran Domestic Bypass, and Resumable HTTP-Range Auto-Updates.",
        "whenFa": "چه زمانی استفاده کنم؟ برای دادن VPN به آیفون/PS5، تست واقعی سرعت، پیدا کردن IP تمیز و کار با سایت‌های بانکی.",
        "whenEn": "When to use: Sharing VPN to iPhone/PS5, verifying true speed, or keeping local banking direct.",
        "meters": [
          {
            "fa": "دقت اسپیدتست داخل تونل",
            "en": "In-Tunnel Speedtest",
            "val": 97
          },
          {
            "fa": "اشتراک با آیفون/کنسول",
            "en": "iPhone/PS5 Sharing",
            "val": 96
          },
          {
            "fa": "دقت بایپس ایران و بانک",
            "en": "Iran & Bank Bypass",
            "val": 98
          },
          {
            "fa": "آپدیت قابل ادامه",
            "en": "Resumable Updates",
            "val": 99
          }
        ],
        "submodes": [
          {
            "nameFa": "Allow LAN (اشتراک با آیفون، PS5 و TV)",
            "nameEn": "Allow LAN / Hotspot Share",
            "tag": "عالی برای آیفون",
            "descFa": "تونل فعال گوشی اندروید یا کامپیوتر شما را روی وای‌فای به اشتراک می‌گذارد تا آیفون، پلی‌استیشن، ایکس‌باکس یا تلویزیون بدون نصب اپ وصل شوند!",
            "descEn": "Shares your active pnifox tunnel over Wi-Fi/Hotspot so iPhones, PS5, Xbox & Smart TVs connect with zero app install.",
            "whenFa": "بهترین راه استفاده از pnifox روی آیفون و کنسول.",
            "whenEn": "Best way to share pnifox with iOS & consoles."
          },
          {
            "nameFa": "اسپیدتست واقعی چنداستریمه",
            "nameEn": "Real Multi-Stream Speedtest",
            "tag": "دقیق",
            "descFa": "سرعت دانلود، آپلود و پینگ را دقیقاً از داخل تونل VPN فعال می‌سنجد تا متوجه شوید کدام سرور واقعاً سریع‌تر است.",
            "descEn": "Measures real download/upload/ping directly inside the active VPN tunnel.",
            "whenFa": "برای مقایسه واقعی سرعت بین دو سرور یا دو پروتکل.",
            "whenEn": "Compare real throughput between servers."
          },
          {
            "nameFa": "اسکنر IP تمیز کلودفلر",
            "nameEn": "Clean IP Scanner",
            "tag": "بهینه‌سازی",
            "descFa": "سریع‌ترین IPهای تمیز و فیلترنشده کلودفلر را روی اپراتور شما پیدا می‌کند تا در AETHER یا کانفیگ‌های CDN استفاده کنید.",
            "descEn": "Discovers low-latency clean Cloudflare IPs on your ISP for AETHER or CDN configs.",
            "whenFa": "وقتی سرعت WARP یا کانفیگ کلودفلر افت کرده است.",
            "whenEn": "Whenever WARP or Cloudflare configs slow down."
          },
          {
            "nameFa": "بایپس ایران + آپدیت قابل ادامه (Resumable)",
            "nameEn": "Iran Bypass & Resumable Update",
            "tag": "خودکار",
            "descFa": "دامنه‌های .ir و سایت‌های محبوب داخلی/بانکی مستقیم باز می‌شوند؛ و آپدیت نسخه جدید مثل تلگرام اگر وسط دانلود قطع شود از ادامه فایل می‌گیرد (با تأیید SHA-256).",
            "descEn": "Routes .ir & domestic/banking sites direct; in-app updates resume from partial downloads (HTTP Range 206) with SHA-256 verification.",
            "whenFa": "همیشه به‌طور خودکار فعال و آماده است.",
            "whenEn": "Always active out of the box."
          }
        ],
        "prosFa": [
          "دادن فیلترشکن به آیفون و PS5 بدون هیچ دردسری با Allow LAN",
          "اسپیدتست واقعی از داخل تونل (نه سرعت خام خط)",
          "باز ماندن خودکار بانک‌ها، اسنپ، دیجی‌کالا و سایت‌های .ir",
          "آپدیت قابل ادامه بدون هدر رفتن حجم اینترنت"
        ],
        "prosEn": [
          "Share VPN to iPhone & PS5 effortlessly via Allow LAN",
          "True in-tunnel multi-stream speedtest",
          "Automatic direct access to Iranian & banking websites",
          "Resumable updates never waste bandwidth"
        ],
        "consFa": [
          "برای Allow LAN هر دو دستگاه باید به یک وای‌فای یا هات‌اسپات وصل باشند"
        ],
        "consEn": [
          "Allow LAN requires both devices on the same Wi-Fi/Hotspot"
        ],
        "stepsFa": [
          "برای اشتراک با آیفون/کنسول، در تنظیمات «Allow LAN» را روشن کنید و IP:Port را در تنظیمات پروکسی وای‌فای دستگاه دوم وارد کنید.",
          "برای تست سرعت واقعی، بعد از اتصال وارد تب اسپیدتست شده و Start را بزنید.",
          "تیک «بایپس سایت‌های ایرانی» را روشن نگه دارید تا بدون قطع VPN به بانک‌ها وصل شوید.",
          "هر وقت نسخه جدید آمد، داخل خود اپ دکمه آپدیت را بزنید (حتی اگر بسته شود از ادامه دانلود می‌کند)."
        ],
        "stepsEn": [
          "Toggle Allow LAN in Settings and enter the shown IP:Port in your iPhone/PS5 Wi-Fi proxy.",
          "Run Speedtest while connected to measure true tunnel speed.",
          "Keep Iran Bypass enabled for uninterrupted banking.",
          "Tap Update inside the app whenever a new release drops."
        ],
        "tipFa": "نکته طلایی: در آیفون کافیه توی Settings ← Wi-Fi ← Configure Proxy ← Manual همان IP و Port نمایش‌داده‌شده در pnifox را وارد کنید؛ تمام اینترنت آیفون از pnifox رد می‌شود!",
        "tipEn": "Pro Tip: On iPhone, enter pnifox's Allow LAN IP & Port under Wi-Fi → Configure Proxy → Manual for instant protection!",
        "nodesFa": [
          "pnifox (اندروید / PC)",
          "Allow LAN + بایپس",
          "اسکنر + اسپیدتست",
          "آیفون / PS5 / بانک‌ها"
        ],
        "nodesEn": [
          "pnifox (Android / PC)",
          "Allow LAN + Bypass",
          "Scanner + Speedtest",
          "iPhone / PS5 / Banking"
        ],
        "flowLabel": "Hotspot Share + Resumable Engine"
      }
    ]
  },
  "foxplanner": {
    "modules": [
      {
        "id": "planner",
        "pillFa": "۱. برنامه‌ریزی و تقویم شمسی",
        "pillEn": "1. Planner & Jalali",
        "tag": "JALALI CALENDAR • TIMELINE • ROAST/STANDARD TONE • COMMAND PALETTE",
        "accent": "#8b5cf6",
        "accent2": "#477bff",
        "titleFa": "داشبورد برنامه‌ریزی، تقویم شمسی و خط زمان روزانه",
        "titleEn": "Smart Planner, Jalali Calendar & Daily Timeline",
        "bestForFa": "چیدن دقیق برنامه درسی و کارهای روزمره با تقویم شمسی واقعی و یادآورهای بامزه",
        "bestForEn": "Organizing study schedules & daily tasks with true Jalali calendar & smart reminders",
        "descFa": "صفحه اول فاکس پلنر با شروع کاملاً تمیز (بدون تسک نمونه مزاحم)، تقویم کامل شمسی با مناسبت‌های دانش‌آموزی و دانشجویی، خط زمان ساعتی (Timeline)، اولویت‌بندی، روتین‌ها، پالت دستورات سریع و حتی حالت تغییر لحن کل برنامه به «شوخ و تیکه‌دار» را در اختیارتان می‌گذارد.",
        "descEn": "Start from a clean workspace featuring a full Jalali calendar with student occasions, hourly daily timeline, subtasks & routines, Command Palette quick-jump, and a unique Standard vs. Witty/Roast Persian tone switcher.",
        "whenFa": "چه زمانی استفاده کنم؟ هر شب یا صبح اول وقت برای چیدن تسک‌ها، زمان‌بندی درس‌ها و تنظیم یادآورهای روز.",
        "whenEn": "When to use: Every morning or evening to lay out your tasks, subjects, and reminders.",
        "meters": [
          {
            "fa": "دقت تقویم شمسی",
            "en": "Jalali Accuracy",
            "val": 100
          },
          {
            "fa": "سرعت ثبت و مدیریت",
            "en": "Quick Workflow",
            "val": 96
          },
          {
            "fa": "انگیزه‌بخشی و لحن",
            "en": "Fun & Motivation",
            "val": 98
          },
          {
            "fa": "شروع تمیز و ساده",
            "en": "Clean UX",
            "val": 97
          }
        ],
        "submodes": [
          {
            "nameFa": "تقویم شمسی + مناسبت‌های دانش‌آموزی",
            "nameEn": "Jalali Calendar & Occasions",
            "tag": "شمسی دقیق",
            "descFa": "جابه‌جایی بین روزها بدون خطای UTC همراه با نمایش مناسبت‌های دانش‌آموزی، دانشجویی و فرهنگی.",
            "descEn": "Timezone-safe Jalali date switching with built-in student and cultural occasions.",
            "whenFa": "برای برنامه‌ریزی امتحانات، کنکور و پروژه‌ها.",
            "whenEn": "Great for exam & semester planning."
          },
          {
            "nameFa": "خط زمان روزانه (Daily Timeline)",
            "nameEn": "Hourly Daily Timeline",
            "tag": "ساعتی",
            "descFa": "تسک‌ها را با ساعت دقیق (پشتیبانی از اعداد فارسی و انگلیسی) روی خط زمان روز می‌چیند تا دقیق بدانید هر ساعت چه کاری دارید.",
            "descEn": "Maps tasks onto an hourly visual schedule supporting both Persian and Latin digits.",
            "whenFa": "وقتی می‌خواهید بازه‌های مطالعه دقیق بچینید.",
            "whenEn": "Ideal for time-blocking study sessions."
          },
          {
            "nameFa": "مود لحن نوشته‌ها (استاندارد vs شوخ و تیکه‌دار!)",
            "nameEn": "Text Tone: Standard vs Roast",
            "tag": "اختصاصی",
            "descFa": "۴۲۶ نگاشت و ۳۵ قانون پویا دارد که کل لحن رابط کاربری فارسی و یادآورها را شوخ و باحال می‌کند (بدون دست زدن به متن یادداشت‌های شخصی شما!).",
            "descEn": "Switches Persian UI & reminder copy between friendly Standard and witty Roast mode without touching your personal notes.",
            "whenFa": "برای اینکه یادآورهای مطالعه خشک و کسل‌کننده نباشند!",
            "whenEn": "Makes daily study nudges genuinely fun!"
          },
          {
            "nameFa": "پالت دستورات سریع (Command Palette)",
            "nameEn": "Command Palette",
            "tag": "حرفه‌ای",
            "descFa": "جستجوی فوری و پرش سریع به هر صفحه، تسک، یادداشت یا ابزار داخل برنامه با یک کلیک.",
            "descEn": "Instant search and jump to any screen, task, note, or modal.",
            "whenFa": "وقتی تعداد تسک‌ها و جزوه‌هایتان زیاد شده است.",
            "whenEn": "Fastest way to navigate large workspaces."
          }
        ],
        "prosFa": [
          "شروع کاملاً تمیز بدون تسک‌های تبلیغاتی یا نمونه مزاحم",
          "تقویم شمسی واقعی + خط زمان ساعتی + روتین و زیرتسک",
          "تغییر لحن یادآورها (دوستانه، انگیزشی، آرام و شوخ/تیکه‌دار)",
          "اجرای هماهنگ روی وب، اندروید و iOS"
        ],
        "prosEn": [
          "Zero clutter seed workspace",
          "True Jalali calendar + hourly timeline + routines",
          "4 customizable reminder tones including witty Roast",
          "Works on Web, Android, and iOS"
        ],
        "consFa": [
          "همگام‌سازی ابری خودکار بین دستگاه‌ها ندارد؛ جابه‌جایی داده‌ها از طریق فایل بکاپ JSON امن انجام می‌شود"
        ],
        "consEn": [
          "Local-first storage (no cloud account); transfer data between devices via validated JSON backup"
        ],
        "stepsFa": [
          "برنامه را باز کنید و روی «+ تسک جدید» بزنید؛ درس/دسته‌بندی، اولویت و ساعت خط زمان را تعیین کنید.",
          "برای کارهای تکراری (مثل لغت خواندن هر شب) گزینه «تکرار / روتین» را فعال کنید.",
          "در بخش یادآورها ساعت و لحن پیام (مثلاً شوخ یا انگیزشی) را انتخاب کنید.",
          "در تنظیمات می‌توانید لحن کل برنامه را بین «استاندارد» و «شوخ/تیکه‌دار» عوض کنید."
        ],
        "stepsEn": [
          "Tap + New Task, assign a subject, priority, and timeline hour.",
          "Toggle Repeat/Routine for recurring daily habits.",
          "Configure reminder time and tone (Friendly, Motivational, Calm, or Witty).",
          "Try switching the app-wide Text Tone in Settings!"
        ],
        "tipFa": "نکته طلایی: با ثبت تسک‌ها در خط زمان روزانه و زدن تیک تکمیل، مستقیم XP می‌گیرید و روباه شما سطح‌به‌سطح تکامل پیدا می‌کند!",
        "tipEn": "Pro Tip: Completing scheduled tasks feeds directly into your XP bar and Fox Evolution rank!",
        "nodesFa": [
          "تقویم شمسی و خط زمان",
          "تسک‌ها و روتین‌ها",
          "یادآور با لحن دلخواه",
          "تکمیل + دریافت XP"
        ],
        "nodesEn": [
          "Jalali & Timeline",
          "Tasks & Routines",
          "Custom-Tone Alerts",
          "Complete + Earn XP"
        ],
        "flowLabel": "Smart Daily Planning • RTL & LTR"
      },
      {
        "id": "pomodoro",
        "pillFa": "۲. پومودورو و موسیقی",
        "pillEn": "2. Pomodoro & Audio",
        "tag": "POMODORO • ZEN MODE • OFFLINE AMBIENT • LO-FI RADIO",
        "accent": "#36d6c5",
        "accent2": "#477bff",
        "titleFa": "تایمر پومودورو، حالت Zen، صدای محیطی آفلاین و رادیو مطالعه",
        "titleEn": "Pomodoro Timer, Zen Mode, Offline Ambient & Study Radio",
        "bestForFa": "تمرکز عمیق بدون حواس‌پرتی با ثبت خودکار دقیقه‌های مطالعه برای هر درس",
        "bestForEn": "Deep distraction-free focus with automatic per-subject time logging",
        "descFa": "تایمر پومودوروی فاکس پلنر به درس‌های شما وصل است، حالت Zen تمام‌صفحه دارد، ۳ صدای محیطی کاملاً آفلاین (باران، نویز قهوه‌ای، باد) پخش می‌کند و یک پخش‌کننده موسیقی مطالعه متصل به رادیوهای جهانی (Lo-Fi، Chill، Classical) و فایل‌های محلی شما دارد.",
        "descEn": "Flexible Pomodoro connected to your subjects and XP, with Zen Mode, 3 offline ambient tracks (Rain, Brown Noise, Wind), Radio Browser Lo-Fi/Chill/Classical streams, custom HTTPS streams, and local MP3/WAV playback.",
        "whenFa": "چه زمانی استفاده کنم؟ هر وقت پای درس یا کار نشستید و می‌خواهید ۲۵ یا ۵۰ دقیقه تمرکز خالص داشته باشید.",
        "whenEn": "When to use: Whenever you sit down for a focused study or work block.",
        "meters": [
          {
            "fa": "تمرکز بدون حواس‌پرتی",
            "en": "Deep Focus UX",
            "val": 98
          },
          {
            "fa": "کارکرد آفلاین صداها",
            "en": "Offline Ambient Audio",
            "val": 100
          },
          {
            "fa": "تنوع موسیقی مطالعه",
            "en": "Study Music Variety",
            "val": 94
          },
          {
            "fa": "ثبت خودکار آمار",
            "en": "Auto Analytics Sync",
            "val": 99
          }
        ],
        "submodes": [
          {
            "nameFa": "تایمر پومودورو + حالت Zen",
            "nameEn": "Pomodoro + Zen Mode",
            "tag": "تمرکز",
            "descFa": "مدت تمرکز و استراحت دلخواه را تنظیم کنید، درس را انتخاب کنید و با حالت Zen همه شلوغی‌های صفحه را محو کنید.",
            "descEn": "Set custom focus/break durations, pick a subject, and enter full-screen Zen Mode.",
            "whenFa": "برای جلسات مطالعه عمیق و ثبت دقیق ساعت مطالعه.",
            "whenEn": "Logs exact study minutes per subject."
          },
          {
            "nameFa": "۳ صدای محیطی کاملاً آفلاین",
            "nameEn": "3 Offline Ambient Sounds",
            "tag": "بدون اینترنت",
            "descFa": "صدای باران، نویز قهوه‌ای (عالی برای حذف صداهای مزاحم محیط) و باد به‌صورت WAV داخلی بدون نیاز به اینترنت پخش می‌شوند.",
            "descEn": "Built-in Rain, Brown Noise, and Wind WAV tracks work completely offline.",
            "whenFa": "در کتابخانه، خوابگاه یا وقتی اینترنت قطع است.",
            "whenEn": "Works anywhere with zero internet."
          },
          {
            "nameFa": "رادیو مطالعه آنلاین (Radio Browser)",
            "nameEn": "Online Study Radio",
            "tag": "Lo-Fi / Classical",
            "descFa": "متصل به ایستگاه‌های رایگان Lo-Fi، Chill و Classical با امکان افزودن لینک استریم HTTPS دلخواه.",
            "descEn": "Streams free Lo-Fi, Chill, and Classical stations via Radio Browser plus custom HTTPS URLs.",
            "whenFa": "وقتی حوصله انتخاب آهنگ ندارید و موزیک پس‌زمینه آرام می‌خواهید.",
            "whenEn": "Instant focus background music."
          },
          {
            "nameFa": "پخش فایل صوتی محلی (MP3 / WAV)",
            "nameEn": "Local Audio Picker",
            "tag": "دلخواه",
            "descFa": "فایل صوتی یا پلی‌لیست مورد علاقه‌تان را مستقیم از حافظه گوشی انتخاب و هنگام پومودورو پخش کنید.",
            "descEn": "Pick local MP3/WAV files directly from your device to play while studying.",
            "whenFa": "برای پخش موسیقی‌های شخصی خودتان.",
            "whenEn": "Play your own stored audio tracks."
          }
        ],
        "prosFa": [
          "ثبت خودکار دقیقه‌های مطالعه به تفکیک هر درس و اتصال مستقیم به XP",
          "صداهای محیطی کاملاً آفلاین بدون مصرف اینترنت",
          "رادیوی رایگان Lo-Fi و کلاسیک داخل خود برنامه",
          "۷ استایل صدای جشن اختصاصی هنگام پایان جلسه"
        ],
        "prosEn": [
          "Auto-logs focus minutes per subject & awards XP",
          "Offline Rain/Brown Noise/Wind tracks",
          "Built-in free Lo-Fi & Classical radio",
          "7 custom celebration chimes on completion"
        ],
        "consFa": [
          "پخش ایستگاه‌های رادیو آنلاین نیازمند اینترنت پایدار است (صداهای محیطی کاملاً آفلاین‌اند)"
        ],
        "consEn": [
          "Online Radio Browser stations require internet (ambient sounds are 100% offline)"
        ],
        "stepsFa": [
          "وارد تب پومودورو شوید و درس یا پروژه فعلی را انتخاب کنید.",
          "اگر صدای پس‌زمینه می‌خواهید، از آیکون صدا یکی از ۳ صدای آفلاین (مثلاً نویز قهوه‌ای) یا رادیوی Lo-Fi را روشن کنید.",
          "دکمه شروع را بزنید و در صورت نیاز حالت Zen را فعال کنید.",
          "با پایان تایمر، دقیقه‌های مطالعه خودکار در نمودار پیشرفت ثبت و XP اضافه می‌شود."
        ],
        "stepsEn": [
          "Open Pomodoro and select your active subject.",
          "Optionally turn on Offline Ambient (Rain/Brown/Wind) or Lo-Fi Radio.",
          "Start the timer and enable Zen Mode.",
          "When finished, study minutes and XP are logged automatically."
        ],
        "tipFa": "نکته طلایی: صدای «نویز قهوه‌ای (Brown Noise)» برای پوشاندن صدای حرف زدن اطرافیان و افزایش تمرکز معجزه می‌کند و کاملاً آفلاین است!",
        "tipEn": "Pro Tip: Offline Brown Noise masks background chatter brilliantly for deep reading!",
        "nodesFa": [
          "انتخاب درس و زمان",
          "حالت Zen + صدای محیط",
          "تکمیل جلسه تمرکز",
          "ثبت آمار + جایزه XP"
        ],
        "nodesEn": [
          "Pick Subject & Timer",
          "Zen + Ambient/Lo-Fi",
          "Finish Focus Block",
          "Auto Stats + XP"
        ],
        "flowLabel": "Offline Ambient + Live Lo-Fi Focus"
      },
      {
        "id": "pniai",
        "pillFa": "۳. دستیار Pni AI",
        "pillEn": "3. Pni AI Assistant",
        "tag": "GEMINI • OPENROUTER • OPENAI • 10 FREE/DAY OR OWN KEY",
        "accent": "#477bff",
        "accent2": "#8b5cf6",
        "titleFa": "پنی هوشمند (Pni AI — دستیار مطالعه و برنامه‌ریزی)",
        "titleEn": "Pni AI (Smart Study & Planning Assistant)",
        "bestForFa": "رفع اشکال درسی، خلاصه‌سازی، طراحی برنامه مطالعه و دریافت مشاوره با لحن دلخواه",
        "bestForEn": "Homework help, summarizing notes, study schedules & adaptive tone replies",
        "descFa": "Pni AI از ۳ سرویس‌دهنده (Google Gemini، OpenRouter و OpenAI) پشتیبانی می‌کند. می‌توانید با سهمیه رایگان روزانه (۱۰ پیام در روز از پروکسی امن) شروع کنید یا کلید API شخصی خودتان را برای استفاده نامحدود وارد کنید.",
        "descEn": "Supports Google Gemini, OpenRouter, and OpenAI. Start immediately with 10 free daily messages via proxy, or plug in your own local-only API key for unlimited use.",
        "whenFa": "چه زمانی استفاده کنم؟ وقتی برای برنامه‌ریزی هفته، توضیح یک مبحث سخت یا ساخت سوال از جزوه کمک می‌خواهید.",
        "whenEn": "When to use: Whenever you need help explaining a topic, summarizing notes, or planning your week.",
        "meters": [
          {
            "fa": "سرعت پاسخ و پایداری",
            "en": "Speed & Fallback",
            "val": 95
          },
          {
            "fa": "امنیت کلید شخصی",
            "en": "API Key Privacy",
            "val": 100
          },
          {
            "fa": "تطبیق با لحن کاربر",
            "en": "Tone Adaptation",
            "val": 96
          },
          {
            "fa": "استفاده رایگان روزانه",
            "en": "Free Daily Quota",
            "val": 90
          }
        ],
        "submodes": [
          {
            "nameFa": "حالت رایگان روزانه (۱۰ پیام/روز)",
            "nameEn": "Free Daily Quota (10/day)",
            "tag": "بدون کلید",
            "descFa": "از طریق پروکسی Cloudflare Worker سازنده، بدون نیاز به ساخت API Key روزانه ۱۰ پیام رایگان می‌گیرید.",
            "descEn": "10 free messages per day via Cloudflare Worker proxy with zero setup.",
            "whenFa": "برای شروع سریع بدون هیچ تنظیماتی.",
            "whenEn": "Zero-setup instant start."
          },
          {
            "nameFa": "کلید API شخصی نامحدود (محرمانه محلی)",
            "nameEn": "Unlimited Personal API Key",
            "tag": "نامحدود",
            "descFa": "کلید Gemini، OpenRouter یا OpenAI خودتان را وارد کنید؛ فقط روی دستگاه شما ذخیره می‌شود و هرگز وارد فایل‌های بکاپ نمی‌شود!",
            "descEn": "Enter your own Gemini/OpenRouter/OpenAI key—stored strictly locally and excluded from backups.",
            "whenFa": "برای چت نامحدود و انتخاب مدل‌های دلخواه.",
            "whenEn": "For unlimited messages & custom models."
          },
          {
            "nameFa": "زنجیره پشتیبان خودکار + تست سرعت مدل‌ها",
            "nameEn": "Auto Fallback & Model Probe",
            "tag": "هوشمند",
            "descFa": "اگر مدل اصلی Gemini تا ۲۲ ثانیه جواب نداد، خودکار مدل‌های جایگزین را موازی رقابت می‌دهد تا معطل نشوید.",
            "descEn": "22-second timeout with parallel fallback model racing plus live model latency probing.",
            "whenFa": "به‌صورت خودکار در پس‌زمینه عمل می‌کند.",
            "whenEn": "Runs automatically behind the scenes."
          }
        ],
        "prosFa": [
          "پشتیبانی همزمان از Gemini، OpenRouter و OpenAI",
          "۱۰ پیام رایگان روزانه بدون نیاز به کلید API",
          "کلید شخصی کاملاً محرمانه می‌ماند و داخل بکاپ نمی‌رود",
          "تطبیق خودکار لحن پاسخ AI با مود انتخابی شما (استاندارد یا شوخ!)"
        ],
        "prosEn": [
          "Supports Gemini, OpenRouter & OpenAI",
          "10 free daily messages out of the box",
          "Personal keys stay strictly local (never exported)",
          "Adapts AI tone to Standard or Witty mode"
        ],
        "consFa": [
          "سهمیه رایگان محدود به ۱۰ پیام در روز است (با کلید رایگان Gemini خودتان نامحدود می‌شود)"
        ],
        "consEn": [
          "Built-in free tier is capped at 10 messages/day (unlimited with your own free Gemini key)"
        ],
        "stepsFa": [
          "آیکون «پنی هوشمند (Pni AI)» را در بالای صفحه بزنید.",
          "سوالتان را بپرسید (مثلاً: برای ۴ ساعت ریاضی و فیزیک امروز برنامه بچین).",
          "برای استفاده نامحدود، در تنظیمات Pni AI سرویس‌دهنده (مثلاً Gemini) و کلید API شخصی‌تان را وارد کنید و تست سرعت بزنید.",
          "پاسخ‌ها را می‌توانید با یک کلیک کپی یا دوباره تولید کنید."
        ],
        "stepsEn": [
          "Tap the Pni AI icon in the header.",
          "Ask your study or planning question.",
          "For unlimited use, add your Gemini/OpenRouter/OpenAI key in Pni AI settings and probe models.",
          "Copy or regenerate replies with one tap."
        ],
        "tipFa": "نکته طلایی: اگر مود لحن برنامه روی «شوخ و تیکه‌دار» باشد، حتی هوش مصنوعی Pni AI هم با همون لحن بامزه جوابتان را می‌دهد!",
        "tipEn": "Pro Tip: Switch the app to Witty/Roast mode and Pni AI automatically matches your playful vibe!",
        "nodesFa": [
          "سوال درسی / برنامه‌ریزی",
          "پروکسی رایگان / کلید محلی",
          "Gemini / OpenRouter",
          "پاسخ سریع با لحن شما"
        ],
        "nodesEn": [
          "Study Prompt",
          "Free Proxy / Local Key",
          "Gemini / OpenRouter",
          "Tone-Matched Reply"
        ],
        "flowLabel": "3 AI Providers • 22s Auto-Fallback"
      },
      {
        "id": "notes",
        "pillFa": "۴. جزوه، فلش‌کارت و پیشرفت",
        "pillEn": "4. Notes, Cards & XP",
        "tag": "MULTIMEDIA NOTES • SPACED FLASHCARDS • 8-TIER FOX • CHRONOTYPE",
        "accent": "#ff8a3d",
        "accent2": "#8b5cf6",
        "titleFa": "جزوه‌های چندرسانه‌ای، فلش‌کارت خودکار و تکامل ۸ سطحی روباه",
        "titleEn": "Multimedia Notes, Auto Flashcards & 8-Tier Fox Evolution",
        "bestForFa": "نگهداری جزوه‌های عکس/ویدیودار، مرور هوشمند و دیدن نمودار واقعی پیشرفت",
        "bestForEn": "Rich study notes, spaced repetition & deep habit analytics",
        "descFa": "در یادداشت‌ها می‌توانید متن، عکس تخته و ویدیو پیوست کنید و با یک کلیک از بخش‌های هایلایت‌شده فلش‌کارت با مرور فاصله‌دار بسازید. در تب پیشرفت هم کرونوتایپ شما (روزخوان یا شب‌خوان)، تقویم ۲۸ روزه و ۸ سطح تکامل روباه نمایش داده می‌شود.",
        "descEn": "Attach photos and videos to notes, auto-extract Spaced-Repetition flashcards from highlights, and track 28-day streaks, Day/Night chronotype, mood trends, and 8 Fox Evolution ranks up to Mythic Fox Legend.",
        "whenFa": "چه زمانی استفاده کنم؟ سر کلاس برای ثبت جزوه و آخر هفته برای مرور فلش‌کارت‌ها و بررسی نمودار پیشرفت.",
        "whenEn": "When to use: In class for notes, before exams for flashcards, and weekly to review progress.",
        "meters": [
          {
            "fa": "جزوه چندرسانه‌ای",
            "en": "Rich Media Notes",
            "val": 96
          },
          {
            "fa": "مرور فاصله‌دار هوشمند",
            "en": "Spaced Repetition",
            "val": 94
          },
          {
            "fa": "عمق آمار و نمودارها",
            "en": "Analytics Depth",
            "val": 98
          },
          {
            "fa": "گیمیفیکیشن روباه",
            "en": "Fox Gamification",
            "val": 100
          }
        ],
        "submodes": [
          {
            "nameFa": "یادداشت چندرسانه‌ای + فلش‌کارت خودکار",
            "nameEn": "Media Notes & Auto Flashcards",
            "tag": "مرور سریع",
            "descFa": "عکس و ویدیو از دوربین/گالری پیوست کنید؛ تیترها و هایلایت‌ها خودکار تبدیل به فلش‌کارت با منطق مرور فاصله‌دار می‌شوند.",
            "descEn": "Attach camera/gallery photos & videos; highlights auto-convert into spaced-repetition flashcards.",
            "whenFa": "برای حفظ فرمول‌ها، لغات زبان و نکات امتحانی.",
            "whenEn": "Perfect for formulas, vocab & exam prep."
          },
          {
            "nameFa": "تحلیل کرونوتایپ و تقویم ۲۸ روزه",
            "nameEn": "Chronotype & 28-Day Streak",
            "tag": "آمار عمیق",
            "descFa": "تشخیص می‌دهد شما روزخوان هستید یا شب‌خوان! همراه با نمودار ۲۴ ساعته، سهم هر درس و روند حال‌وهوای روزانه.",
            "descEn": "Detects Day vs Night Owl chronotype, 24h hourly bars, subject share & daily mood trends.",
            "whenFa": "برای شناخت بهترین ساعت بازدهی مغزتان.",
            "whenEn": "Discover your peak focus hours."
          },
          {
            "nameFa": "تکامل ۸ سطحی روباه + Streak Freeze",
            "nameEn": "8-Tier Fox Evolution & Freeze",
            "tag": "0 → 2000+ XP",
            "descFa": "از «روباه کنجکاو» (۰ XP) تا «اسطوره افسانه‌ای فاکس» (۲۰۰۰+ XP با تاج طلایی و هاله سه‌لایه)؛ به علاوه خرید فریز استمرار با ۱۰۰ امتیاز!",
            "descEn": "Evolve from Curious Kit (0 XP) to Mythic Fox Legend (2000+ XP) + buy Streak Freeze for 100 pts.",
            "whenFa": "وقتی یک روز نتوانستید بخوانید و می‌خواهید استمرارتان نشکند.",
            "whenEn": "Use Streak Freeze on rest days to protect streaks."
          }
        ],
        "prosFa": [
          "استخراج خودکار فلش‌کارت از خود جزوه‌ها بدون دوباره‌کاری",
          "تشخیص علمی کرونوتایپ (شب‌خوان/روزخوان) و سهم درس‌ها",
          "سیستم انگیزشی ۸ سطحی تکامل روباه + Streak Freeze"
        ],
        "prosEn": [
          "Auto-extracts flashcards directly from note highlights",
          "Scientific chronotype & subject-share charts",
          "8-tier Fox Evolution + Streak Freeze protection"
        ],
        "consFa": [
          "پیوست ویدیوهای خیلی سنگین فضای حافظه محلی دستگاه را بیشتر اشغال می‌کند"
        ],
        "consEn": [
          "Attaching large video files uses more local device storage"
        ],
        "stepsFa": [
          "در تب جزوه‌ها یک نوت جدید بسازید و عکس یا متن و هایلایت اضافه کنید.",
          "دکمه «ساخت فلش‌کارت» را بزنید تا کارت‌ها خودکار آماده مرور شوند.",
          "هر روز حس‌وحال (Mood) خود را ثبت کنید و در تب پیشرفت نمودارها و سطح روباهتان را ببینید.",
          "اگر روزی وقت نداشتید، قبل از پایان روز یک Streak Freeze بخرید تا رکوردتان حفظ شود."
        ],
        "stepsEn": [
          "Create a note with highlights, photos, or video clips.",
          "Tap Extract Flashcards to start spaced-repetition review.",
          "Log your daily mood and inspect Progress charts & Fox Rank.",
          "Grab a Streak Freeze (100 pts) whenever you need a guilt-free rest day."
        ],
        "tipFa": "نکته طلایی: با رسیدن به ۲۰۰۰ XP روباه شما به سطح «اسطوره افسانه‌ای فاکس» با تاج سلطنتی طلایی و هاله سه‌لایه می‌رسد!",
        "tipEn": "Pro Tip: Hit 2,000+ XP to unlock the Mythic Fox Legend rank with the triple-aura royal crown!",
        "nodesFa": [
          "جزوه و هایلایت",
          "فلش‌کارت فاصله‌دار",
          "آمار ۲۸ روزه و کرونوتایپ",
          "تکامل ۸ سطحی روباه"
        ],
        "nodesEn": [
          "Notes & Highlights",
          "Spaced Flashcards",
          "28-Day & Chronotype",
          "8-Tier Fox Rank"
        ],
        "flowLabel": "Smart Notes → Flashcards → Mythic Fox"
      },
      {
        "id": "wellness",
        "pillFa": "۵. تنفس، تم‌ها و امنیت",
        "pillEn": "5. Breathing & Security",
        "tag": "6-PETAL BREATHING • 8 SOFT 3D THEMES • PIN LOCK • APK UPDATER",
        "accent": "#36d6c5",
        "accent2": "#8b5cf6",
        "titleFa": "استودیوی تنفس عمیق، ۸ تم Soft 3D، فونت‌ها، قفل PIN و آپدیتر",
        "titleEn": "Breathing Studio, 8 Soft 3D Themes, PIN Lock & Updater",
        "bestForFa": "رفع استرس امتحان در ۲ دقیقه، شخصی‌سازی کامل ظاهر و حفاظت از حریم شخصی",
        "bestForEn": "2-minute stress relief, full aesthetic customization & PIN privacy",
        "descFa": "تب سلامت شامل استودیوی تنفس تمام‌صفحه با گل نورانی ۶ گلبرگی و صدای هارمونیک آفلاین + آکادمی مطالعه است. در تنظیمات هم ۸ تم کامل Soft 3D، ۸ فونت فارسی، قفل PIN امن، بکاپ JSON و آپدیتر مستقیم APK اندروید دارید.",
        "descEn": "Relax with the full-screen 6-petal SVG Breathing Studio and Study Academy, then customize across 8 Soft 3D themes, 8 Persian fonts, constant-time hashed PIN Lock, validated JSON backups, and in-app Android APK updates.",
        "whenFa": "چه زمانی استفاده کنم؟ قبل از امتحان یا وسط مطالعه وقتی خسته و مضطرب شدید، و برای شخصی‌سازی و قفل برنامه.",
        "whenEn": "When to use: Before exams or study breaks to reset your focus, and to secure/theme your workspace.",
        "meters": [
          {
            "fa": "آرامش‌بخشی استودیو تنفس",
            "en": "Breathing Calm",
            "val": 99
          },
          {
            "fa": "تنوع تم و فونت فارسی",
            "en": "Themes & Fonts",
            "val": 100
          },
          {
            "fa": "امنیت PIN و بکاپ",
            "en": "PIN & Backup Safety",
            "val": 98
          },
          {
            "fa": "آپدیت درون‌برنامه‌ای",
            "en": "In-App Updates",
            "val": 95
          }
        ],
        "submodes": [
          {
            "nameFa": "استودیوی تنفس (گل ۶ گلبرگی + صدای آفلاین)",
            "nameEn": "6-Petal Breathing Studio",
            "tag": "رفع استرس",
            "descFa": "الگوهای مربعی (Box)، ۴-۷-۸، برابر و دلخواه همراه با راهنمای صوتی دم/حبس/بازدم کاملاً آفلاین.",
            "descEn": "Box, 4-7-8, Equal, and Custom patterns with offline harmonic inhale/hold/exhale cues.",
            "whenFa": "۲ دقیقه قبل از شروع مطالعه یا امتحان.",
            "whenEn": "2 minutes before study blocks or exams."
          },
          {
            "nameFa": "۸ تم Soft 3D و ۸ فونت فارسی",
            "nameEn": "8 Soft 3D Themes & 8 Fonts",
            "tag": "شخصی‌سازی",
            "descFa": "تم‌های Cosmic Calm (پیش‌فرض)، شفق آرام، کاغذ کرم، کلبه روباه، مهتاب، شکوفه، چای سبز و پاپ‌پاستل + فونت‌های IBM Plex، وزیرمتن، لاله‌زار، روبیک و...",
            "descEn": "Cosmic Calm, Midnight Sage, Warm Paper, Forest Fox, Moonlit, Sakura, Matcha, Candy Pop + 8 Arabic/Persian Google Fonts.",
            "whenFa": "برای تنظیم دقیق ظاهر مطابق سلیقه روز و شب شما.",
            "whenEn": "Match your exact day/night aesthetic."
          },
          {
            "nameFa": "قفل PIN امن، بکاپ JSON و آپدیتر APK",
            "nameEn": "PIN Lock, Backup & Updater",
            "tag": "امنیت",
            "descFa": "قفل صفحه با هش امن زمان‌ثابت، خروجی/ورودی بکاپ JSON اعتبارسنجی‌شده (بدون کلید API) و دانلود/نصب مستقیم نسخه جدید APK در اندروید.",
            "descEn": "Constant-time hashed PIN lock, schema-validated JSON backup, and direct in-app Android APK installer.",
            "whenFa": "برای حفظ حریم یادداشت‌ها و آپدیت راحت بدون سایت.",
            "whenEn": "Protect private notes & stay up to date."
          }
        ],
        "prosFa": [
          "استودیوی تنفس تمام‌صفحه و آفلاین با طراحی مدرن",
          "۸ تم کامل و ۸ فونت فارسی + ۴ مقیاس اندازه متن",
          "قفل PIN امن و بکاپ JSON بدون ذخیره کلیدهای محرمانه",
          "آپدیتر مستقیم APK داخل خود اپلیکیشن اندروید"
        ],
        "prosEn": [
          "Offline full-screen Breathing Studio",
          "8 themes, 8 Persian fonts & 4 text scales",
          "Secure PIN lock & safe JSON backups",
          "Direct in-app Android APK updater"
        ],
        "consFa": [
          "اگر رمز PIN را فراموش کنید، به دلیل ذخیره محلی بدون سرور، قابل بازیابی از ایمیل نیست"
        ],
        "consEn": [
          "Because data is 100% local, forgotten PINs cannot be reset via email"
        ],
        "stepsFa": [
          "برای کاهش استرس وارد تب سلامت شوید، الگوی ۴-۷-۸ یا مربعی را بزنید و با گل نورانی نفس بکشید.",
          "در مرکز تنظیمات، تم دلخواه (مثلاً Cosmic Calm یا کاغذ کرم) و فونت محبوبتان را انتخاب کنید.",
          "در بخش امنیت، قفل PIN را فعال کرده و هر ماه یک بکاپ JSON بگیرید.",
          "برای آپدیت، گزینه «بررسی نسخه جدید» را بزنید تا APK مستقیم دانلود و نصب شود."
        ],
        "stepsEn": [
          "Open Wellness → Breathing Studio and try Box or 4-7-8.",
          "Open Settings Hub to customize theme, font, and celebration chime.",
          "Enable PIN Lock and export a monthly JSON backup.",
          "Tap Check for Updates to download & install new Android APKs in-app."
        ],
        "tipFa": "نکته طلایی: قبل از خواب الگوی تنفس «۴-۷-۸» را با صدای هارمونیک آفلاین امتحان کنید؛ ضربان قلب و استرس را ظرف ۲ دقیقه پایین می‌آورد!",
        "tipEn": "Pro Tip: Try the 4-7-8 pattern with harmonic audio before sleep to unwind in under 2 minutes!",
        "nodesFa": [
          "استودیوی تنفس / آکادمی",
          "۸ تم و ۸ فونت",
          "قفل PIN و بکاپ JSON",
          "آپدیتر مستقیم APK"
        ],
        "nodesEn": [
          "Breathing & Academy",
          "8 Themes & 8 Fonts",
          "PIN & JSON Backup",
          "In-App APK Updater"
        ],
        "flowLabel": "Wellness + Soft 3D Dark + Privacy"
      }
    ]
  },
  "bebineem": {
    "modules": [
      {
        "id": "sync",
        "pillFa": "۱. همگام‌سازی و وای‌فای محلی",
        "pillEn": "1. Sync & Wi-Fi Stream",
        "tag": "NTP SOFT SYNC • ZERO DATA LOCAL FILE • HOME WI-FI SERVER",
        "accent": "#10b981",
        "accent2": "#38bdf8",
        "titleFa": "تماشای هم‌زمان با فایل محلی (مصرف نت ≈ ۰) و سرور وای‌فای خانه",
        "titleEn": "Zero-Data Local Sync & Home Wi-Fi Stream Server",
        "bestForFa": "دیدن فیلم 4K/MKV کنار دوستان با مصرف اینترنت تقریباً صفر و هماهنگی دقیق میلی‌ثانیه‌ای",
        "bestForEn": "Watching 4K/MKV movies together with near-zero internet data & millisecond NTP sync",
        "descFa": "اگر فیلم را هر دو روی دستگاهتان دارید (یا لینک مستقیم دارید)، ببینیم فقط فرمان Play/Pause و زمان دقیق را با همگام‌سازی ساعت NTP ردوبدل می‌کند! حتی در خانه می‌توانید روی یک گوشی فیلم را انتخاب کنید و با «سرور وای‌فای محلی» بدون مصرف اینترنت روی گوشی‌ها و لپ‌تاپ‌های دیگر پخش کنید.",
        "descEn": "When everyone has the local file (or a direct URL), Bebineem syncs only tiny NTP timestamps—using near-zero data. On home Wi-Fi, the app's built-in HTTP Range server streams directly to nearby devices with zero internet usage.",
        "whenFa": "چه زمانی استفاده کنم؟ وقتی فایل فیلم را دارید و بالاترین کیفیت ممکن (MKV/x265/4K) را بدون لگ و بدون مصرف حجم اینترنت می‌خواهید.",
        "whenEn": "When to use: When you have the movie file and want lossless 4K/MKV quality with near-zero data.",
        "meters": [
          {
            "fa": "کیفیت تصویر (اصلی فایل)",
            "en": "Native File Quality",
            "val": 100
          },
          {
            "fa": "صرفه‌جویی در اینترنت",
            "en": "Data Savings",
            "val": 99
          },
          {
            "fa": "دقت همگام‌سازی NTP",
            "en": "NTP Sync Precision",
            "val": 98
          },
          {
            "fa": "اشتراک وای‌فای خانه",
            "en": "Home Wi-Fi Stream",
            "val": 96
          }
        ],
        "submodes": [
          {
            "nameFa": "پخش فایل محلی (مصرف نت ≈ ۰)",
            "nameEn": "Local File Mode (~0 MB)",
            "tag": "بهترین کیفیت",
            "descFa": "هیچ فیلمی آپلود نمی‌شود! هر نفر فایل خودش را باز می‌کند، ببینیم اختلاف طول فایل را چک می‌کند و با تغییر سرعت نرم (برای اختلاف زیر ۱ ثانیه) همه را هم‌زمان نگه می‌دارد.",
            "descEn": "Zero video upload—everyone opens their local file and soft NTP playback-rate sync keeps everyone aligned.",
            "whenFa": "برای تماشای فیلم‌های باکیفیت با دوستان از راه دور.",
            "whenEn": "Best for high-bitrate movies with remote friends."
          },
          {
            "nameFa": "توقف خودکار بافر + شمارش ۳-۲-۱",
            "nameEn": "Auto-Pause Buffer & 3-2-1",
            "tag": "هوشمند",
            "descFa": "اگر اینترنت یکی از اعضا بافر کرد، پخش برای همه مکث می‌کند تا آماده شود؛ و با دکمه ۳-۲-۱ شروع هیجان‌انگیز هماهنگ می‌سازید.",
            "descEn": "Automatically pauses everyone if someone buffers, plus a synced 3-2-1 start countdown.",
            "whenFa": "برای اینکه هیچ‌کس از صحنه‌های مهم عقب نماند.",
            "whenEn": "Keeps everyone on the exact same frame."
          },
          {
            "nameFa": "سرور محلی وای‌فای (توکن امن یک‌بارمصرف)",
            "nameEn": "Local Wi-Fi Stream Server",
            "tag": "اپ اندروید/ویندوز",
            "descFa": "در اپلیکیشن فلاتر، فیلم را روی وای‌فای خانه با HTTP Range و توکن تصادفی یک‌بارمصرف (?t=...) فقط برای همان فایل انتخاب‌شده پخش می‌کند.",
            "descEn": "Built-in HTTP Range server shares only the chosen movie over home Wi-Fi using a one-time random token.",
            "whenFa": "وقتی با خانواده یا هم‌اتاقی روی یک مودم هستید.",
            "whenEn": "Watch together on home Wi-Fi with zero internet."
          }
        ],
        "prosFa": [
          "مصرف اینترنت تقریباً صفر و کیفیت ۱۰۰٪ اصلی فیلم",
          "تشخیص اختلاف زمان نسخه فایل‌ها و همگام‌سازی نرم بدون پرش آزاردهنده",
          "سرور وای‌فای محلی امن با توکن یک‌بارمصرف",
          "پشتیبانی کامل از MKV، x265، AC3 و چندزبانه در اپ Flutter"
        ],
        "prosEn": [
          "Near-zero data usage & 100% original file quality",
          "Soft drift correction with no jarring seeks",
          "Secure one-time-token home Wi-Fi streaming",
          "Full MKV, x265, AC3 & multi-audio support in Flutter app"
        ],
        "consFa": [
          "در حالت فایل محلی، همه اعضا باید فایل فیلم را روی دستگاه خودشان داشته باشند (اگر ندارند از حالت پخش زنده پورت ۴۴۳ استفاده کنید!)"
        ],
        "consEn": [
          "In local-file mode everyone needs the file (if only the host has it, use Port-443 Live Broadcast!)"
        ],
        "stepsFa": [
          "سایت یا اپلیکیشن ببینیم را باز کنید و روی «ساخت اتاق جدید» بزنید.",
          "لینک دعوت هوشمند (یا کد اتاق) را برای دوستانتان بفرستید.",
          "فایل فیلم محلی (یا لینک مستقیم) را انتخاب کنید؛ دوستان هم فایلشان را انتخاب می‌کنند.",
          "دکمه ۳-۲-۱ یا Play را بزنید تا فیلم همزمان برای همه شروع شود!"
        ],
        "stepsEn": [
          "Open Bebineem (Web or App) and create a room.",
          "Share the smart invite link or room code.",
          "Select your local movie file (or direct URL).",
          "Hit 3-2-1 Countdown or Play to watch in perfect sync!"
        ],
        "tipFa": "نکته طلایی: اگر نسخه فایل شما و دوستتان چند ثانیه تفاوت داشت، ببینیم خودش اختلاف طول فایل (Duration Mismatch) را بهتان هشدار می‌دهد!",
        "tipEn": "Pro Tip: Bebineem automatically detects and warns you if guests loaded a slightly different cut/duration!",
        "nodesFa": [
          "انتخاب فایل محلی",
          "همگام‌سازی ساعت NTP",
          "کنترل نرم سرعت و بافر",
          "پخش دقیق هم‌زمان"
        ],
        "nodesEn": [
          "Pick Local File",
          "NTP Clock Sync",
          "Soft Rate & Buffer Guard",
          "Frame-Accurate Sync"
        ],
        "flowLabel": "Zero-Upload NTP Sync • Home Wi-Fi"
      },
      {
        "id": "live",
        "pillFa": "۲. پخش زنده بدون فیلترشکن",
        "pillEn": "2. Port-443 Live Stream",
        "tag": "PORT 443 WSS RELAY • NO VPN NEEDED • MEDIARECORDER + MSE",
        "accent": "#38bdf8",
        "accent2": "#a855f7",
        "titleFa": "پخش زنده پنجره فیلم / فایل روی پورت ۴۴۳ (بدون نیاز به فیلترشکن!)",
        "titleEn": "Live Window/Movie Broadcast over Port 443 (Zero VPN Required)",
        "bestForFa": "وقتی فقط میزبان فیلم را دارد و دوستان می‌خواهند مستقیم بدون دانلود و بدون فیلترشکن ببینند",
        "bestForEn": "When only the host has the movie and guests want instant viewing with zero VPN",
        "descFa": "یکی از خاص‌ترین قابلیت‌های ببینیم: به‌جای WebRTC که در ایران اغلب فیلتر است یا قطع می‌شود، میزبان پنجره فیلم یا فایل را با MediaRecorder به بسته‌های WebM تبدیل کرده و از روی پورت ۴۴۳ (WSS امن) زنده برای مهمان‌ها پخش می‌کند — کاملاً بدون نیاز به فیلترشکن!",
        "descEn": "Instead of brittle WebRTC UDP that gets blocked, the host captures the movie window or file via MediaRecorder and relays binary WebM chunks over Port-443 HTTPS/WSS directly into guests' MediaSource (MSE) player—zero VPN required!",
        "whenFa": "چه زمانی استفاده کنم؟ وقتی دوستتان فایل فیلم را دانلود نکرده و می‌خواهید همان لحظه از روی سیستم شما فیلم یا یوتیوب/سایت را زنده ببیند.",
        "whenEn": "When to use: When guests don't have the file and want to watch your movie window live right away.",
        "meters": [
          {
            "fa": "کارکرد بدون فیلترشکن",
            "en": "Works Without VPN",
            "val": 99
          },
          {
            "fa": "راحتی برای مهمان‌ها",
            "en": "Guest Simplicity",
            "val": 100
          },
          {
            "fa": "ثبات روی پورت ۴۴۳",
            "en": "Port-443 Reliability",
            "val": 95
          },
          {
            "fa": "سرعت شروع پخش",
            "en": "Instant Start",
            "val": 92
          }
        ],
        "submodes": [
          {
            "nameFa": "رله باینری پورت ۴۴۳ (WSS + MSE)",
            "nameEn": "Port-443 WSS Binary Relay",
            "tag": "بدون فیلترشکن",
            "descFa": "ویدیو و صدا در قالب باینری WebM روی پورت استاندارد ۴۴۳ منتقل می‌شود و در مرورگر مهمان بدون نیاز به هیچ پلاگین یا VPN پخش می‌شود.",
            "descEn": "Streams binary WebM video+audio over standard Port 443 directly into guests' browsers.",
            "whenFa": "وقتی WebRTC معمولی روی اینترنت شما وصل نمی‌شود.",
            "whenEn": "Works reliably even on strict NAT/ISPs."
          },
          {
            "nameFa": "پشتیبانی از TURN / ICE",
            "nameEn": "STUN / TURN Ready",
            "tag": "ExpressTURN",
            "descFa": "سرور ببینیم اندپوینت اختصاصی /ice-config با ExpressTURN دارد تا در شبکه‌های سخت هم اتصال پایدار بماند.",
            "descEn": "Dedicated /ice-config endpoint backed by ExpressTURN for hard NAT traversal.",
            "whenFa": "به‌صورت خودکار توسط سرور مدیریت می‌شود.",
            "whenEn": "Managed automatically by the server."
          }
        ],
        "prosFa": [
          "کارکرد روان در ایران بدون نیاز به فیلترشکن (پورت ۴۴۳)",
          "مهمان‌ها نیازی به دانلود فایل فیلم یا نصب هیچ برنامه‌ای ندارند",
          "مناسب پخش فیلم، سریال، انیمه یا حتی اسکرین‌شیر پنجره مرورگر"
        ],
        "prosEn": [
          "Works smoothly without VPN over Port 443",
          "Zero downloads or app installs required for guests",
          "Great for movies, anime, or browser window sharing"
        ],
        "consFa": [
          "نسبت به حالت فایل محلی، به اینترنت آپلود خوب از سمت میزبان نیاز دارد",
          "سقف هر بسته پخش زنده ۱.۵ مگابایت برای جلوگیری از فشار DoS است"
        ],
        "consEn": [
          "Requires decent upload bandwidth on the host's side",
          "Chunk size capped at 1.5 MB for server DoS protection"
        ],
        "stepsFa": [
          "میزبان اتاق را در نسخه وب ببینیم باز می‌کند و لینک را برای مهمان‌ها می‌فرستد.",
          "میزبان دکمه «پخش زنده پنجره / فایل» را می‌زند و پنجره فیلم (یا تب مرورگر) را با تیک اشتراک صدا انتخاب می‌کند.",
          "مهمان‌ها فقط لینک را باز می‌کنند و تصویر زنده + صدا مستقیم در صفحه پخش می‌شود.",
          "با دکمه توقف پخش زنده، هر لحظه می‌توانید به حالت فایل محلی برگردید."
        ],
        "stepsEn": [
          "Host creates a room on Bebineem Web and shares the invite link.",
          "Host clicks Live Broadcast and selects the movie window/tab with audio enabled.",
          "Guests open the link and watch live with zero setup.",
          "Stop broadcast anytime to return to local sync."
        ],
        "tipFa": "نکته طلایی: هنگام انتخاب پنجره یا تب برای پخش زنده در کروم/اج، حتماً تیک «Also share audio / اشتراک صدا» را روشن کنید تا صدای فیلم هم برود!",
        "tipEn": "Pro Tip: Always check 'Share tab/system audio' in Chrome/Edge so guests hear the movie audio!",
        "nodesFa": [
          "پنجره فیلم میزبان",
          "MediaRecorder (WebM)",
          "رله امن پورت ۴۴۳ (WSS)",
          "پخش زنده مهمان (MSE)"
        ],
        "nodesEn": [
          "Host Movie Window",
          "MediaRecorder (WebM)",
          "Port-443 WSS Relay",
          "Guest Live Player (MSE)"
        ],
        "flowLabel": "Port-443 Binary Relay • Zero VPN"
      },
      {
        "id": "social",
        "pillFa": "۳. ویس، چت و زیرنویس فارسی",
        "pillEn": "3. Voice, Chat & Subtitles",
        "tag": "OPUS PORT-443 VOICE • SIDE CHAT • PERSIAN SRT FIXER • POLLS",
        "accent": "#ff6a1a",
        "accent2": "#10b981",
        "titleFa": "ویس‌چت ۴۴۳، چت کنار ویدیو در تمام‌صفحه و اصلاح خودکار زیرنویس فارسی",
        "titleEn": "Port-443 Voice Chat, Fullscreen Side Chat & Persian SRT Auto-Fixer",
        "bestForFa": "حس واقعی سینما کنار دوستان: حرف زدن زنده، چت روی تمام‌صفحه و زیرنویس فارسی بی‌نقص",
        "bestForEn": "True watch-party feel: live voice, Kick-style fullscreen chat & crisp Persian subtitles",
        "descFa": "دیگر نیازی نیست همزمان دیسکورد باز کنید یا زیرنویس به‌هم‌ریخته را دستی تبدیل کنید! ببینیم ویس‌چت Opus روی پورت ۴۴۳، چت کشویی کنار ویدیو در تمام‌صفحه، واکنش‌های متنی سریع، ایموجی شناور، نظرسنجی، صف پخش و اصلاح خودکار زیرنویس فارسی (Windows-1256 به UTF-8) را یک‌جا دارد.",
        "descEn": "Skip running Discord alongside your movie: Bebineem packs Port-443 Opus voice chat with mute, Kick/YouTube-Live fullscreen side chat, quick reactions, floating emojis, polls, watch queue, Cinema Mode, and an automatic Windows-1256→UTF-8 Persian SRT fixer.",
        "whenFa": "چه زمانی استفاده کنم؟ در تمام طول فیلم برای گپ زدن، واکنش نشان دادن به صحنه‌های خفن و انتخاب فیلم بعدی با نظرسنجی.",
        "whenEn": "When to use: Throughout your watch party for talking, reacting, and voting on the next movie.",
        "meters": [
          {
            "fa": "ویس‌چت بدون فیلترشکن",
            "en": "Zero-VPN Voice Chat",
            "val": 97
          },
          {
            "fa": "اصلاح خودکار زیرنویس",
            "en": "Persian SRT Auto-Fix",
            "val": 100
          },
          {
            "fa": "تجربه چت تمام‌صفحه",
            "en": "Fullscreen Side Chat",
            "val": 98
          },
          {
            "fa": "ابزارهای تعاملی اتاق",
            "en": "Polls & Watch Queue",
            "val": 95
          }
        ],
        "submodes": [
          {
            "nameFa": "ویس‌چت زنده Opus روی پورت ۴۴۳",
            "nameEn": "Port-443 Opus Voice Chat",
            "tag": "بدون فیلترشکن",
            "descFa": "صدای شفاف با کدک Opus روی پورت ۴۴۳ همراه با دکمه سریع میوت/آنمیوت بدون نیاز به دیسکورد یا فیلترشکن.",
            "descEn": "Clear Opus voice streaming over Port 443 with quick mute/unmute—no Discord or VPN needed.",
            "whenFa": "برای حرف زدن حین فیلم با دوستان.",
            "whenEn": "Talk live with friends during the movie."
          },
          {
            "nameFa": "چت کشویی تمام‌صفحه + حالت سینما (🌙)",
            "nameEn": "Fullscreen Side Chat & Cinema",
            "tag": "سبک Kick/YT",
            "descFa": "در حالت تمام‌صفحه چت به‌صورت کشویی کنار ویدیو باز می‌شود، همراه با ساعت پیام (HH:MM)، دکمه‌های واکنش سریع (😍 این صحنه رو!) و ایموجی شناور.",
            "descEn": "Slide-out fullscreen side chat with timestamps, quick reaction buttons, floating emojis & Cinema Mode.",
            "whenFa": "برای خواندن و نوشتن پیام بدون خارج شدن از تمام‌صفحه.",
            "whenEn": "Chat seamlessly without leaving fullscreen."
          },
          {
            "nameFa": "اصلاح خودکار زیرنویس فارسی + تأخیر ±0.5s",
            "nameEn": "Persian SRT Fixer & Offset",
            "tag": "UTF-8 خودکار",
            "descFa": "زیرنویس‌های فارسی به‌هم‌ریخته (Windows-1256) را خودکار به UTF-8 خوانا تبدیل می‌کند و با دکمه ±0.5s هماهنگش می‌کند (سقف ۵۱۲ کیلوبایت).",
            "descEn": "Auto-fixes garbled Windows-1256 Persian SRTs to UTF-8 with ±0.5s live offset controls.",
            "whenFa": "هر وقت فایل زیرنویس .srt را در اتاق آپلود کنید.",
            "whenEn": "Works automatically on any uploaded .srt file."
          },
          {
            "nameFa": "نظرسنجی داخل اتاق + صف پخش (Queue)",
            "nameEn": "Room Polls & Watch Queue",
            "tag": "گروهی",
            "descFa": "برای انتخاب فیلم بعدی نظرسنجی بسازید و چند لینک یا قسمت سریال را در صف پخش بچینید.",
            "descEn": "Create live polls to vote on the next movie and line up episodes in the shared queue.",
            "whenFa": "برای شب‌های فیلم گروهی و ماراتن سریال.",
            "whenEn": "Great for group movie nights & series marathons."
          }
        ],
        "prosFa": [
          "ویس‌چت مستقیم داخل اتاق روی پورت ۴۴۳ بدون فیلترشکن",
          "حل همیشگی مشکل زیرنویس فارسی به‌هم‌ریخته با یک کلیک",
          "چت کنار ویدیو در حالت تمام‌صفحه + حالت سینما",
          "نظرسنجی، صف پخش و ایموجی‌های شناور زنده"
        ],
        "prosEn": [
          "Built-in Port-443 voice chat with zero VPN",
          "Auto-fixes broken Persian SRT encodings instantly",
          "Kick/YouTube-Live style fullscreen side chat",
          "Live polls, watch queue & floating reactions"
        ],
        "consFa": [
          "سقف حجم فایل زیرنویس برای امنیت سرور ۵۱۲ کیلوبایت است (که برای هر فیلمی بیش از حد کافیست)"
        ],
        "consEn": [
          "Subtitle uploads are capped at 512 KB for server safety (plenty for any movie)"
        ],
        "stepsFa": [
          "برای حرف زدن، دکمه میکروفون (ویس‌چت) را بزنید و هر وقت خواستید میوت کنید.",
          "فایل زیرنویس .srt را انتخاب کنید تا خودکار فارسی تمیز شود و برای همه اعضای اتاق نمایش داده شود.",
          "اگر زیرنویس جلو یا عقب بود، با دکمه‌های +0.5s و -0.5s دقیق تنظیمش کنید.",
          "در تمام‌صفحه از دکمه چت کناری، واکنش‌های سریع و حالت 🌙 سینما استفاده کنید."
        ],
        "stepsEn": [
          "Tap Join Voice to talk over Port 443 and mute anytime.",
          "Upload any .srt file—it auto-fixes Persian encoding and syncs to all guests.",
          "Fine-tune subtitle timing with ±0.5s controls.",
          "Toggle fullscreen side chat, quick reactions, and 🌙 Cinema Mode."
        ],
        "tipFa": "نکته طلایی: در نسخه ویندوز می‌توانید با کلیدهای میانبر Space (پخش/مکث)، ←/→ (عقب/جلو)، F (تمام‌صفحه) و M (بی‌صدا) مثل یک پلیر حرفه‌ای کنترل کنید!",
        "tipEn": "Pro Tip: On Windows, use Space (Play/Pause), Left/Right (Seek), F (Fullscreen), and M (Mute)!",
        "nodesFa": [
          "میکروفون / چت / SRT",
          "اصلاح UTF-8 و Opus",
          "رله پورت ۴۴۳",
          "چت تمام‌صفحه و زیرنویس"
        ],
        "nodesEn": [
          "Mic / Chat / SRT",
          "UTF-8 Fixer & Opus",
          "Port-443 Relay",
          "Fullscreen Chat & Subs"
        ],
        "flowLabel": "Voice + Side Chat + Auto Persian SRT"
      },
      {
        "id": "security",
        "pillFa": "۴. کنترل میزبان، امنیت و اپ",
        "pillEn": "4. Host Controls & Security",
        "tag": "IN-MEMORY ZERO STORAGE • HOST APPROVAL • MEDIA_KIT • FOX UPDATER",
        "accent": "#10b981",
        "accent2": "#fbbf24",
        "titleFa": "کنترل کامل میزبان، حریم خصوصی ۱۰۰٪ و اپلیکیشن اندروید/ویندوز",
        "titleEn": "Host Controls, 100% Privacy & Flutter Android/Windows App",
        "bestForFa": "مدیریت امن اتاق‌های خصوصی بدون ثبت‌نام و پخش بی‌نقص تمام فرمت‌های فیلم",
        "bestForEn": "Private zero-signup rooms with full host moderation & universal codec playback",
        "descFa": "سرور ببینیم کاملاً درون‌حافظه‌ای (In-Memory) و بدون دیتابیس است؛ یعنی هیچ فیلم، چت یا اطلاعات کاربری ذخیره نمی‌شود! میزبان هم کنترل کامل (تأیید ورود، فقط میزبان، اخراج و بستن اتاق) دارد و اپ Flutter اندروید و ویندوز با موتور media_kit و آپدیتر روباه سبک دیسکورد آماده است.",
        "descEn": "Bebineem's server is 100% in-memory with zero database—no movies, chats, or accounts are ever stored. Hosts get approval mode, host-only controls, and kick tools, while the Flutter app delivers universal MKV/x265 playback via media_kit and a Discord-style Fox resumable updater.",
        "whenFa": "چه زمانی استفاده کنم؟ وقتی اتاق خصوصی با خانواده/دوستان می‌سازید یا می‌خواهید فایل‌های سنگین MKV/x265 را روی اندروید و ویندوز پخش کنید.",
        "whenEn": "When to use: For private rooms with moderation, or whenever you want native MKV/x265/AC3 playback.",
        "meters": [
          {
            "fa": "حریم خصوصی (بدون ذخیره)",
            "en": "Zero-Storage Privacy",
            "val": 100
          },
          {
            "fa": "کنترل و امنیت اتاق",
            "en": "Host Moderation",
            "val": 98
          },
          {
            "fa": "پشتیبانی فرمت‌ها (MKV/x265)",
            "en": "Codec Support",
            "val": 99
          },
          {
            "fa": "آپدیتر سبک دیسکورد",
            "en": "Fox Resumable Updater",
            "val": 97
          }
        ],
        "submodes": [
          {
            "nameFa": "کنترل‌های میزبان (تأیید ورود، قفل کنترل، اخراج)",
            "nameEn": "Host Moderation Suite",
            "tag": "اختیار میزبان",
            "descFa": "حالت «فقط میزبان» (مهمان‌ها نتوانند فیلم را جلو/عقب ببرند)، «تأیید ورود مهمان» (بنر قبول/رد)، اخراج کاربر و بستن کامل اتاق برای همه.",
            "descEn": "Host-only playback control, guest join-approval banner, kick member, and close room for all.",
            "whenFa": "برای اتاق‌های شلوغ یا کاملاً خصوصی.",
            "whenEn": "Essential for private or group watch parties."
          },
          {
            "nameFa": "امنیت چندلایه و حریم خصوصی ۱۰۰٪",
            "nameEn": "In-Memory & XSS/DoS Shield",
            "tag": "بدون ثبت‌نام",
            "descFa": "نیازی به ایمیل یا شماره نیست؛ اتاق‌های خالی بعد از ۲ دقیقه (فرصت سوییچ اپ موبایل) و غیرفعال‌ها بعد از ۲ ساعت خودکار پاک می‌شوند؛ همراه با محافظت کامل XSS و DoS.",
            "descEn": "Zero sign-up; empty rooms expire after 2 min (grace period) and idle rooms after 2 hours, with full XSS/DoS & HTTP security headers.",
            "whenFa": "همیشه به‌طور خودکار در سرور فعال است.",
            "whenEn": "Always enforced on the server."
          },
          {
            "nameFa": "اپلیکیشن Flutter (media_kit + آپدیتر روباه)",
            "nameEn": "Flutter App + Fox Updater",
            "tag": "اندروید و ویندوز",
            "descFa": "پخش همه‌کاره MKV/x265/AC3 و ترک‌های صوتی چندزبانه + آپدیتر درون‌برنامه‌ای سبک دیسکورد با انیمیشن روباه و دانلود قابل ادامه (فقط از GitHub رسمی).",
            "descEn": "Universal MKV/x265/AC3 playback via media_kit + Discord-style animated Fox resumable updater locked strictly to official GitHub HTTPS.",
            "whenFa": "وقتی فیلم‌های MKV یا چندزبانه می‌بینید (مرورگرها MKV/AC3 را کامل پخش نمی‌کنند).",
            "whenEn": "Best choice for MKV, x265, and multi-audio movies."
          }
        ],
        "prosFa": [
          "صفر ثبت‌نام، صفر دیتابیس و صفر ذخیره فایل یا پیام",
          "کنترل کامل میزبان با تأیید ورود و حالت فقط میزبان",
          "پخش تمام فرمت‌های حرفه‌ای (MKV/x265/AC3) در اپ اندروید و ویندوز",
          "آپدیتر درون‌برنامه‌ای روباه با دانلود قابل ادامه"
        ],
        "prosEn": [
          "Zero sign-up, zero database, zero stored files/chats",
          "Complete host moderation & join-approval controls",
          "Plays MKV/x265/AC3 & multi-audio in Android/Windows app",
          "Animated Fox resumable in-app updater"
        ],
        "consFa": [
          "مرورگرهای وب به ذات خود کدک‌های MKV/AC3/x265 را محدود پخش می‌کنند (برای این فرمت‌ها اپ اندروید یا ویندوز ببینیم عالی است)"
        ],
        "consEn": [
          "Web browsers natively restrict MKV/AC3/x265—use the Bebineem Android/Windows app for those files"
        ],
        "stepsFa": [
          "برای استفاده سریع بدون نصب، نسخه وب ببینیم را باز کنید.",
          "برای فیلم‌های MKV/x265 یا سرور وای‌فای خانه، نسخه اندروید (arm64-v8a) یا ویندوز ZIP را از صفحه Releases دانلود کنید.",
          "داخل اتاق از منوی تنظیمات، حالت «فقط میزبان» یا «تأیید ورود مهمان» را هرطور دوست دارید روشن کنید.",
          "نسخه‌های بعدی اپلیکیشن به‌طور خودکار در صفحه انیمیشن روباه آپدیت می‌شوند!"
        ],
        "stepsEn": [
          "Open Bebineem Web for instant zero-install viewing.",
          "Download Android (arm64-v8a) or Windows ZIP from Releases for MKV/x265 & Wi-Fi streaming.",
          "Toggle Host-Only Control or Join Approval inside room settings.",
          "Future updates download automatically via the Fox Updater screen!"
        ],
        "tipFa": "نکته طلایی: اگر وسط فیلم در موبایل ۲ دقیقه رفتید تلگرام یا جواب پیام دادید نگران نباشید؛ اتاق با Grace Period دو دقیقه‌ای زنده می‌ماند و دوباره وصل می‌شوید!",
        "tipEn": "Pro Tip: Switching apps briefly on mobile won't kill your room—the 2-minute grace period keeps it alive!",
        "nodesFa": [
          "اتاق خصوصی بدون ثبت‌نام",
          "تأیید میزبان + XSS/DoS",
          "media_kit / وب",
          "پاک‌سازی خودکار حافظه"
        ],
        "nodesEn": [
          "Zero-Signup Room",
          "Host Guard + XSS/DoS",
          "media_kit / Web",
          "Auto Memory Wipe"
        ],
        "flowLabel": "100% In-Memory • Zero-Tracking Cinema"
      }
    ]
  }
};

  let activeApp = "pnifox";
  let activeModId = "aether";

  function buildMotionSvg(m, isEn) {
    const nodes = isEn ? m.nodesEn : m.nodesFa;
    const c1 = m.accent;
    const c2 = m.accent2;
    return `
      <svg class="mg-svg" viewBox="0 0 880 210" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="${m.tag}">
        <defs>
          <linearGradient id="mgGrad" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stop-color="${c1}" />
            <stop offset="100%" stop-color="${c2}" />
          </linearGradient>
          <filter id="mgGlow" x="-30%" y="-30%" width="160%" height="160%">
            <feGaussianBlur stdDeviation="5" result="blur" />
            <feMerge>
              <feMergeNode in="blur" />
              <feMergeNode in="SourceGraphic" />
            </feMerge>
          </filter>
          <path id="pktPath1" d="M 110 92 L 330 92 L 550 92 L 770 92" />
          <path id="pktPath2" d="M 770 116 L 550 116 L 330 116 L 110 116" />
        </defs>
        <rect x="26" y="18" width="828" height="174" rx="18" fill="rgba(11,17,32,0.55)" stroke="rgba(255,255,255,0.07)" />
        <rect x="265" y="28" width="350" height="24" rx="12" fill="rgba(255,255,255,0.05)" stroke="rgba(255,255,255,0.1)" />
        <text x="440" y="44" text-anchor="middle" fill="#cbd5e1" font-size="11.5" font-weight="700" font-family="Vazirmatn, sans-serif">${m.flowLabel}</text>
        <line x1="110" y1="92" x2="770" y2="92" stroke="url(#mgGrad)" stroke-width="3" stroke-opacity="0.32" />
        <line x1="110" y1="92" x2="770" y2="92" stroke="url(#mgGrad)" stroke-width="3" class="mg-flow-line" />
        <line x1="110" y1="116" x2="770" y2="116" stroke="url(#mgGrad)" stroke-width="2" stroke-opacity="0.22" />
        <line x1="770" y1="116" x2="110" y2="116" stroke="${c2}" stroke-width="2" stroke-opacity="0.7" class="mg-flow-line-slow" />
        <circle r="6" fill="${c1}" filter="url(#mgGlow)">
          <animateMotion dur="2.6s" repeatCount="indefinite"><mpath href="#pktPath1" /></animateMotion>
        </circle>
        <circle r="5" fill="#fff" opacity="0.9">
          <animateMotion dur="2.6s" begin="1.3s" repeatCount="indefinite"><mpath href="#pktPath1" /></animateMotion>
        </circle>
        <circle r="4.5" fill="${c2}" filter="url(#mgGlow)">
          <animateMotion dur="3.1s" repeatCount="indefinite"><mpath href="#pktPath2" /></animateMotion>
        </circle>
        ${[110, 330, 550, 770].map((cx, i) => `
          <g>
            <circle cx="${cx}" cy="104" r="30" fill="none" stroke="${i % 2 === 0 ? c1 : c2}" stroke-opacity="0.35" stroke-width="2" class="mg-pulse-ring" style="animation-delay:${i * 0.45}s" />
            <circle cx="${cx}" cy="104" r="26" fill="#0b1120" stroke="${i % 2 === 0 ? c1 : c2}" stroke-width="2.4" />
            <text x="${cx}" y="109" text-anchor="middle" fill="#f8fafc" font-size="14" font-weight="900" font-family="Vazirmatn, sans-serif">0${i + 1}</text>
            <text x="${cx}" y="158" text-anchor="middle" fill="#f8fafc" font-size="12.5" font-weight="800" font-family="Vazirmatn, sans-serif">${nodes[i]}</text>
          </g>
        `).join("")}
      </svg>
    `;
  }

  function renderPills() {
    const nav = document.getElementById("module-nav");
    if (!nav) return;
    const isEn = document.documentElement.lang === "en";
    const mods = APPS[activeApp].modules;
    nav.innerHTML = mods.map((m) => `
      <button class="module-pill ${m.id === activeModId ? "active" : ""}" type="button" data-mod="${m.id}">
        <span class="mod-dot"></span>
        <span>${isEn ? m.pillEn : m.pillFa}</span>
      </button>
    `).join("");

    nav.querySelectorAll(".module-pill").forEach((btn) => {
      btn.addEventListener("click", () => {
        renderModule(activeApp, btn.getAttribute("data-mod"));
        if (history.replaceState) history.replaceState(null, "", `#${activeApp}/${activeModId}`);
      });
    });
  }

  function renderModule(appKey, modId) {
    if (!APPS[appKey]) appKey = "pnifox";
    activeApp = appKey;
    const mods = APPS[activeApp].modules;
    const found = mods.find((x) => x.id === modId) || mods[0];
    activeModId = found.id;
    const isEn = document.documentElement.lang === "en";

    document.querySelectorAll("#app-switcher .app-switch-btn").forEach((b) => {
      b.classList.toggle("active", b.getAttribute("data-app") === activeApp);
    });

    renderPills();

    const titleEl = document.getElementById("mg-title");
    const tagEl = document.getElementById("mg-tag");
    const svgWrap = document.getElementById("mg-svg-wrap");
    const bestEl = document.getElementById("mg-bestfor-badge");
    const descEl = document.getElementById("mg-desc");
    const whenEl = document.getElementById("mg-when");
    const metersEl = document.getElementById("mg-meters");
    const subGrid = document.getElementById("mg-submodes-grid");
    const subCount = document.getElementById("mg-submodes-count");
    const prosEl = document.getElementById("mg-pros");
    const consEl = document.getElementById("mg-cons");
    const stepsEl = document.getElementById("mg-steps");
    const tipEl = document.getElementById("mg-tip");

    if (titleEl) titleEl.textContent = isEn ? found.titleEn : found.titleFa;
    if (tagEl) tagEl.textContent = found.tag;
    if (svgWrap) svgWrap.innerHTML = buildMotionSvg(found, isEn);
    if (bestEl) bestEl.textContent = isEn ? found.bestForEn : found.bestForFa;
    if (descEl) descEl.textContent = isEn ? found.descEn : found.descFa;
    if (whenEl) whenEl.textContent = isEn ? found.whenEn : found.whenFa;

    if (metersEl) {
      metersEl.innerHTML = found.meters.map((mt) => `
        <div class="meter-row">
          <div class="meter-head">
            <span>${isEn ? mt.en : mt.fa}</span>
            <span>${mt.val}%</span>
          </div>
          <div class="meter-track"><div class="meter-fill" style="width:${mt.val}%"></div></div>
        </div>
      `).join("");
    }

    if (subGrid && Array.isArray(found.submodes)) {
      if (subCount) {
        subCount.textContent = isEn
          ? `${found.submodes.length} Modes / Settings`
          : `${found.submodes.length} حالت و تنظیم داخلی`;
      }
      subGrid.innerHTML = found.submodes.map((sm) => `
        <div class="submode-card">
          <div class="submode-top">
            <span class="submode-name">${isEn ? sm.nameEn : sm.nameFa}</span>
            <span class="submode-tag">${sm.tag}</span>
          </div>
          <p class="submode-desc">${isEn ? sm.descEn : sm.descFa}</p>
          <div class="submode-when">▸ ${isEn ? sm.whenEn : sm.whenFa}</div>
        </div>
      `).join("");
    }

    if (prosEl) prosEl.innerHTML = (isEn ? found.prosEn : found.prosFa).map((x) => `<li>${x}</li>`).join("");
    if (consEl) consEl.innerHTML = (isEn ? found.consEn : found.consFa).map((x) => `<li>${x}</li>`).join("");
    if (stepsEl) {
      stepsEl.innerHTML = (isEn ? found.stepsEn : found.stepsFa)
        .map((x, idx) => `<li><span class="step-num">${idx + 1}</span><span>${x}</span></li>`)
        .join("");
    }
    if (tipEl) tipEl.textContent = isEn ? found.tipEn : found.tipFa;
  }

  function parseHash() {
    const raw = (window.location.hash || "").replace("#", "").toLowerCase();
    if (!raw) return ["pnifox", "aether"];
    if (raw === "fox-planner" || raw === "foxplanner") return ["foxplanner", "planner"];
    if (raw === "bebineem") return ["bebineem", "sync"];
    if (raw.includes("/")) {
      const [a, m] = raw.split("/");
      const mapped = a === "fox-planner" ? "foxplanner" : a;
      if (APPS[mapped]) return [mapped, m];
    }
    // Check if hash matches a pnifox module id directly (e.g. #gaming, #firefox)
    if (APPS.pnifox.modules.some((x) => x.id === raw)) return ["pnifox", raw];
    return ["pnifox", "aether"];
  }

  function initGuide() {
    const switcher = document.getElementById("app-switcher");
    if (!switcher) return;

    switcher.querySelectorAll(".app-switch-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        const appKey = btn.getAttribute("data-app");
        renderModule(appKey, APPS[appKey].modules[0].id);
        if (history.replaceState) history.replaceState(null, "", `#${appKey}`);
      });
    });

    const [initApp, initMod] = parseHash();
    renderModule(initApp, initMod);

    const langToggle = document.getElementById("lang-toggle");
    if (langToggle) {
      langToggle.addEventListener("click", () => setTimeout(() => renderModule(activeApp, activeModId), 25));
    }
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", initGuide);
  } else {
    initGuide();
  }
})();
