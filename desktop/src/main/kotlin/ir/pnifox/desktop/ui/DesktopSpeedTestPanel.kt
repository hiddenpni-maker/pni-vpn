package ir.pnifox.desktop.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.pnifox.core.model.AppLanguage
import ir.pnifox.core.model.CountryFlagHelper
import ir.pnifox.core.vpn.SpeedTestMode
import ir.pnifox.core.vpn.SpeedTestServer
import ir.pnifox.core.vpn.SpeedTestPhase
import ir.pnifox.core.vpn.SpeedTestSnapshot
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin

private val DeskSpeedBg = Color(0xFF141526)
private val DeskSpeedCard = Color(0xFF1C1E36)
private val DeskCyan = Color(0xFF00E5FF)
private val DeskBlue = Color(0xFF2563EB)
private val DeskPurple = Color(0xFFC084FC)
private val DeskPink = Color(0xFFEC4899)
private val DeskAmber = Color(0xFFFBBF24)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopSpeedTestCard(
    snap: SpeedTestSnapshot,
    onSelectMode: (SpeedTestMode) -> Unit,
    onSelectServer: (SpeedTestServer) -> Unit = {},
    onToggleRun: () -> Unit,
) {
    val isFa = LocalDesktopLanguage.current == AppLanguage.PERSIAN
    val isIdle = !snap.isRunning && snap.phase == SpeedTestPhase.IDLE && snap.downloadMbps == null && snap.pingMs == null
    val isUpload = snap.phase == SpeedTestPhase.UPLOAD
    val normSpeed = if (snap.liveMbps <= 0.0) 0f else (ln(1.0 + snap.liveMbps) / ln(251.0)).toFloat().coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(targetValue = normSpeed, animationSpec = tween(180))

    val pulseTransition = rememberInfiniteTransition()
    val pulsePhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1800, easing = LinearEasing), repeatMode = RepeatMode.Restart),
    )
    val glowAlpha = 0.35f + 0.45f * (0.5f + 0.5f * sin(pulsePhase * 2.0 * PI).toFloat())

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DeskSpeedBg,
        border = BorderStroke(1.dp, Color(0xFF2A2D4D)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SPEEDTEST", color = Color.White, fontWeight = FontWeight.Black, letterSpacing = 2.sp, style = MaterialTheme.typography.titleMedium)
                    DesktopInfoPopupButton(
                        title = dtr("Speed Test Guide", "راهنمای تست سرعت واقعی"),
                        body = dtr(
                            "• International (Cloudflare): Measures real speed to Cloudflare global edge — ideal for testing VPN speed.\n• Iran Domestic (Tehran): Auto-picks fastest live Tehran datacenter (IranServer / ArvanCloud / Shatel). If 'Bypass Iran' is enabled, Tehran traffic goes direct without VPN.\n\n• Idle Ping: Clean minimum RTT before load.\n• Loaded Ping (↓ / ↑): Latency under full download/upload load (shows bufferbloat).\n• Jitter & Loss: Stability for online gaming and calls.\n• Modes: Multi (4 streams, standard), Single (1 stream), Stress (6 streams), Gaming (Ping/Jitter/Loss only).",
                            "• سرور بین‌الملل (Cloudflare): سرعت واقعی تا شبکه جهانی کلودفلر را می‌سنجد — مناسب بررسی سرعت واقعی VPN.\n• سرور داخل ایران (تهران): سریع‌ترین دیتاسنتر تهران (ایران‌سرور / آروان‌کلود / شاتل) را خودکار انتخاب می‌کند. اگر گزینه «عبور مستقیم سایت‌های ایرانی» روشن باشد، تست داخل ایران مستقیم از اینترنت خودتان انجام می‌شود.\n\n• پینگ پایه (Idle Ping): کمترین تأخیر تمیز قبل از فشار روی خط.\n• پینگ زیر بار (دانلود/آپلود): میزان افزایش پینگ هنگام دانلود یا آپلود سنگین (بافربلوت).\n• جیتر و پکت‌لاس: معیار پایداری برای بازی آنلاین و تماس صوتی/تصویری.\n• حالت‌ها: ۴ استریم (استاندارد)، تک‌کانکشن، ۶ استریم (سنگین) و گیمینگ (فقط پینگ، جیتر و پکت‌لاس).",
                        ),
                    )
                }
                Text(
                    text = if (snap.routedViaTunnel) dtr("VPN TUNNEL", "از داخل VPN") else dtr("DIRECT ISP", "اینترنت مستقیم"),
                    color = if (snap.routedViaTunnel) DeskCyan else Color(0xFF94A3B8),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Surface(shape = RoundedCornerShape(12.dp), color = DeskSpeedCard, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    DeskOoklaMetric(dtr("PING ms", "پینگ ms"), snap.pingMs?.toString() ?: "—", DeskAmber, snap.phase == SpeedTestPhase.PING, Modifier.weight(1f))
                    DeskOoklaMetric(dtr("↓ DOWNLOAD Mbps", "↓ دانلود Mbps"), snap.downloadMbps?.let { String.format(Locale.US, "%.1f", it) } ?: "—", DeskCyan, snap.phase == SpeedTestPhase.DOWNLOAD, Modifier.weight(1f))
                    DeskOoklaMetric(dtr("↑ UPLOAD Mbps", "↑ آپلود Mbps"), snap.uploadMbps?.let { String.format(Locale.US, "%.1f", it) } ?: "—", DeskPurple, snap.phase == SpeedTestPhase.UPLOAD, Modifier.weight(1f))
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                if (isIdle) {
                    Box(
                        modifier = Modifier.size(180.dp).clip(CircleShape).clickable { onToggleRun() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f
                            drawCircle(brush = Brush.radialGradient(listOf(DeskCyan.copy(alpha = glowAlpha * 0.35f), Color.Transparent)), radius = r)
                            drawCircle(brush = Brush.sweepGradient(listOf(DeskCyan, DeskBlue, DeskPurple, DeskCyan)), radius = r * 0.84f, style = Stroke(4.dp.toPx()))
                            drawCircle(color = DeskSpeedCard, radius = r * 0.78f)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("GO", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                            Text(dtr("CLICK TO START", "شروع تست"), color = DeskCyan, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    val activeBrush = if (isUpload) Brush.sweepGradient(listOf(DeskPurple, DeskPink, DeskPurple)) else Brush.sweepGradient(listOf(DeskBlue, DeskCyan, DeskCyan))
                    val needleColor = if (isUpload) DeskPurple else DeskCyan
                    Box(modifier = Modifier.size(216.dp).clickable { onToggleRun() }, contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 13.dp.toPx()
                            val pad = strokeW + 7.dp.toPx()
                            val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                            val topLeft = Offset(pad, pad)
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val outerR = size.minDimension / 2f - 4.dp.toPx()
                            for (t in 0..24) {
                                val rad = Math.toRadians(140.0 + (260.0 * t / 24.0))
                                val isMajor = t % 4 == 0
                                val innerTick = outerR - (if (isMajor) 9.dp.toPx() else 4.dp.toPx())
                                drawLine(
                                    color = if (isMajor) Color(0xFF64748B) else Color(0xFF334155),
                                    start = Offset(cx + (cos(rad) * innerTick).toFloat(), cy + (sin(rad) * innerTick).toFloat()),
                                    end = Offset(cx + (cos(rad) * outerR).toFloat(), cy + (sin(rad) * outerR).toFloat()),
                                    strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                            drawArc(Color(0xFF262947), 140f, 260f, false, topLeft, arcSize, style = Stroke(strokeW, cap = StrokeCap.Round))
                            if (animatedSweep > 0.005f) {
                                drawArc(activeBrush, 140f, 260f * animatedSweep, false, topLeft, arcSize, style = Stroke(strokeW, cap = StrokeCap.Round))
                            }
                            val angleRad = Math.toRadians(140.0 + 260.0 * animatedSweep)
                            val needleLen = (arcSize.minDimension / 2f) - 8.dp.toPx()
                            drawLine(needleColor, Offset(cx, cy), Offset(cx + (cos(angleRad) * needleLen).toFloat(), cy + (sin(angleRad) * needleLen).toFloat()), 3.5.dp.toPx(), StrokeCap.Round)
                            drawCircle(needleColor, 5.dp.toPx(), Offset(cx, cy))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 64.dp)) {
                            Text(String.format(Locale.US, "%.1f", snap.liveMbps), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                            Text("Mbps", color = needleColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (isFa) snap.phase.labelFa else snap.phase.labelEn, color = DeskCyan, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    val samples = if (isUpload && snap.uploadSamples.size >= 2) snap.uploadSamples else snap.downloadSamples
                    if (samples.size >= 2) {
                        Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                            val maxVal = (samples.maxOrNull() ?: 1f).coerceAtLeast(1f)
                            val stepX = size.width / (samples.size - 1).coerceAtLeast(1)
                            val col = if (isUpload) DeskPurple else DeskCyan
                            val lp = Path()
                            val fp = Path()
                            samples.forEachIndexed { idx, v ->
                                val x = idx * stepX
                                val y = size.height - ((v / maxVal).coerceIn(0f, 1f) * (size.height * 0.85f)) - size.height * 0.08f
                                if (idx == 0) { lp.moveTo(x, y); fp.moveTo(x, size.height); fp.lineTo(x, y) }
                                else { lp.lineTo(x, y); fp.lineTo(x, y) }
                            }
                            fp.lineTo(size.width, size.height); fp.close()
                            drawPath(fp, Brush.verticalGradient(listOf(col.copy(alpha = 0.30f), Color.Transparent)))
                            drawPath(lp, col, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpeedTestServer.entries.forEach { srv ->
                            val selected = snap.server == srv
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) DeskCyan.copy(alpha = 0.16f) else DeskSpeedCard,
                                border = BorderStroke(1.dp, if (selected) DeskCyan else Color(0xFF2E3256)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !snap.isRunning) { onSelectServer(srv) },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    if (srv == SpeedTestServer.IRAN_DOMESTIC) {
                                        DesktopCountryFlag(locationOrCode = "IR", width = 16.dp, height = 11.dp)
                                    } else {
                                        Text("🌍", fontSize = 12.sp)
                                    }
                                    Text(
                                        text = if (isFa) srv.labelFa else srv.labelEn,
                                        color = if (selected) DeskCyan else Color(0xFFCBD5E1),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SpeedTestMode.entries.forEach { m ->
                            FilterChip(
                                selected = snap.mode == m,
                                onClick = { onSelectMode(m) },
                                enabled = !snap.isRunning,
                                label = { Text(if (isFa) m.labelFa else m.labelEn, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!isIdle) {
                            OutlinedButton(
                                onClick = onToggleRun,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, if (snap.isRunning) Color(0xFFEF4444) else DeskCyan),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = if (snap.isRunning) dtr("STOP", "توقف") else dtr("TEST AGAIN", "تست مجدد"),
                                    color = if (snap.isRunning) Color(0xFFEF4444) else DeskCyan,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                        Text(
                            text = "Jitter: ${snap.jitterMs?.let { "${it}ms" } ?: "—"} • Loss: ${snap.packetLossPct}% • ↓Load: ${snap.downloadLoadedPingMs?.let { "${it}ms" } ?: "—"} • ↑Load: ${snap.uploadLoadedPingMs?.let { "${it}ms" } ?: "—"}",
                            color = Color(0xFF94A3B8),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (snap.exitLocation.isNotBlank()) {
                            DesktopCountryFlag(locationOrCode = snap.exitLocation, width = 18.dp, height = 12.dp)
                        }
                        Text(
                            text = buildString {
                                val srvLabel = snap.activeServerLabel.ifBlank {
                                    if (isFa) snap.server.labelFa else snap.server.labelEn
                                }
                                append(srvLabel)
                                if (snap.exitIp.isNotBlank()) {
                                    append("  •  ")
                                    append(CountryFlagHelper.formatExitIpPlain(snap.exitIp, snap.exitLocation))
                                }
                            },
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (!snap.errorMessage.isNullOrBlank()) {
                        Text(snap.errorMessage.orEmpty(), style = MaterialTheme.typography.labelSmall, color = Color(0xFFF87171))
                    }
                }
            }
        }
    }
}

@Composable
private fun DeskOoklaMetric(label: String, value: String, accent: Color, active: Boolean, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = if (active) accent else Color(0xFF94A3B8), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(value, color = if (value == "—") Color(0xFF64748B) else Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
