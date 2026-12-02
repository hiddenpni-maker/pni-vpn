package ir.pnifox.core.vpn

import ir.pnifox.core.model.DnsEngineType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.atomic.AtomicInteger

data class DnsResolverCandidate(
    val label: String,
    val ip: String,
    val category: String,
)

enum class DnsLeakStatus {
    EXTERNAL_LEAK_OPEN,
    DOMESTIC_ONLY_OR_BLOCKED,
    POISONED,
    TIMEOUT,
}

enum class BlackoutDiagnosisLevel {
    READY_LEAK_OPEN,
    LIMITED_RETRY_OR_RELAY,
    BLOCKED_NEED_RELAY,
}

data class BlackoutDiagnosisSummary(
    val level: BlackoutDiagnosisLevel,
    val titleEn: String,
    val titleFa: String,
    val detailEn: String,
    val detailFa: String,
    val bestLeakIp: String?,
)

data class DnsE2EResult(
    val label: String,
    val ip: String,
    val category: String,
    val latencyMs: Long,
    val isReachable: Boolean,
    val isPoisoned: Boolean,
    val resolvedSampleIp: String?,
    val statusNoteEn: String,
    val statusNoteFa: String,
    val nsLeakVerified: Boolean = false,
    val leakStatus: DnsLeakStatus = if (isPoisoned) DnsLeakStatus.POISONED else if (isReachable) DnsLeakStatus.EXTERNAL_LEAK_OPEN else DnsLeakStatus.TIMEOUT,
)

/**
 * Zero-ICMP Port-53 End-to-End & Blackout Leak DNS Scanner.
 * Because many Iranian ISPs block ICMP echo (`ping`), this scanner tests real DNS wire
 * resolution over UDP Port 53, verifies A records against ISP sinkholes (`10.10.34.x`),
 * and optionally probes external NS/TXT delegation leaks for DNSTT / Slipstream blackouts.
 */
object DnsE2EScanner {

    val builtInCandidates: List<DnsResolverCandidate> = listOf(
        // Iranian ISP / Domestic Resolvers (priority candidates for UDP/53 blackout leaks)
        DnsResolverCandidate("TCI (مخابرات ۱)", "217.218.127.127", "Iran-ISP"),
        DnsResolverCandidate("TCI Alt (مخابرات ۲)", "217.218.155.155", "Iran-ISP"),
        DnsResolverCandidate("Shatel (شاتل)", "85.15.1.14", "Iran-ISP"),
        DnsResolverCandidate("Asiatech (آسیاتک)", "94.232.174.194", "Iran-ISP"),
        DnsResolverCandidate("ParsOnline (پارس‌آنلاین)", "91.98.128.2", "Iran-ISP"),
        DnsResolverCandidate("Mobinnet (مبین‌نت)", "46.224.1.221", "Iran-ISP"),
        // Iranian Anti-Sanction / Gaming Resolvers
        DnsResolverCandidate("Radar Game (رادار)", "10.202.10.10", "Gaming"),
        DnsResolverCandidate("Radar Alt", "10.202.10.11", "Gaming"),
        DnsResolverCandidate("403 Online", "10.202.10.202", "Gaming"),
        DnsResolverCandidate("403 Alt", "10.202.10.102", "Gaming"),
        DnsResolverCandidate("Shecan DNS (شکن)", "178.22.122.100", "Gaming"),
        DnsResolverCandidate("Shecan Alt", "185.51.200.2", "Gaming"),
        DnsResolverCandidate("Electro DNS (الکترو)", "78.157.42.100", "Gaming"),
        DnsResolverCandidate("Electro Alt", "78.157.42.101", "Gaming"),
        DnsResolverCandidate("Begzar DNS (بگذر)", "185.55.226.26", "Gaming"),
        DnsResolverCandidate("Shelter DNS", "94.103.125.157", "Gaming"),
        // Global Resolvers
        DnsResolverCandidate("Cloudflare Primary", "1.1.1.1", "Global"),
        DnsResolverCandidate("Cloudflare Alt", "1.0.0.1", "Global"),
        DnsResolverCandidate("Google DNS", "8.8.8.8", "Global"),
        DnsResolverCandidate("Google Alt", "8.8.4.4", "Global"),
        DnsResolverCandidate("Quad9 Unfiltered", "9.9.9.10", "DNSTT"),
        DnsResolverCandidate("Quad9 Secure", "9.9.9.9", "Global"),
        DnsResolverCandidate("OpenDNS", "208.67.222.222", "DNSTT"),
        DnsResolverCandidate("OpenDNS Alt", "208.67.220.220", "DNSTT"),
        DnsResolverCandidate("AdGuard DNS", "94.140.14.14", "Global"),
        DnsResolverCandidate("CleanBrowsing", "185.228.168.9", "Global"),
        DnsResolverCandidate("Verisign DNS", "64.6.64.6", "DNSTT"),
    )

    fun pairedSecondaryFor(primaryAddress: String): String {
        val cleanIp = primaryAddress.trim()
            .removePrefix("https://").removePrefix("http://")
            .removePrefix("tls://").removePrefix("quic://")
            .substringBefore('/').substringBefore(':')
        return when (cleanIp) {
            "178.22.122.100" -> "185.51.200.2:53"
            "185.51.200.2" -> "178.22.122.100:53"
            "78.157.42.100" -> "78.157.42.101:53"
            "78.157.42.101" -> "78.157.42.100:53"
            "10.202.10.202" -> "10.202.10.102:53"
            "10.202.10.102" -> "10.202.10.202:53"
            "10.202.10.10" -> "10.202.10.11:53"
            "10.202.10.11" -> "10.202.10.10:53"
            "185.55.226.26" -> "185.55.225.25:53"
            "94.103.125.157" -> "94.103.125.158:53"
            "1.1.1.1" -> "1.0.0.1:53"
            "1.0.0.1" -> "1.1.1.1:53"
            "8.8.8.8" -> "8.8.4.4:53"
            "8.8.4.4" -> "8.8.8.8:53"
            "9.9.9.9" -> "149.112.112.112:53"
            "208.67.222.222" -> "208.67.220.220:53"
            "94.140.14.14" -> "94.140.15.15:53"
            else -> ""
        }
    }

    suspend fun scanResolvers(
        extraIpsCsv: String = "",
        probeDomain: String = "youtube.com",
        concurrency: Int = 8,
        timeoutMs: Int = 1_800,
        blackoutLeakCheck: Boolean = false,
        tunnelNameserver: String = "",
        candidates: List<DnsResolverCandidate> = builtInCandidates,
        onProgress: ((done: Int, total: Int) -> Unit)? = null,
    ): List<DnsE2EResult> = coroutineScope {
        val extras = extraIpsCsv.split(',', '\n', ' ')
            .map { it.trim().substringBefore(':') }
            .filter { it.count { ch -> ch == '.' } == 3 }
            .map { DnsResolverCandidate("Custom ($it)", it, "Custom") }
        val allCandidates = (candidates + extras).distinctBy { it.ip }
        val total = allCandidates.size
        val doneCount = AtomicInteger(0)
        val sem = Semaphore(concurrency.coerceIn(1, 16))

        allCandidates.map { candidate ->
            async(Dispatchers.IO) {
                sem.withPermit {
                    val res = probeSingle(
                        candidate = candidate,
                        probeDomain = probeDomain,
                        timeoutMs = timeoutMs,
                        blackoutLeakCheck = blackoutLeakCheck,
                        tunnelNameserver = tunnelNameserver,
                    )
                    val cur = doneCount.incrementAndGet()
                    onProgress?.invoke(cur, total)
                    res
                }
            }
        }.awaitAll().sortedWith(
            compareBy<DnsE2EResult>(
                { !(it.isReachable && !it.isPoisoned) },
                { !it.nsLeakVerified },
                { it.latencyMs },
            ),
        )
    }

    /** Anti-sanction + clean global resolvers (excludes domestic ISP resolvers that censor games/apps). */
    fun antiSanctionScanCandidates(): List<DnsResolverCandidate> =
        builtInCandidates.filter { it.category != "Iran-ISP" }

    /**
     * Runs Port-53 scan tuned to the selected [engineType]:
     * - `DNS_CHANGER`: scans anti-sanction/global resolvers against `auth.riotgames.com` without NS-leak check.
     * - Tunnel modes (`CUSTOM_DNSTT` / `AUTO_TUNNEL`): scans domestic ISP & global resolvers for external NS/TXT leak.
     */
    suspend fun scanResolversForEngine(
        engineType: DnsEngineType,
        extraIpsCsv: String = "",
        tunnelNameserver: String = "",
        blackoutLeakCheck: Boolean = true,
        timeoutMs: Int = 1_800,
        onProgress: ((done: Int, total: Int) -> Unit)? = null,
    ): List<DnsE2EResult> {
        val isChanger = engineType == DnsEngineType.DNS_CHANGER
        val probeHost = if (isChanger) "auth.riotgames.com" else "youtube.com"
        val checkLeak = blackoutLeakCheck && !isChanger
        val results = scanResolvers(
            extraIpsCsv = extraIpsCsv,
            probeDomain = probeHost,
            timeoutMs = timeoutMs,
            blackoutLeakCheck = checkLeak,
            tunnelNameserver = tunnelNameserver,
            candidates = if (isChanger) antiSanctionScanCandidates() else builtInCandidates,
            onProgress = onProgress,
        )
        if (!isChanger) return results
        return results.sortedWith(
            compareBy<DnsE2EResult>(
                { !(it.isReachable && !it.isPoisoned) },
                { it.category != "Gaming" && it.category != "Custom" },
                { it.latencyMs },
            ),
        )
    }

    fun probeSingle(
        candidate: DnsResolverCandidate,
        probeDomain: String = "youtube.com",
        timeoutMs: Int = 1_800,
        blackoutLeakCheck: Boolean = false,
        tunnelNameserver: String = "",
        port: Int = 53,
    ): DnsE2EResult {
        val cleanIp = candidate.ip.substringBefore(':').trim()
        val effectivePort = candidate.ip.substringAfter(':', "").toIntOrNull()?.coerceIn(1, 65535) ?: port
        val aOutcome = DnsWireCodec.sendUdpDnsQuery(
            resolverIp = cleanIp,
            domain = probeDomain,
            qType = DnsWireCodec.QTYPE_A,
            port = effectivePort,
            timeoutMs = timeoutMs,
        )
        val decoded = aOutcome.decoded
        if (decoded == null) {
            return DnsE2EResult(
                label = candidate.label,
                ip = candidate.ip,
                category = candidate.category,
                latencyMs = 9999L,
                isReachable = false,
                isPoisoned = false,
                resolvedSampleIp = null,
                statusNoteEn = "UDP/53 timed out",
                statusNoteFa = "عدم پاسخ پورت ۵۳",
                nsLeakVerified = false,
                leakStatus = DnsLeakStatus.TIMEOUT,
            )
        }
        val rtt = (aOutcome.latencyMs ?: 1).toLong().coerceAtLeast(1L)
        if (!decoded.isSuccessNoError) {
            val rcodeName = DnsWireCodec.rcodeLabel(decoded.rcode)
            return DnsE2EResult(
                label = candidate.label,
                ip = candidate.ip,
                category = candidate.category,
                latencyMs = 9999L,
                isReachable = false,
                isPoisoned = false,
                resolvedSampleIp = null,
                statusNoteEn = "DNS rejected ($rcodeName)",
                statusNoteFa = "رد کوئری توسط رِزالور ($rcodeName)",
                nsLeakVerified = false,
                leakStatus = DnsLeakStatus.TIMEOUT,
            )
        }

        val answerIp = aOutcome.firstIpv4
        if (answerIp.isNullOrBlank()) {
            return DnsE2EResult(
                label = candidate.label,
                ip = candidate.ip,
                category = candidate.category,
                latencyMs = 9999L,
                isReachable = false,
                isPoisoned = false,
                resolvedSampleIp = null,
                statusNoteEn = "Empty A record returned (NOERROR without IP)",
                statusNoteFa = "پاسخ خالی بدون آی‌پی (غیرقابل استفاده)",
                nsLeakVerified = false,
                leakStatus = DnsLeakStatus.DOMESTIC_ONLY_OR_BLOCKED,
            )
        }

        val poisoned = aOutcome.isPoisoned || LocalDpiDesyncServer.isPoisonedIp(answerIp)
        if (poisoned) {
            return DnsE2EResult(
                label = candidate.label,
                ip = candidate.ip,
                category = candidate.category,
                latencyMs = rtt,
                isReachable = true,
                isPoisoned = true,
                resolvedSampleIp = answerIp,
                statusNoteEn = "Poisoned ($answerIp sinkhole)",
                statusNoteFa = "مسموم‌سازی شده ($answerIp)",
                nsLeakVerified = false,
                leakStatus = DnsLeakStatus.POISONED,
            )
        }

        if (blackoutLeakCheck) {
            val targetNs = tunnelNameserver.trim().ifBlank { "cloudflare.com" }
            val qType = if (tunnelNameserver.isNotBlank()) DnsWireCodec.QTYPE_TXT else DnsWireCodec.QTYPE_NS
            val leakOutcome = DnsWireCodec.sendUdpDnsQuery(
                resolverIp = cleanIp,
                domain = targetNs,
                qType = qType,
                port = effectivePort,
                timeoutMs = timeoutMs,
            )
            val leakDecoded = leakOutcome.decoded
            val forwarded = leakDecoded != null &&
                leakDecoded.isSuccessNoError &&
                (leakDecoded.anCount > 0 || leakDecoded.nsCount > 0 || leakDecoded.hasAuthorityOrTxtRecord)
            if (forwarded) {
                val totalRtt = (leakOutcome.latencyMs?.toLong() ?: rtt).coerceAtLeast(1L)
                return DnsE2EResult(
                    label = candidate.label,
                    ip = candidate.ip,
                    category = candidate.category,
                    latencyMs = totalRtt,
                    isReachable = true,
                    isPoisoned = false,
                    resolvedSampleIp = answerIp,
                    statusNoteEn = "Port-53 Leak Open (${totalRtt}ms) — Ready for DNSTT/Slipstream",
                    statusNoteFa = "نشتی پورت ۵۳ باز است ✓ (${totalRtt}ms) — آماده DNSTT",
                    nsLeakVerified = true,
                    leakStatus = DnsLeakStatus.EXTERNAL_LEAK_OPEN,
                )
            }
            val leakErrNote = when {
                leakDecoded == null -> "NS/TXT timed out"
                !leakDecoded.isSuccessNoError -> DnsWireCodec.rcodeLabel(leakDecoded.rcode)
                else -> "empty NS/TXT"
            }
            return DnsE2EResult(
                label = candidate.label,
                ip = candidate.ip,
                category = candidate.category,
                latencyMs = rtt,
                isReachable = true,
                isPoisoned = false,
                resolvedSampleIp = answerIp,
                statusNoteEn = "Domestic A OK ($answerIp), external NS blocked ($leakErrNote)",
                statusNoteFa = "پاسخ A باز است ($answerIp)، اما نشتی خارجی NS بسته ($leakErrNote)",
                nsLeakVerified = false,
                leakStatus = DnsLeakStatus.DOMESTIC_ONLY_OR_BLOCKED,
            )
        }

        return DnsE2EResult(
            label = candidate.label,
            ip = candidate.ip,
            category = candidate.category,
            latencyMs = rtt,
            isReachable = true,
            isPoisoned = false,
            resolvedSampleIp = answerIp,
            statusNoteEn = "Clean E2E ($answerIp)",
            statusNoteFa = "پاسخ سالم ($answerIp)",
            nsLeakVerified = false,
            leakStatus = DnsLeakStatus.EXTERNAL_LEAK_OPEN,
        )
    }

    fun diagnoseBlackout(results: List<DnsE2EResult>, hasCustomTunnel: Boolean): BlackoutDiagnosisSummary {
        val leakOpen = results.filter { !it.isPoisoned && (it.nsLeakVerified || it.leakStatus == DnsLeakStatus.EXTERNAL_LEAK_OPEN && it.isReachable) }
        val domesticOrGaming = results.filter { it.isReachable && !it.isPoisoned }
        val poisonedCount = results.count { it.isPoisoned }
        val best = leakOpen.firstOrNull() ?: domesticOrGaming.firstOrNull()

        return when {
            leakOpen.any { it.nsLeakVerified } -> {
                val b = leakOpen.first { it.nsLeakVerified }
                BlackoutDiagnosisSummary(
                    level = BlackoutDiagnosisLevel.READY_LEAK_OPEN,
                    titleEn = "Port-53 Leak Found: ${b.label} (${b.ip}) • ${b.latencyMs}ms",
                    titleFa = "نشتی پورت ۵۳ باز پیدا شد: ${b.label} (${b.ip}) • ${b.latencyMs}ms",
                    detailEn = if (hasCustomTunnel) {
                        "Tap 'Apply' on ${b.ip} and tap Connect on DNSTT. Once connected, tap 'Open in Telegram' (tg://socks)."
                    } else {
                        "Port-53 external leak works on your network! Import a slipnet:// or DNSTT config (or try Auto DNS Tunnel), apply ${b.ip}, and connect."
                    },
                    detailFa = if (hasCustomTunnel) {
                        "این DNS روی اینترنت فعلی شما نشتی پورت ۵۳ به خارج دارد. روی «اعمال» بزنید و دکمه اتصال DNSTT را بزنید؛ سپس با دکمه tg://socks تلگرام را باز کنید."
                    } else {
                        "پورت ۵۳ روی نت شما به خارج نشتی دارد! برای استفاده، یک لینک slipnet:// یا مشخصات سرور DNSTT وارد کنید یا از «اتصال خودکار» استفاده کنید."
                    },
                    bestLeakIp = b.ip,
                )
            }
            domesticOrGaming.isNotEmpty() -> {
                val b = domesticOrGaming.first()
                BlackoutDiagnosisSummary(
                    level = BlackoutDiagnosisLevel.LIMITED_RETRY_OR_RELAY,
                    titleEn = "DNS Reachable (${b.ip}), but External NS Leak Blocked ($poisonedCount poisoned)",
                    titleFa = "فقط DNS داخلی/تحریم (${b.ip}) پاسخ داد — نشتی پورت ۵۳ بسته به نظر می‌رسد",
                    detailEn = "DNSTT/Slipstream over Port 53 is blocked on tested resolvers. Try MHR (Google Fronting), Akamai CDN in Unblock, or a Telegram 'ee' proxy hosted on an Iranian whitelist relay.",
                    detailFa = "رِزالورهای تست‌شده اجازه کوئری خارجی DNSTT ندادند ($poisonedCount مورد مسموم). از «MHR (رله گوگل)»، «اکامای CDN» در تب رفع فیلتر، یا پروکسی تلگرام ee با سرور واسط داخلی وایت‌لیست استفاده کنید.",
                    bestLeakIp = b.ip,
                )
            }
            else -> BlackoutDiagnosisSummary(
                level = BlackoutDiagnosisLevel.BLOCKED_NEED_RELAY,
                titleEn = "Total UDP/53 Cut — Complete Blackout Detected",
                titleFa = "خاموشی کامل پورت ۵۳ — هیچ رِزالور فعالی پاسخ نداد",
                detailEn = "Your ISP appears to block all external Port-53 DNS forwarding. Use a Telegram 'ee' FakeTLS proxy running on a whitelisted domestic Iran relay server, or MHR if Google is reachable.",
                detailFa = "در حال حاضر کل خروجی پورت ۵۳ روی اینترنت شما بسته است. در این حالت فقط «پروکسی تلگرام ee روی سرور واسط داخل ایران (وایت‌لیست)» یا در صورت باز بودن گوگل تب «MHR» و یا اشتراک هات‌اسپات از یک خط متصل دیگر جواب می‌دهد.",
                bestLeakIp = null,
            )
        }
    }
}
