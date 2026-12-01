package ir.pnifox.core.vpn

import ir.pnifox.core.model.DnsTunnelMode
import ir.pnifox.core.model.DnsTunnelSettings
import java.io.ByteArrayOutputStream
import java.io.InputStream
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

object RealDelaySocketProber {

    const val DEFAULT_PROBE_URL = "https://www.gstatic.com/generate_204"

    fun probeHttp204ViaSocks5(
        socksHost: String = "127.0.0.1",
        socksPort: Int,
        targetHost: String = "www.gstatic.com",
        targetPort: Int = 443,
        path: String = "/generate_204",
        timeoutMs: Int = 5500,
        fastSingleTarget: Boolean = false,
        shouldAbort: () -> Boolean = { false },
        onSocketOpened: ((Socket) -> Unit)? = null,
    ): Int? {
        val targets = if (fastSingleTarget) {
            listOf(Triple(targetHost, targetPort, path))
        } else {
            listOf(
                Triple(targetHost, targetPort, path),
                Triple("cp.cloudflare.com", 443, "/generate_204"),
                Triple("connectivitycheck.gstatic.com", 443, "/generate_204"),
            ).distinct()
        }
        for ((h, p, reqPath) in targets) {
            if (shouldAbort() || Thread.currentThread().isInterrupted) return null
            val ms = probeSingleHttp204ViaSocks5(socksHost, socksPort, h, p, reqPath, timeoutMs, onSocketOpened)
            if (ms != null) return ms
        }
        return null
    }

    /**
     * Fetches the active tunnel's public Exit IP and location/colo via Cloudflare trace over SOCKS5.
     */
    /**
     * Measures true 1x HTTP/204 RTT directly via the OS network stack (used when WinTUN system VPN is active).
     */
    fun probeHttp204Direct(
        targetHost: String = "www.gstatic.com",
        targetPort: Int = 443,
        path: String = "/generate_204",
        timeoutMs: Int = 5500,
    ): Int? {
        val targets = listOf(
            Triple(targetHost, targetPort, path),
            Triple("cp.cloudflare.com", 443, "/generate_204"),
            Triple("connectivitycheck.gstatic.com", 443, "/generate_204"),
        ).distinct()
        for ((h, p, reqPath) in targets) {
            val ms = runCatching {
                val rawSocket = Socket()
                rawSocket.soTimeout = timeoutMs
                rawSocket.connect(InetSocketAddress(h, p), minOf(2500, timeoutMs))
                val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
                val ssl = factory.createSocket(rawSocket, h, p, true) as SSLSocket
                ssl.use { tlsSock ->
                    tlsSock.soTimeout = timeoutMs
                    val params = tlsSock.sslParameters
                    params.serverNames = listOf(SNIHostName(h))
                    tlsSock.sslParameters = params
                    tlsSock.startHandshake()
                    val tStart = System.nanoTime()
                    val httpReq = "GET $reqPath HTTP/1.1\r\nHost: $h\r\nUser-Agent: pnifox/2.0\r\nConnection: close\r\n\r\n"
                    tlsSock.outputStream.write(httpReq.toByteArray(Charsets.US_ASCII))
                    tlsSock.outputStream.flush()
                    val line = tlsSock.inputStream.bufferedReader().readLine() ?: error("Empty HTTP response")
                    val rttMs = ((System.nanoTime() - tStart) / 1_000_000L).toInt().coerceAtLeast(1)
                    val statusCode = line.split(' ').getOrNull(1)?.toIntOrNull() ?: error("Malformed HTTP line: $line")
                    check(statusCode in 200..499) { "HTTP error $statusCode" }
                    rttMs
                }
            }.getOrNull()
            if (ms != null) return ms
        }
        return null
    }

    /**
     * Fetches the active tunnel's public Exit IP directly via the OS network stack (used in WinTUN mode).
     */
    fun fetchExitIpDirect(timeoutMs: Int = 4500): Pair<String, String>? = runCatching {
        val rawSocket = Socket()
        rawSocket.soTimeout = timeoutMs
        rawSocket.connect(InetSocketAddress("1.1.1.1", 443), minOf(2500, timeoutMs))
        val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
        val ssl = factory.createSocket(rawSocket, "cloudflare.com", 443, true) as SSLSocket
        var ip = ""
        var loc = ""
        var colo = ""
        ssl.use { tls ->
            tls.soTimeout = timeoutMs
            tls.startHandshake()
            val httpReq = "GET /cdn-cgi/trace HTTP/1.1\r\nHost: 1.1.1.1\r\nConnection: close\r\n\r\n"
            tls.outputStream.write(httpReq.toByteArray(Charsets.US_ASCII))
            tls.outputStream.flush()
            val body = tls.inputStream.bufferedReader().readText()
            body.lineSequence().forEach { line ->
                when {
                    line.startsWith("ip=") -> ip = line.removePrefix("ip=").trim()
                    line.startsWith("loc=") -> loc = line.removePrefix("loc=").trim()
                    line.startsWith("colo=") -> colo = line.removePrefix("colo=").trim()
                }
            }
        }
        check(ip.isNotBlank())
        val locLabel = listOf(loc, colo).filter { it.isNotBlank() }.joinToString(" / ")
        ip to locLabel
    }.getOrNull()

    fun fetchExitIpViaSocks5(
        socksHost: String = "127.0.0.1",
        socksPort: Int,
        timeoutMs: Int = 4500,
    ): Pair<String, String>? = runCatching {
        val rawSocket = Socket()
        rawSocket.soTimeout = timeoutMs
        rawSocket.connect(InetSocketAddress(socksHost, socksPort), 1500)
        val out = rawSocket.getOutputStream()
        val ins = rawSocket.getInputStream()
        out.write(byteArrayOf(0x05, 0x01, 0x00))
        out.flush()
        val greet = ByteArray(2)
        readExact(ins, greet)
        check(greet[0] == 0x05.toByte() && greet[1] == 0x00.toByte())
        val targetHost = "1.1.1.1"
        val hostBytes = targetHost.toByteArray(Charsets.US_ASCII)
        val req = ByteArrayOutputStream(7 + hostBytes.size)
        req.write(byteArrayOf(0x05, 0x01, 0x00, 0x03, hostBytes.size.toByte()))
        req.write(hostBytes)
        req.write(0x01)
        req.write(0xBB)
        out.write(req.toByteArray())
        out.flush()
        val repHead = ByteArray(4)
        readExact(ins, repHead)
        check(repHead[0] == 0x05.toByte() && repHead[1] == 0x00.toByte())
        when (repHead[3].toInt() and 0xFF) {
            0x01 -> readExact(ins, ByteArray(6))
            0x04 -> readExact(ins, ByteArray(18))
            0x03 -> { val len = ins.read(); check(len > 0); readExact(ins, ByteArray(len + 2)) }
        }
        val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
        val ssl = factory.createSocket(rawSocket, "cloudflare.com", 443, true) as SSLSocket
        var ip = ""
        var loc = ""
        var colo = ""
        ssl.use { tls ->
            tls.soTimeout = timeoutMs
            tls.startHandshake()
            val httpReq = "GET /cdn-cgi/trace HTTP/1.1\r\nHost: 1.1.1.1\r\nConnection: close\r\n\r\n"
            tls.outputStream.write(httpReq.toByteArray(Charsets.US_ASCII))
            tls.outputStream.flush()
            val body = tls.inputStream.bufferedReader().readText()
            body.lineSequence().forEach { line ->
                when {
                    line.startsWith("ip=") -> ip = line.removePrefix("ip=").trim()
                    line.startsWith("loc=") -> loc = line.removePrefix("loc=").trim()
                    line.startsWith("colo=") -> colo = line.removePrefix("colo=").trim()
                }
            }
        }
        check(ip.isNotBlank())
        val locLabel = listOf(loc, colo).filter { it.isNotBlank() }.joinToString(" / ")
        ip to locLabel
    }.getOrNull()

    private fun probeSingleHttp204ViaSocks5(
        socksHost: String,
        socksPort: Int,
        targetHost: String,
        targetPort: Int,
        path: String,
        timeoutMs: Int,
        onSocketOpened: ((Socket) -> Unit)? = null,
    ): Int? = runCatching {
        val rawSocket = Socket()
        onSocketOpened?.invoke(rawSocket)
        rawSocket.soTimeout = timeoutMs
        rawSocket.connect(InetSocketAddress(socksHost, socksPort), minOf(1500, timeoutMs))

        val out = rawSocket.getOutputStream()
        val ins = rawSocket.getInputStream()

        out.write(byteArrayOf(0x05, 0x01, 0x00))
        out.flush()
        val greet = ByteArray(2)
        readExact(ins, greet)
        check(greet[0] == 0x05.toByte() && greet[1] == 0x00.toByte()) { "SOCKS5 greeting rejected" }

        val hostBytes = targetHost.toByteArray(Charsets.US_ASCII)
        val req = ByteArrayOutputStream(7 + hostBytes.size)
        req.write(byteArrayOf(0x05, 0x01, 0x00, 0x03, hostBytes.size.toByte()))
        req.write(hostBytes)
        req.write((targetPort ushr 8) and 0xFF)
        req.write(targetPort and 0xFF)
        out.write(req.toByteArray())
        out.flush()

        val repHead = ByteArray(4)
        readExact(ins, repHead)
        check(repHead[0] == 0x05.toByte() && repHead[1] == 0x00.toByte()) { "SOCKS5 CONNECT error ${repHead[1]}" }
        when (repHead[3].toInt() and 0xFF) {
            0x01 -> readExact(ins, ByteArray(4 + 2))
            0x04 -> readExact(ins, ByteArray(16 + 2))
            0x03 -> {
                val len = ins.read()
                check(len > 0)
                readExact(ins, ByteArray(len + 2))
            }
        }

        val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
        val ssl = factory.createSocket(rawSocket, targetHost, targetPort, true) as SSLSocket
        ssl.use { tlsSock ->
            tlsSock.soTimeout = timeoutMs
            val params = tlsSock.sslParameters
            params.serverNames = listOf(SNIHostName(targetHost))
            tlsSock.sslParameters = params
            tlsSock.startHandshake()

            // Measure true single HTTP round-trip (1x RTT) after TCP/TLS setup, matching v2rayNG/Clash/Hiddify
            val tStart = System.nanoTime()
            val httpReq = "GET $path HTTP/1.1\r\nHost: $targetHost\r\nUser-Agent: pnifox/2.0\r\nConnection: close\r\n\r\n"
            tlsSock.outputStream.write(httpReq.toByteArray(Charsets.US_ASCII))
            tlsSock.outputStream.flush()

            val line = tlsSock.inputStream.bufferedReader().readLine() ?: error("Empty HTTP response")
            val rttMs = ((System.nanoTime() - tStart) / 1_000_000L).toInt().coerceAtLeast(1)
            val statusCode = line.split(' ').getOrNull(1)?.toIntOrNull() ?: error("Malformed HTTP line: $line")
            check(statusCode in 200..499) { "HTTP error $statusCode" }
            rttMs
        }
    }.getOrNull()

    fun measureDnsResolverLatencyMs(dns: DnsTunnelSettings, timeoutMs: Int = 3500): Int? = runCatching {
        val raw = dns.resolverAddress.trim()
        val query = buildGoogleADnsQuery()
        if (dns.mode == DnsTunnelMode.DOH || raw.startsWith("https://", ignoreCase = true)) {
            val url = if (raw.startsWith("http", ignoreCase = true)) raw else "https://$raw/dns-query"
            val tStart = System.nanoTime()
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/dns-message")
                setRequestProperty("Accept", "application/dns-message")
            }
            conn.outputStream.use { it.write(query) }
            val code = conn.responseCode
            val len = runCatching { conn.inputStream?.readBytes()?.size ?: 0 }.getOrDefault(0)
            conn.disconnect()
            check(code in 200..299 && len >= 12) { "DoH probe failed: HTTP $code len=$len" }
            return@runCatching ((System.nanoTime() - tStart) / 1_000_000L).toInt().coerceAtLeast(1)
        }
        val isTls = raw.startsWith("tls://", ignoreCase = true) || dns.mode == DnsTunnelMode.DOT
        val isQuic = raw.startsWith("quic://", ignoreCase = true)
        val cleaned = raw.removePrefix("quic://").removePrefix("tls://").substringBefore('/')
        val host = cleaned.substringBefore(':')
        val port = cleaned.substringAfter(':', "").toIntOrNull()?.coerceIn(1, 65535)
            ?: if (isTls || isQuic) 853 else 53
        if (isTls || isQuic) {
            val tStart = System.nanoTime()
            val sock = Socket()
            sock.connect(InetSocketAddress(host, port), timeoutMs)
            val ssl = (SSLSocketFactory.getDefault() as SSLSocketFactory)
                .createSocket(sock, host, port, true) as SSLSocket
            return@runCatching ssl.use { tlsSock ->
                tlsSock.soTimeout = timeoutMs
                tlsSock.startHandshake()
                val frame = ByteArray(2 + query.size)
                frame[0] = ((query.size shr 8) and 0xFF).toByte()
                frame[1] = (query.size and 0xFF).toByte()
                System.arraycopy(query, 0, frame, 2, query.size)
                tlsSock.outputStream.write(frame)
                tlsSock.outputStream.flush()
                val lenHdr = ByteArray(2)
                readExact(tlsSock.inputStream, lenHdr)
                val respLen = ((lenHdr[0].toInt() and 0xFF) shl 8) or (lenHdr[1].toInt() and 0xFF)
                check(respLen >= 12) { "Invalid DoT DNS frame len=$respLen" }
                ((System.nanoTime() - tStart) / 1_000_000L).toInt().coerceAtLeast(1)
            }
        }
        val tStart = System.nanoTime()
        DatagramSocket().use { s ->
            s.soTimeout = timeoutMs
            s.send(DatagramPacket(query, query.size, InetAddress.getByName(host), port))
            val rx = DatagramPacket(ByteArray(512), 512)
            s.receive(rx)
            check(rx.length >= 12)
        }
        ((System.nanoTime() - tStart) / 1_000_000L).toInt().coerceAtLeast(1)
    }.getOrNull()

    private fun buildGoogleADnsQuery(): ByteArray {
        val baos = ByteArrayOutputStream()
        baos.write(byteArrayOf(0x41, 0x42, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00))
        "google.com".split('.').forEach { label ->
            val bytes = label.toByteArray(Charsets.US_ASCII)
            baos.write(bytes.size)
            baos.write(bytes)
        }
        baos.write(0x00)
        baos.write(byteArrayOf(0x00, 0x01, 0x00, 0x01))
        return baos.toByteArray()
    }

    private fun readExact(ins: InputStream, buf: ByteArray) {
        var offset = 0
        while (offset < buf.size) {
            val n = ins.read(buf, offset, buf.size - offset)
            if (n < 0) error("Unexpected EOF")
            offset += n
        }
    }
}
