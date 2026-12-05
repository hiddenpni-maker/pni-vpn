(() => {
  const MODULES = {
    aether: {
      tag: "MASQUE • WARP • WG-IN-MASQUE • PSIPHON • TOR",
      accent: "#ff6a1a",
      accent2: "#10b981",
      titleFa: "هاب رفع فیلتر AETHER (اتصال هوشمند بدون سرور)",
      titleEn: "AETHER Unblock Hub (Zero-Config Smart Connect)",
      bestForFa: "بهترین انتخاب برای استفاده روزمره و اتصال یک‌کلیکی بدون خرید کانفیگ",
      bestForEn: "Best for everyday browsing & one-tap connect with zero server setup",
      descFa: "AETHER قلبِ هوشمند pnifox است که چندین پروتکل ضدسانسور (MASQUE روی HTTP/3، WARP، WireGuard داخل MASQUE، سایفون و پل‌های Tor obfs4) را پشت یک دکمه جمع کرده و خودش سریع‌ترین مسیر باز روی اینترنت شما را پیدا می‌کند.",
      descEn: "AETHER is pnifox's smart multi-transport core combining MASQUE (HTTP/3), WARP, WG-in-MASQUE, Psiphon, and Tor obfs4 behind a single button—automatically probing and picking the fastest open route.",
      whenFa: "چه زمانی استفاده کنم؟ وقتی کانفیگ شخصی ندارید یا اینترنت ناپایدار شده و می‌خواهید با یک کلیک و بدون دردسر وصل شوید.",
      whenEn: "When to use: Whenever you have no private server or your ISP suddenly tightens filtering and you want a quick one-tap connection.",
      meters: [
        { fa: "سرعت و پایداری", en: "Speed & Stability", val: 86 },
        { fa: "مقاومت در فیلترینگ شدید", en: "Censorship Resilience", val: 88 },
        { fa: "مناسب گیمینگ", en: "Gaming Suitability", val: 65 },
        { fa: "سادگی استفاده", en: "Ease of Use", val: 98 },
      ],
      prosFa: [
        "کاملاً رایگان و بدون نیاز به خرید سرور یا وارد کردن کانفیگ",
        "تغییر خودکار مسیر بین MASQUE، WARP، Psiphon و Tor هنگام اختلال",
        "سازگار با بایپس خودکار سایت‌های ایرانی و بانکی",
        "کارکرد یکپارچه روی اندروید، ویندوز و لینوکس",
      ],
      prosEn: [
        "100% free with zero server purchase or manual configuration",
        "Automatic failover across MASQUE, WARP, Psiphon, and Tor obfs4",
        "Works seamlessly with automatic Iran domestic & banking bypass",
        "Identical workflow across Android, Windows, and Linux",
      ],
      consFa: [
        "سرعت در ساعات شلوغی ممکن است از سرور اختصاصی VLESS Reality کمتر باشد",
        "در حالت Tor obfs4 به دلیل عبور چندلایه، پینگ بالاتر می‌رود",
        "برای بازی‌های رقابتی حساس به پینگ، حالت Gaming Optimizer بهتر است",
      ],
      consEn: [
        "Peak-hour throughput can be lower than a dedicated private VLESS Reality server",
        "Tor obfs4 multi-hop mode increases latency by design",
        "For competitive low-ping games, Gaming Optimizer is a better match",
      ],
      stepsFa: [
        "تب AETHER را در صفحه اصلی برنامه باز کنید.",
        "حالت «خودکار / Smart Auto» (یا پروتکل دلخواه مثل MASQUE یا WARP) را انتخاب کنید.",
        "دکمه بزرگ اتصال را بزنید تا هسته به‌طور خودکار بهترین نقطه اتصال را تست و وصل کند.",
        "در صورت اختلال UDP روی نت همراه، روی حالت WG-in-MASQUE یا Psiphon سوییچ کنید.",
      ],
      stepsEn: [
        "Open the AETHER tab from the main screen.",
        "Keep Smart Auto selected (or pick MASQUE / WARP / Psiphon manually).",
        "Press Connect—pnifox automatically probes and locks onto the healthiest route.",
        "If mobile UDP is throttled, switch to WG-in-MASQUE or Psiphon.",
      ],
      tipFa: "نکته طلایی: اگر روی همراه اول یا ایرانسل سرعت MASQUE افت کرد، یک بار اسکنر IP تمیز را بزنید یا حالت را روی Psiphon / Tor obfs4 بگذارید.",
      tipEn: "Pro Tip: If MASQUE slows down on mobile data, run the Clean IP Scanner or flip to Psiphon / Tor obfs4.",
      nodesFa: ["دستگاه شما", "موتور هوشمند AETHER", "تونل MASQUE / WARP", "اینترنت آزاد"],
      nodesEn: ["Your Device", "AETHER Smart Core", "MASQUE / WARP Tunnel", "Open Internet"],
      flowLabel: "Encrypted HTTP/3 + Auto-Failover",
    },
    gaming: {
      tag: "TCP SNI DESYNC • ANTI-SANCTION DNS • WARP H3→H2 • REAL TLS PING",
      accent: "#10b981",
      accent2: "#38bdf8",
      titleFa: "بهینه‌ساز گیمینگ (کاهش پینگ و رفع تحریم بازی‌ها)",
      titleEn: "Gaming Optimizer (Low Ping & Anti-Sanction)",
      bestForFa: "بهترین انتخاب برای بازی‌های آنلاین PC، موبایل و کنسول بدون افت پینگ",
      bestForEn: "Best for PC, Mobile & Console online gaming with minimal latency",
      descFa: "به‌جای فرستادن کل ترافیک بازی از سرورهای دور، این بخش ۴ ابزار تخصصی دارد: ضدDPI محلی (تکه‌تکه کردن SNI بدون سرور اضافه)، DNS ضدتحریم روی WinTUN/Linux TUN، WARP گیمینگ با سوییچ خودکار ۱۵ ثانیه‌ای H3→H2، و تست پینگ واقعی TLS.",
      descEn: "Instead of routing all game packets through distant relays, Gaming Optimizer offers 4 modes: Local TCP SNI DPI Desync (zero hop overhead), Anti-Sanction DNS over TUN, Gaming WARP with 15s HTTP/3→HTTP/2 failover, and real TLS handshake latency checks.",
      whenFa: "چه زمانی استفاده کنم؟ وقتی بازی تحریم است (ارور لاگین/مچ‌میکینگ) یا می‌خواهید با کمترین پینگ ممکن و بدون پکت‌لاس بازی کنید.",
      whenEn: "When to use: When a game blocks your region/login or you want the lowest possible ping without packet loss.",
      meters: [
        { fa: "سرعت و پینگ پایین", en: "Low Latency / Speed", val: 97 },
        { fa: "مقاومت در نت ملی", en: "Blackout Resilience", val: 55 },
        { fa: "مناسب گیمینگ", en: "Gaming Suitability", val: 99 },
        { fa: "سادگی استفاده", en: "Ease of Use", val: 90 },
      ],
      prosFa: [
        "در حالت Anti-Sanction DNS و SNI Desync عملاً هیچ پینگ اضافه‌ای تحمیل نمی‌شود",
        "اندازه‌گیری پینگ واقعی TLS به‌جای اعداد نمایشی و فیک 1ms",
        "سوییچ خودکار WARP Gaming از HTTP/3 به HTTP/2 هنگام اختلال UDP",
        "قابل اشتراک‌گذاری با PS5 / Xbox از طریق قابلیت Allow LAN / Hotspot",
      ],
      prosEn: [
        "Anti-Sanction DNS & Local SNI Desync add virtually zero extra latency",
        "Measures genuine end-to-end TLS handshake ping instead of fake 1ms local pings",
        "Gaming WARP auto-switches from HTTP/3 to HTTP/2 in 15s when UDP is throttled",
        "Shareable to PS5 / Xbox / Switch via Allow LAN Hotspot",
      ],
      consFa: [
        "حالت DNS ضدتحریم فقط تحریم بازی‌ها و سرویس‌ها را رد می‌کند، نه سایت‌های فیلترشده با DPI",
        "روی ویندوز و لینوکس برای عبور کامل ترافیک بازی‌ها، حالت WinTUN / Linux TUN لازم است",
      ],
      consEn: [
        "Anti-Sanction DNS bypasses geo-sanctions, not full DPI-blocked websites",
        "On Windows/Linux, full game routing requires WinTUN / Linux TUN (Admin/sudo -E)",
      ],
      stepsFa: [
        "در دسکتاپ حالت اتصال را روی WinTUN (ویندوز) یا Linux TUN بگذارید.",
        "وارد بخش بهینه‌ساز گیمینگ شوید و یکی از ۴ حالت (ضدتحریم DNS، ضدDPI محلی، WARP گیمینگ یا سرور دلخواه) را انتخاب کنید.",
        "دکمه تست پینگ واقعی را بزنید تا کمترین زمان پاسخ TLS نمایش داده شود.",
        "اتصال را بزنید و مستقیم وارد بازی شوید.",
      ],
      stepsEn: [
        "On desktop, switch routing mode to WinTUN (Windows) or Linux TUN.",
        "Open Gaming Optimizer and choose Anti-Sanction DNS, Local SNI Desync, Gaming WARP, or Custom Server.",
        "Run the Real TLS Ping check to verify end-to-end latency.",
        "Hit Connect and launch your game.",
      ],
      tipFa: "نکته طلایی: اول حالت «DNS ضدتحریم» را تست کنید (کمترین پینگ). اگر بازی هنوز وصل نشد، یک مرحله بالاتر بروید و «WARP Gaming» را روشن کنید.",
      tipEn: "Pro Tip: Always test Anti-Sanction DNS first for lowest ping; if the game needs full IP masking, step up to Gaming WARP.",
      nodesFa: ["بازی / کنسول", "TUN + SNI Desync", "DNS ضدتحریم / WARP", "سرور بازی (پینگ کم)"],
      nodesEn: ["Game / Console", "TUN + SNI Desync", "Anti-Sanction / WARP", "Game Server (Low Ping)"],
      flowLabel: "Real TLS Ping • Zero Extra Hop",
    },
    personal: {
      tag: "XRAY-CORE • SING-BOX • VLESS REALITY • HYSTERIA2 • WIREGUARD • SSH",
      accent: "#f59e0b",
      accent2: "#ff6a1a",
      titleFa: "سرورهای شخصی و سابسکریپشن (Xray و Sing-box)",
      titleEn: "Personal Servers & Subscriptions (Xray / Sing-box)",
      bestForFa: "حداکثر سرعت دانلود، تماشای یوتیوب 4K و اتصال کاملاً اختصاصی",
      bestForEn: "Maximum throughput, 4K streaming & dedicated private IP",
      descFa: "اگر لینک کانفیگ یا سابسکریپشن اختصاصی دارید، pnifox هر دو هسته قدرتمند Xray-core و Sing-box را به‌صورت بومی اجرا می‌کند و از جدیدترین پروتکل‌ها مثل VLESS Reality، Hysteria2، VMess، Trojan، WireGuard و SSH پشتیبانی کامل دارد.",
      descEn: "Bring your own configs or subscription URLs—pnifox runs both native Xray-core and Sing-box engines with full support for VLESS Reality, Hysteria2, VMess, Trojan, WireGuard, and SSH.",
      whenFa: "چه زمانی استفاده کنم؟ وقتی کانفیگ اختصاصی دارید و می‌خواهید تمام پهنای باند اینترنتتان را بدون افت سرعت بگیرید.",
      whenEn: "When to use: When you own a private VPS or subscription and want full line-rate bandwidth.",
      meters: [
        { fa: "سرعت دانلود و استریم", en: "Download & 4K Speed", val: 99 },
        { fa: "مقاومت در فیلترینگ", en: "Anti-DPI Resistance", val: 95 },
        { fa: "مناسب گیمینگ", en: "Gaming Suitability", val: 90 },
        { fa: "سادگی استفاده", en: "Ease of Use", val: 80 },
      ],
      prosFa: [
        "بالاترین سرعت واقعی و پایدارترین اتصال برای دانلود، یوتیوب و کار روزمره",
        "پشتیبانی از به‌روزرسانی خودکار لینک سابسکریپشن و تست پینگ گروهی",
        "انتقال فوری کانفیگ‌ها بین گوشی و کامپیوتر با اسکن QR کد",
        "تفکیک خودکار ترافیک ایران و سایت‌های بانکی (Bypass Iran)",
      ],
      prosEn: [
        "Highest real-world throughput and rock-solid stability",
        "Auto-refreshing subscription groups with batch latency testing",
        "Instant QR code transfer between phone and desktop",
        "Automatic Iran & banking bypass built into routing rules",
      ],
      consFa: [
        "نیازمند داشتن لینک کانفیگ یا سرور شخصی (رایگان داخلی نیست)",
        "کیفیت اتصال به کیفیت سرور ارائه‌دهنده شما بستگی دارد",
      ],
      consEn: [
        "Requires your own server config or subscription URL",
        "Performance depends on the upstream server you provide",
      ],
      stepsFa: [
        "لینک کانفیگ (vless://, vmess://, trojan://, hy2://) یا لینک سابسکریپشن را کپی کنید.",
        "در تب سرورها روی دکمه «+ افزودن از کلیپ‌بورد» یا اسکن QR بزنید.",
        "یک بار «تست پینگ همه» را بزنید تا سریع‌ترین سرور مشخص شود.",
        "سرور سبز را انتخاب کرده و دکمه اتصال را بزنید.",
      ],
      stepsEn: [
        "Copy your config URI (vless://, trojan://, hy2://, etc.) or subscription link.",
        "Tap + Import from Clipboard or Scan QR inside the Servers tab.",
        "Run Batch Ping Test to highlight the fastest responding node.",
        "Select the lowest-latency server and press Connect.",
      ],
      tipFa: "نکته طلایی: برای عبور از سخت‌ترین فیلترینگ‌ها، کانفیگ‌های VLESS Reality (TCP/gRPC) یا Hysteria2 بهترین عملکرد را روی هسته‌های Xray و Sing-box دارند.",
      tipEn: "Pro Tip: VLESS Reality and Hysteria2 offer the strongest blend of speed and DPI camouflage on Xray/Sing-box.",
      nodesFa: ["دستگاه شما", "هسته Xray / Sing-box", "تونل Reality / Hy2", "سرور اختصاصی شما"],
      nodesEn: ["Your Device", "Xray / Sing-box Core", "Reality / Hy2 Tunnel", "Your Private Server"],
      flowLabel: "TLS 1.3 Reality / QUIC Full Speed",
    },
    firefox: {
      tag: "MOZILLA FASTLY EDGE • HTTP/2 & HTTP/3 • 50 GB/MO FREE",
      accent: "#fb923c",
      accent2: "#a855f7",
      titleFa: "Firefox VPN (۵۰ گیگابایت رایگان ماهانه روی Fastly)",
      titleEn: "Firefox VPN (50 GB/mo Free on Fastly Edge)",
      bestForFa: "اینترنت رایگان، سریع و تمیز با زیرساخت معتبر جهانی موزیلا و Fastly",
      bestForEn: "Clean, fast free traffic powered by Mozilla & Fastly CDN",
      descFa: "pnifox به سرویس رسمی پروکسی موزیلا روی شبکه سریع Fastly متصل می‌شود. هر اکانت رایگان موزیلا ۵۰ گیگابایت ترافیک ماهانه با پروتکل‌های مدرن HTTP/2 و HTTP/3 می‌دهد و می‌توانید چند اکانت را با هم مدیریت و چرخش (Rotation) دهید.",
      descEn: "pnifox connects to Mozilla's Fastly edge proxy over modern HTTP/2 and HTTP/3. Each free Mozilla account provides 50 GB/month, and pnifox supports multi-account rotation seamlessly.",
      whenFa: "چه زمانی استفاده کنم؟ وقتی آی‌پی تمیز و سرعت عالی برای وب‌گردی، هوش مصنوعی (ChatGPT/Gemini) و کارهای روزمره می‌خواهید.",
      whenEn: "When to use: When you want clean residential-grade CDN IPs and high speed for browsing, AI tools, and daily work.",
      meters: [
        { fa: "سرعت و کیفیت IP", en: "Speed & Clean IP", val: 92 },
        { fa: "مقاومت در فیلترینگ", en: "Censorship Resilience", val: 78 },
        { fa: "مناسب گیمینگ", en: "Gaming Suitability", val: 58 },
        { fa: "سادگی استفاده", en: "Ease of Use", val: 85 },
      ],
      prosFa: [
        "۵۰ گیگابایت ترافیک کاملاً رایگان در ماه به ازای هر اکانت موزیلا",
        "آی‌پی بسیار تمیز روی شبکه Fastly (کمترین کپچا و بلاک در سایت‌ها)",
        "مدیریت چنداکانته و نمایش دقیق حجم مصرفی داخل خود pnifox",
      ],
      prosEn: [
        "50 GB free monthly bandwidth per Mozilla account",
        "Ultra-clean Fastly edge IPs with minimal captchas",
        "Built-in multi-account manager and usage tracking",
      ],
      consFa: [
        "برای بار اول نیاز به ساخت یا لاگین با یک اکانت رایگان Firefox دارد",
        "پروتکل آن مخصوص TCP/HTTP است و برای بازی‌های UDP محور ایده‌آل نیست",
      ],
      consEn: [
        "Requires signing in once with a free Mozilla/Firefox account",
        "Optimized for HTTP/TCP workloads rather than UDP-heavy games",
      ],
      stepsFa: [
        "وارد بخش Firefox VPN در pnifox شوید.",
        "روی افزودن اکانت بزنید و با اکانت رایگان موزیلا وارد شوید.",
        "لوکیشن یا حالت HTTP/2 / HTTP/3 را انتخاب کنید.",
        "دکمه اتصال را بزنید و از ۵۰ گیگ ترافیک سریع استفاده کنید.",
      ],
      stepsEn: [
        "Open the Firefox VPN section inside pnifox.",
        "Tap Add Account and sign in with your free Mozilla account.",
        "Choose your preferred HTTP/2 or HTTP/3 transport.",
        "Press Connect and enjoy 50 GB/mo clean Fastly bandwidth.",
      ],
      tipFa: "نکته طلایی: اگر حجم یک اکانت تمام شد، می‌توانید اکانت دوم را اضافه کنید تا pnifox به‌صورت منظم بین آن‌ها جابه‌جا شود.",
      tipEn: "Pro Tip: Add a second free account to rotate seamlessly whenever one hits its 50 GB monthly allowance.",
      nodesFa: ["دستگاه شما", "مدیریت اکانت موزیلا", "شبکه Fastly H2/H3", "اینترنت تمیز (بدون کپچا)"],
      nodesEn: ["Your Device", "Mozilla Account Auth", "Fastly Edge H2/H3", "Clean Open Web"],
      flowLabel: "50 GB/mo • HTTP/2 & HTTP/3 CDN",
    },
    dnstt: {
      tag: "PORT 53 DNS TUNNEL • MULTI-FREQUENCY • BLACKOUT RESCUE",
      accent: "#ef4444",
      accent2: "#f59e0b",
      titleFa: "تونل DNS (DNSTT) و جعبه نجات نت ملی",
      titleEn: "DNSTT Tunnel & Blackout Rescue Toolkit",
      bestForFa: "شرایط بحرانی، قطع سراسری اینترنت بین‌الملل و نت ملی شدید",
      bestForEn: "Emergency blackouts when only domestic Port-53 DNS stays open",
      descFa: "وقتی تمام پورت‌ها و پروتکل‌های VPN بسته می‌شوند، معمولاً پورت ۵۳ (درخواست‌های DNS) آخرین روزنه باز شبکه است. DNSTT ترافیک شما را داخل بسته‌های عادی DNS مخفی می‌کند و با اسکنر رزالور داخلی pnifox، رزالورهای تمیز و مسموم‌نشده را پیدا می‌کند.",
      descEn: "When all normal VPN ports and TLS handshakes are blocked, Port-53 DNS is often the last open crack. DNSTT encapsulates encrypted data inside standard DNS queries, paired with pnifox's built-in clean resolver scanner.",
      whenFa: "چه زمانی استفاده کنم؟ فقط در شرایط اختلال خیلی شدید یا نت ملی وقتی هیچ پروتکل عادی وصل نمی‌شود (برای تلگرام، پیام‌رسان‌ها و خبرها).",
      whenEn: "When to use: During extreme blackouts when normal VPNs fail—ideal for messaging, news, and emergency connectivity.",
      meters: [
        { fa: "سرعت (مناسب پیام و متن)", en: "Throughput (Text/Chat)", val: 32 },
        { fa: "مقاومت در نت ملی", en: "Blackout Survival", val: 99 },
        { fa: "مناسب گیمینگ", en: "Gaming Suitability", val: 10 },
        { fa: "سادگی استفاده", en: "Ease of Use", val: 72 },
      ],
      prosFa: [
        "آخرین خط دفاعی؛ حتی در شدیدترین محدودیت‌ها روی پورت ۵۳ کار می‌کند",
        "دارای اسکنر هوشمند رزالور با تشخیص مسموم‌سازی (DNS Poisoning)",
        "پشتیبانی از حالت چندفرکانسه (چند رزالور همزمان) برای افزایش پایداری",
        "همراه با ابزار اختصاصی مدیریت و تست پراکسی‌های تلگرام",
      ],
      prosEn: [
        "Last line of defense—works over Port 53 during severe blackouts",
        "Built-in DNS resolver scanner with ISP poisoning detection",
        "Multi-channel resolver striping for better stability",
        "Includes dedicated Telegram proxy tester & manager",
      ],
      consFa: [
        "سرعت به ذات پروتکل DNS محدود است (مناسب چت و وب سبک، نه دانلود سنگین یا ویدیو)",
        "برای پیدا کردن بهترین رزالور روی اپراتور شما، نیاز به ۳۰ ثانیه اسکن اولیه دارد",
      ],
      consEn: [
        "Bandwidth is inherently limited by DNS packet size (great for chat/text, not HD video)",
        "Requires a quick 30-second resolver scan to find unpoisoned local resolvers",
      ],
      stepsFa: [
        "بخش DNSTT / نجات نت ملی را باز کنید.",
        "ابتدا دکمه «اسکن رزالورهای تمیز» را بزنید تا رزالورهای سالم اپراتور شما لیست شوند.",
        "بهترین رزالورها را تیک بزنید (یا حالت چندفرکانسه را فعال کنید).",
        "اتصال را بزنید؛ حالا تلگرام و پیام‌رسان‌ها از داخل تونل DNS باز می‌شوند.",
      ],
      stepsEn: [
        "Open the DNSTT / Blackout Rescue section.",
        "Run Clean Resolver Scan to find unpoisoned Port-53 resolvers on your ISP.",
        "Select top resolvers (or enable Multi-Channel mode).",
        "Press Connect—messaging apps and text browsing will flow through DNS.",
      ],
      tipFa: "نکته طلایی: همیشه قبل از قطع شدن اینترنت، یک بار لیست رزالورهای سالم نت خودتان را در pnifox اسکن و ذخیره کنید تا در روز مبادا آماده باشد.",
      tipEn: "Pro Tip: Scan and save working resolvers for your ISP ahead of time so they're ready offline during emergencies.",
      nodesFa: ["دستگاه شما", "کدگذاری DNSTT", "رزالور پورت ۵۳", "تونل نجات آزاد"],
      nodesEn: ["Your Device", "DNSTT Encoder", "Port-53 Resolver", "Emergency Open Exit"],
      flowLabel: "Stealth DNS Queries • Port 53",
    },
    mhr: {
      tag: "GOOGLE APPS SCRIPT • HTTP RELAY • SNI FRONTING",
      accent: "#38bdf8",
      accent2: "#10b981",
      titleFa: "رله MHR (عبور از طریق Google Apps Script)",
      titleEn: "MHR Relay (Google Apps Script HTTP Bridge)",
      bestForFa: "عبور از فایروال‌های سخت‌گیرانه که فقط دامنه‌های گوگل را باز می‌گذارند",
      bestForEn: "Piercing strict firewalls where Google domains remain reachable",
      descFa: "در این روش، ترافیک شما به‌صورت درخواست‌های عادی HTTPS به سمت سرویس رایگان Google Apps Script ارسال می‌شود (با SNI Fronting). چون مقصد روی زیرساخت گوگل است، در شبکه‌هایی که پروتکل‌های VPN را کاملاً می‌بندند، یک مسیر جایگزین بسیار هوشمند می‌سازد.",
      descEn: "MHR tunnels traffic as standard HTTPS requests through a free Google Apps Script endpoint with SNI fronting. Because traffic rides over Google's infrastructure, it bypasses firewalls that drop standard VPN handshakes.",
      whenFa: "چه زمانی استفاده کنم؟ وقتی پروتکل‌های مرسوم VPN مسدودند اما دسترسی به سرویس‌های گوگل باز است.",
      whenEn: "When to use: When standard VPN protocols are blocked on your network while Google HTTPS endpoints remain accessible.",
      meters: [
        { fa: "سرعت وب‌گردی و پیام", en: "Browsing Speed", val: 68 },
        { fa: "مقاومت در فیلترینگ", en: "Firewall Bypass", val: 92 },
        { fa: "مناسب گیمینگ", en: "Gaming Suitability", val: 25 },
        { fa: "سادگی استفاده", en: "Ease of Use", val: 74 },
      ],
      prosFa: [
        "کاملاً رایگان با استفاده از Google Apps Script بدون نیاز به خرید VPS",
        "مخفی شدن ترافیک پشت زیرساخت معتبر HTTPS گوگل",
        "مناسب دور زدن فایروال‌های اداری، دانشگاهی یا محدودیت‌های شدید ISP",
      ],
      prosEn: [
        "100% free via Google Apps Script—no VPS rental required",
        "Camouflages traffic inside standard Google HTTPS requests",
        "Ideal for restrictive office, campus, or strict ISP firewalls",
      ],
      consFa: [
        "محدودیت سهمیه روزانه رایگان گوگل روی هر اسکریپت",
        "مناسب دانلود فایل‌های چند گیگابایتی یا بازی آنلاین نیست",
      ],
      consEn: [
        "Subject to Google Apps Script daily free execution quotas",
        "Not intended for multi-GB downloads or real-time gaming",
      ],
      stepsFa: [
        "وارد تب MHR Relay در pnifox شوید.",
        "لینک وب‌اپ Google Apps Script (یا آدرس رله آماده) را وارد کنید.",
        "در صورت نیاز گزینه SNI Fronting را روشن بگذارید.",
        "دکمه اتصال را بزنید تا ترافیک از مسیر HTTPS گوگل عبور کند.",
      ],
      stepsEn: [
        "Open the MHR Relay tab in pnifox.",
        "Paste your Google Apps Script Web App URL.",
        "Keep SNI Fronting enabled if your network inspects TLS headers.",
        "Hit Connect to tunnel over Google HTTPS.",
      ],
      tipFa: "نکته طلایی: می‌توانید با جیمیل شخصی خودتان در ۲ دقیقه یک اسکریپت اختصاصی بسازید تا سهمیه روزانه‌اش فقط مال خودتان باشد.",
      tipEn: "Pro Tip: Deploy your own free Google Apps Script in 2 minutes so the daily quota is exclusively yours.",
      nodesFa: ["دستگاه شما", "کلاینت رله MHR", "Google Apps Script", "اینترنت آزاد"],
      nodesEn: ["Your Device", "MHR Relay Client", "Google Apps Script", "Open Internet"],
      flowLabel: "HTTPS / SNI Fronting over Google",
    },
    desktop: {
      tag: "SYSTEM PROXY VS WINTUN / LINUX TUN",
      accent: "#a855f7",
      accent2: "#ff6a1a",
      titleFa: "تفاوت System Proxy با WinTUN / Linux TUN در دسکتاپ",
      titleEn: "Desktop Modes: System Proxy vs WinTUN / Linux TUN",
      bestForFa: "انتخاب درست بین مرورگر تنها (Proxy) یا کل ویندوز/لینوکس و بازی‌ها (TUN)",
      bestForEn: "Choosing between browser-only (Proxy) vs full-system & games (TUN)",
      descFa: "در ویندوز و لینوکس دو مدل اتصال دارید: «System Proxy» فقط مرورگرها و اپ‌هایی که پروکسی می‌شناسند را رد می‌کند (سبک و بدون نیاز به Admin). اما «WinTUN / Linux TUN» یک کارت شبکه مجازی می‌سازد و کل ترافیک سیستم، تلگرام، استیم، بازی‌ها و ترمینال را بی‌نقص عبور می‌دهد.",
      descEn: "On Windows and Linux, System Proxy routes proxy-aware browsers without admin rights. WinTUN / Linux TUN creates a virtual network interface that captures 100% of system traffic—games, Steam, Telegram, CLI tools, and UDP.",
      whenFa: "چه زمانی کدام را انتخاب کنم؟ فقط برای مرورگر ← System Proxy. برای بازی، دیسکورد، تلگرام دسکتاپ، Git/ترمینال و کل سیستم ← TUN.",
      whenEn: "When to pick which: Browser-only → System Proxy. Games, Discord, Telegram Desktop, Git/Terminal → WinTUN / Linux TUN.",
      meters: [
        { fa: "پوشش کامل برنامه‌ها (TUN)", en: "Full App Coverage (TUN)", val: 100 },
        { fa: "راحتی بدون Admin (Proxy)", en: "No-Admin Ease (Proxy)", val: 95 },
        { fa: "مناسب گیمینگ (TUN)", en: "Gaming Ready (TUN)", val: 98 },
        { fa: "حفظ سایت‌های ایرانی", en: "Iran Bypass Support", val: 96 },
      ],
      prosFa: [
        "حالت TUN تمام بازی‌ها، UDP، ترمینال و نرم‌افزارهای بدون تنظیم پروکسی را پوشش می‌دهد",
        "حالت System Proxy سبک است و در لینوکس (GNOME/KDE) بدون sudo هم کار می‌کند",
        "بایپس سایت‌های ایرانی در هر دو حالت فعال است",
      ],
      prosEn: [
        "TUN covers all games, UDP apps, terminals, and non-proxy-aware software",
        "System Proxy is lightweight and runs without root/admin privileges",
        "Iran domestic & banking bypass works in both modes",
      ],
      consFa: [
        "حالت TUN در ویندوز نیاز به اجرای Administrator (خودکار در نصاب) و در لینوکس دستور sudo -E دارد",
        "حالت System Proxy ترافیک بازی‌های آنلاین و بسیاری از ابزارهای خط فرمان را عبور نمی‌دهد",
      ],
      consEn: [
        "TUN requires Administrator on Windows (auto-handled by installer) or sudo -E on Linux",
        "System Proxy does not capture most online games or CLI apps",
      ],
      stepsFa: [
        "در بالای صفحه دسکتاپ pnifox، سوییچ بین System Proxy و TUN را ببینید.",
        "برای مرورگر و کار سبک روی System Proxy بگذارید و وصل شوید.",
        "برای بازی و کل سیستم، حالت TUN را انتخاب کنید (در لینوکس برنامه را با sudo -E /opt/pnifox/bin/pnifox باز کنید).",
        "بعد از قطع اتصال، pnifox به‌طور خودکار تنظیمات شبکه سیستم را به حالت تمیز برمی‌گرداند.",
      ],
      stepsEn: [
        "Locate the System Proxy / TUN mode toggle at the top of pnifox Desktop.",
        "Use System Proxy for quick browser sessions with zero elevation.",
        "Switch to TUN for games & full system (on Linux, launch with sudo -E /opt/pnifox/bin/pnifox).",
        "When disconnecting, pnifox cleanly restores your OS network settings.",
      ],
      tipFa: "نکته طلایی: در ویندوز نسخه Installer (.exe) به‌طور خودکار دسترسی Admin و درایور WinTUN را تنظیم می‌کند تا با یک کلیک حالت TUN آماده باشد.",
      tipEn: "Pro Tip: The Windows Setup (.exe) automatically configures UAC elevation and WinTUN so TUN mode works on the first click.",
      nodesFa: ["برنامه‌ها و بازی‌ها", "کارت شبکه مجازی TUN", "مسیریابی هوشمند (ایران/خارج)", "اینترنت آزاد + داخلی"],
      nodesEn: ["Apps & Games", "Virtual TUN Interface", "Split Routing (Local/VPN)", "Open Web + Local Direct"],
      flowLabel: "Full System Layer-3 Capture",
    },
    utilities: {
      tag: "CLEAN IP SCANNER • SPEEDTEST • ALLOW LAN • IRAN BYPASS",
      accent: "#10b981",
      accent2: "#fbbf24",
      titleFa: "ابزارهای هوشمند داخلی (اسکنر، اسپیدتست، هات‌اسپات و بایپس ایران)",
      titleEn: "Built-In Smart Utilities (Scanner, Speedtest, Hotspot, Bypass)",
      bestForFa: "پیدا کردن بهترین IP، تست سرعت واقعی، اشتراک فیلترشکن و باز ماندن بانک‌ها",
      bestForEn: "Finding clean IPs, real speedtests, sharing VPN & keeping banking direct",
      descFa: "pnifox فقط یک دکمه وصل شدن نیست؛ یک جعبه‌ابزار کامل شبکه است: اسکنر IP تمیز کلودفلر، اسپیدتست واقعی چنداستریمه داخل تونل، اشتراک‌گذاری فیلترشکن روی وای‌فای برای کنسول و تلویزیون (Allow LAN + QR)، و بایپس هوشمند سایت‌های ایرانی.",
      descEn: "pnifox packs a complete network toolkit: Cloudflare Clean IP Scanner, real multi-stream in-tunnel Speedtest, Allow LAN Wi-Fi/Hotspot VPN sharing with QR setup, and automatic Iran domestic & banking bypass.",
      whenFa: "چه زمانی استفاده کنم؟ هر وقت خواستید سرعت واقعی تونل را بسنجید، VPN را به PS5/تلویزیون بدهید یا بدون قطع VPN وارد سایت بانک شوید.",
      whenEn: "When to use: To verify true tunnel speed, share VPN to PS5/Smart TV, or access banking websites without disconnecting.",
      meters: [
        { fa: "دقت اسپیدتست واقعی", en: "Real Speedtest Accuracy", val: 96 },
        { fa: "اشتراک با کنسول/TV", en: "Console/TV Sharing", val: 94 },
        { fa: "دقت بایپس ایران", en: "Iran Bypass Accuracy", val: 97 },
        { fa: "سادگی استفاده", en: "Ease of Use", val: 95 },
      ],
      prosFa: [
        "اسپیدتست چنداستریمه دقیقاً از داخل تونل فعال (نه سرعت عادی خط!)",
        "قابلیت Allow LAN برای دادن فیلترشکن به PS5، Xbox، آیفون و تلویزیون هوشمند",
        "بایپس خودکار دامنه‌های .ir و سایت‌های محبوب داخلی غیر .ir (دیجی‌کالا، اسنپ، بانک‌ها و...)",
        "آپدیت درون‌برنامه‌ای قابل ادامه (Resumable) حتی اگر وسط دانلود برنامه بسته شود",
      ],
      prosEn: [
        "Multi-stream speedtest runs directly through the active VPN tunnel",
        "Allow LAN shares your active tunnel to PS5, Xbox, iPhone & Smart TVs",
        "Smart Iran Bypass routes .ir and popular domestic/banking sites directly",
        "Resumable HTTP Range auto-updates continue right where they left off",
      ],
      consFa: [
        "برای استفاده از Allow LAN، هر دو دستگاه باید به یک مودم یا هات‌اسپات وصل باشند",
        "اسکنر IP تمیز هنگام اسکن عمیق ممکن است ۱ تا ۲ دقیقه زمان ببرد",
      ],
      consEn: [
        "Allow LAN requires both devices to be on the same Wi-Fi or Hotspot",
        "Deep Clean IP scans can take 1–2 minutes depending on range size",
      ],
      stepsFa: [
        "برای اشتراک VPN با کنسول یا گوشی دوم، در تنظیمات «Allow LAN» را روشن کنید و IP/Port نمایش‌داده‌شده را در وای‌فای دستگاه دوم وارد کنید.",
        "برای سنجش سرعت واقعی، پس از اتصال وارد بخش اسپیدتست شوید و شروع را بزنید.",
        "گزینه «بایپس سایت‌های ایرانی» به‌طور پیش‌فرض روشن است؛ نیازی به قطع کردن فیلترشکن برای بانک‌ها ندارید.",
        "برای پیدا کردن IP کم‌پینگ، اسکنر IP تمیز را اجرا کرده و بهترین نتیجه را ذخیره کنید.",
      ],
      stepsEn: [
        "Enable Allow LAN in Settings and enter the shown local IP & port on your PS5, TV, or second phone.",
        "Run Speedtest while connected to measure true multi-stream tunnel throughput.",
        "Keep Whitelist Iran Sites enabled so domestic and banking websites stay direct.",
        "Use Clean IP Scanner whenever you need fresh low-latency Cloudflare endpoints.",
      ],
      tipFa: "نکته طلایی: اگر آیفون یا کنسول دارید و می‌خواهید از تمام قدرت pnifox استفاده کنید، Allow LAN روی گوشی اندرویدی یا کامپیوتر بهترین و سریع‌ترین راه است!",
      tipEn: "Pro Tip: Allow LAN lets iPhones, PS5s, and Smart TVs ride on your Android/PC pnifox tunnel with zero app install!",
      nodesFa: ["گوشی / PC (pnifox)", "اسکنر + اسپیدتست", "Allow LAN + بایپس ایران", "PS5 / آیفون / بانک‌ها"],
      nodesEn: ["Phone / PC (pnifox)", "Scanner + Speedtest", "Allow LAN + Split Route", "PS5 / iPhone / Banking"],
      flowLabel: "Hotspot Proxy + Smart Split Routing",
    },
  };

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

        <!-- Background Tech Track -->
        <rect x="26" y="18" width="828" height="174" rx="18" fill="rgba(11,17,32,0.55)" stroke="rgba(255,255,255,0.07)" />

        <!-- Top Protocol Label Pill -->
        <rect x="290" y="28" width="300" height="24" rx="12" fill="rgba(255,255,255,0.05)" stroke="rgba(255,255,255,0.1)" />
        <text x="440" y="44" text-anchor="middle" fill="#cbd5e1" font-size="11.5" font-weight="700" font-family="Vazirmatn, sans-serif">${m.flowLabel}</text>

        <!-- Animated Fiber Lines (Forward & Return) -->
        <line x1="110" y1="92" x2="770" y2="92" stroke="url(#mgGrad)" stroke-width="3" stroke-opacity="0.32" />
        <line x1="110" y1="92" x2="770" y2="92" stroke="url(#mgGrad)" stroke-width="3" class="mg-flow-line" />

        <line x1="110" y1="116" x2="770" y2="116" stroke="url(#mgGrad)" stroke-width="2" stroke-opacity="0.22" />
        <line x1="770" y1="116" x2="110" y2="116" stroke="${c2}" stroke-width="2" stroke-opacity="0.7" class="mg-flow-line-slow" />

        <!-- Moving Glowing Packet Orbs -->
        <circle r="6" fill="${c1}" filter="url(#mgGlow)">
          <animateMotion dur="2.6s" repeatCount="indefinite"><mpath href="#pktPath1" /></animateMotion>
        </circle>
        <circle r="5" fill="#fff" opacity="0.9">
          <animateMotion dur="2.6s" begin="1.3s" repeatCount="indefinite"><mpath href="#pktPath1" /></animateMotion>
        </circle>
        <circle r="4.5" fill="${c2}" filter="url(#mgGlow)">
          <animateMotion dur="3.1s" repeatCount="indefinite"><mpath href="#pktPath2" /></animateMotion>
        </circle>

        <!-- 4 Glowing Stage Nodes -->
        ${[110, 330, 550, 770].map((cx, i) => `
          <g>
            <circle cx="${cx}" cy="104" r="30" fill="none" stroke="${i % 2 === 0 ? c1 : c2}" stroke-opacity="0.35" stroke-width="2" class="mg-pulse-ring" style="animation-delay:${i * 0.45}s" />
            <circle cx="${cx}" cy="104" r="26" fill="#0b1120" stroke="${i % 2 === 0 ? c1 : c2}" stroke-width="2.4" />
            <text x="${cx}" y="109" text-anchor="middle" fill="#f8fafc" font-size="14" font-weight="900" font-family="Vazirmatn, sans-serif">0${i + 1}</text>
            <text x="${cx}" y="158" text-anchor="middle" fill="#f8fafc" font-size="13" font-weight="800" font-family="Vazirmatn, sans-serif">${nodes[i]}</text>
          </g>
        `).join("")}
      </svg>
    `;
  }

  let activeMod = "aether";

  function renderModule(key) {
    if (!MODULES[key]) key = "aether";
    activeMod = key;
    const m = MODULES[key];
    const isEn = document.documentElement.lang === "en";

    document.querySelectorAll("#module-nav .module-pill").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("data-mod") === key);
    });

    const titleEl = document.getElementById("mg-title");
    const tagEl = document.getElementById("mg-tag");
    const svgWrap = document.getElementById("mg-svg-wrap");
    const bestEl = document.getElementById("mg-bestfor-badge");
    const descEl = document.getElementById("mg-desc");
    const whenEl = document.getElementById("mg-when");
    const metersEl = document.getElementById("mg-meters");
    const prosEl = document.getElementById("mg-pros");
    const consEl = document.getElementById("mg-cons");
    const stepsEl = document.getElementById("mg-steps");
    const tipEl = document.getElementById("mg-tip");

    if (titleEl) titleEl.textContent = isEn ? m.titleEn : m.titleFa;
    if (tagEl) tagEl.textContent = m.tag;
    if (svgWrap) svgWrap.innerHTML = buildMotionSvg(m, isEn);
    if (bestEl) bestEl.textContent = isEn ? m.bestForEn : m.bestForFa;
    if (descEl) descEl.textContent = isEn ? m.descEn : m.descFa;
    if (whenEl) whenEl.textContent = isEn ? m.whenEn : m.whenFa;

    if (metersEl) {
      metersEl.innerHTML = m.meters.map((mt) => `
        <div class="meter-row">
          <div class="meter-head">
            <span>${isEn ? mt.en : mt.fa}</span>
            <span>${mt.val}%</span>
          </div>
          <div class="meter-track"><div class="meter-fill" style="width:${mt.val}%"></div></div>
        </div>
      `).join("");
    }

    if (prosEl) {
      prosEl.innerHTML = (isEn ? m.prosEn : m.prosFa).map((x) => `<li>${x}</li>`).join("");
    }
    if (consEl) {
      consEl.innerHTML = (isEn ? m.consEn : m.consFa).map((x) => `<li>${x}</li>`).join("");
    }
    if (stepsEl) {
      stepsEl.innerHTML = (isEn ? m.stepsEn : m.stepsFa)
        .map((x, idx) => `<li><span class="step-num">${idx + 1}</span><span>${x}</span></li>`)
        .join("");
    }
    if (tipEl) tipEl.textContent = isEn ? m.tipEn : m.tipFa;
  }

  function initGuide() {
    const nav = document.getElementById("module-nav");
    if (!nav) return;

    nav.querySelectorAll(".module-pill").forEach((btn) => {
      btn.addEventListener("click", () => {
        const key = btn.getAttribute("data-mod");
        renderModule(key);
        if (history.replaceState) history.replaceState(null, "", `#${key}`);
      });
    });

    const hashKey = (window.location.hash || "").replace("#", "").toLowerCase();
    renderModule(MODULES[hashKey] ? hashKey : "aether");

    const langToggle = document.getElementById("lang-toggle");
    if (langToggle) {
      langToggle.addEventListener("click", () => setTimeout(() => renderModule(activeMod), 20));
    }
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", initGuide);
  } else {
    initGuide();
  }
})();
