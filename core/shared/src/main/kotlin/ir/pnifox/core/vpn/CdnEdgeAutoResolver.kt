package ir.pnifox.core.vpn

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import kotlin.random.Random

data class ResolvedCdnPlan(
    val cdnSet: String,
    val ips: List<String>,
    val sniHostnames: List<String> = emptyList(),
    val strategyLabelEn: String = "",
    val strategyLabelFa: String = "",
)

data class VerifiedCdnEdge(
    val ip: String,
    val tcpMs: Int,
    val tlsMs: Int?,
    val workingSni: String = "",
)

/**
 * Modem & Blackout resilient CDN Fronting Auto-Resolver & Deep Probe Engine.
 *
 * Why home modems (ADSL / TD-LTE / Fiber) often fail where mobile ISPs (Irancell) succeed:
 * 1. Modem ISP DNS often blocks, hijacks (`10.10.34.x`), or returns a single DPI-throttled subnet.
 * 2. ISP DPI frequently allows raw TCP SYN-ACK on :443 while dropping/resetting `TLS ClientHello` + SNI.
 * 3. Selecting only Fastly because TCP:443 replied prevents trying Akamai's 2,200+ CIDR subnets or alternate SNIs.
 *
 * This engine combines native DNS with diverse CIDR sampling (`akamai_v4.txt`), verifies real
 * `TLS + SNI` handshakes across clean shared-pool SNIs, and produces multiple distinct fallback
 * cascade batches (varying `/16` subnets, SNIs, and CDN providers) for rapid ~28s cascade connect.
 */
object CdnEdgeAutoResolver {

    // Shared-pool Akamai fronting edges (excludes dedicated enterprise slots like apple.com/microsoft.com that return 400)
    val akamaiSharedHosts = listOf(
        "www.akamai.com",
        "www.akamaized.net",
        "a248.e.akamai.net",
        "e28578.dsca.akamaiedge.net",
        "a1.akamaiedge.net",
        "e1.akamaiedge.net",
        "e2.akamaiedge.net",
        "s.yimg.com",
    )

    // Diverse core Akamai IPv4 ranges used when offline asset list isn't passed explicitly
    val akamaiBuiltinCidrs = listOf(
        "2.16.0.0/13",
        "23.0.0.0/12",
        "23.32.0.0/11",
        "23.64.0.0/14",
        "23.72.0.0/13",
        "23.192.0.0/11",
        "69.192.0.0/16",
        "72.246.0.0/15",
        "88.221.0.0/16",
        "92.122.0.0/15",
        "96.6.0.0/15",
        "96.16.0.0/15",
        "104.64.0.0/10",
        "118.214.0.0/16",
        "172.224.0.0/12",
        "184.24.0.0/13",
        "184.50.0.0/15",
        "184.84.0.0/14",
    )

    // Pure Fastly Anycast edges (excludes geo-DNS domains like jsdelivr that can return Cloudflare 104.16.x)
    val fastlyHosts = listOf(
        "pypi.org",
        "files.pythonhosted.org",
        "www.fastly.com",
        "github.githubassets.com",
    )

    val cloudflareHosts = listOf(
        "www.cloudflare.com",
        "speed.cloudflare.com",
    )

    val cloudfrontHosts = listOf(
        "d0.awsstatic.com",
        "a0.awsstatic.com",
        "aws.amazon.com",
    )

    val bunnyHosts = listOf(
        "bunny.net",
        "bunnycdn.com",
    )

    val vercelHosts = listOf(
        "vercel.com",
        "nextjs.org",
    )

    val githubHosts = listOf(
        "github.com",
        "raw.githubusercontent.com",
    )

    /**
     * Builds ordered, distinct cascade connection plans for resilient modem / National Internet connect:
     * - If cached working IPs still pass real `TLS + SNI` verification right now -> Batch 0 for fast reconnect.
     * - For Akamai (`psiphon-akamai` or `Auto`), samples across diverse Akamai CIDRs + DNS, verifies real
     *   `TLS ClientHello + SNI` handshakes across Akamai shared SNIs, and splits diverse `/16` subnets into
     *   Batch 1 and Batch 2 with rotated working SNIs.
     * - For `Auto`, evaluates Akamai Deep, Fastly, and CloudFront with real TLS verification so a broken
     *   TCP-only provider never blocks working providers.
     */
    suspend fun resolveCascadePlans(
        cdnSets: String,
        akamaiCidrs: List<String> = emptyList(),
        preferredSnis: List<String> = emptyList(),
        cachedWorkingIps: List<String> = emptyList(),
        cachedWorkingSet: String = "",
        cachedWorkingSni: String = "",
        maxIpsPerBatch: Int = 10,
        onLog: (String) -> Unit = {},
    ): List<ResolvedCdnPlan> = withContext(Dispatchers.IO) {
        val cleanSet = cdnSets.trim().lowercase()
        val plans = mutableListOf<ResolvedCdnPlan>()

        // 0. Fast verification of previously working edge cache on the same network
        val cachedClean = cachedWorkingIps.map { it.trim() }.filter(::isValidPublicEdgeIpv4).distinct()
        if (cachedClean.isNotEmpty()) {
            val checkSet = cachedWorkingSet.trim().lowercase().ifBlank { cleanSet }
            val matchesRequestedSet = cleanSet.isBlank() ||
                (checkSet.isNotBlank() && checkSet.contains(cleanSet.removePrefix("psiphon-")))
            if (matchesRequestedSet) {
                val sniPool = buildSniCandidatesForSet(checkSet, preferredSnis, cachedWorkingSni)
                val cachedVerified = verifyEdgeListWithTls(
                    ips = cachedClean.take(6),
                    sniCandidates = sniPool.take(2),
                    timeoutMs = 1500,
                )
                if (cachedVerified.isNotEmpty()) {
                    val winningSni = cachedVerified.firstOrNull { it.workingSni.isNotBlank() }?.workingSni.orEmpty()
                    val bestSnis = (listOfNotNull(winningSni.takeIf { it.isNotBlank() }) + sniPool).distinct().take(4)
                    val effectiveSet = cachedWorkingSet.ifBlank { cleanSet.ifBlank { "psiphon-akamai" } }
                    plans += ResolvedCdnPlan(
                        cdnSet = effectiveSet,
                        ips = cachedVerified.map { it.ip },
                        sniHostnames = bestSnis,
                        strategyLabelEn = "Saved verified edge ($effectiveSet)",
                        strategyLabelFa = "اتصال سریع با آی‌پی سالم قبلی ($effectiveSet)",
                    )
                    onLog("Verified ${cachedVerified.size} cached $effectiveSet IPs via TLS+SNI (fastest: ${cachedVerified.first().ip} @ ${cachedVerified.first().tlsMs ?: cachedVerified.first().tcpMs}ms)")
                }
            }
        }

        // Helper to build diverse Akamai batches with real TLS + Multi-SNI verification
        suspend fun resolveAkamaiPlans(): List<ResolvedCdnPlan> {
            val sniPool = buildSniCandidatesForSet("psiphon-akamai", preferredSnis)
            val cidrSource = akamaiCidrs.ifEmpty { akamaiBuiltinCidrs }
            val dnsIps = resolveHostsViaOsDns(akamaiSharedHosts)
            val cidrSamples = JvmCdnScanner.expandCidrs(
                cidrs = cidrSource,
                maxSamples = 72,
                excludeIps = dnsIps.toSet(),
            ).filter(::isValidPublicEdgeIpv4)
            val pool = (dnsIps + cidrSamples).distinct()
            if (pool.isEmpty()) {
                onLog("Akamai pool empty.")
                return emptyList()
            }
            val verified = sieveTcpThenVerifyTls(
                ips = pool,
                sniCandidates = sniPool.take(4),
                tcpTimeoutMs = 1200,
                tlsTimeoutMs = 1800,
                maxTlsChecks = 26,
            )
            if (verified.isEmpty()) {
                onLog("Probed ${pool.size} Akamai candidates; none completed TLS+SNI handshake (modem DPI or blackout).")
                return emptyList()
            }
            val tlsPassed = verified.filter { it.tlsMs != null }
            val ranked = (tlsPassed.sortedBy { it.tlsMs } + verified.filter { it.tlsMs == null }.sortedBy { it.tcpMs })
                .distinctBy { it.ip }
            val winningSnis = (ranked.mapNotNull { it.workingSni.takeIf { s -> s.isNotBlank() } } + sniPool)
                .distinct()
                .take(4)

            val batch1Ips = selectDiverseSubnetsFirst(ranked.map { it.ip }, maxIpsPerBatch)
            val result = mutableListOf<ResolvedCdnPlan>()
            if (batch1Ips.isNotEmpty()) {
                val topEdge = ranked.first()
                onLog("Akamai Deep Probe: ${tlsPassed.size}/${verified.size} passed real TLS+SNI (best: ${topEdge.ip} @ ${topEdge.tlsMs ?: topEdge.tcpMs}ms via ${topEdge.workingSni.ifBlank { winningSnis.firstOrNull().orEmpty() }})")
                result += ResolvedCdnPlan(
                    cdnSet = "psiphon-akamai",
                    ips = batch1Ips,
                    sniHostnames = winningSnis,
                    strategyLabelEn = "Akamai Deep TLS (${batch1Ips.size} diverse IPs)",
                    strategyLabelFa = "اکامای عمیق تاییدشده با TLS (${batch1Ips.size} آی‌پی متنوع)",
                )
            }
            // Alternate subnet batch + rotated SNIs in case batch 1 subnet is throttled mid-handshake on ADSL/TD-LTE
            val remainingIps = ranked.map { it.ip }.filter { it !in batch1Ips }
            val batch2Ips = if (remainingIps.size >= 4) {
                selectDiverseSubnetsFirst(remainingIps, maxIpsPerBatch)
            } else {
                // Sample a completely fresh 2nd slice across remaining Akamai CIDRs with TLS check
                val freshPool = JvmCdnScanner.expandCidrs(
                    cidrs = cidrSource,
                    maxSamples = 56,
                    excludeIps = batch1Ips.toSet(),
                ).filter(::isValidPublicEdgeIpv4)
                sieveTcpThenVerifyTls(
                    ips = freshPool,
                    sniCandidates = sniPool.drop(1).ifEmpty { sniPool }.take(3),
                    tcpTimeoutMs = 1300,
                    tlsTimeoutMs = 1900,
                    maxTlsChecks = 18,
                ).filter { it.tlsMs != null }.sortedBy { it.tlsMs }.map { it.ip }.take(maxIpsPerBatch)
            }
            if (batch2Ips.isNotEmpty()) {
                val rotatedSnis = if (winningSnis.size > 1) winningSnis.drop(1) + winningSnis.first() else winningSnis
                result += ResolvedCdnPlan(
                    cdnSet = "psiphon-akamai",
                    ips = batch2Ips,
                    sniHostnames = rotatedSnis,
                    strategyLabelEn = "Akamai Alternate Subnets + SNI",
                    strategyLabelFa = "تغییر ساب‌نت و SNI جایگزین اکامای (ضد DPI مودم)",
                )
            }
            return result
        }

        suspend fun resolveDnsProviderPlan(setName: String, hosts: List<String>, labelFa: String): ResolvedCdnPlan? {
            val sniPool = buildSniCandidatesForSet(setName, preferredSnis)
            val dnsIps = resolveHostsViaOsDns(hosts)
            if (dnsIps.isEmpty()) {
                onLog("Native DNS returned 0 IPs for $setName.")
                return null
            }
            val verified = sieveTcpThenVerifyTls(
                ips = dnsIps,
                sniCandidates = sniPool.take(3),
                tcpTimeoutMs = 1300,
                tlsTimeoutMs = 1800,
                maxTlsChecks = 16,
            )
            val tlsPassed = verified.filter { it.tlsMs != null }.sortedBy { it.tlsMs }
            val best = if (tlsPassed.isNotEmpty()) tlsPassed else emptyList()
            if (best.isEmpty()) {
                onLog("$setName TCP responded (${verified.size}), but TLS+SNI failed on this network.")
                return null
            }
            val topIps = best.take(maxIpsPerBatch).map { it.ip }
            val winSnis = (best.mapNotNull { it.workingSni.takeIf { s -> s.isNotBlank() } } + sniPool).distinct().take(3)
            onLog("Auto-verified ${topIps.size} $setName edges via TLS+SNI (fastest: ${best.first().ip} @ ${best.first().tlsMs}ms)")
            return ResolvedCdnPlan(
                cdnSet = setName,
                ips = topIps,
                sniHostnames = winSnis,
                strategyLabelEn = "$setName TLS-verified (${topIps.size} IPs)",
                strategyLabelFa = "$labelFa (${topIps.size} IP سالم TLS)",
            )
        }

        when {
            cleanSet.isBlank() || cleanSet == "auto" -> {
                // Race Akamai Deep + Fastly + CloudFront in parallel so modem networks never get stuck on one dead CDN
                val (akPlans, fastlyPlan, cfPlan) = coroutineScope {
                    val a = async { resolveAkamaiPlans() }
                    val f = async { resolveDnsProviderPlan("fastly", fastlyHosts, "فستلی Fastly") }
                    val c = async { resolveDnsProviderPlan("cloudfront", cloudfrontHosts, "کلودفرانت AWS") }
                    Triple(a.await(), f.await(), c.await())
                }
                // Deduplicate against Batch 0 if identical
                val cachedSetIps = plans.firstOrNull()?.ips?.toSet() ?: emptySet()
                // On desktop/modems Akamai Deep has 2200+ ranges so interleave Fastly + Akamai cleanly
                akPlans.forEachIndexed { idx, p ->
                    if (idx == 0 && p.ips.toSet() == cachedSetIps) return@forEachIndexed
                    plans += p
                }
                if (fastlyPlan != null && fastlyPlan.ips.toSet() != cachedSetIps) {
                    // Put Fastly as Plan 1 or 2 cleanly depending on latency or immediately after primary Akamai
                    val insertPos = if (plans.size >= 2) 2 else plans.size
                    plans.add(insertPos, fastlyPlan)
                }
                if (cfPlan != null) {
                    plans += cfPlan
                }
            }
            cleanSet.contains("akamai") -> {
                val cachedSetIps = plans.firstOrNull()?.ips?.toSet() ?: emptySet()
                resolveAkamaiPlans().forEach { p ->
                    if (p.ips.toSet() != cachedSetIps) plans += p
                }
            }
            else -> {
                val hosts = hostsForSetName(cleanSet)
                resolveDnsProviderPlan(cdnSets.trim(), hosts, cdnSets.trim())?.let { plans += it }
            }
        }

        plans
    }

    /**
     * Backwards-compatible single-best plan resolver.
     */
    suspend fun resolveMatchedCdnPlan(
        cdnSets: String,
        maxIps: Int = 10,
        onLog: (String) -> Unit = {},
    ): ResolvedCdnPlan = resolveCascadePlans(
        cdnSets = cdnSets,
        maxIpsPerBatch = maxIps,
        onLog = onLog,
    ).firstOrNull() ?: ResolvedCdnPlan(cdnSet = cdnSets.trim(), ips = emptyList())

    suspend fun resolveLiveCdnIps(
        cdnSets: String,
        maxIps: Int = 10,
        onLog: (String) -> Unit = {},
    ): List<String> = resolveMatchedCdnPlan(cdnSets, maxIps, onLog).ips

    /**
     * Verifies an explicit list of user/scanned CDN edge IPs using REAL TCP + TLS + SNI probes,
     * rejecting DPI false-positives where port 443 accepts TCP SYN-ACK then drops TLS ClientHello.
     */
    suspend fun verifyEdgeListWithTls(
        ips: List<String>,
        sniCandidates: List<String>,
        port: Int = 443,
        timeoutMs: Int = 1800,
    ): List<VerifiedCdnEdge> = withContext(Dispatchers.IO) {
        val clean = ips.map { it.trim() }.filter(::isValidPublicEdgeIpv4).distinct()
        if (clean.isEmpty()) return@withContext emptyList()
        val snis = sniCandidates.map { it.trim() }.filter { it.isNotBlank() }.distinct()
            .ifEmpty { listOf("www.akamai.com", "a248.e.akamai.net", "pypi.org") }
        val sem = Semaphore(24)
        coroutineScope {
            clean.map { ip ->
                async {
                    sem.withPermit {
                        val tcpMs = probeTcp443Ms(ip, minOf(1300, timeoutMs), port) ?: return@withPermit null
                        var bestTls: Int? = null
                        var winSni = ""
                        for (sni in snis.take(3)) {
                            val tlsMs = probeTlsSniMs(ip, port, sni, timeoutMs)
                            if (tlsMs != null) {
                                bestTls = tlsMs
                                winSni = sni
                                break
                            }
                        }
                        if (bestTls != null) {
                            VerifiedCdnEdge(ip = ip, tcpMs = tcpMs, tlsMs = bestTls, workingSni = winSni)
                        } else {
                            null
                        }
                    }
                }
            }.awaitAll().filterNotNull().sortedBy { it.tlsMs ?: it.tcpMs }
        }
    }

    private suspend fun resolveHostsViaOsDns(hosts: List<String>): List<String> = coroutineScope {
        hosts.map { host ->
            async(Dispatchers.IO) {
                runCatching {
                    InetAddress.getAllByName(host)
                        .filterIsInstance<Inet4Address>()
                        .mapNotNull { it.hostAddress }
                        .filter(::isValidPublicEdgeIpv4)
                }.getOrDefault(emptyList())
            }
        }.awaitAll().flatten().distinct()
    }

    private suspend fun sieveTcpThenVerifyTls(
        ips: List<String>,
        sniCandidates: List<String>,
        tcpTimeoutMs: Int,
        tlsTimeoutMs: Int,
        maxTlsChecks: Int,
    ): List<VerifiedCdnEdge> = coroutineScope {
        val tcpSem = Semaphore(48)
        val tcpAlive = ips.map { ip ->
            async(Dispatchers.IO) {
                tcpSem.withPermit {
                    probeTcp443Ms(ip, tcpTimeoutMs)?.let { tcpMs -> ip to tcpMs }
                }
            }
        }.awaitAll().filterNotNull().sortedBy { it.second }

        if (tcpAlive.isEmpty()) return@coroutineScope emptyList()

        // Ensure diverse /16 subnets enter the TLS phase rather than 26 IPs from one throttled /16
        val diverseTop = selectDiverseOrder(tcpAlive, maxTlsChecks)
        val tlsSem = Semaphore(16)
        diverseTop.map { (ip, tcpMs) ->
            async(Dispatchers.IO) {
                tlsSem.withPermit {
                    var tlsMs: Int? = null
                    var winSni = ""
                    for (sni in sniCandidates.take(3)) {
                        val ms = probeTlsSniMs(ip, 443, sni, tlsTimeoutMs)
                        if (ms != null) {
                            tlsMs = ms
                            winSni = sni
                            break
                        }
                    }
                    VerifiedCdnEdge(ip = ip, tcpMs = tcpMs, tlsMs = tlsMs, workingSni = winSni)
                }
            }
        }.awaitAll()
    }

    fun probeTlsSniMs(ip: String, port: Int = 443, sni: String, timeoutMs: Int = 1800): Int? = runCatching {
        val raw = Socket()
        raw.soTimeout = timeoutMs
        raw.connect(InetSocketAddress(ip, port), minOf(1200, timeoutMs))
        val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
        val ssl = factory.createSocket(raw, sni, port, true) as SSLSocket
        ssl.use { sock ->
            sock.soTimeout = timeoutMs
            val params = sock.sslParameters
            if (sni.isNotBlank()) {
                params.serverNames = listOf(SNIHostName(sni))
            }
            sock.sslParameters = params
            val t0 = System.nanoTime()
            sock.startHandshake()
            ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
        }
    }.getOrNull()

    private fun probeTcp443Ms(ip: String, timeoutMs: Int, port: Int = 443): Int? = runCatching {
        val t0 = System.nanoTime()
        Socket().use { s -> s.connect(InetSocketAddress(ip, port), timeoutMs) }
        ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
    }.getOrNull()

    private fun selectDiverseOrder(items: List<Pair<String, Int>>, limit: Int): List<Pair<String, Int>> {
        if (items.size <= limit) return items
        val picked = mutableListOf<Pair<String, Int>>()
        val seenPrefixes = mutableSetOf<String>()
        val leftovers = mutableListOf<Pair<String, Int>>()
        for (pair in items) {
            val prefix16 = pair.first.split('.').take(2).joinToString(".")
            if (seenPrefixes.add(prefix16)) {
                picked += pair
                if (picked.size >= limit) break
            } else {
                leftovers += pair
            }
        }
        for (pair in leftovers) {
            if (picked.size >= limit) break
            picked += pair
        }
        return picked
    }

    private fun selectDiverseSubnetsFirst(ips: List<String>, limit: Int): List<String> =
        selectDiverseOrder(ips.map { it to 0 }, limit).map { it.first }

    private fun hostsForSetName(cleanSet: String): List<String> = when {
        cleanSet.contains("fastly") -> fastlyHosts
        cleanSet.contains("akamai") -> akamaiSharedHosts
        cleanSet.contains("cloudflare") -> cloudflareHosts
        cleanSet.contains("cloudfront") -> cloudfrontHosts
        cleanSet.contains("bunny") -> bunnyHosts
        cleanSet.contains("vercel") -> vercelHosts
        cleanSet.contains("github") -> githubHosts
        else -> akamaiSharedHosts
    }

    fun buildSniCandidatesForSet(
        cleanSet: String,
        preferredSnis: List<String> = emptyList(),
        cachedSni: String = "",
    ): List<String> {
        val defaults = hostsForSetName(cleanSet.trim().lowercase())
        return (
            preferredSnis.map { it.trim() }.filter { it.isNotBlank() } +
                listOfNotNull(cachedSni.trim().takeIf { it.isNotBlank() }) +
                defaults
            ).distinct()
    }

    fun isValidPublicEdgeIpv4(ip: String): Boolean {
        val parts = ip.split('.')
        if (parts.size != 4) return false
        val a = parts[0].toIntOrNull() ?: return false
        val b = parts[1].toIntOrNull() ?: return false
        val c = parts[2].toIntOrNull() ?: return false
        val d = parts[3].toIntOrNull() ?: return false
        if (c !in 0..255 || d !in 0..255) return false
        if (a == 0 || a == 10 || a == 127) return false
        if (a == 172 && b in 16..31) return false
        if (a == 192 && b == 168) return false
        if (a == 169 && b == 254) return false
        if (a >= 224) return false
        return true
    }
}
