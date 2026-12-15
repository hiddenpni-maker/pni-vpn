package ir.pnifox.core.vpn

import ir.pnifox.core.model.ActiveSectionEngine
import ir.pnifox.core.model.ConnectionError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MasqueProbeAndErrorReportTest {

    @Test
    fun `grok_com is prioritized as default and top MASQUE SNI candidate`() {
        assertEquals("grok.com", MasqueSniScanner.DEFAULT_SNI)
        assertEquals("grok.com", MasqueSniScanner.defaultSniCandidates.first())
        val candidates = MasqueSniScanner.buildCandidates()
        assertEquals("grok.com", candidates.first())
    }

    @Test
    fun `parseSettingsEnableConnectProtocol detects RFC 8441 setting 0x0008 equal to 1`() {
        // Two 6-byte settings: MAX_CONCURRENT_STREAMS (0x0003)=100, ENABLE_CONNECT_PROTOCOL (0x0008)=1
        val validPayload = byteArrayOf(
            0x00, 0x03, 0x00, 0x00, 0x00, 0x64,
            0x00, 0x08, 0x00, 0x00, 0x00, 0x01,
        )
        assertTrue(MasqueSniScanner.parseSettingsEnableConnectProtocol(validPayload))

        // ENABLE_CONNECT_PROTOCOL (0x0008)=0 -> false
        val disabledPayload = byteArrayOf(0x00, 0x08, 0x00, 0x00, 0x00, 0x00)
        assertFalse(MasqueSniScanner.parseSettingsEnableConnectProtocol(disabledPayload))

        // Unrelated setting only -> false
        val otherPayload = byteArrayOf(0x00, 0x04, 0x00, 0x01, 0x00, 0x00)
        assertFalse(MasqueSniScanner.parseSettingsEnableConnectProtocol(otherPayload))
    }

    @Test
    fun `diagnoseFromLogs identifies MASQUE DPI drop and MHR 401 and builds full report`() {
        val masqueLogs = listOf(
            "[01:10:01] INFO/Aether: dialing 162.159.198.2:443",
            "[01:10:02] ERROR/Aether: masque/h2 connect-ip failed: unexpected EOF after handshake",
        )
        val diagMasque = ConnectionErrorAdvisor.diagnoseFromLogs(
            rawError = ConnectionError.ProcessExited(1, "exited"),
            section = ActiveSectionEngine.AETHER,
            recentLogs = masqueLogs,
        )
        assertTrue(diagMasque.reasonFa.contains("grok.com"))

        val mhrLogs = listOf(
            "[01:12:00] INFO/MHR: connecting to script.google.com",
            "[01:12:01] ERROR/MHR: HTTP 401 Unauthorized (AUTH_KEY mismatch)",
        )
        val diagMhr = ConnectionErrorAdvisor.diagnoseFromLogs(
            rawError = ConnectionError.ProcessExited(1, "401"),
            section = ActiveSectionEngine.MHR,
            recentLogs = mhrLogs,
        )
        assertTrue(diagMhr.reasonFa.contains("AUTH_KEY"))

        val report = ConnectionErrorAdvisor.buildDiagnosticReport(
            section = ActiveSectionEngine.AETHER,
            error = diagMasque,
            stageLabelFa = "برقراری تونل MASQUE",
            stageLabelEn = "Establishing MASQUE tunnel",
            recentLogs = masqueLogs,
            platformLabel = "Desktop (Windows)",
        )
        assertTrue(report.contains("=== PNIFOX Connection Error Report ==="))
        assertTrue(report.contains("برقراری تونل MASQUE"))
        assertTrue(report.contains("connect-ip failed"))
    }
}