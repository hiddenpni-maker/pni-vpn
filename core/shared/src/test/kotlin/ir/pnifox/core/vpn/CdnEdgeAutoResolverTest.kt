package ir.pnifox.core.vpn

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.ServerSocket

class CdnEdgeAutoResolverTest {

    @Test
    fun `rejects hijacked private loopback and reserved IPv4 addresses`() {
        assertFalse(CdnEdgeAutoResolver.isValidPublicEdgeIpv4("10.10.34.35"))
        assertFalse(CdnEdgeAutoResolver.isValidPublicEdgeIpv4("127.0.0.1"))
        assertFalse(CdnEdgeAutoResolver.isValidPublicEdgeIpv4("192.168.1.1"))
        assertFalse(CdnEdgeAutoResolver.isValidPublicEdgeIpv4("172.16.0.1"))
        assertFalse(CdnEdgeAutoResolver.isValidPublicEdgeIpv4("169.254.1.1"))
        assertFalse(CdnEdgeAutoResolver.isValidPublicEdgeIpv4("224.0.0.1"))
        assertFalse(CdnEdgeAutoResolver.isValidPublicEdgeIpv4("bad.ip"))

        assertTrue(CdnEdgeAutoResolver.isValidPublicEdgeIpv4("23.64.16.10"))
        assertTrue(CdnEdgeAutoResolver.isValidPublicEdgeIpv4("2.16.100.5"))
        assertTrue(CdnEdgeAutoResolver.isValidPublicEdgeIpv4("151.101.1.69"))
    }

    @Test
    fun `builds prioritized SNI list preserving custom and cached SNIs before defaults`() {
        val snis = CdnEdgeAutoResolver.buildSniCandidatesForSet(
            cleanSet = "psiphon-akamai",
            preferredSnis = listOf("custom.cdn.example", "www.akamai.com"),
            cachedSni = "a248.e.akamai.net",
        )
        assertEquals("custom.cdn.example", snis[0])
        assertEquals("www.akamai.com", snis[1])
        assertEquals("a248.e.akamai.net", snis[2])
        assertEquals(snis.size, snis.distinct().size)
    }

    @Test
    fun `verifyEdgeListWithTls rejects TCP-open DPI blackhole sockets that drop TLS handshake`() = runBlocking {
        // Simulate Iranian modem DPI: TCP :port accepts SYN-ACK immediately, then drops/closes before TLS ServerHello
        ServerSocket(0, 4, InetAddress.getByName("127.0.0.1")).use { blackholeTcp ->
            val port = blackholeTcp.localPort
            val t = Thread {
                runCatching {
                    blackholeTcp.accept().use { sock ->
                        // Read ClientHello bytes then immediately close with RST/EOF (DPI TLS block)
                        runCatching { sock.getInputStream().read(ByteArray(256)) }
                    }
                }
            }.apply { isDaemon = true; start() }

            // Private loopback won't pass isValidPublicEdgeIpv4; verify directly via probeTlsSniMs that TLS-drop returns null
            val tlsMs = CdnEdgeAutoResolver.probeTlsSniMs("127.0.0.1", port, "www.akamai.com", timeoutMs = 800)
            assertEquals(null, tlsMs)
            t.join(500)
        }
    }
}
