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

/**
 * Genuine native-OS DNS auto-resolver for standalone Akamai / CDN Fronting mode.
 *
 * Why this exists:
 * On Android (non-root), `/etc/resolv.conf` does not exist, so Go's default DNS resolver inside
 * `libpsiphon.so` can fail with `read udp 127.0.0.1:53: connection refused` when no CDN IPs are
 * supplied. By resolving public Akamai / Fastly edge domains via the device's native OS DNS
 * (`InetAddress.getAllByName`) and live-probing TCP :443 before launching, standalone CDN connects
 * cleanly with zero manual IP entry while rejecting DNS-hijacked (`10.10.34.x`) or dead IPs.
 */
object CdnEdgeAutoResolver {

    private val akamaiFrontHosts = listOf(
        "www.akamai.com",
        "a248.e.akamai.net",
        "www.apple.com",
        "www.microsoft.com",
        "www.adobe.com",
        "www.ebay.com",
        "www.ibm.com",
        "www.nvidia.com",
    )

    private val fastlyFrontHosts = listOf(
        "pypi.org",
        "files.pythonhosted.org",
        "cdn.jsdelivr.net",
        "www.fastly.com",
    )

    suspend fun resolveLiveCdnIps(
        cdnSets: String,
        maxIps: Int = 12,
        onLog: (String) -> Unit = {},
    ): List<String> = withContext(Dispatchers.IO) {
        val lower = cdnSets.lowercase()
        val hosts = when {
            lower.contains("akamai") && !lower.contains("fastly") -> akamaiFrontHosts
            lower.contains("fastly") && !lower.contains("akamai") -> fastlyFrontHosts
            else -> akamaiFrontHosts + fastlyFrontHosts
        }

        val resolvedIps = coroutineScope {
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

        if (resolvedIps.isEmpty()) {
            onLog("Native DNS returned 0 public CDN edge IPs; letting core use built-in defaults.")
            return@withContext emptyList()
        }

        val probed = coroutineScope {
            resolvedIps.map { ip ->
                async(Dispatchers.IO) {
                    val ms = probeTcp443Ms(ip, timeoutMs = 1400)
                    if (ms != null) ip to ms else null
                }
            }.awaitAll().filterNotNull().sortedBy { it.second }
        }

        val top = probed.take(maxIps)
        if (top.isNotEmpty()) {
            val best = top.first()
            onLog("Auto-resolved ${top.size} live CDN edge IPs via native DNS (fastest: ${best.first} @ ${best.second}ms)")
        } else {
            onLog("Resolved ${resolvedIps.size} CDN IPs via native DNS, none answered :443 within 1.4s.")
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
        // Reject RFC1918, loopback, link-local, and Iran ISP DNS hijack (10.10.34.x)
        if (a == 0 || a == 10 || a == 127) return false
        if (a == 172 && b in 16..31) return false
        if (a == 192 && b == 168) return false
        if (a == 169 && b == 254) return false
        if (a >= 224) return false
        return true
    }
}
