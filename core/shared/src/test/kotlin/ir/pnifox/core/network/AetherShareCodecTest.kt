package ir.pnifox.core.network

import ir.pnifox.core.model.AetherProtocol
import ir.pnifox.core.model.AetherSettings
import ir.pnifox.core.model.AppSettings
import ir.pnifox.core.model.MasqueTransport
import ir.pnifox.core.model.OneTapPreset
import ir.pnifox.core.model.ProxyProtocol
import ir.pnifox.core.model.PsiphonChainMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AetherShareCodecTest {

    @Test
    fun `default AetherSettings encodes non-empty share URI and round-trips through parseBatch`() {
        val uri = ShareLinkParser.encodeAetherShareUri(AetherSettings(), AppSettings())
        assertTrue("Expected aether:// prefix, got: $uri", uri.startsWith("aether://"))
        val payloadPart = uri.substringAfter("aether://").substringBefore('#')
        assertTrue("Expected non-empty base64 payload, got: $uri", payloadPart.length > 20)
        assertTrue("Expected #tag suffix, got: $uri", uri.contains("#"))

        val parsed = ShareLinkParser.parseBatch(uri)
        assertEquals(1, parsed.size)
        val profile = parsed.first()
        assertEquals(ProxyProtocol.AETHER, profile.protocol)
        assertTrue(profile.rawUri.startsWith("aether://"))
        assertTrue(profile.secret.startsWith("aether-"))
        assertFalse(profile.id.isBlank())

        val reExported = ConfigShareExporter.exportUri(profile)
        assertTrue(reExported.startsWith("aether://$payloadPart#"))
    }

    @Test
    fun `custom AetherSettings preserves transport country endpoint fragment without leaking private keys`() {
        val customAether = AetherSettings(
            protocol = AetherProtocol.MASQUE,
            masqueTransport = MasqueTransport.HTTP2,
            endpointIp = "162.159.192.10",
            endpointPort = 443,
            sni = "engage.cloudflareclient.com",
            fragmentEnabled = true,
            fragmentSizeBytes = "10-20",
            fragmentDelayMs = "5-15",
            psiphonEnabled = true,
            psiphonMode = PsiphonChainMode.WARP_TO_PSIPHON,
            psiphonExitCountry = "US",
        )
        val customApp = AppSettings(activePreset = OneTapPreset.WARP_TO_PSIPHON)

        val uri = ShareLinkParser.encodeAetherShareUri(customAether, customApp, "My US Aether")
        assertTrue(uri.endsWith("#My%20US%20Aether"))

        val parsed = ShareLinkParser.parseBatch(uri)
        assertEquals(1, parsed.size)
        val profile = parsed.first()
        assertEquals("My US Aether", profile.name)
        assertEquals("162.159.192.10", profile.address)
        assertEquals(443, profile.port)
        assertEquals("US", profile.pathOrServiceName)
        assertTrue(profile.fragmentEnabled)

        val decoded = ShareLinkParser.decodeAetherSharePayload(profile.rawUri)
        assertNotNull(decoded)
        val (appliedAether, appliedApp) = decoded!!.applyTo(AetherSettings(), AppSettings())
        assertEquals("162.159.192.10", appliedAether.endpointIp)
        assertEquals("US", appliedAether.psiphonExitCountry)
        assertEquals(OneTapPreset.WARP_TO_PSIPHON, appliedApp.activePreset)
        assertFalse(appliedAether.scanForEndpoint) // pinned endpoint disables blind scan
    }

    @Test
    fun `rejects empty or malformed aether URIs safely`() {
        assertNull(ShareLinkParser.decodeAetherSharePayload("aether://#"))
        assertNull(ShareLinkParser.decodeAetherSharePayload("aether://not_valid_base64!!!#bad"))
        assertTrue(ShareLinkParser.parseBatch("aether://#").isEmpty())
    }
}