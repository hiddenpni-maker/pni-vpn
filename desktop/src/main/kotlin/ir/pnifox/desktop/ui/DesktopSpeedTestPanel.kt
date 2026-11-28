package ir.pnifox.desktop.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.pnifox.core.model.AppLanguage
import ir.pnifox.core.model.CountryFlagHelper
import ir.pnifox.core.vpn.SpeedTestMode
import ir.pnifox.core.vpn.SpeedTestPhase
import ir.pnifox.core.vpn.SpeedTestSnapshot
import java.util.Locale
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopSpeedTestCard(
    snap: SpeedTestSnapshot,
    onSelectMode: (SpeedTestMode) -> Unit,
    onToggleRun: () -> Unit,
) {
    val isFa = LocalDesktopLanguage.current == AppLanguage.PERSIAN
    val normSpeed = if (snap.liveMbps <= 0.0) 0f else (ln(1.0 + snap.liveMbps) / ln(151.0)).toFloat().coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(targetValue = normSpeed, animationSpec = tween(220))

    DesktopCard {
        Text(
            text = dtr("Pro Speed Test (Cloudflare Edge — Real Measurement)", "تست سرعت حرفه‌ای (اندازه‌گیری واقعی)"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SpeedTestMode.entries.forEach { m ->
                FilterChip(
                    selected = snap.mode == m,
                    onClick = { onSelectMode(m) },
                    enabled = !snap.isRunning,
                    label = { Text(if (isFa) m.labelFa else m.labelEn, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(180.dp), contentAlignment = Alignment.Center) {
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                val primaryColor = if (snap.phase == SpeedTestPhase.UPLOAD) Color(0xFFF97316) else Color(0xFF10B981)
                val secondaryColor = Color(0xFF38BDF8)
                Canvas(modifier = Modifier.size(180.dp)) {
                    val strokeW = 14.dp.toPx()
                    val arcSize = Size(size.width - strokeW, size.height - strokeW)
                    val topLeft = Offset(strokeW / 2f, strokeW / 2f)
                    drawArc(trackColor, 140f, 260f, false, topLeft, arcSize, style = Stroke(strokeW, cap = StrokeCap.Round))
                    if (animatedSweep > 0.005f) {
                        drawArc(
                            brush = Brush.sweepGradient(listOf(secondaryColor, primaryColor, Color(0xFFF59E0B))),
                            startAngle = 140f,
                            sweepAngle = 260f * animatedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(strokeW, cap = StrokeCap.Round),
                        )
                    }
                    val angleRad = Math.toRadians(140.0 + 260.0 * animatedSweep)
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = (size.minDimension / 2f) - strokeW * 1.4f
                    drawLine(primaryColor, Offset(cx, cy), Offset(cx + (cos(angleRad) * r).toFloat(), cy + (sin(angleRad) * r).toFloat()), 4.dp.toPx(), StrokeCap.Round)
                    drawCircle(primaryColor, 5.dp.toPx(), Offset(cx, cy))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 36.dp)) {
                    Text(String.format(Locale.US, "%.1f", snap.liveMbps), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Text("Mbps", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isFa) snap.phase.labelFa else snap.phase.labelEn,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                if (snap.isRunning) {
                    LinearProgressIndicator(progress = { snap.progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(5.dp))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DesktopSpeedBox(dtr("Download", "دانلود"), snap.downloadMbps?.let { String.format(Locale.US, "%.1f Mbps", it) } ?: "—", Color(0xFF10B981), Modifier.weight(1f))
                    DesktopSpeedBox(dtr("Upload", "آپلود"), snap.uploadMbps?.let { String.format(Locale.US, "%.1f Mbps", it) } ?: "—", Color(0xFFF97316), Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DesktopSpeedBox(dtr("Latency", "پینگ"), snap.pingMs?.let { "$it ms" } ?: "—", Color(0xFF38BDF8), Modifier.weight(1f))
                    DesktopSpeedBox(dtr("Jitter", "جیتر"), snap.jitterMs?.let { "$it ms" } ?: "—", Color(0xFFA855F7), Modifier.weight(1f))
                    DesktopSpeedBox(dtr("Loss", "پکت‌لاس"), "${snap.packetLossPct}%", if (snap.packetLossPct > 0) Color(0xFFEF4444) else Color(0xFF10B981), Modifier.weight(1f))
                }
                Button(onClick = onToggleRun, shape = RoundedCornerShape(10.dp)) {
                    Text(if (snap.isRunning) dtr("Stop Test", "توقف تست") else dtr("🚀 Start Real Speed Test", "🚀 شروع تست سرعت واقعی"), fontWeight = FontWeight.Bold)
                }
                if (snap.exitIp.isNotBlank()) {
                    val routeTag = if (snap.routedViaTunnel) dtr("via VPN Tunnel", "از داخل تونل VPN") else dtr("Direct ISP", "اینترنت مستقیم")
                    Text(
                        text = "${CountryFlagHelper.formatExitIpWithFlag(snap.exitIp, snap.exitLocation)} • $routeTag",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (!snap.errorMessage.isNullOrBlank()) {
                    Text(snap.errorMessage.orEmpty(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun DesktopSpeedBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f), modifier = modifier) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
