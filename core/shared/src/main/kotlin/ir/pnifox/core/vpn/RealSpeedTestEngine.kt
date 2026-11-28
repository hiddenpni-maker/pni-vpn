package ir.pnifox.core.vpn

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URL
import kotlin.math.abs

enum class SpeedTestMode(
    val labelEn: String,
    val labelFa: String,
    val downloadBytes: Int,
    val uploadBytes: Int,
    val includeThroughput: Boolean = true,
) {
    QUICK("Quick (10 MB)", "تست سریع (۱۰ مگابایت)", 10 * 1024 * 1024, 3 * 1024 * 1024, true),
    STANDARD("Standard (25 MB)", "تست استاندارد (۲۵ مگابایت)", 25 * 1024 * 1024, 6 * 1024 * 1024, true),
    HEAVY("Stress (50 MB)", "تست سنگین (۵۰ مگابایت)", 50 * 1024 * 1024, 10 * 1024 * 1024, true),
    GAMING("Gaming (Ping & Jitter)", "گیمینگ (پینگ و جیتر)", 0, 0, false),
}

enum class SpeedTestPhase(val labelEn: String, val labelFa: String) {
    IDLE("Ready to measure real speed", "آماده تست سرعت واقعی"),
    PING("Measuring Latency & Jitter...", "در حال اندازه‌گیری پینگ و جیتر..."),
    DOWNLOAD("Testing Download Speed...", "در حال تست سرعت دانلود..."),
    UPLOAD("Testing Upload Speed...", "در حال تست سرعت آپلود..."),
    DONE("Speed Test Complete", "تست سرعت کامل شد"),
    ERROR("Test Failed / No Internet", "خطا در تست سرعت / عدم دسترسی"),
}

data class SpeedTestSnapshot(
    val isRunning: Boolean = false,
    val mode: SpeedTestMode = SpeedTestMode.QUICK,
    val phase: SpeedTestPhase = SpeedTestPhase.IDLE,
    val progress: Float = 0f,
    val liveMbps: Double = 0.0,
    val pingMs: Int? = null,
    val jitterMs: Int? = null,
    val packetLossPct: Int = 0,
    val downloadMbps: Double? = null,
    val uploadMbps: Double? = null,
    val exitIp: String = "",
    val exitLocation: String = "",
    val routedViaTunnel: Boolean = false,
    val errorMessage: String? = null,
)

/**
 * Genuine network speed test engine powered by real Cloudflare Speed Test endpoints
 * (`speed.cloudflare.com/__down` & `/__up`) routed through the active SOCKS5 tunnel when connected,
 * or directly when disconnected. Zero fake or simulated numbers.
 */
object RealSpeedTestEngine {

    private fun openUrl(urlStr: String, socksPort: Int?, connectTimeoutMs: Int, readTimeoutMs: Int): HttpURLConnection {
        val url = URL(urlStr)
        val conn = if (socksPort != null && socksPort > 0) {
            val proxy = Proxy(Proxy.Type.SOCKS, InetSocketAddress("127.0.0.1", socksPort))
            url.openConnection(proxy) as HttpURLConnection
        } else {
            url.openConnection() as HttpURLConnection
        }
        conn.connectTimeout = connectTimeoutMs
        conn.readTimeout = readTimeoutMs
        conn.useCaches = false
        conn.setRequestProperty("User-Agent", "pnifox-speedtest/2.6")
        conn.setRequestProperty("Cache-Control", "no-cache")
        return conn
    }

    suspend fun runSpeedTest(
        mode: SpeedTestMode,
        activeSocksPort: Int?,
        onProgress: (SpeedTestSnapshot) -> Unit,
    ): SpeedTestSnapshot = withContext(Dispatchers.IO) {
        val viaTunnel = activeSocksPort != null && activeSocksPort > 0
        var snap = SpeedTestSnapshot(
            isRunning = true,
            mode = mode,
            phase = SpeedTestPhase.PING,
            progress = 0.04f,
            routedViaTunnel = viaTunnel,
        )
        onProgress(snap)

        // 0. Fetch real Exit IP & Country
        val traceInfo = runCatching {
            if (viaTunnel) {
                RealDelaySocketProber.fetchExitIpViaSocks5("127.0.0.1", activeSocksPort!!, timeoutMs = 4500)
            } else {
                val c = openUrl("https://1.1.1.1/cdn-cgi/trace", null, 3500, 3500)
                val body = c.inputStream.bufferedReader().readText()
                c.disconnect()
                val map = body.lineSequence().mapNotNull {
                    val idx = it.indexOf('=')
                    if (idx > 0) it.substring(0, idx).trim() to it.substring(idx + 1).trim() else null
                }.toMap()
                val ip = map["ip"].orEmpty()
                val loc = map["loc"].orEmpty()
                if (ip.isNotBlank()) ip to loc else null
            }
        }.getOrNull()
        if (traceInfo != null) {
            snap = snap.copy(exitIp = traceInfo.first, exitLocation = traceInfo.second)
            onProgress(snap)
        }

        // 1. Real Latency + Jitter (6 probes)
        val probeCount = if (mode == SpeedTestMode.GAMING) 10 else 6
        val latencies = mutableListOf<Int>()
        for (i in 0 until probeCount) {
            if (!currentCoroutineContext().isActive) return@withContext snap.copy(isRunning = false, phase = SpeedTestPhase.IDLE)
            val ms = runCatching {
                val t0 = System.nanoTime()
                val c = openUrl("https://speed.cloudflare.com/__down?bytes=0", activeSocksPort, 4000, 4000)
                c.requestMethod = "GET"
                val code = c.responseCode
                runCatching { c.inputStream.close() }
                c.disconnect()
                check(code in 200..399)
                ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
            }.getOrElse {
                runCatching {
                    val t0 = System.nanoTime()
                    val c = openUrl("https://www.gstatic.com/generate_204", activeSocksPort, 4000, 4000)
                    c.requestMethod = "GET"
                    val code = c.responseCode
                    c.disconnect()
                    check(code in 200..399)
                    ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
                }.getOrNull()
            }
            if (ms != null) latencies += ms
            val curAvg = if (latencies.isNotEmpty()) latencies.average().toInt() else null
            val curJitter = computeJitter(latencies)
            val loss = (((i + 1 - latencies.size) * 100) / (i + 1)).coerceIn(0, 100)
            snap = snap.copy(
                pingMs = curAvg,
                jitterMs = curJitter,
                packetLossPct = loss,
                progress = if (mode.includeThroughput) 0.05f + 0.15f * ((i + 1f) / probeCount) else ((i + 1f) / probeCount),
            )
            onProgress(snap)
        }

        if (latencies.isEmpty()) {
            val errSnap = snap.copy(
                isRunning = false,
                phase = SpeedTestPhase.ERROR,
                errorMessage = "Could not reach speed test server. Check connection or try another node.",
            )
            onProgress(errSnap)
            return@withContext errSnap
        }

        if (!mode.includeThroughput) {
            val done = snap.copy(isRunning = false, phase = SpeedTestPhase.DONE, progress = 1f, liveMbps = 0.0)
            onProgress(done)
            return@withContext done
        }

        // 2. Real Download Speed Test
        snap = snap.copy(phase = SpeedTestPhase.DOWNLOAD, progress = 0.22f, liveMbps = 0.0)
        onProgress(snap)

        val dlMbps = runCatching {
            val targetBytes = mode.downloadBytes
            val c = openUrl("https://speed.cloudflare.com/__down?bytes=$targetBytes", activeSocksPort, 8000, 15000)
            c.requestMethod = "GET"
            val buf = ByteArray(32 * 1024)
            var totalRead = 0L
            val tStart = System.nanoTime()
            var lastEmit = tStart
            val maxDurationNs = 12_000_000_000L // Cap at 12 seconds so slow links don't hang forever

            c.inputStream.use { inp ->
                while (currentCoroutineContext().isActive) {
                    val n = inp.read(buf)
                    if (n <= 0) break
                    totalRead += n
                    val now = System.nanoTime()
                    val elapsedNs = (now - tStart).coerceAtLeast(1L)
                    if (now - lastEmit >= 160_000_000L) {
                        val mbps = (totalRead * 8.0) / (elapsedNs / 1_000_000_000.0) / 1_000_000.0
                        val frac = (totalRead.toFloat() / targetBytes.toFloat()).coerceIn(0f, 1f)
                        snap = snap.copy(
                            liveMbps = mbps,
                            downloadMbps = mbps,
                            progress = 0.22f + frac * 0.43f,
                        )
                        onProgress(snap)
                        lastEmit = now
                    }
                    if (elapsedNs >= maxDurationNs) break
                }
            }
            c.disconnect()
            val totalSec = ((System.nanoTime() - tStart).coerceAtLeast(1L)) / 1_000_000_000.0
            if (totalRead > 0L) (totalRead * 8.0) / totalSec / 1_000_000.0 else null
        }.getOrNull()

        snap = snap.copy(downloadMbps = dlMbps, liveMbps = dlMbps ?: 0.0, progress = 0.65f)
        onProgress(snap)

        // 3. Real Upload Speed Test
        snap = snap.copy(phase = SpeedTestPhase.UPLOAD, progress = 0.67f, liveMbps = 0.0)
        onProgress(snap)

        val ulMbps = runCatching {
            val targetBytes = mode.uploadBytes
            val c = openUrl("https://speed.cloudflare.com/__up", activeSocksPort, 8000, 15000)
            c.requestMethod = "POST"
            c.doOutput = true
            c.setChunkedStreamingMode(32 * 1024)
            c.setRequestProperty("Content-Type", "application/octet-stream")
            val chunk = ByteArray(32 * 1024) { (it and 0x7F).toByte() }
            var totalSent = 0L
            val tStart = System.nanoTime()
            var lastEmit = tStart
            val maxDurationNs = 10_000_000_000L

            c.outputStream.use { out: OutputStream ->
                while (totalSent < targetBytes && currentCoroutineContext().isActive) {
                    val toWrite = minOf(chunk.size.toLong(), targetBytes - totalSent).toInt()
                    out.write(chunk, 0, toWrite)
                    totalSent += toWrite
                    val now = System.nanoTime()
                    val elapsedNs = (now - tStart).coerceAtLeast(1L)
                    if (now - lastEmit >= 160_000_000L) {
                        val mbps = (totalSent * 8.0) / (elapsedNs / 1_000_000_000.0) / 1_000_000.0
                        val frac = (totalSent.toFloat() / targetBytes.toFloat()).coerceIn(0f, 1f)
                        snap = snap.copy(
                            liveMbps = mbps,
                            uploadMbps = mbps,
                            progress = 0.67f + frac * 0.31f,
                        )
                        onProgress(snap)
                        lastEmit = now
                    }
                    if (elapsedNs >= maxDurationNs) break
                }
                out.flush()
            }
            runCatching { c.responseCode }
            c.disconnect()
            val totalSec = ((System.nanoTime() - tStart).coerceAtLeast(1L)) / 1_000_000_000.0
            if (totalSent > 0L) (totalSent * 8.0) / totalSec / 1_000_000.0 else null
        }.getOrNull()

        val finalSnap = snap.copy(
            isRunning = false,
            phase = if (dlMbps == null && ulMbps == null) SpeedTestPhase.ERROR else SpeedTestPhase.DONE,
            uploadMbps = ulMbps,
            liveMbps = dlMbps ?: ulMbps ?: 0.0,
            progress = 1f,
        )
        onProgress(finalSnap)
        finalSnap
    }

    private fun computeJitter(samples: List<Int>): Int {
        if (samples.size < 2) return 0
        var sumDiff = 0
        for (i in 1 until samples.size) {
            sumDiff += abs(samples[i] - samples[i - 1])
        }
        return sumDiff / (samples.size - 1)
    }
}
