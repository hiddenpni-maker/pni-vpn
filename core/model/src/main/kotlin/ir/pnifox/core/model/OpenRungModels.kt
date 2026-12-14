package ir.pnifox.core.model

import kotlinx.serialization.Serializable

@Serializable
data class OpenRungRelayInfo(
    val id: String,
    val country: String = "",
    val region: String = "",
    val city: String = "",
    val latencyMs: Int = -1,
    val hasReality: Boolean = true,
    val hasWss: Boolean = false,
)

@Serializable
data class OpenRungConnectSnapshot(
    val relayId: String = "",
    val country: String = "",
    val region: String = "",
    val city: String = "",
    val transport: String = "",
    val broker: String = "",
    val latencyMs: Int = -1,
) {
    fun displayEndpointLabel(): String {
        if (relayId.isBlank()) return "OpenRung (VLESS Reality)"
        val loc = listOf(country, city).filter { it.isNotBlank() }.joinToString("/")
        val ms = if (latencyMs > 0) " • ${latencyMs}ms" else ""
        val tr = if (transport.isNotBlank()) " • ${transport.uppercase()}" else ""
        return if (loc.isNotBlank()) "OpenRung • $relayId ($loc$ms$tr)" else "OpenRung • $relayId ($ms$tr)"
    }
}