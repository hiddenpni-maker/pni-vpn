package ir.pnifox.core.vpn

import ir.pnifox.core.model.DnsEducationCatalog
import ir.pnifox.core.model.DnsEngineType
import ir.pnifox.core.model.DnsInnerProtocol
import ir.pnifox.core.model.DnsTunnelMode
import ir.pnifox.core.network.VersionComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DnsProScannerAndCacheTest {

    @Test
    fun `expandIpInputs supports single ips cidr subnets and dash ranges`() {
        val slash29 = DnsE2EScanner.expandIpInputs("178.22.122.96/29")
        assertEquals(
            listOf(
                "178.22.122.97",
                "178.22.122.98",
                "178.22.122.99",
                "178.22.122.100",
                "178.22.122.101",
                "178.22.122.102",
            ),
            slash29,
        )

        val dash = DnsE2EScanner.expandIpInputs("10.202.10.9-12, 1.1.1.1")
        assertEquals(
            listOf("10.202.10.9", "10.202.10.10", "10.202.10.11", "10.202.10.12", "1.1.1.1"),
            dash,
        )

        val invalid = DnsE2EScanner.expandIpInputs("not-an-ip, 999.999.1.1/24, 1.2.3.4/8")
        assertTrue(invalid.isEmpty())
    }

    @Test
    fun `dns education catalog covers all engines protocols and inner modes in both languages`() {
        DnsEngineType.entries.forEach { e ->
            val g = DnsEducationCatalog.guideForEngine(e)
            assertTrue(g.bestForFa.isNotBlank() && g.notForFa.isNotBlank() && g.prosFa.isNotBlank() && g.consFa.isNotBlank())
        }
        DnsTunnelMode.entries.forEach { m ->
            val g = DnsEducationCatalog.guideForProtocol(m)
            assertTrue(g.bestForEn.isNotBlank() && g.notForEn.isNotBlank() && g.prosEn.isNotBlank() && g.consEn.isNotBlank())
        }
        DnsInnerProtocol.entries.forEach { p ->
            val g = DnsEducationCatalog.guideForInnerProtocol(p)
            assertTrue(g.bestForFa.isNotBlank() && g.consFa.isNotBlank())
        }
    }

    @Test
    fun `isStaleCachedInstaller cleans installed and older apks while preserving newer downloads`() {
        assertTrue(VersionComparator.isStaleCachedInstaller("pnifox-2.9.0.apk", "2.9.0"))
        assertTrue(VersionComparator.isStaleCachedInstaller("pnifox-2.8.8.apk", "2.9.0"))
        assertTrue(VersionComparator.isStaleCachedInstaller("pnifox-update-2.8.9.deb.part", "2.9.0"))
        assertFalse(VersionComparator.isStaleCachedInstaller("pnifox-2.9.1.apk", "2.9.0"))
        assertFalse(VersionComparator.isStaleCachedInstaller("pnifox-2.9.1.apk.part", "2.9.0"))
        assertFalse(VersionComparator.isStaleCachedInstaller("readme.txt", "2.9.0"))
    }
}
