package ir.pnifox.core.vpn

import ir.pnifox.core.model.TunnelState
import kotlin.math.abs

/**
 * Maps real-time core log events and tunnel states into varied, witty, and accurate
 * Persian/English status messages displayed right next to the Connect button.
 */
object ConnectionStatusNarrator {

    data class FunStage(
        val en: String,
        val fa: String,
    )

    private val scanningPool = listOf(
        FunStage("Hunting for the cleanest IP... 🔍", "داره دنبال تمیزترین آی‌پی می‌گرده، یه لحظه... 🔍"),
        FunStage("Scanning edges for the fastest path... 📡", "در حال اسکن مسیرهای سریع، صبور باش... 📡"),
        FunStage("Checking endpoints for low ping... 🕵️", "داره کم‌پینگ‌ترین دروازه رو پیدا می‌کنه... 🕵️"),
    )

    private val candidatePool = listOf(
        FunStage("Found a fast IP candidate, checking ping... ⚡", "یه آی‌پی باحال پیدا شد، داره پینگش رو می‌سنجـه ⚡"),
        FunStage("Spotted a clean node, testing speed... 🏎️", "یه نود تمیز شکار شد، داره سرعتشو تست می‌کنه 🏎️"),
        FunStage("Good signal detected — verifying... 📶", "سیگنال خوب گرفت! داره تاییدش می‌کنه 📶"),
    )

    private val lockedPool = listOf(
        FunStage("Locked onto the best IP — almost there! 🎯", "بهترین آی‌پی قفل شد، الان وصل میشه! 🎯"),
        FunStage("Best gateway picked — dialing in... 📞", "بهترین دروازه انتخاب شد، داره وصل میشه... 📞"),
        FunStage("Target acquired — opening link! 🚀", "مسیر طلایی پیدا شد، الان وصل میشه 🚀"),
    )

    private val tlsPool = listOf(
        FunStage("TLS handshake OK — opening tunnel... 🤝", "دست‌دهی امن اوکی شد، صبور باش داره وصل میشه... 🤝"),
        FunStage("Encrypted channel established... 🔐", "کانال رمزنگاری‌شده باز شد، یه ثانیه دیگه... 🔐"),
        FunStage("HTTP/2 stream accepted — almost live! ⚡", "پروتکل HTTP/2 جواب داد، الان آماده‌ست! ⚡"),
    )

    private val validatePool = listOf(
        FunStage("Tunnel responded 200 OK — final check... 🚀", "تونل جواب ۲۰۰ داد! تست نهایی، الان وصل میشه... 🚀"),
        FunStage("Verifying live data flow... 🧪", "داره رد شدن واقعی دیتا رو چک می‌کنه... 🧪"),
        FunStage("Data-plane confirmed — finishing up! ✨", "ترافیک تایید شد، آخرای کاره... ✨"),
    )

    private val psiphonPool = listOf(
        FunStage("Chaining with Psiphon — hold tight! 🔗", "الان نوبت چین با سایفونه، یه کوچولو صبر کن... 🔗"),
        FunStage("Psiphon is building your clean exit... ✨", "سایفون داره آی‌پی تمیز رو آماده می‌کنه... ✨"),
        FunStage("Linking WARP → Psiphon tunnel... 🛡️", "در حال اتصال زنجیره امن، الان وصل میشه... 🛡️"),
    )

    private val akamaiPool = listOf(
        FunStage("Connecting via Akamai CDN fronting... 🌐", "داره از طریق فرانتینگ Akamai وصل میشه... 🌐"),
        FunStage("Negotiating CDN edge route... 🛰️", "در حال هماهنگی با لبه CDN، صبور باش... 🛰️"),
    )

    private val cacheResetPool = listOf(
        FunStage("Psiphon cache locked — resetting & retrying! 🔧", "سایفون قفل کرده بود، کش رو پاک کردم دوباره می‌زنم 🔧"),
        FunStage("Cleared stale lock — fresh retry! 🧹", "قفل قدیمی پاک شد، الان تمیز دوباره وصل میشه 🧹"),
    )

    private val rescanPool = listOf(
        FunStage("Path didn't reply — trying another IP! 😅", "این مسیر جواب نداد! داره یه آی‌پی دیگه تست می‌کنه 😅"),
        FunStage("Endpoint timed out — switching route... 🔄", "این دروازه تایم‌اوت شد، رفت سراغ مسیر بعدی... 🔄"),
    )

    private val connectedPool = listOf(
        FunStage("Boom! Connected & free 🎉", "بوم! وصل شدی، اینترنت آزاد شد 🎉"),
        FunStage("Green light! Enjoy the speed 🚀", "چراغ سبز شد! بزن بریم گشت‌وگذار 🚀"),
        FunStage("Tunnel locked & solid ✨", "تونل قفل شد و ردیفه، حالشو ببر ✨"),
        FunStage("All clear — smooth sailing ⚡", "اتصال برقراره، سرعتت نوش جانت ⚡"),
    )

    private val disconnectedPool = listOf(
        FunStage("Ready to fly — tap Connect 🐾", "آماده پرواز! دکمه رو بزن بریم 🐾"),
        FunStage("On standby — waiting for your tap ⚡", "استندبایم، یه اشاره کن وصل شم ⚡"),
        FunStage("Disconnected — resting between runs 😌", "قطع شد! هر وقت خواستی دوباره بزن 😌"),
        FunStage("All quiet — tap power to launch 🚀", "فعلاً آرومه، دکمه پاور رو بزن بترکونیم 🚀"),
    )

    private val errorPool = listOf(
        FunStage("Oops, hit a snag! 😅", "ای وای ارور داد! 😅"),
        FunStage("This route didn't cooperate 🔧", "این مسیر راه نداد! یه بار دیگه بزن 🔧"),
        FunStage("Server stayed silent — check logs 🔍", "سرور جواب نداد! لاگ رو یه نگاه بنداز 🔍"),
    )

    private fun pick(pool: List<FunStage>, seed: Long): FunStage {
        val idx = (abs(seed) % pool.size).toInt()
        return pool[idx]
    }

    fun fromLogLine(line: String, seed: Long = System.currentTimeMillis() / 2000L): FunStage? {
        val lower = line.lowercase()
        val s = seed + line.hashCode()
        return when {
            lower.contains("trydatastoreopendb") || lower.contains("psiphon stopped before it was ready") ->
                pick(cacheResetPool, s)
            lower.contains("scan deadline reached") || lower.contains("no usable masque gateway") || lower.contains("no clean endpoint found") ->
                pick(rescanPool, s)
            lower.contains("hunting for") || lower.contains("scan mode=") ->
                pick(scanningPool, s)
            lower.contains("candidate ok") ->
                pick(candidatePool, s)
            lower.contains("best gateway") || lower.contains("selected masque") || lower.contains("selected wireguard") || lower.contains("using forced peer") ->
                pick(lockedPool, s)
            lower.contains("tls established") || lower.contains("connect-ip request sent") ->
                pick(tlsPool, s)
            lower.contains("connect-ip status: 200") || lower.contains("validating data-plane") || lower.contains("tunnel validated") || lower.contains("socks5 server listening") ->
                pick(validatePool, s)
            lower.contains("psiphon shape: cdn") || lower.contains("psiphon-akamai") ->
                pick(akamaiPool, s)
            lower.contains("psiphon is waiting") || lower.contains("starting psiphon") || lower.contains("psiphon reached a server") || lower.contains("psiphon is ready") ->
                pick(psiphonPool, s)
            lower.contains("bootstrapping tor") ->
                FunStage("Spinning up Tor relays... 🧅", "داره مسیر تور رو می‌سازه، یه کم صبر کن... 🧅")
            lower.contains("disconnecting tunnel") ->
                FunStage("Disconnecting cleanly... 👋", "داره قطع می‌کنه... فعلاً خداحافظ 👋")
            else -> null
        }
    }

    fun headlineForState(
        state: TunnelState,
        isFa: Boolean,
        latestLogLine: String = "",
        rotationSeed: Long = 0L,
    ): String {
        return when (state) {
            is TunnelState.Connecting -> {
                val fromLog = if (latestLogLine.isNotBlank()) fromLogLine(latestLogLine, rotationSeed) else null
                if (fromLog != null) {
                    if (isFa) fromLog.fa else fromLog.en
                } else {
                    if (isFa) state.stageLabelFa.ifBlank { "صبور باش داره وصل میشه... 🚀" }
                    else state.stageLabelEn.ifBlank { "Hang tight, connecting... 🚀" }
                }
            }
            is TunnelState.Connected -> {
                val item = pick(connectedPool, state.connectedAtEpochMs + rotationSeed)
                if (isFa) item.fa else item.en
            }
            is TunnelState.Error -> {
                val item = pick(errorPool, state.error.hashCode().toLong() + rotationSeed)
                val base = if (isFa) item.fa else item.en
                val detail = if (isFa) state.error.titleFa else state.error.titleEn
                "$base ($detail)"
            }
            TunnelState.Disconnected -> {
                val item = pick(disconnectedPool, rotationSeed)
                if (isFa) item.fa else item.en
            }
        }
    }
}
