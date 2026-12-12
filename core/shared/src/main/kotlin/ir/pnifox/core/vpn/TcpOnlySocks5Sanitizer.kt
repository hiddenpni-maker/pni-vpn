package ir.pnifox.core.vpn

import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Lightweight local loopback SOCKS5 sanitizer placed between `hev-socks5-tunnel` and TCP-only
 * cores (`Psiphon`, `Tor`, `MHR`, `CUSTOM_DNSTT`).
 *
 * Why this is critical:
 * When `hev-socks5-tunnel` runs with `udp: 'tcp'` (to avoid raw UDP bypass on TCP-only tunnels),
 * Chrome/QUIC/Google Play UDP packets arrive as custom non-RFC SOCKS5 command `0x05` (or `0x03`).
 * Standard RFC-1928 Go/Rust TCP-only SOCKS5 servers like Psiphon reject `0x05` with
 * `"socks5ReadCommand: SOCKS message field command was 0x05, not 0x01"` and suffer socket/port-forward churn.
 *
 * This bridge intercepts non-`0x01` commands on loopback, replies cleanly with RFC-1928
 * `REP=0x07 (Command not supported)` so browsers fall back to HTTPS/TCP immediately, and passes
 * `CMD=0x01 (CONNECT)` traffic transparently to the upstream SOCKS5 core with zero copying lag.
 */
class TcpOnlySocks5Sanitizer(
    private val upstreamPort: Int,
    private val upstreamHost: String = "127.0.0.1",
    listenPort: Int = 0,
    private val bindHost: String = "127.0.0.1",
    private val upstreamConnectTimeoutMs: Int = 4500,
    private val authUser: String? = null,
    private val authPass: String? = null,
) : Closeable {

    private val running = AtomicBoolean(false)
    private var serverSocket: ServerSocket? = null
    private val executor: ExecutorService = Executors.newCachedThreadPool { r ->
        Thread(r, "pnifox-socks-sanitizer").apply { isDaemon = true }
    }

    val blockedNonTcpCount = AtomicLong(0L)
    val forwardedTcpCount = AtomicLong(0L)

    @Volatile
    var actualListenPort: Int = listenPort
        private set

    fun start(): Int {
        if (running.getAndSet(true)) return actualListenPort
        val srv = ServerSocket()
        srv.reuseAddress = true
        srv.bind(InetSocketAddress(InetAddress.getByName(bindHost), actualListenPort), 128)
        serverSocket = srv
        actualListenPort = srv.localPort

        executor.execute {
            while (running.get() && !srv.isClosed) {
                try {
                    val client = srv.accept()
                    executor.execute { handleClient(client) }
                } catch (_: Throwable) {
                    if (!running.get()) break
                }
            }
        }
        return actualListenPort
    }

    private fun handleClient(client: Socket) {
        var upstream: Socket? = null
        try {
            client.tcpNoDelay = true
            client.soTimeout = 15_000
            val cIn = client.getInputStream()
            val cOut = client.getOutputStream()

            // 1. Read SOCKS5 client greeting: VER(1) | NMETHODS(1) | METHODS(N)
            val ver = cIn.read()
            if (ver != 0x05) return
            val nMethods = cIn.read()
            if (nMethods <= 0 || nMethods > 255) return
            val methods = ByteArray(nMethods)
            readExact(cIn, methods)

            val requireAuth = !authUser.isNullOrEmpty() && !authPass.isNullOrEmpty()
            if (requireAuth) {
                if (!methods.contains(0x02.toByte())) {
                    cOut.write(byteArrayOf(0x05, 0xFF.toByte()))
                    cOut.flush()
                    return
                }
                cOut.write(byteArrayOf(0x05, 0x02))
                cOut.flush()
                val authVer = cIn.read()
                val uLen = cIn.read()
                if (authVer != 0x01 || uLen < 0 || uLen > 255) {
                    cOut.write(byteArrayOf(0x01, 0x01))
                    cOut.flush()
                    return
                }
                val uBytes = ByteArray(uLen)
                readExact(cIn, uBytes)
                val pLen = cIn.read()
                if (pLen < 0 || pLen > 255) {
                    cOut.write(byteArrayOf(0x01, 0x01))
                    cOut.flush()
                    return
                }
                val pBytes = ByteArray(pLen)
                readExact(cIn, pBytes)
                val uOk = LocalSocksSessionAuth.constantTimeEquals(uBytes, authUser!!.toByteArray(Charsets.UTF_8))
                val pOk = LocalSocksSessionAuth.constantTimeEquals(pBytes, authPass!!.toByteArray(Charsets.UTF_8))
                if (!(uOk && pOk)) {
                    cOut.write(byteArrayOf(0x01, 0x01))
                    cOut.flush()
                    return
                }
                cOut.write(byteArrayOf(0x01, 0x00))
                cOut.flush()
            } else {
                // Reply No-Auth
                cOut.write(byteArrayOf(0x05, 0x00))
                cOut.flush()
            }

            // 2. Read SOCKS5 command request: VER(1) | CMD(1) | RSV(1) | ATYP(1) | DST.ADDR | DST.PORT(2)
            val reqHead = ByteArray(4)
            readExact(cIn, reqHead)
            if (reqHead[0] != 0x05.toByte()) return
            val cmd = reqHead[1].toInt() and 0xFF
            val atyp = reqHead[3].toInt() and 0xFF

            val fullReq = ByteArrayOutputStream(32)
            fullReq.write(reqHead)
            when (atyp) {
                0x01 -> { // IPv4 (4) + Port (2)
                    val tail = ByteArray(6)
                    readExact(cIn, tail)
                    fullReq.write(tail)
                }
                0x03 -> { // Domain len (1) + Domain + Port (2)
                    val dLen = cIn.read()
                    if (dLen <= 0 || dLen > 255) {
                        sendSocksErrorReply(cOut, 0x08)
                        return
                    }
                    fullReq.write(dLen)
                    val tail = ByteArray(dLen + 2)
                    readExact(cIn, tail)
                    fullReq.write(tail)
                }
                0x04 -> { // IPv6 (16) + Port (2)
                    val tail = ByteArray(18)
                    readExact(cIn, tail)
                    fullReq.write(tail)
                }
                else -> {
                    sendSocksErrorReply(cOut, 0x08)
                    return
                }
            }

            // Intercept UDP-over-TCP (0x05), UDP ASSOCIATE (0x03), or BIND (0x02) cleanly before reaching TCP-only core
            if (cmd != 0x01) {
                blockedNonTcpCount.incrementAndGet()
                sendSocksErrorReply(cOut, 0x07) // Command not supported
                return
            }

            // 3. Forward legitimate TCP CONNECT (0x01) directly to upstream core
            forwardedTcpCount.incrementAndGet()
            val up = Socket()
            upstream = up
            up.tcpNoDelay = true
            up.connect(InetSocketAddress(upstreamHost, upstreamPort), upstreamConnectTimeoutMs)
            up.soTimeout = 15_000
            val uIn = up.getInputStream()
            val uOut = up.getOutputStream()

            if (!LocalSocksSessionAuth.performClientGreetingAndAuth(uIn, uOut, authUser, authPass)) {
                sendSocksErrorReply(cOut, 0x01)
                return
            }

            uOut.write(fullReq.toByteArray())
            uOut.flush()

            // Remove short handshake timeout for long-lived streams (matching hev 300s idle timeout)
            client.soTimeout = 0
            up.soTimeout = 0

            val upDone = java.util.concurrent.CountDownLatch(1)
            executor.execute {
                try {
                    pump(uIn, cOut)
                } finally {
                    runCatching { client.shutdownOutput() }
                    upDone.countDown()
                }
            }
            pump(cIn, uOut)
            runCatching { up.shutdownOutput() }
            // Wait briefly for upstream->client drain before finally closing both sockets
            runCatching { upDone.await(2_000L, java.util.concurrent.TimeUnit.MILLISECONDS) }
        } catch (_: Throwable) {
            // Normal client EOF / upstream refusal
        } finally {
            runCatching { upstream?.close() }
            runCatching { client.close() }
        }
    }

    private fun pump(src: InputStream, dst: OutputStream) {
        val buf = ByteArray(16 * 1024)
        try {
            while (true) {
                val n = src.read(buf)
                if (n < 0) break
                dst.write(buf, 0, n)
                dst.flush()
            }
        } catch (_: Throwable) {
            // Stream closed or reset
        }
    }

    private fun sendSocksErrorReply(out: OutputStream, rep: Int) {
        runCatching {
            out.write(byteArrayOf(0x05, rep.toByte(), 0x00, 0x01, 0, 0, 0, 0, 0, 0))
            out.flush()
        }
    }

    private fun readExact(ins: InputStream, buf: ByteArray) {
        var off = 0
        while (off < buf.size) {
            val n = ins.read(buf, off, buf.size - off)
            if (n < 0) throw EOFException("Unexpected SOCKS EOF")
            off += n
        }
    }

    fun stop() {
        if (!running.getAndSet(false)) return
        runCatching { serverSocket?.close() }
        serverSocket = null
        runCatching { executor.shutdownNow() }
    }

    override fun close() = stop()
}
