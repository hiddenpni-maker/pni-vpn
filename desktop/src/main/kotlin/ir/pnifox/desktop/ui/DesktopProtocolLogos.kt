package ir.pnifox.desktop.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.pnifox.core.model.AetherProtocol
import ir.pnifox.core.model.MasqueTransport
import kotlin.math.PI
import kotlin.math.sin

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
 * Custom animated vector/canvas brand logos (logo-motion) for networking protocols & engines.
 * Crisp at every DPI without using text emojis.
 */
@Composable
fun AnimatedProtocolBrandLogo(
    kind: BrandLogoKind,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "brand_logo_motion")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "brand_phase",
    )
    val pulse = (0.5f + 0.5f * sin(phase * 2.0 * PI).toFloat())

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.44f

        when (kind) {
            BrandLogoKind.TOR -> {
                // Stylized Tor Onion: purple concentric rings + green sprout + breathing glow
                drawCircle(
                    color = Color(0xFF9333EA).copy(alpha = 0.18f + 0.14f * pulse),
                    radius = r * 1.10f,
                    center = Offset(cx, cy + h * 0.04f),
                )
                drawCircle(
                    brush = Brush.linearGradient(listOf(Color(0xFF7D4698), Color(0xFFA855F7))),
                    radius = r * 0.88f,
                    center = Offset(cx, cy + h * 0.06f),
                )
                // Inner onion arcs
                drawArc(
                    color = Color.White.copy(alpha = 0.85f),
                    startAngle = -55f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.58f, cy + h * 0.06f - r * 0.58f),
                    size = Size(r * 1.16f, r * 1.16f),
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round),
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.65f),
                    startAngle = -45f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.30f, cy + h * 0.06f - r * 0.30f),
                    size = Size(r * 0.60f, r * 0.60f),
                    style = Stroke(width = w * 0.07f, cap = StrokeCap.Round),
                )
                // Sprout on top
                val sprout = Path().apply {
                    moveTo(cx, cy - r * 0.72f)
                    lineTo(cx - r * 0.24f, cy - r * 1.02f)
                    moveTo(cx, cy - r * 0.72f)
                    lineTo(cx + r * 0.24f, cy - r * 1.04f)
                }
                drawPath(sprout, color = Color(0xFF22C55E), style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
            }

            BrandLogoKind.PSIPHON -> {
                // Stylized Psiphon crimson shield + bold white geometric "P"
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFFE11D48), Color(0xFFFB7185))),
                    topLeft = Offset(w * 0.08f, h * 0.08f),
                    size = Size(w * 0.84f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.26f, w * 0.26f),
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.22f + 0.25f * pulse),
                    topLeft = Offset(w * 0.08f, h * 0.08f),
                    size = Size(w * 0.84f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.26f, w * 0.26f),
                    style = Stroke(width = w * 0.06f),
                )
                // Bold "P" path
                val pPath = Path().apply {
                    moveTo(w * 0.35f, h * 0.74f)
                    lineTo(w * 0.35f, h * 0.27f)
                    lineTo(w * 0.56f, h * 0.27f)
                    cubicTo(w * 0.72f, h * 0.27f, w * 0.72f, h * 0.54f, w * 0.55f, h * 0.54f)
                    lineTo(w * 0.35f, h * 0.54f)
                }
                drawPath(
                    path = pPath,
                    color = Color.White,
                    style = Stroke(width = w * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }

            BrandLogoKind.AKAMAI_CDN -> {
                // Stylized Akamai ocean-blue dual sweeping waves with subtle motion
                val waveShift = (pulse - 0.5f) * w * 0.06f
                drawCircle(
                    color = Color(0xFF009BDE).copy(alpha = 0.16f),
                    radius = r * 1.05f,
                    center = Offset(cx, cy),
                )
                val wave1 = Path().apply {
                    moveTo(w * 0.14f + waveShift, h * 0.62f)
                    cubicTo(w * 0.28f, h * 0.20f, w * 0.72f, h * 0.20f, w * 0.86f + waveShift, h * 0.50f)
                }
                val wave2 = Path().apply {
                    moveTo(w * 0.22f - waveShift, h * 0.76f)
                    cubicTo(w * 0.40f, h * 0.44f, w * 0.68f, h * 0.46f, w * 0.82f - waveShift, h * 0.70f)
                }
                drawPath(wave1, color = Color(0xFF009BDE), style = Stroke(width = w * 0.13f, cap = StrokeCap.Round))
                drawPath(wave2, color = Color(0xFF38BDF8), style = Stroke(width = w * 0.10f, cap = StrokeCap.Round))
            }

            BrandLogoKind.WIREGUARD -> {
                // Classic WireGuard crimson emblem with stylized inner dragon-S wave
                drawCircle(
                    brush = Brush.linearGradient(listOf(Color(0xFF88171A), Color(0xFFDC2626))),
                    radius = r * 0.96f,
                    center = Offset(cx, cy),
                )
                val crest = Path().apply {
                    moveTo(w * 0.66f, h * 0.28f)
                    cubicTo(w * 0.34f, h * 0.24f, w * 0.32f, h * 0.50f, w * 0.54f, h * 0.52f)
                    cubicTo(w * 0.72f, h * 0.54f, w * 0.64f, h * 0.76f, w * 0.34f, h * 0.72f)
                }
                drawPath(crest, color = Color.White, style = Stroke(width = w * 0.11f, cap = StrokeCap.Round))
            }

            BrandLogoKind.MASQUE, BrandLogoKind.WARP_DIRECT -> {
                // Glowing Cloudflare/MASQUE orange-amber shield + electric bolt
                drawCircle(
                    brush = Brush.linearGradient(listOf(Color(0xFFF97316), Color(0xFFF59E0B))),
                    radius = r * 0.96f,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = Color(0xFFFDE68A).copy(alpha = 0.25f + 0.35f * pulse),
                    radius = r * 1.06f,
                    center = Offset(cx, cy),
                    style = Stroke(width = w * 0.06f),
                )
                val bolt = Path().apply {
                    moveTo(w * 0.56f, h * 0.20f)
                    lineTo(w * 0.34f, h * 0.54f)
                    lineTo(w * 0.51f, h * 0.54f)
                    lineTo(w * 0.44f, h * 0.80f)
                    lineTo(w * 0.68f, h * 0.46f)
                    lineTo(w * 0.51f, h * 0.46f)
                    close()
                }
                drawPath(bolt, color = Color.White)
            }

            BrandLogoKind.NESTED_TUNNEL -> {
                // Interlocking dual glowing rings (WARP-in-WARP / MASQUE-in-MASQUE / WG-over-MASQUE)
                drawCircle(
                    color = Color(0xFF38BDF8),
                    radius = r * 0.56f,
                    center = Offset(cx - r * 0.26f, cy),
                    style = Stroke(width = w * 0.11f),
                )
                drawCircle(
                    color = Color(0xFFF97316).copy(alpha = 0.82f + 0.18f * pulse),
                    radius = r * 0.56f,
                    center = Offset(cx + r * 0.26f, cy),
                    style = Stroke(width = w * 0.11f),
                )
            }

            BrandLogoKind.HTTP2 -> {
                // Clean cyan dual-stream TCP/HTTP2 emblem
                drawRoundRect(
                    color = Color(0xFF0284C7),
                    topLeft = Offset(w * 0.08f, h * 0.14f),
                    size = Size(w * 0.84f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                )
                drawLine(Color.White, Offset(w * 0.24f, h * 0.40f), Offset(w * 0.76f, h * 0.40f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
                drawLine(Color(0xFFBAE6FD), Offset(w * 0.24f, h * 0.62f), Offset(w * 0.64f, h * 0.62f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
            }

            BrandLogoKind.HTTP3 -> {
                // Clean emerald/amber triple-arc QUIC/HTTP3 emblem with pulse
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF10B981))),
                    topLeft = Offset(w * 0.08f, h * 0.14f),
                    size = Size(w * 0.84f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                )
                drawLine(Color.White, Offset(w * 0.22f, h * 0.34f), Offset(w * 0.78f, h * 0.34f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                drawLine(Color(0xFFA7F3D0), Offset(w * 0.22f, h * 0.50f), Offset(w * 0.72f, h * 0.50f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                drawLine(Color(0xFFFDE68A).copy(alpha = 0.75f + 0.25f * pulse), Offset(w * 0.22f, h * 0.66f), Offset(w * 0.64f, h * 0.66f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            }
        }
    }
}
