package ir.pnifox.core.vpn

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

data class MasqueSniProbeResult(
    val sni: String,
    val reachable: Boolean,
    val latencyMs: Int?,
    val endpointUsed: String = "",
    val error: String? = null,
)

/**
 * Smart parallel TLS/SNI probe for MASQUE (especially masque-h2 over IPv4).
 *
 * When ISPs DPI-block specific SNIs (such as default www.cloudflare.com) on MASQUE IPv4 endpoints,
 * this scanner tests a curated list of Cloudflare-compatible whitelisted SNIs in parallel using a
 * real TCP + TLS ClientHello (with SNI and ALPN=h2 when supported) and ranks working SNIs by RTT.
 */
object MasqueSniScanner {
    const val DEFAULT_SNI: String = "speedtest.net"

    val defaultSniCandidates: List<String> = listOf(
        "tgju.org",
        "grok.com",
        "hcaptcha.com",
        "github.com",
        "sciencedirect.com",
        "elsevier.com",
        "researchgate.net",
        "hyundai.com",
        "verizon.com",
        "scopus.com",
        "sourceforge.net",
        "speedtest.net",
        "npmjs.com",
        "tandfonline.com",
        "speedtest.org",
        "qaraati.ir",
        "iranva.ir",
        "yahoo.com",
        "cdnjs.cloudflare.com",
        "challenges.cloudflare.com",
        "speed.cloudflare.com",
        "chatgpt.com",
    )

    val defaultMasqueEndpoints: List<String> = listOf(
        "162.159.198.1",
        "162.159.198.2",
        "162.159.197.1",
        "162.159.193.1",
    )

    private val diagnosticSslFactory: SSLSocketFactory by lazy {
        val trustAll = arrayOf<TrustManager>(
            object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<X509Certificate>?, authType: String?) = Unit
                override fun checkServerTrusted(chain: Array<X509Certificate>?, authType: String?) = Unit
                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            },
        )
        runCatching {
            SSLContext.getInstance("TLS").apply {
                init(null, trustAll, SecureRandom())
            }.socketFactory
        }.getOrElse {
            SSLSocketFactory.getDefault() as SSLSocketFactory
        }
    }

    fun normalizeSni(raw: String): String {
        val trimmed = raw.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore('/')
            .substringBefore(':')
            .trim()
            .lowercase()
        if (trimmed.isBlank() || trimmed.any { it.isWhitespace() } || !trimmed.contains('.')) {
            return ""
        }
        return trimmed
    }

    fun buildCandidates(
        currentSni: String = "",
        extraSnis: List<String> = emptyList(),
    ): List<String> {
        val combined = buildList {
            val cur = normalizeSni(currentSni)
            if (cur.isNotBlank()) add(cur)
            extraSnis.map(::normalizeSni).filter { it.isNotBlank() }.forEach(::add)
            addAll(defaultSniCandidates)
        }
        return combined.distinct()
    }

    suspend fun scanBestSnis(
        endpointIp: String = "",
        endpointPort: Int = 443,
        currentSni: String = "",
        extraSnis: List<String> = emptyList(),
        timeoutMs: Int = 2000,
    ): List<MasqueSniProbeResult> = withContext(Dispatchers.IO) {
        val port = endpointPort.takeIf { it in 1..65535 } ?: 443
        val cleanEndpoint = endpointIp.trim().removePrefix("[").removeSuffix("]")
        val targetIp = if (cleanEndpoint.isNotBlank()) {
            cleanEndpoint
        } else {
            pickReachableMasqueEndpoint(port = port, timeoutMs = minOf(1200, timeoutMs))
                ?: defaultMasqueEndpoints.first()
        }

        val candidates = buildCandidates(currentSni = currentSni, extraSnis = extraSnis)
        val sem = Semaphore(8)
        val rawResults = coroutineScope {
            candidates.map { sni ->
                async {
                    sem.withPermit {
                        probeSingleSni(
                            endpointIp = targetIp,
                            endpointPort = port,
                            sni = sni,
                            timeoutMs = timeoutMs,
                        )
                    }
                }
            }.awaitAll()
        }

        rawResults.sortedWith(
            compareByDescending<MasqueSniProbeResult> { it.reachable }
                .thenBy { it.latencyMs ?: Int.MAX_VALUE },
        )
    }

    private suspend fun pickReachableMasqueEndpoint(
        port: Int,
        timeoutMs: Int,
    ): String? = coroutineScope {
        defaultMasqueEndpoints.map { ip ->
            async(Dispatchers.IO) {
                val ms = runCatching {
                    val t0 = System.nanoTime()
                    Socket().use { s -> s.connect(InetSocketAddress(ip, port), timeoutMs) }
                    ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
                }.getOrNull()
                if (ms != null) ip to ms else null
            }
        }.awaitAll().filterNotNull().minByOrNull { it.second }?.first
    }

    private fun probeSingleSni(
        endpointIp: String,
        endpointPort: Int,
        sni: String,
        timeoutMs: Int,
    ): MasqueSniProbeResult {
        val rawSocket = Socket()
        return try {
            rawSocket.soTimeout = timeoutMs
            rawSocket.connect(InetSocketAddress(endpointIp, endpointPort), minOf(1200, timeoutMs))
            val sslSocket = diagnosticSslFactory.createSocket(rawSocket, sni, endpointPort, true) as SSLSocket
            sslSocket.use { sock ->
                sock.soTimeout = timeoutMs
                val params = sock.sslParameters
                params.serverNames = listOf(SNIHostName(sni))
                // Set ALPN=h2 safely via reflection so Android API 24-28 never throws NoSuchMethodError.
                runCatching {
                    params.javaClass
                        .getMethod("setApplicationProtocols", Array<String>::class.java)
                        .invoke(params, arrayOf("h2"))
                }
                sock.sslParameters = params
                val t0 = System.nanoTime()
                sock.startHandshake()
                val rttMs = ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
                MasqueSniProbeResult(
                    sni = sni,
                    reachable = true,
                    latencyMs = rttMs,
                    endpointUsed = "$endpointIp:$endpointPort",
                )
            }
        } catch (t: Throwable) {
            runCatching { rawSocket.close() }
            MasqueSniProbeResult(
                sni = sni,
                reachable = false,
                latencyMs = null,
                endpointUsed = "$endpointIp:$endpointPort",
                error = t.javaClass.simpleName,
            )
        }
    }
}
