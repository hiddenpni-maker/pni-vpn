package ir.pnifox.core.vpn

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket

data class ResolvedCdnPlan(
    val cdnSet: String,
    val ips: List<String>,
)

/**
 * Genuine native-OS DNS auto-resolver for standalone Psiphon CDN Fronting mode.
 *
 * Resolves ONLY matching edge hostnames for each CDN provider via the device's native OS DNS
 * (`InetAddress.getAllByName`), rejects RFC1918 / Iran ISP DNS-hijack (`10.10.34.x`) IPs,
 * probes TCP :443 in parallel, and NEVER mixes IPs from two different CDN providers in one
 * `--psiphon-cdn-ips` list (eliminating cross-CDN HTTP 400 / 409 rejections).
 */
object CdnEdgeAutoResolver {

    // Shared-pool Akamai fronting edges (excludes dedicated enterprise slots like apple.com/microsoft.com that return 400)
    private val akamaiSharedHosts = listOf(
        "a248.e.akamai.net",
        "e28578.dsca.akamaiedge.net",
        "www.akamai.com",
        "www.akamaized.net",
        "a1.akamaiedge.net",
        "e1.akamaiedge.net",
        "e2.akamaiedge.net",
        "s.yimg.com",
    )

    // Pure Fastly Anycast edges (excludes geo-DNS domains like jsdelivr that can return Cloudflare 104.16.x)
    private val fastlyHosts = listOf(
        "pypi.org",
        "files.pythonhosted.org",
        "www.fastly.com",
        "github.githubassets.com",
    )

    private val cloudflareHosts = listOf(
        "www.cloudflare.com",
        "speed.cloudflare.com",
    )

    private val cloudfrontHosts = listOf(
        "d0.awsstatic.com",
        "a0.awsstatic.com",
        "aws.amazon.com",
    )

    private val bunnyHosts = listOf(
        "bunny.net",
        "bunnycdn.com",
    )

    private val vercelHosts = listOf(
        "vercel.com",
        "nextjs.org",
    )

    private val githubHosts = listOf(
        "github.com",
        "raw.githubusercontent.com",
    )

    /**
     * Resolves a matched `(cdnSet, ips)` plan for the requested [cdnSets].
     * When [cdnSets] is blank (Auto), picks the first provider with live reachable edge IPs
     * in reliability order: Fastly (verified fastest on Iran mobile ISPs) -> Akamai shared pool -> CloudFront.
     */
    suspend fun resolveMatchedCdnPlan(
        cdnSets: String,
        maxIps: Int = 10,
        onLog: (String) -> Unit = {},
    ): ResolvedCdnPlan = withContext(Dispatchers.IO) {
        val cleanSet = cdnSets.trim().lowercase()
        if (cleanSet.isBlank()) {
            // Auto mode: never mix different CDN providers in one IP list.
            val autoOrder = listOf(
                "fastly" to fastlyHosts,
                "psiphon-akamai" to akamaiSharedHosts,
                "cloudfront" to cloudfrontHosts,
            )
            for ((setName, hosts) in autoOrder) {
                val ips = resolveAndProbeHosts(hosts, maxIps, onLog, label = setName)
                if (ips.isNotEmpty()) {
                    return@withContext ResolvedCdnPlan(cdnSet = setName, ips = ips)
                }
            }
            return@withContext ResolvedCdnPlan(cdnSet = "", ips = emptyList())
        }

        val hosts = when {
            cleanSet.contains("fastly") -> fastlyHosts
            cleanSet.contains("akamai") -> akamaiSharedHosts
            cleanSet.contains("cloudflare") -> cloudflareHosts
            cleanSet.contains("cloudfront") -> cloudfrontHosts
            cleanSet.contains("bunny") -> bunnyHosts
            cleanSet.contains("vercel") -> vercelHosts
            cleanSet.contains("github") -> githubHosts
            else -> fastlyHosts
        }
        val ips = resolveAndProbeHosts(hosts, maxIps, onLog, label = cleanSet)
        ResolvedCdnPlan(cdnSet = cdnSets.trim(), ips = ips)
    }

    suspend fun resolveLiveCdnIps(
        cdnSets: String,
        maxIps: Int = 10,
        onLog: (String) -> Unit = {},
    ): List<String> = resolveMatchedCdnPlan(cdnSets, maxIps, onLog).ips

    private suspend fun resolveAndProbeHosts(
        hosts: List<String>,
        maxIps: Int,
        onLog: (String) -> Unit,
        label: String,
    ): List<String> = coroutineScope {
        val resolvedIps = hosts.map { host ->
            async(Dispatchers.IO) {
                runCatching {
                    InetAddress.getAllByName(host)
                        .filterIsInstance<Inet4Address>()
                        .mapNotNull { it.hostAddress }
                        .filter(::isValidPublicEdgeIpv4)
                }.getOrDefault(emptyList())
            }
        }.awaitAll().flatten().distinct()

        if (resolvedIps.isEmpty()) {
            onLog("Native DNS returned 0 public edge IPs for $label.")
            return@coroutineScope emptyList()
        }

        val probed = resolvedIps.map { ip ->
            async(Dispatchers.IO) {
                val ms = probeTcp443Ms(ip, timeoutMs = 1400)
                if (ms != null) ip to ms else null
            }
        }.awaitAll().filterNotNull().sortedBy { it.second }

        val top = probed.take(maxIps)
        if (top.isNotEmpty()) {
            val best = top.first()
            onLog("Auto-resolved ${top.size} matched $label edge IPs via native DNS (fastest: ${best.first} @ ${best.second}ms)")
        } else {
            onLog("Resolved ${resolvedIps.size} $label IPs via native DNS, none answered :443 within 1.4s.")
        }
        top.map { it.first }
    }

    private fun probeTcp443Ms(ip: String, timeoutMs: Int): Int? = runCatching {
        val t0 = System.nanoTime()
        Socket().use { s -> s.connect(InetSocketAddress(ip, 443), timeoutMs) }
        ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
    }.getOrNull()

    private fun isValidPublicEdgeIpv4(ip: String): Boolean {
        val parts = ip.split('.')
        if (parts.size != 4) return false
        val a = parts[0].toIntOrNull() ?: return false
        val b = parts[1].toIntOrNull() ?: return false
        if (a == 0 || a == 10 || a == 127) return false
        if (a == 172 && b in 16..31) return false
        if (a == 192 && b == 168) return false
        if (a == 169 && b == 254) return false
        if (a >= 224) return false
        return true
    }
}
