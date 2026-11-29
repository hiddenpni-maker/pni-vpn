package ir.pnifox.core.vpn

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

enum class SpeedTestServer(
    val labelEn: String,
    val labelFa: String,
    val flag: String,
) {
    INTERNATIONAL(
        labelEn = "International (Cloudflare)",
        labelFa = "بین‌الملل (Cloudflare)",
        flag = "🌍",
    ),
    IRAN_DOMESTIC(
        labelEn = "Iran Domestic (Tehran)",
        labelFa = "داخل ایران (تهران)",
        flag = "🇮🇷",
    ),
}

enum class SpeedTestMode(
    val labelEn: String,
    val labelFa: String,
    val streams: Int,
    val downloadDurationMs: Long,
    val uploadDurationMs: Long,
    val includeThroughput: Boolean = true,
) {
    MULTI("Multi (4x Streams)", "چندکانکشن (۴ استریم - استاندارد)", 4, 9_000L, 8_000L, true),
    SINGLE("Single (1x Stream)", "تک‌کانکشن (۱ استریم)", 1, 9_000L, 8_000L, true),
    HEAVY("Stress (6x Streams)", "تست سنگین (۶ استریم)", 6, 12_000L, 10_000L, true),
    GAMING("Gaming (Ping & Jitter)", "گیمینگ (پینگ، جیتر و پکت‌لاس)", 1, 0L, 0L, false),
}

enum class SpeedTestPhase(val labelEn: String, val labelFa: String) {
    IDLE("Ready to measure real speed", "آماده تست واقعی شبکه"),
    PING("Measuring Idle Ping & Jitter...", "اندازه‌گیری پینگ پایه و جیتر..."),
    DOWNLOAD("Downloading (Multi-Stream)...", "تست واقعی دانلود (موازی)..."),
    UPLOAD("Uploading (Multi-Stream)...", "تست واقعی آپلود (موازی)..."),
    DONE("Speed Test Complete", "تست واقعی شبکه کامل شد"),
    ERROR("Test Failed / No Response", "خطا در ارتباط با سرور تست"),
}

data class SpeedTestSnapshot(
    val isRunning: Boolean = false,
    val server: SpeedTestServer = SpeedTestServer.INTERNATIONAL,
    val mode: SpeedTestMode = SpeedTestMode.MULTI,
    val phase: SpeedTestPhase = SpeedTestPhase.IDLE,
    val progress: Float = 0f,
    val liveMbps: Double = 0.0,
    val pingMs: Int? = null,
    val jitterMs: Int? = null,
    val downloadLoadedPingMs: Int? = null,
    val uploadLoadedPingMs: Int? = null,
    val packetLossPct: Int = 0,
    val downloadMbps: Double? = null,
    val uploadMbps: Double? = null,
    val downloadSamples: List<Float> = emptyList(),
    val uploadSamples: List<Float> = emptyList(),
    val exitIp: String = "",
    val exitLocation: String = "",
    val activeServerLabel: String = "",
    val routedViaTunnel: Boolean = false,
    val errorMessage: String? = null,
)

private data class ResolvedSpeedEndpoint(
    val displayName: String,
    val pingUrl: String,
    val pingMethod: String,
    val downloadUrl: String,
    val uploadUrl: String,
)

/**
 * Genuine Ookla/Cloudflare-grade network speed benchmark supporting both:
 * - International (Cloudflare Global Edge: `speed.cloudflare.com`)
 * - Iran Domestic (auto-selected fastest live Tehran datacenter mirror: ArvanCloud / IranServer / Shatel)
 *
 * Accuracy guarantees (zero fake or inflated metrics):
 * 1. `Accept-Encoding: identity` is forced on every HTTP connection so the HTTP stack NEVER
 *    transparently decompresses `.gz`/gzipped payloads and inflates download byte counts.
 * 2. Upload counts bytes STRICTLY AFTER the remote server returns HTTP `200..299` (`responseCode`),
 *    so local OS TCP send-buffer (`SO_SNDBUF`) writes are NEVER miscounted as uploaded bandwidth.
 * 3. Idle Ping uses Ookla's minimum clean keep-alive RTT after warm-up (excluding cold TLS setup),
 *    while Jitter & Packet Loss are computed from all live RTT probes.
 */
object RealSpeedTestEngine {

    private val iranMirrors = listOf(
        ResolvedSpeedEndpoint(
            displayName = "🇮🇷 IranServer (Tehran)",
            pingUrl = "https://mirror.iranserver.com/ubuntu/",
            pingMethod = "HEAD",
            downloadUrl = "https://mirror.iranserver.com/ubuntu/ls-lR.gz",
            uploadUrl = "https://speedtest.pishgaman.net/backend/empty.php",
        ),
        ResolvedSpeedEndpoint(
            displayName = "🇮🇷 ArvanCloud (Tehran)",
            pingUrl = "https://mirror.arvancloud.ir/ubuntu/",
            pingMethod = "HEAD",
            downloadUrl = "https://mirror.arvancloud.ir/ubuntu/ls-lR.gz",
            uploadUrl = "https://speedtest.pishgaman.net/backend/empty.php",
        ),
        ResolvedSpeedEndpoint(
            displayName = "🇮🇷 Shatel (Tehran)",
            pingUrl = "https://mirror.shatel.ir/debian/",
            pingMethod = "HEAD",
            downloadUrl = "https://mirror.shatel.ir/debian/ls-lR.gz",
            uploadUrl = "https://speedtest.pishgaman.net/backend/empty.php",
        ),
    )

    private val cloudflareEndpoint = ResolvedSpeedEndpoint(
        displayName = "🌍 Cloudflare Global Edge",
        pingUrl = "https://speed.cloudflare.com/__down?bytes=0",
        pingMethod = "GET",
        downloadUrl = "https://speed.cloudflare.com/__down?bytes=25000000",
        uploadUrl = "https://speed.cloudflare.com/__up",
    )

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
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("User-Agent", "pnifox-speedtest/2.6.10")
        // CRITICAL: disable transparent gzip decompression so read() counts exact wire bytes
        conn.setRequestProperty("Accept-Encoding", "identity")
        conn.setRequestProperty("Cache-Control", "no-cache, no-store")
        conn.setRequestProperty("Connection", "keep-alive")
        return conn
    }

    private fun appendCacheBuster(baseUrl: String, tag: String): String {
        val sep = if (baseUrl.contains('?')) '&' else '?'
        return "$baseUrl${sep}$tag=${System.nanoTime()}"
    }

    private fun probeEndpointRttMs(
        endpoint: ResolvedSpeedEndpoint,
        socksPort: Int?,
        timeoutMs: Int = 3500,
    ): Int? {
        return runCatching {
            val t0 = System.nanoTime()
            val c = openUrl(appendCacheBuster(endpoint.pingUrl, "r"), socksPort, timeoutMs, timeoutMs)
            c.requestMethod = endpoint.pingMethod
            val code = c.responseCode
            runCatching {
                if (endpoint.pingMethod == "GET") c.inputStream.use { it.readBytes() }
                else c.inputStream.close()
            }
            check(code in 200..399)
            ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
        }.getOrNull()
    }

    private suspend fun selectBestEndpoint(
        server: SpeedTestServer,
        socksPort: Int?,
    ): ResolvedSpeedEndpoint = coroutineScope {
        if (server == SpeedTestServer.INTERNATIONAL) return@coroutineScope cloudflareEndpoint
        val results = iranMirrors.map { candidate ->
            async(Dispatchers.IO) {
                val rtt = probeEndpointRttMs(candidate, socksPort, timeoutMs = 3500)
                candidate to rtt
            }
        }.awaitAll()
        results
            .filter { it.second != null }
            .minByOrNull { it.second!! }
            ?.first
            ?: iranMirrors.first()
    }

    private fun probeUploadAcceptsPost(urlStr: String, socksPort: Int?): Boolean = runCatching {
        val c = openUrl(appendCacheBuster(urlStr, "u"), socksPort, 3500, 4500)
        c.requestMethod = "POST"
        c.doOutput = true
        val sample = ByteArray(16 * 1024) { 0x41 }
        c.setFixedLengthStreamingMode(sample.size)
        c.setRequestProperty("Content-Type", "application/octet-stream")
        c.outputStream.use { it.write(sample); it.flush() }
        val code = c.responseCode
        runCatching { c.inputStream.close() }
        c.disconnect()
        code in 200..299
    }.getOrDefault(false)

    suspend fun runSpeedTest(
        mode: SpeedTestMode,
        activeSocksPort: Int?,
        server: SpeedTestServer = SpeedTestServer.INTERNATIONAL,
        viaSystemVpn: Boolean = false,
        onProgress: (SpeedTestSnapshot) -> Unit,
    ): SpeedTestSnapshot = withContext(Dispatchers.IO) {
        val viaTunnel = viaSystemVpn || (activeSocksPort != null && activeSocksPort > 0)
        var snap = SpeedTestSnapshot(
            isRunning = true,
            server = server,
            mode = mode,
            phase = SpeedTestPhase.PING,
            progress = 0.03f,
            routedViaTunnel = viaTunnel,
        )
        onProgress(snap)

        // 0. Resolve best live endpoint (for Iran Domestic, auto-selects fastest live Tehran mirror)
        val endpoint = selectBestEndpoint(server, activeSocksPort)
        snap = snap.copy(activeServerLabel = endpoint.displayName)
        onProgress(snap)

        // 0b. Real Exit IP & Country via Cloudflare trace
        val traceInfo = runCatching {
            if (activeSocksPort != null && activeSocksPort > 0) {
                RealDelaySocketProber.fetchExitIpViaSocks5("127.0.0.1", activeSocksPort, timeoutMs = 4500)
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

        // 1. Warm-up 1 probe (discard cold TLS setup), then measure real Idle Ping + Jitter + Packet Loss
        probeEndpointRttMs(endpoint, activeSocksPort, timeoutMs = 4000)
        val probeCount = if (mode == SpeedTestMode.GAMING) 12 else 8
        val latencies = mutableListOf<Int>()
        for (i in 0 until probeCount) {
            if (!currentCoroutineContext().isActive) return@withContext snap.copy(isRunning = false, phase = SpeedTestPhase.IDLE)
            val ms = probeEndpointRttMs(endpoint, activeSocksPort, timeoutMs = 3500)
            if (ms != null) latencies += ms
            val sorted = latencies.sorted()
            val minCleanRtt = sorted.firstOrNull() // Ookla-style minimum clean keep-alive RTT
            val curJitter = computeJitter(latencies)
            val loss = (((i + 1 - latencies.size) * 100) / (i + 1)).coerceIn(0, 100)
            snap = snap.copy(
                pingMs = minCleanRtt,
                jitterMs = curJitter,
                packetLossPct = loss,
                progress = if (mode.includeThroughput) 0.04f + 0.14f * ((i + 1f) / probeCount) else ((i + 1f) / probeCount),
            )
            onProgress(snap)
            delay(80L)
        }

        if (latencies.isEmpty()) {
            val errSnap = snap.copy(
                isRunning = false,
                phase = SpeedTestPhase.ERROR,
                errorMessage = "Could not reach ${endpoint.displayName}. Check your tunnel or internet connection.",
            )
            onProgress(errSnap)
            return@withContext errSnap
        }

        if (!mode.includeThroughput) {
            val done = snap.copy(isRunning = false, phase = SpeedTestPhase.DONE, progress = 1f, liveMbps = 0.0)
            onProgress(done)
            return@withContext done
        }

        // 2. Multi-Stream Real Download Test + Download Loaded Latency (Bufferbloat)
        snap = snap.copy(phase = SpeedTestPhase.DOWNLOAD, progress = 0.20f, liveMbps = 0.0)
        onProgress(snap)

        val dlTotalBytes = AtomicLong(0L)
        val dlWarmupBytes = AtomicLong(0L)
        val dlWarmupCaptured = AtomicBoolean(false)
        val dlStop = AtomicBoolean(false)
        val dlLoadedSamples = mutableListOf<Int>()
        val dlWindowSamples = mutableListOf<Double>()

        val dlStartMs = System.currentTimeMillis()
        val warmupMs = 1_500L

        coroutineScope {
            val workers = (0 until mode.streams).map { streamIdx ->
                async(Dispatchers.IO) {
                    val buf = ByteArray(64 * 1024)
                    while (isActive && !dlStop.get()) {
                        val ok = runCatching {
                            val c = openUrl(appendCacheBuster(endpoint.downloadUrl, "s$streamIdx"), activeSocksPort, 6000, 8000)
                            c.requestMethod = "GET"
                            val code = c.responseCode
                            check(code in 200..299)
                            c.inputStream.use { inp ->
                                while (isActive && !dlStop.get()) {
                                    val n = inp.read(buf)
                                    if (n <= 0) break
                                    dlTotalBytes.addAndGet(n.toLong())
                                }
                            }
                            c.disconnect()
                            true
                        }.getOrDefault(false)
                        if (!ok) delay(250L)
                    }
                }
            }

            // Concurrent loaded latency probe during download
            val loadedProbeJob = launch(Dispatchers.IO) {
                delay(1800L)
                while (isActive && !dlStop.get()) {
                    probeEndpointRttMs(endpoint, activeSocksPort, timeoutMs = 3000)?.let { ms ->
                        synchronized(dlLoadedSamples) { dlLoadedSamples += ms }
                    }
                    delay(1200L)
                }
            }

            var prevBytes = 0L
            var prevTime = System.nanoTime()
            while (isActive) {
                delay(220L)
                val nowMs = System.currentTimeMillis()
                val elapsedMs = nowMs - dlStartMs
                val curBytes = dlTotalBytes.get()
                if (!dlWarmupCaptured.get() && elapsedMs >= warmupMs) {
                    dlWarmupBytes.set(curBytes)
                    dlWarmupCaptured.set(true)
                }
                val nowNs = System.nanoTime()
                val dtSec = ((nowNs - prevTime).coerceAtLeast(1L)) / 1_000_000_000.0
                val instMbps = ((curBytes - prevBytes) * 8.0) / dtSec / 1_000_000.0
                prevBytes = curBytes
                prevTime = nowNs

                if (elapsedMs >= warmupMs && instMbps > 0.0) {
                    dlWindowSamples += instMbps
                }
                val sustainedMbps = if (dlWarmupCaptured.get() && elapsedMs > warmupMs + 200L) {
                    val activeSec = (elapsedMs - warmupMs) / 1000.0
                    ((curBytes - dlWarmupBytes.get()).coerceAtLeast(0L) * 8.0) / activeSec / 1_000_000.0
                } else {
                    instMbps
                }
                val loadedAvg = synchronized(dlLoadedSamples) {
                    if (dlLoadedSamples.isNotEmpty()) dlLoadedSamples.average().toInt() else null
                }
                val frac = (elapsedMs.toFloat() / mode.downloadDurationMs.toFloat()).coerceIn(0f, 1f)
                snap = snap.copy(
                    liveMbps = sustainedMbps,
                    downloadMbps = sustainedMbps,
                    downloadLoadedPingMs = loadedAvg,
                    downloadSamples = (snap.downloadSamples + instMbps.toFloat()).takeLast(48),
                    progress = 0.20f + frac * 0.40f,
                )
                onProgress(snap)
                if (elapsedMs >= mode.downloadDurationMs) break
            }
            dlStop.set(true)
            loadedProbeJob.cancel()
            workers.forEach { it.cancel() }
        }

        val finalDlMbps = trimmedMean(dlWindowSamples) ?: snap.downloadMbps?.takeIf { it > 0.0 }
        snap = snap.copy(downloadMbps = finalDlMbps, liveMbps = finalDlMbps ?: 0.0, progress = 0.60f)
        onProgress(snap)

        // 3. Multi-Stream Real Upload Test + Upload Loaded Latency
        // CRITICAL: Count bytes ONLY AFTER HTTP 200..299 responseCode confirms server receipt,
        // so local OS TCP send-buffer (SO_SNDBUF) writes NEVER inflate upload Mbps.
        snap = snap.copy(phase = SpeedTestPhase.UPLOAD, progress = 0.62f, liveMbps = 0.0)
        onProgress(snap)

        val resolvedUploadUrl = if (server == SpeedTestServer.IRAN_DOMESTIC) {
            if (probeUploadAcceptsPost(endpoint.uploadUrl, activeSocksPort)) {
                endpoint.uploadUrl
            } else {
                cloudflareEndpoint.uploadUrl
            }
        } else {
            cloudflareEndpoint.uploadUrl
        }

        val ulAckedBytes = AtomicLong(0L)
        val ulWarmupBytes = AtomicLong(0L)
        val ulWarmupCaptured = AtomicBoolean(false)
        val ulStop = AtomicBoolean(false)
        val ulLoadedSamples = mutableListOf<Int>()
        val ulWindowSamples = mutableListOf<Double>()

        val ulStartMs = System.currentTimeMillis()
        // 256 KB per POST block gives fine-grained server-ACKed throughput without buffer inflation
        val uploadChunkBytes = 256 * 1024
        val payloadBuf = ByteArray(32 * 1024) { ((it * 31) and 0x7F).toByte() }

        coroutineScope {
            val workers = (0 until mode.streams).map { streamIdx ->
                async(Dispatchers.IO) {
                    while (isActive && !ulStop.get()) {
                        val ok = runCatching {
                            val c = openUrl(appendCacheBuster(resolvedUploadUrl, "s$streamIdx"), activeSocksPort, 6000, 10000)
                            c.requestMethod = "POST"
                            c.doOutput = true
                            c.setFixedLengthStreamingMode(uploadChunkBytes)
                            c.setRequestProperty("Content-Type", "application/octet-stream")
                            var sent = 0
                            c.outputStream.use { out: OutputStream ->
                                while (sent < uploadChunkBytes && isActive && !ulStop.get()) {
                                    val toWrite = minOf(payloadBuf.size, uploadChunkBytes - sent)
                                    out.write(payloadBuf, 0, toWrite)
                                    sent += toWrite
                                }
                                out.flush()
                            }
                            val code = c.responseCode
                            runCatching { c.inputStream.close() }
                            c.disconnect()
                            if (code in 200..299 && sent == uploadChunkBytes) {
                                ulAckedBytes.addAndGet(sent.toLong())
                                true
                            } else {
                                false
                            }
                        }.getOrDefault(false)
                        if (!ok) delay(250L)
                    }
                }
            }

            val loadedProbeJob = launch(Dispatchers.IO) {
                delay(1800L)
                while (isActive && !ulStop.get()) {
                    probeEndpointRttMs(endpoint, activeSocksPort, timeoutMs = 3000)?.let { ms ->
                        synchronized(ulLoadedSamples) { ulLoadedSamples += ms }
                    }
                    delay(1200L)
                }
            }

            var prevBytes = 0L
            var prevTime = System.nanoTime()
            while (isActive) {
                delay(250L)
                val nowMs = System.currentTimeMillis()
                val elapsedMs = nowMs - ulStartMs
                val curBytes = ulAckedBytes.get()
                if (!ulWarmupCaptured.get() && elapsedMs >= warmupMs) {
                    ulWarmupBytes.set(curBytes)
                    ulWarmupCaptured.set(true)
                }
                val nowNs = System.nanoTime()
                val dtSec = ((nowNs - prevTime).coerceAtLeast(1L)) / 1_000_000_000.0
                val instMbps = ((curBytes - prevBytes) * 8.0) / dtSec / 1_000_000.0
                prevBytes = curBytes
                prevTime = nowNs

                val sustainedMbps = if (ulWarmupCaptured.get() && elapsedMs > warmupMs + 300L) {
                    val activeSec = (elapsedMs - warmupMs) / 1000.0
                    ((curBytes - ulWarmupBytes.get()).coerceAtLeast(0L) * 8.0) / activeSec / 1_000_000.0
                } else if (elapsedMs > 400L) {
                    (curBytes * 8.0) / (elapsedMs / 1000.0) / 1_000_000.0
                } else {
                    0.0
                }
                if (elapsedMs >= warmupMs && sustainedMbps > 0.0) {
                    ulWindowSamples += sustainedMbps
                }
                val loadedAvg = synchronized(ulLoadedSamples) {
                    if (ulLoadedSamples.isNotEmpty()) ulLoadedSamples.average().toInt() else null
                }
                val frac = (elapsedMs.toFloat() / mode.uploadDurationMs.toFloat()).coerceIn(0f, 1f)
                snap = snap.copy(
                    liveMbps = sustainedMbps,
                    uploadMbps = sustainedMbps,
                    uploadLoadedPingMs = loadedAvg,
                    uploadSamples = (snap.uploadSamples + sustainedMbps.toFloat()).takeLast(48),
                    progress = 0.62f + frac * 0.36f,
                )
                onProgress(snap)
                if (elapsedMs >= mode.uploadDurationMs) break
            }
            ulStop.set(true)
            loadedProbeJob.cancel()
            workers.forEach { it.cancel() }
        }

        val finalUlMbps = trimmedMean(ulWindowSamples) ?: snap.uploadMbps?.takeIf { it > 0.0 }
        val finalSnap = snap.copy(
            isRunning = false,
            phase = if (finalDlMbps == null && finalUlMbps == null) SpeedTestPhase.ERROR else SpeedTestPhase.DONE,
            downloadMbps = finalDlMbps,
            uploadMbps = finalUlMbps,
            liveMbps = finalDlMbps ?: finalUlMbps ?: 0.0,
            progress = 1f,
        )
        onProgress(finalSnap)
        finalSnap
    }

    /** Ookla-style trimmed mean: drops top 10% and bottom 20% outlier samples for true sustained bandwidth. */
    private fun trimmedMean(samples: List<Double>): Double? {
        if (samples.isEmpty()) return null
        if (samples.size < 4) return samples.average()
        val sorted = samples.sorted()
        val low = (sorted.size * 0.20).toInt()
        val high = (sorted.size * 0.90).toInt().coerceAtLeast(low + 1)
        return sorted.subList(low, high).average()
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
