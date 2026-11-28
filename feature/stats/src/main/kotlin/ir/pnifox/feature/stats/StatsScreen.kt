package ir.pnifox.feature.stats

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.pnifox.core.model.AppLanguage
import ir.pnifox.core.model.CountryFlagHelper
import ir.pnifox.core.model.TrafficChartPoint
import ir.pnifox.core.model.TrafficTimeframe
import ir.pnifox.core.ui.LocalAppLanguage
import ir.pnifox.core.ui.PnifoxCard
import ir.pnifox.core.ui.PnifoxSectionLabel
import ir.pnifox.core.ui.ResponsiveScreenContainer
import ir.pnifox.core.ui.formatBytes
import ir.pnifox.core.ui.formatSpeedBps
import ir.pnifox.core.ui.responsiveListPadding
import ir.pnifox.core.ui.tr
import ir.pnifox.core.vpn.SpeedTestMode
import ir.pnifox.core.vpn.SpeedTestPhase
import ir.pnifox.core.vpn.SpeedTestSnapshot
import java.util.Locale
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin

@Composable
fun StatsRoute(
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isFa = LocalAppLanguage.current == AppLanguage.PERSIAN
    var confirmReset by remember { mutableStateOf(false) }

    val (selectedRx, selectedTx) = when (state.timeframe) {
        TrafficTimeframe.SESSION -> state.summary.sessionRxBytes to state.summary.sessionTxBytes
        TrafficTimeframe.DAILY -> state.summary.todayRxBytes to state.summary.todayTxBytes
        TrafficTimeframe.WEEKLY -> state.summary.weekRxBytes to state.summary.weekTxBytes
        TrafficTimeframe.MONTHLY -> state.summary.monthRxBytes to state.summary.monthTxBytes
    }

    ResponsiveScreenContainer { metrics ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = responsiveListPadding(metrics),
            verticalArrangement = Arrangement.spacedBy(metrics.sectionSpacing),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tr("Speed Test & Traffic", "تست سرعت و آمار مصرف"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    OutlinedButton(onClick = { confirmReset = true }) { Text(tr("Reset", "بازنشانی")) }
                }
            }

            // Professional Speedtest.net-style Real Speed Test Card
            item {
                ProSpeedTestCard(
                    snap = state.speedTest,
                    isFa = isFa,
                    onSelectMode = viewModel::selectSpeedTestMode,
                    onToggleRun = viewModel::startOrStopSpeedTest,
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TrafficTimeframe.entries) { tf ->
                        FilterChip(
                            selected = state.timeframe == tf,
                            onClick = { viewModel.selectTimeframe(tf) },
                            label = { Text(if (isFa) tf.labelFa else tf.labelEn) },
                        )
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val tfLabel = if (isFa) state.timeframe.labelFa else state.timeframe.labelEn
                    PnifoxCard(modifier = Modifier.weight(1f), contentPadding = metrics.cardPadding) {
                        Text(tr("Download ($tfLabel)", "دانلود ($tfLabel)"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(6.dp))
                        Text(formatBytes(selectedRx), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                        Text("Rate: ${formatSpeedBps(state.summary.rxSpeedBps)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    PnifoxCard(modifier = Modifier.weight(1f), contentPadding = metrics.cardPadding) {
                        Text(tr("Upload ($tfLabel)", "آپلود ($tfLabel)"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(6.dp))
                        Text(formatBytes(selectedTx), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFFF97316))
                        Text("Rate: ${formatSpeedBps(state.summary.txSpeedBps)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                PnifoxCard(contentPadding = metrics.cardPadding) {
                    PnifoxSectionLabel(title = tr("7-Day Usage History", "نمودار مصرف ۷ روز گذشته"))
                    Spacer(Modifier.height(12.dp))
                    TrafficSevenDayChart(points = state.summary.chartPoints)
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(tr("Reset all traffic statistics?", "پاک‌کردن تمام آمار مصرف؟")) },
            text = { Text(tr("Session, daily, weekly, and monthly counters will be cleared.", "سوابق نشست فعلی، روزانه، هفتگی و ماهانه صفر می‌شوند.")) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { viewModel.resetAllStats(); confirmReset = false },
                ) { Text(tr("Reset", "بازنشانی")) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text(tr("Cancel", "انصراف")) }
            },
        )
    }
}

@Composable
private fun ProSpeedTestCard(
    snap: SpeedTestSnapshot,
    isFa: Boolean,
    onSelectMode: (SpeedTestMode) -> Unit,
    onToggleRun: () -> Unit,
) {
    val normSpeed = if (snap.liveMbps <= 0.0) 0f else (ln(1.0 + snap.liveMbps) / ln(151.0)).toFloat().coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(targetValue = normSpeed, animationSpec = tween(220), label = "speed_gauge")

    PnifoxCard(contentPadding = 16.dp) {
        PnifoxSectionLabel(
            title = tr("Pro Speed Test (Cloudflare Edge)", "تست سرعت حرفه‌ای (واقعی)"),
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SpeedTestMode.entries) { m ->
                FilterChip(
                    selected = snap.mode == m,
                    onClick = { onSelectMode(m) },
                    enabled = !snap.isRunning,
                    label = { Text(if (isFa) m.labelFa else m.labelEn, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                )
            }
        }
        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier.fillMaxWidth().height(190.dp),
            contentAlignment = Alignment.Center,
        ) {
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            val primaryColor = if (snap.phase == SpeedTestPhase.UPLOAD) Color(0xFFF97316) else Color(0xFF10B981)
            val secondaryColor = Color(0xFF38BDF8)
            Canvas(modifier = Modifier.size(190.dp)) {
                val strokeW = 16.dp.toPx()
                val arcSize = Size(size.width - strokeW, size.height - strokeW)
                val topLeft = Offset(strokeW / 2f, strokeW / 2f)
                drawArc(
                    color = trackColor,
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round),
                )
                if (animatedSweep > 0.005f) {
                    drawArc(
                        brush = Brush.sweepGradient(listOf(secondaryColor, primaryColor, Color(0xFFF59E0B))),
                        startAngle = 140f,
                        sweepAngle = 260f * animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                }
                val angleRad = Math.toRadians((140.0 + 260.0 * animatedSweep))
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = (size.minDimension / 2f) - strokeW * 1.4f
                drawLine(
                    color = primaryColor,
                    start = Offset(cx, cy),
                    end = Offset(cx + (cos(angleRad) * r).toFloat(), cy + (sin(angleRad) * r).toFloat()),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(color = primaryColor, radius = 6.dp.toPx(), center = Offset(cx, cy))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 42.dp)) {
                Text(
                    text = String.format(Locale.US, "%.1f", snap.liveMbps),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Mbps",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isFa) snap.phase.labelFa else snap.phase.labelEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (snap.isRunning) {
            LinearProgressIndicator(
                progress = { snap.progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(5.dp),
            )
            Spacer(Modifier.height(10.dp))
        }

        Button(
            onClick = onToggleRun,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (snap.isRunning) tr("Stop Test", "توقف تست") else tr("🚀 Start Real Speed Test", "🚀 شروع تست سرعت واقعی"),
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SpeedStatBox(
                label = tr("Download", "دانلود"),
                value = snap.downloadMbps?.let { String.format(Locale.US, "%.1f Mbps", it) } ?: "—",
                accent = Color(0xFF10B981),
                modifier = Modifier.weight(1f),
            )
            SpeedStatBox(
                label = tr("Upload", "آپلود"),
                value = snap.uploadMbps?.let { String.format(Locale.US, "%.1f Mbps", it) } ?: "—",
                accent = Color(0xFFF97316),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SpeedStatBox(
                label = tr("Latency", "پینگ"),
                value = snap.pingMs?.let { "$it ms" } ?: "—",
                accent = Color(0xFF38BDF8),
                modifier = Modifier.weight(1f),
            )
            SpeedStatBox(
                label = tr("Jitter", "جیتر"),
                value = snap.jitterMs?.let { "$it ms" } ?: "—",
                accent = Color(0xFFA855F7),
                modifier = Modifier.weight(1f),
            )
            SpeedStatBox(
                label = tr("Loss", "پکت‌لاس"),
                value = "${snap.packetLossPct}%",
                accent = if (snap.packetLossPct > 0) Color(0xFFEF4444) else Color(0xFF10B981),
                modifier = Modifier.weight(1f),
            )
        }

        if (snap.exitIp.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            val routeTag = if (snap.routedViaTunnel) tr("via VPN Tunnel", "از داخل تونل VPN") else tr("Direct ISP", "اینترنت مستقیم")
            Text(
                text = "${CountryFlagHelper.formatExitIpWithFlag(snap.exitIp, snap.exitLocation)} • $routeTag",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!snap.errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = snap.errorMessage.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun SpeedStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TrafficSevenDayChart(points: List<TrafficChartPoint>) {
    val maxBytes = points.maxOfOrNull { (it.rxBytes + it.txBytes).coerceAtLeast(1L) } ?: 1L
    val rxColor = Color(0xFF10B981)
    val txColor = Color(0xFFF97316)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.fillMaxWidth().height(140.dp).padding(horizontal = 4.dp)) {
            if (points.isEmpty()) return@Canvas
            val slotWidth = size.width / points.size
            val barWidth = (slotWidth * 0.44f).coerceAtLeast(10f)

            points.forEachIndexed { idx, pt ->
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                drawRoundRect(color = trackColor, topLeft = Offset(left, 0f), size = Size(barWidth, size.height), cornerRadius = CornerRadius(8f, 8f))
                val rxH = (pt.rxBytes.toFloat() / maxBytes.toFloat()).coerceIn(0f, 1f) * size.height
                val txH = (pt.txBytes.toFloat() / maxBytes.toFloat()).coerceIn(0f, 1f) * size.height
                if (rxH > 1f) drawRoundRect(color = rxColor, topLeft = Offset(left, size.height - rxH), size = Size(barWidth, rxH), cornerRadius = CornerRadius(8f, 8f))
                if (txH > 1f) drawRoundRect(color = txColor, topLeft = Offset(left, (size.height - rxH - txH).coerceAtLeast(0f)), size = Size(barWidth, txH.coerceAtMost(size.height)), cornerRadius = CornerRadius(8f, 8f))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            points.forEach { pt ->
                Text(text = pt.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}
