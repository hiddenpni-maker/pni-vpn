package ir.pnifox.core.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.pnifox.core.model.AetherProtocol
import ir.pnifox.core.model.MasqueTransport

enum class BrandLogoKind {
    MASQUE,
    WIREGUARD,
    NESTED_TUNNEL,
    PSIPHON,
    TOR,
    AKAMAI_CDN,
    HTTP2,
    HTTP3,
    WARP_DIRECT,
}

fun logoForProtocol(protocol: AetherProtocol): BrandLogoKind = when (protocol) {
    AetherProtocol.MASQUE -> BrandLogoKind.MASQUE
    AetherProtocol.WIREGUARD -> BrandLogoKind.WIREGUARD
    AetherProtocol.WARP_IN_WARP,
    AetherProtocol.MASQUE_IN_MASQUE,
    AetherProtocol.WIREGUARD_OVER_MASQUE,
    -> BrandLogoKind.NESTED_TUNNEL
}

fun logoForTransport(transport: MasqueTransport): BrandLogoKind = when (transport) {
    MasqueTransport.HTTP2 -> BrandLogoKind.HTTP2
    MasqueTransport.HTTP3 -> BrandLogoKind.HTTP3
}

/**
 * Clean, uniform Material Rounded vector icons for protocols and transports
 * (replaces synthetic hand-drawn shapes for consistent stroke weight and clarity).
 */
@Composable
fun AnimatedProtocolBrandLogo(
    kind: BrandLogoKind,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    val (icon, tint) = when (kind) {
        BrandLogoKind.MASQUE -> Icons.Rounded.Bolt to Color(0xFF38BDF8)
        BrandLogoKind.WIREGUARD -> Icons.Rounded.VpnKey to Color(0xFF34D399)
        BrandLogoKind.NESTED_TUNNEL -> Icons.Rounded.Layers to Color(0xFFA78BFA)
        BrandLogoKind.PSIPHON -> Icons.Rounded.Shield to Color(0xFF60A5FA)
        BrandLogoKind.TOR -> Icons.Rounded.Security to Color(0xFFC084FC)
        BrandLogoKind.AKAMAI_CDN -> Icons.Rounded.Public to Color(0xFF38BDF8)
        BrandLogoKind.HTTP2 -> Icons.Rounded.SwapHoriz to MaterialTheme.colorScheme.onSurfaceVariant
        BrandLogoKind.HTTP3 -> Icons.Rounded.Speed to Color(0xFF34D399)
        BrandLogoKind.WARP_DIRECT -> Icons.Rounded.Cloud to Color(0xFF38BDF8)
    }
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = modifier.size(size),
    )
}
