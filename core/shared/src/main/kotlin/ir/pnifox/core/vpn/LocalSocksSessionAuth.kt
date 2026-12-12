package ir.pnifox.core.vpn

import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream
import java.net.Authenticator
import java.net.PasswordAuthentication
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Process-private per-session 128-bit RFC 1929 SOCKS5 & localhost Control API credential holder.
 *
 * Credentials are generated fresh per VPN session using [SecureRandom], passed to `pnifox-core`
 * exclusively via process environment variables (`PNIFOX_SOCKS_USER`, `PNIFOX_SOCKS_PASS`,
 * `PNIFOX_CONTROL_TOKEN` — never CLI argv), and wiped on disconnect.
 */
object LocalSocksSessionAuth {

    private val rng = SecureRandom()

    @Volatile
    var activeUser: String? = null
        private set

    @Volatile
    var activePass: String? = null
        private set

    @Volatile
    var activeControlToken: String? = null
        private set

    val isActive: Boolean
        get() = !activeUser.isNullOrEmpty() && !activePass.isNullOrEmpty()

    @Synchronized
    fun generateControlToken(): String {
        val bytes = ByteArray(16).also { rng.nextBytes(it) }
        val token = bytes.joinToString("") { "%02x".format(it) }
        activeControlToken = token
        return token
    }

    @Synchronized
    fun generateNewSession(): Pair<String, String> {
        val uBytes = ByteArray(8).also { rng.nextBytes(it) }
        val pBytes = ByteArray(16).also { rng.nextBytes(it) }
        val user = "pf-" + uBytes.joinToString("") { "%02x".format(it) }
        val pass = pBytes.joinToString("") { "%02x".format(it) }
        activeUser = user
        activePass = pass
        generateControlToken()
        installJvmAuthenticator(user, pass)
        return user to pass
    }

    @Synchronized
    fun clear() {
        activeUser = null
        activePass = null
        activeControlToken = null
        runCatching { Authenticator.setDefault(null) }
    }

    private fun installJvmAuthenticator(user: String, pass: String) {
        runCatching {
            Authenticator.setDefault(object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication? {
                    val host = requestingHost ?: requestingSite?.hostAddress ?: ""
                    return if (host == "127.0.0.1" || host == "localhost" || host == "::1") {
                        PasswordAuthentication(user, pass.toCharArray())
                    } else {
                        null
                    }
                }
            })
        }
    }

    fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean = MessageDigest.isEqual(a, b)

    /**
     * Performs client-side SOCKS5 greeting + optional RFC 1929 username/password subnegotiation.
     * Automatically falls back to NO-AUTH (0x00) if the server selects 0x00 (e.g. non-pnifox-core
     * upstreams like Aether/Xray) when both methods are offered.
     */
    fun performClientGreetingAndAuth(
        inp: InputStream,
        out: OutputStream,
        user: String? = activeUser,
        pass: String? = activePass,
    ): Boolean {
        val hasCreds = !user.isNullOrEmpty() && !pass.isNullOrEmpty()
        if (hasCreds) {
            // Offer both NO-AUTH (0x00) and RFC 1929 USER/PASS (0x02) so non-auth cores still work
            out.write(byteArrayOf(0x05, 0x02, 0x00, 0x02))
        } else {
            out.write(byteArrayOf(0x05, 0x01, 0x00))
        }
        out.flush()

        val greet = ByteArray(2)
        readExact(inp, greet)
        if (greet[0] != 0x05.toByte()) return false
        return when (greet[1].toInt() and 0xFF) {
            0x00 -> true
            0x02 -> {
                if (!hasCreds) return false
                val uBytes = user!!.toByteArray(Charsets.UTF_8)
                val pBytes = pass!!.toByteArray(Charsets.UTF_8)
                if (uBytes.size > 255 || pBytes.size > 255) return false
                val frame = ByteArray(3 + uBytes.size + pBytes.size)
                frame[0] = 0x01
                frame[1] = uBytes.size.toByte()
                System.arraycopy(uBytes, 0, frame, 2, uBytes.size)
                frame[2 + uBytes.size] = pBytes.size.toByte()
                System.arraycopy(pBytes, 0, frame, 3 + uBytes.size, pBytes.size)
                out.write(frame)
                out.flush()
                val authRep = ByteArray(2)
                readExact(inp, authRep)
                authRep[0] == 0x01.toByte() && authRep[1] == 0x00.toByte()
            }
            else -> false
        }
    }

    private fun readExact(ins: InputStream, buf: ByteArray) {
        var off = 0
        while (off < buf.size) {
            val n = ins.read(buf, off, buf.size - off)
            if (n < 0) throw EOFException("Unexpected SOCKS5 EOF")
            off += n
        }
    }
}
