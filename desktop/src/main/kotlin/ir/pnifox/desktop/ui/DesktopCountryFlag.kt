package ir.pnifox.desktop.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.pnifox.core.model.CountryFlagHelper

/**
 * Crisp vector country flag rendered with Compose Canvas for Windows 10/11,
 * where Segoe UI Emoji intentionally displays raw letters (`CA`, `US`, `IR`)
 * instead of colorful Unicode flag emojis.
 */
@Composable
fun DesktopCountryFlag(
    locationOrCode: String,
    width: Dp = 20.dp,
    height: Dp = 14.dp,
    modifier: Modifier = Modifier,
) {
    val code = CountryFlagHelper.extractCountryCode(locationOrCode)
    val shape = RoundedCornerShape(3.dp)
    val knownCodes = setOf(
        "CA", "US", "IR", "DE", "NL", "FR", "GB", "UK", "JP", "IT", "PL", "UA",
        "TR", "CH", "SE", "FI", "AE", "RU", "SG", "ES", "AU", "IN",
    )
    if (code == null || code !in knownCodes) {
        Box(
            modifier = modifier
                .size(width = width, height = height)
                .clip(shape)
                .background(Color(0xFF334155)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = code ?: "🌐",
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        return
    }

    Canvas(modifier = modifier.size(width = width, height = height).clip(shape)) {
        val w = size.width
        val h = size.height
        when (code) {
            "CA" -> {
                // Red | White | Red + red maple emblem
                drawRect(Color(0xFFD80621), Offset(0f, 0f), Size(w * 0.25f, h))
                drawRect(Color.White, Offset(w * 0.25f, 0f), Size(w * 0.50f, h))
                drawRect(Color(0xFFD80621), Offset(w * 0.75f, 0f), Size(w * 0.25f, h))
                val cx = w / 2f
                val cy = h / 2f
                val leaf = Path().apply {
                    moveTo(cx, cy - h * 0.34f)
                    lineTo(cx + w * 0.06f, cy - h * 0.12f)
                    lineTo(cx + w * 0.14f, cy - h * 0.16f)
                    lineTo(cx + w * 0.10f, cy + h * 0.04f)
                    lineTo(cx + w * 0.14f, cy + h * 0.12f)
                    lineTo(cx + w * 0.03f, cy + h * 0.12f)
                    lineTo(cx + w * 0.02f, cy + h * 0.30f)
                    lineTo(cx - w * 0.02f, cy + h * 0.30f)
                    lineTo(cx - w * 0.03f, cy + h * 0.12f)
                    lineTo(cx - w * 0.14f, cy + h * 0.12f)
                    lineTo(cx - w * 0.10f, cy + h * 0.04f)
                    lineTo(cx - w * 0.14f, cy - h * 0.16f)
                    lineTo(cx - w * 0.06f, cy - h * 0.12f)
                    close()
                }
                drawPath(leaf, Color(0xFFD80621))
            }
            "IR" -> {
                drawRect(Color(0xFF239F40), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFFDA0000), Offset(0f, h * 2f / 3f), Size(w, h / 3f))
                drawCircle(Color(0xFFDA0000), radius = h * 0.11f, center = Offset(w / 2f, h / 2f))
            }
            "US" -> {
                drawRect(Color.White, Offset.Zero, size)
                val stripeH = h / 7f
                for (i in 0 until 7 step 2) {
                    drawRect(Color(0xFFB22234), Offset(0f, i * stripeH), Size(w, stripeH))
                }
                drawRect(Color(0xFF3C3B6E), Offset.Zero, Size(w * 0.44f, h * 0.56f))
            }
            "DE" -> {
                drawRect(Color(0xFF111111), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color(0xFFDD0000), Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFFFFCE00), Offset(0f, h * 2f / 3f), Size(w, h / 3f))
            }
            "NL" -> {
                drawRect(Color(0xFFAE1C28), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFF21468B), Offset(0f, h * 2f / 3f), Size(w, h / 3f))
            }
            "FR" -> {
                drawRect(Color(0xFF0055A4), Offset(0f, 0f), Size(w / 3f, h))
                drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFEF4135), Offset(w * 2f / 3f, 0f), Size(w / 3f, h))
            }
            "IT" -> {
                drawRect(Color(0xFF009246), Offset(0f, 0f), Size(w / 3f, h))
                drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFCE2B37), Offset(w * 2f / 3f, 0f), Size(w / 3f, h))
            }
            "GB", "UK" -> {
                drawRect(Color(0xFF012169), Offset.Zero, size)
                drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.22f)
                drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.22f)
                drawRect(Color.White, Offset(w * 0.38f, 0f), Size(w * 0.24f, h))
                drawRect(Color.White, Offset(0f, h * 0.34f), Size(w, h * 0.32f))
                drawRect(Color(0xFFC8102E), Offset(w * 0.43f, 0f), Size(w * 0.14f, h))
                drawRect(Color(0xFFC8102E), Offset(0f, h * 0.41f), Size(w, h * 0.18f))
            }
            "JP" -> {
                drawRect(Color.White, Offset.Zero, size)
                drawCircle(Color(0xFFBC002D), radius = h * 0.28f, center = Offset(w / 2f, h / 2f))
            }
            "PL" -> {
                drawRect(Color.White, Offset(0f, 0f), Size(w, h / 2f))
                drawRect(Color(0xFFDC143C), Offset(0f, h / 2f), Size(w, h / 2f))
            }
            "UA" -> {
                drawRect(Color(0xFF0057B7), Offset(0f, 0f), Size(w, h / 2f))
                drawRect(Color(0xFFFFD700), Offset(0f, h / 2f), Size(w, h / 2f))
            }
            "TR" -> {
                drawRect(Color(0xFFE30A17), Offset.Zero, size)
                drawCircle(Color.White, radius = h * 0.25f, center = Offset(w * 0.42f, h / 2f))
                drawCircle(Color(0xFFE30A17), radius = h * 0.20f, center = Offset(w * 0.47f, h / 2f))
                drawCircle(Color.White, radius = h * 0.09f, center = Offset(w * 0.63f, h / 2f))
            }
            "CH" -> {
                drawRect(Color(0xFFFF0000), Offset.Zero, size)
                drawRect(Color.White, Offset(w * 0.42f, h * 0.20f), Size(w * 0.16f, h * 0.60f))
                drawRect(Color.White, Offset(w * 0.28f, h * 0.39f), Size(w * 0.44f, h * 0.22f))
            }
            "SE" -> {
                drawRect(Color(0xFF006AA7), Offset.Zero, size)
                drawRect(Color(0xFFFECC00), Offset(w * 0.30f, 0f), Size(w * 0.16f, h))
                drawRect(Color(0xFFFECC00), Offset(0f, h * 0.40f), Size(w, h * 0.20f))
            }
            "FI" -> {
                drawRect(Color.White, Offset.Zero, size)
                drawRect(Color(0xFF003580), Offset(w * 0.30f, 0f), Size(w * 0.18f, h))
                drawRect(Color(0xFF003580), Offset(0f, h * 0.38f), Size(w, h * 0.24f))
            }
            "AE" -> {
                drawRect(Color(0xFF00732F), Offset(w * 0.25f, 0f), Size(w * 0.75f, h / 3f))
                drawRect(Color.White, Offset(w * 0.25f, h / 3f), Size(w * 0.75f, h / 3f))
                drawRect(Color(0xFF111111), Offset(w * 0.25f, h * 2f / 3f), Size(w * 0.75f, h / 3f))
                drawRect(Color(0xFFFF0000), Offset.Zero, Size(w * 0.25f, h))
            }
            "RU" -> {
                drawRect(Color.White, Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color(0xFF0039A6), Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFFD52B1E), Offset(0f, h * 2f / 3f), Size(w, h / 3f))
            }
            "SG" -> {
                drawRect(Color(0xFFEF3340), Offset(0f, 0f), Size(w, h / 2f))
                drawRect(Color.White, Offset(0f, h / 2f), Size(w, h / 2f))
                drawCircle(Color.White, radius = h * 0.16f, center = Offset(w * 0.24f, h * 0.25f))
                drawCircle(Color(0xFFEF3340), radius = h * 0.13f, center = Offset(w * 0.28f, h * 0.25f))
            }
            "ES" -> {
                drawRect(Color(0xFFAA151B), Offset(0f, 0f), Size(w, h * 0.25f))
                drawRect(Color(0xFFF1BF00), Offset(0f, h * 0.25f), Size(w, h * 0.50f))
                drawRect(Color(0xFFAA151B), Offset(0f, h * 0.75f), Size(w, h * 0.25f))
            }
            "AU" -> {
                drawRect(Color(0xFF00008B), Offset.Zero, size)
                drawRect(Color.White, Offset(w * 0.16f, 0f), Size(w * 0.08f, h * 0.45f))
                drawRect(Color.White, Offset(0f, h * 0.18f), Size(w * 0.40f, h * 0.10f))
                drawCircle(Color.White, radius = h * 0.08f, center = Offset(w * 0.72f, h * 0.65f))
            }
            "IN" -> {
                drawRect(Color(0xFFFF9933), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFF138808), Offset(0f, h * 2f / 3f), Size(w, h / 3f))
                drawCircle(Color(0xFF000080), radius = h * 0.11f, center = Offset(w / 2f, h / 2f))
            }
        }
    }
}
