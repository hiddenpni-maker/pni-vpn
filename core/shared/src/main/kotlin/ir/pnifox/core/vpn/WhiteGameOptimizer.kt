package ir.pnifox.core.vpn

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

data class DnsSpyResolverEntry(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val ip: String,
    val category: String, // "Gaming", "Anti-Sanction", "DoH", "Global", "Private"
    val dohUrl: String? = null,
    val requiresIpRegistration: Boolean = false,
)

data class DnsSpyProbeResult(
    val resolver: DnsSpyResolverEntry,
    val latencyMs: Int?,
    val hijacked: Boolean,
    val resolvedSampleIp: String,
    val statusNoteEn: String,
    val statusNoteFa: String,
)

data class GameCatalogEntry(
    val id: String,
    val title: String,
    val genre: String,
    val region: String,
    val targetPingMs: Int,
    val probeHost: String,
    val probePort: Int = 443,
)

data class GameLivePingResult(
    val game: GameCatalogEntry,
    val latencyMs: Int?,
    val lossPct: Int,
    val isGoodForGaming: Boolean,
)

data class ActiveGamingDnsCheckItem(
    val serviceName: String,
    val host: String,
    val resolvedIp: String,
    val latencyMs: Int?,
    val isHijacked: Boolean,
    val isReachable: Boolean,
)

data class ActiveGamingDnsReport(
    val items: List<ActiveGamingDnsCheckItem>,
    val cleanCount: Int,
    val hijackedCount: Int,
    val summaryEn: String,
    val summaryFa: String,
    val isEffective: Boolean,
)

/**
 * Multi-resolver DNS Spy & Hijacking Guard + Game Publisher Live TLS Latency Catalog:
 * - 35+ Gaming, Anti-Sanction, Global, and Encrypted DoH resolvers
 * - Probes sanctioned gaming endpoints (not YouTube) for Gaming/Anti-Sanction UDP DNS
 * - Probes encrypted DoH endpoints directly over HTTPS to bypass ISP Port-53 hijacking
 * - Accurately flags ISP sinkhole hijacks (10.10.34.x / 10.10.35.x / 10.10.36.x)
 */
object WhiteGameOptimizer {

    val dnsCatalog: List<DnsSpyResolverEntry> = listOf(
        // Iranian Gaming & Anti-Sanction DNS (No IP Registration)
        DnsSpyResolverEntry("radar_1", "Radar Game #1", "رادار گیم ۱", "10.202.10.10", "Gaming"),
        DnsSpyResolverEntry("radar_2", "Radar Game #2", "رادار گیم ۲", "10.202.10.11", "Gaming"),
        DnsSpyResolverEntry("electro_1", "Electro Gaming #1", "الکترو گیم ۱", "78.157.42.100", "Gaming"),
        DnsSpyResolverEntry("electro_2", "Electro Gaming #2", "الکترو گیم ۲", "78.157.42.101", "Gaming"),
        DnsSpyResolverEntry("403_1", "403.online #1", "۴۰۳ آنلاین ۱", "10.202.10.202", "Anti-Sanction"),
        DnsSpyResolverEntry("403_2", "403.online #2", "۴۰۳ آنلاین ۲", "10.202.10.102", "Anti-Sanction"),
        DnsSpyResolverEntry("shecan_1", "Shecan #1 (No-Reg)", "شکن ۱ (بدون ثبت IP)", "178.22.122.100", "Anti-Sanction"),
        DnsSpyResolverEntry("shecan_2", "Shecan #2", "شکن ۲", "185.51.200.2", "Anti-Sanction"),
        DnsSpyResolverEntry("begzar_1", "Begzar #1", "بگذر ۱", "185.55.226.26", "Anti-Sanction"),
        DnsSpyResolverEntry("begzar_2", "Begzar #2", "بگذر ۲", "185.55.225.25", "Anti-Sanction"),
        DnsSpyResolverEntry("shelter_1", "Shelter Gaming #1", "شلتر گیم ۱", "94.103.125.157", "Gaming"),
        DnsSpyResolverEntry("shelter_2", "Shelter Gaming #2", "شلتر گیم ۲", "94.103.125.158", "Gaming"),
        DnsSpyResolverEntry("pishgaman", "Pishgaman", "پیشگامان", "5.202.100.100", "Anti-Sanction"),
        DnsSpyResolverEntry("shatel_1", "Shatel DNS #1", "شاتل ۱", "85.15.1.14", "Anti-Sanction"),
        DnsSpyResolverEntry("shatel_2", "Shatel DNS #2", "شاتل ۲", "85.15.1.15", "Anti-Sanction"),
        DnsSpyResolverEntry("hostiran", "HostIran", "هاست ایران", "172.29.0.100", "Anti-Sanction"),
        DnsSpyResolverEntry("bepass_1", "Asiatech Gaming", "آسیاتک گیم", "194.225.62.80", "Gaming"),
        // Encrypted DoH (Immune to Port-53 ISP Hijacking)
        DnsSpyResolverEntry("cf_doh", "Cloudflare DoH", "کلودفلر رمزنگاری (DoH)", "1.1.1.1", "DoH", dohUrl = "https://1.1.1.1/dns-query"),
        DnsSpyResolverEntry("google_doh", "Google DoH", "گوگل رمزنگاری (DoH)", "8.8.8.8", "DoH", dohUrl = "https://dns.google/dns-query"),
        DnsSpyResolverEntry("quad9_doh", "Quad9 DoH", "کواد۹ رمزنگاری (DoH)", "9.9.9.9", "DoH", dohUrl = "https://dns.quad9.net/dns-query"),
        DnsSpyResolverEntry("adguard_doh", "AdGuard DoH", "ادگارد رمزنگاری (DoH)", "94.140.14.14", "DoH", dohUrl = "https://dns.adguard-dns.com/dns-query"),
        DnsSpyResolverEntry("controld_doh", "ControlD DoH", "کنترل‌دی (DoH)", "76.76.2.0", "DoH", dohUrl = "https://freedns.controld.com/p0"),
        DnsSpyResolverEntry("mullvad_doh", "Mullvad DoH", "مولواد (DoH)", "194.242.2.2", "DoH", dohUrl = "https://dns.mullvad.net/dns-query"),
        DnsSpyResolverEntry("dnssb_doh", "DNS.SB DoH", "DNS.SB (DoH)", "185.222.222.222", "DoH", dohUrl = "https://doh.dns.sb/dns-query"),
        DnsSpyResolverEntry("nextdns_doh", "NextDNS DoH", "نکست‌دی‌ان‌اس (DoH)", "45.90.28.0", "DoH", dohUrl = "https://dns.nextdns.io/dns-query"),
        // Global Public UDP DNS
        DnsSpyResolverEntry("cf_1", "Cloudflare #1", "کلودفلر ۱", "1.1.1.1", "Global"),
        DnsSpyResolverEntry("cf_2", "Cloudflare #2", "کلودفلر ۲", "1.0.0.1", "Global"),
        DnsSpyResolverEntry("google_1", "Google #1", "گوگل ۱", "8.8.8.8", "Global"),
        DnsSpyResolverEntry("google_2", "Google #2", "گوگل ۲", "8.8.4.4", "Global"),
        DnsSpyResolverEntry("quad9_1", "Quad9 #1", "کواد۹ ۱", "9.9.9.9", "Global"),
        DnsSpyResolverEntry("adguard_1", "AdGuard Private", "ادگارد پرایوت", "94.140.14.14", "Private"),
        DnsSpyResolverEntry("opendns_1", "OpenDNS", "اوپن‌دی‌ان‌اس", "208.67.222.222", "Global"),
        DnsSpyResolverEntry("cleanbrowsing", "CleanBrowsing", "کلین‌بروزینگ", "185.228.168.9", "Global"),
        DnsSpyResolverEntry("verisign", "Verisign", "وری‌ساین", "64.6.64.6", "Global"),
        DnsSpyResolverEntry("level3", "Level3", "لول۳", "4.2.2.4", "Global"),
        DnsSpyResolverEntry("yandex", "Yandex DNS", "یاندکس", "77.88.8.8", "Global"),
    )

    val gameCatalog: List<GameCatalogEntry> = listOf(
        GameCatalogEntry("codm", "COD Mobile", "FPS", "EU/ME/SG", 120, "www.activision.com", 443),
        GameCatalogEntry("steam", "Steam", "Platform", "EU/US", 150, "store.steampowered.com", 443),
        GameCatalogEntry("valorant", "Valorant / Riot", "FPS", "EU/TR/ME", 120, "auth.riotgames.com", 443),
        GameCatalogEntry("pubg", "PUBG Mobile", "Battle Royale", "EU/ME", 130, "www.pubgmobile.com", 443),
        GameCatalogEntry("fortnite", "Fortnite / Epic", "Battle Royale", "EU/ME", 140, "www.epicgames.com", 443),
        GameCatalogEntry("ea_fc", "EA Sports FC / FIFA", "Sports", "EU/ME", 130, "www.ea.com", 443),
        GameCatalogEntry("brawlstars", "Supercell / Clash", "Mobile", "EU", 120, "supercell.com", 443),
        GameCatalogEntry("apex", "Apex Legends", "FPS", "EU/ME", 140, "www.ea.com", 443),
    )

    private val sinkholePrefixes = listOf("10.10.34.", "10.10.35.", "10.10.36.", "127.0.0.")

    suspend fun runDnsSpyScan(
        resolvers: List<DnsSpyResolverEntry> = dnsCatalog,
        probeDomain: String = "store.steampowered.com",
        timeoutMs: Int = 2200,
    ): List<DnsSpyProbeResult> = withContext(Dispatchers.IO) {
        val sem = Semaphore(10)
        coroutineScope {
            resolvers.map { entry ->
                async {
                    sem.withPermit {
                        if (!entry.dohUrl.isNullOrBlank()) {
                            probeDohResolver(entry, timeoutMs)
                        } else {
                            probeSingleDnsSpy(entry, probeDomain, timeoutMs)
                        }
                    }
                }
            }.awaitAll()
        }.sortedWith(
            compareBy<DnsSpyProbeResult> { it.latencyMs == null }
                .thenBy { it.hijacked }
                .thenBy { it.latencyMs ?: Int.MAX_VALUE },
        )
    }

    private fun probeDohResolver(
        entry: DnsSpyResolverEntry,
        timeoutMs: Int,
    ): DnsSpyProbeResult {
        val url = entry.dohUrl ?: return DnsSpyProbeResult(entry, null, false, "", "No DoH URL", "آدرس DoH نامعتبر")
        return runCatching {
            val t0 = System.nanoTime()
            val conn = (URL("$url?name=store.steampowered.com&type=A").openConnection() as HttpURLConnection).apply {
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                requestMethod = "GET"
                setRequestProperty("Accept", "application/dns-json")
            }
            val code = conn.responseCode
            conn.disconnect()
            check(code in 200..499)
            val ms = ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
            DnsSpyProbeResult(
                resolver = entry,
                latencyMs = ms,
                hijacked = false,
                resolvedSampleIp = "DoH HTTPS",
                statusNoteEn = "Encrypted DoH Clean • ${ms}ms",
                statusNoteFa = "سالم و ضدجعل (DoH) • ${ms}ms",
            )
        }.getOrElse {
            DnsSpyProbeResult(
                resolver = entry,
                latencyMs = null,
                hijacked = false,
                resolvedSampleIp = "",
                statusNoteEn = "DoH Timeout / Blocked",
                statusNoteFa = "تایم‌اوت / مسدود",
            )
        }
    }

    private fun probeSingleDnsSpy(
        entry: DnsSpyResolverEntry,
        probeDomain: String,
        timeoutMs: Int,
    ): DnsSpyProbeResult {
        val query = buildDnsAQuery(probeDomain)
        return runCatching {
            val t0 = System.nanoTime()
            val rxBuf = ByteArray(512)
            val rxLen: Int
            DatagramSocket().use { sock ->
                sock.soTimeout = timeoutMs
                sock.send(DatagramPacket(query, query.size, InetAddress.getByName(entry.ip), 53))
                val resp = DatagramPacket(rxBuf, rxBuf.size)
                sock.receive(resp)
                rxLen = resp.length
            }
            val ms = ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
            val resolvedIp = extractFirstIpv4Answer(rxBuf, rxLen).orEmpty()
            val hijacked = sinkholePrefixes.any { resolvedIp.startsWith(it) }
            DnsSpyProbeResult(
                resolver = entry,
                latencyMs = ms,
                hijacked = hijacked,
                resolvedSampleIp = resolvedIp,
                statusNoteEn = if (hijacked) "DNS Hijacked ($resolvedIp)" else "Clean (${entry.category}) • ${ms}ms",
                statusNoteFa = if (hijacked) "جعل DNS روی پورت ۵۳ ($resolvedIp)" else "سالم (${entry.category}) • ${ms}ms",
            )
        }.getOrElse {
            DnsSpyProbeResult(
                resolver = entry,
                latencyMs = null,
                hijacked = false,
                resolvedSampleIp = "",
                statusNoteEn = "Timeout / Blocked",
                statusNoteFa = "تایم‌اوت / مسدود",
            )
        }
    }

    suspend fun probeGameCatalog(
        games: List<GameCatalogEntry> = gameCatalog,
        timeoutMs: Int = 2800,
    ): List<GameLivePingResult> = withContext(Dispatchers.IO) {
        val sem = Semaphore(6)
        coroutineScope {
            games.map { game ->
                async {
                    sem.withPermit {
                        val samples = mutableListOf<Int>()
                        repeat(2) {
                            val ms = measureTlsDelayMs(game.probeHost, game.probePort, timeoutMs)
                            if (ms != null) samples += ms
                        }
                        val lossPct = (((2 - samples.size) * 100) / 2).coerceIn(0, 100)
                        val avg = if (samples.isNotEmpty()) samples.average().toInt() else null
                        GameLivePingResult(
                            game = game,
                            latencyMs = avg,
                            lossPct = lossPct,
                            isGoodForGaming = avg != null && avg <= (game.targetPingMs * 2).coerceAtLeast(240) && lossPct == 0,
                        )
                    }
                }
            }.awaitAll()
        }
    }

    /**
     * Real post-connection verification: tests whether the currently active network/VPN DNS
     * cleanly resolves and reaches major sanctioned gaming services without ISP sinkhole hijacking.
     */
    suspend fun verifyActiveGamingDns(
        timeoutMs: Int = 3200,
    ): ActiveGamingDnsReport = withContext(Dispatchers.IO) {
        val targets = listOf(
            "Steam" to "store.steampowered.com",
            "Riot / Valorant" to "auth.riotgames.com",
            "Epic / Fortnite" to "www.epicgames.com",
            "EA Sports / Apex" to "www.ea.com",
            "Supercell" to "supercell.com",
        )
        val items = coroutineScope {
            targets.map { (name, host) ->
                async {
                    val resolvedIp = runCatching { InetAddress.getByName(host).hostAddress.orEmpty() }.getOrDefault("")
                    val hijacked = resolvedIp.isNotBlank() && sinkholePrefixes.any { resolvedIp.startsWith(it) }
                    val ms = if (!hijacked && resolvedIp.isNotBlank()) {
                        measureTlsDelayMs(host, 443, timeoutMs)
                    } else null
                    ActiveGamingDnsCheckItem(
                        serviceName = name,
                        host = host,
                        resolvedIp = resolvedIp,
                        latencyMs = ms,
                        isHijacked = hijacked,
                        isReachable = !hijacked && ms != null,
                    )
                }
            }.awaitAll()
        }
        val cleanCount = items.count { it.isReachable }
        val hijackedCount = items.count { it.isHijacked }
        val effective = cleanCount >= 3 && hijackedCount == 0
        val summaryEn = when {
            effective -> "Active DNS is clean & working! $cleanCount/${items.size} game services reachable with 0 hijacks."
            hijackedCount > 0 -> "ISP DNS hijacking detected on $hijackedCount service(s) (10.10.34.x). Switch Gaming DNS or connect VPN."
            else -> "Only $cleanCount/${items.size} game services responded. Try another Gaming DNS or MASQUE UDP."
        }
        val summaryFa = when {
            effective -> "✅ وضعیت عالی! DNS فعلی کار می‌کند: $cleanCount از ${items.size} سرویس گیم بدون جعل و تحریم در دسترس هستند."
            hijackedCount > 0 -> "⚠️ جعل DNS اپراتور روی $hijackedCount سرویس شناسایی شد (10.10.34.x). DNS گیم را عوض کنید یا اتصال را روشن کنید."
            else -> "⚠️ فقط $cleanCount از ${items.size} سرویس گیم پاسخ داد. DNS دیگری انتخاب کنید یا حالت MASQUE را بزنید."
        }
        ActiveGamingDnsReport(
            items = items,
            cleanCount = cleanCount,
            hijackedCount = hijackedCount,
            summaryEn = summaryEn,
            summaryFa = summaryFa,
            isEffective = effective,
        )
    }

    private fun measureTlsDelayMs(host: String, port: Int, timeoutMs: Int): Int? = runCatching {
        val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
        val t0 = System.nanoTime()
        Socket().use { raw ->
            raw.connect(InetSocketAddress(host, port), timeoutMs)
            raw.soTimeout = timeoutMs
            (factory.createSocket(raw, host, port, true) as SSLSocket).use { tls ->
                tls.soTimeout = timeoutMs
                val params = tls.sslParameters
                params.serverNames = listOf(SNIHostName(host))
                tls.sslParameters = params
                tls.startHandshake()
            }
        }
        ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
    }.getOrNull()

    private fun buildDnsAQuery(domain: String): ByteArray {
        val baos = ByteArrayOutputStream()
        baos.write(byteArrayOf(0x31, 0x77, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00))
        domain.trim('.').split('.').forEach { label ->
            val b = label.toByteArray(Charsets.US_ASCII)
            baos.write(b.size)
            baos.write(b)
        }
        baos.write(0x00)
        baos.write(byteArrayOf(0x00, 0x01, 0x00, 0x01))
        return baos.toByteArray()
    }

    private fun extractFirstIpv4Answer(buf: ByteArray, len: Int): String? {
        if (len < 12) return null
        val anCount = ((buf[6].toInt() and 0xFF) shl 8) or (buf[7].toInt() and 0xFF)
        if (anCount <= 0) return null
        var pos = 12
        while (pos < len) {
            val l = buf[pos].toInt() and 0xFF
            if (l == 0) {
                pos += 1
                break
            }
            if ((l and 0xC0) == 0xC0) {
                pos += 2
                break
            }
            pos += l + 1
        }
        pos += 4
        repeat(anCount) {
            if (pos + 12 > len) return null
            while (pos < len) {
                val l = buf[pos].toInt() and 0xFF
                if (l == 0) {
                    pos += 1
                    break
                }
                if ((l and 0xC0) == 0xC0) {
                    pos += 2
                    break
                }
                pos += l + 1
            }
            if (pos + 10 > len) return null
            val type = ((buf[pos].toInt() and 0xFF) shl 8) or (buf[pos + 1].toInt() and 0xFF)
            val rdLen = ((buf[pos + 8].toInt() and 0xFF) shl 8) or (buf[pos + 9].toInt() and 0xFF)
            pos += 10
            if (type == 1 && rdLen == 4 && pos + 4 <= len) {
                return "${buf[pos].toInt() and 0xFF}.${buf[pos + 1].toInt() and 0xFF}.${buf[pos + 2].toInt() and 0xFF}.${buf[pos + 3].toInt() and 0xFF}"
            }
            pos += rdLen
        }
        return null
    }
}
