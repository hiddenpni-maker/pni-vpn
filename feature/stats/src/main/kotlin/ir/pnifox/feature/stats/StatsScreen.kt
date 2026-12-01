package ir.pnifox.feature.stats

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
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
import ir.pnifox.core.vpn.SpeedTestServer
import ir.pnifox.core.vpn.SpeedTestPhase
import ir.pnifox.core.vpn.SpeedTestSnapshot
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin

private val SpeedStageBg = Color(0xFF141A24)
private val SpeedCardBg = Color(0xFF1C2331)
private val SpeedCyan = Color(0xFF32D5EE)
private val SpeedBlue = Color(0xFF278CFF)
private val SpeedPurple = Color(0xFFA78BFA)
private val SpeedPink = Color(0xFF38BDF8)
private val SpeedAmber = Color(0xFFF4B65B)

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
                        text = tr("SPEEDTEST & Traffic", "تست سرعت و آمار مصرف"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    OutlinedButton(onClick = { confirmReset = true }) { Text(tr("Reset", "بازنشانی")) }
                }
            }

            item {
                OoklaStyleSpeedTestCard(
                    snap = state.speedTest,
                    isFa = isFa,
                    onSelectMode = viewModel::selectSpeedTestMode,
                    onSelectServer = viewModel::selectSpeedTestServer,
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
                        Text(formatBytes(selectedRx), style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold, color = Color(0xFF35C98A))
                        Text("Rate: ${formatSpeedBps(state.summary.rxSpeedBps)}", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    PnifoxCard(modifier = Modifier.weight(1f), contentPadding = metrics.cardPadding) {
                        Text(tr("Upload ($tfLabel)", "آپلود ($tfLabel)"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(6.dp))
                        Text(formatBytes(selectedTx), style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold, color = Color(0xFF32D5EE))
                        Text("Rate: ${formatSpeedBps(state.summary.txSpeedBps)}", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurfaceVariant)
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
private fun OoklaStyleSpeedTestCard(
    snap: SpeedTestSnapshot,
    isFa: Boolean,
    onSelectMode: (SpeedTestMode) -> Unit,
    onSelectServer: (SpeedTestServer) -> Unit,
    onToggleRun: () -> Unit,
) {
    val isIdle = !snap.isRunning && snap.phase == SpeedTestPhase.IDLE && snap.downloadMbps == null && snap.pingMs == null
    val isUpload = snap.phase == SpeedTestPhase.UPLOAD
    val normSpeed = if (snap.liveMbps <= 0.0) 0f else (ln(1.0 + snap.liveMbps) / ln(251.0)).toFloat().coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(targetValue = normSpeed, animationSpec = tween(180), label = "ookla_gauge")

    val pulseTransition = rememberInfiniteTransition(label = "go_pulse")
    val pulsePhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1800, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "go_phase",
    )
    val glowAlpha = 0.35f + 0.45f * (0.5f + 0.5f * sin(pulsePhase * 2.0 * PI).toFloat())

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SpeedStageBg,
        border = BorderStroke(1.dp, Color(0xFF2A2D4D)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            var showSpeedGuide by remember { mutableStateOf(false) }
            if (showSpeedGuide) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { showSpeedGuide = false },
                    title = { Text(tr("Speed Test Guide", "راهنمای تست سرعت واقعی")) },
                    text = {
                        Text(
                            text = tr(
                                "• International (Cloudflare): Measures real speed to Cloudflare global edge — ideal for testing VPN speed.\n• Iran Domestic (Tehran): Auto-picks fastest Tehran datacenter (IranServer / ArvanCloud / Shatel). With 'Bypass Iran' ON, domestic traffic tests your direct ISP line.\n\n• Idle Ping: Clean minimum RTT before load.\n• Loaded Ping (↓ / ↑): Latency under full download/upload load (bufferbloat).\n• Jitter & Loss: Stability for gaming & calls.\n• Modes: Multi (4 streams), Single (1 stream), Stress (6 streams), Gaming (Ping/Jitter/Loss only).",
                                "• سرور بین‌الملل (Cloudflare): سرعت واقعی تا شبکه جهانی کلودفلر را می‌سنجد — مناسب بررسی سرعت واقعی VPN.\n• سرور داخل ایران (تهران): سریع‌ترین دیتاسنتر تهران (ایران‌سرور / آروان‌کلود / شاتل) را خودکار انتخاب می‌کند. اگر گزینه «عبور مستقیم سایت‌های ایرانی» روشن باشد، تست داخل ایران مستقیم از خط خودتان انجام می‌شود.\n\n• پینگ پایه (Idle Ping): کمترین تأخیر تمیز قبل از فشار روی خط.\n• پینگ زیر بار (دانلود/آپلود): میزان افزایش پینگ هنگام دانلود یا آپلود سنگین.\n• جیتر و پکت‌لاس: معیار پایداری برای بازی آنلاین و تماس.\n• حالت‌ها: ۴ استریم (استاندارد)، تک‌کانکشن، ۶ استریم (سنگین) و گیمینگ (فقط پینگ، جیتر و پکت‌لاس).",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    confirmButton = {
                        androidx.compose.material3.TextButton(onClick = { showSpeedGuide = false }) {
                            Text(tr("Got it", "متوجه شدم"))
                        }
                    },
                )
            }
            // Top Brand & Mode Switcher
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "SPEEDTEST",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SpeedCardBg,
                        border = BorderStroke(1.dp, Color(0xFF2B2F52)),
                        modifier = Modifier.clickable { showSpeedGuide = true },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Info, null, tint = SpeedCyan, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr("Guide", "توضیحات"), color = Color(0xFFCBD5E1), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Text(
                    text = if (snap.routedViaTunnel) tr("VPN TUNNEL", "از داخل VPN") else tr("DIRECT ISP", "اینترنت مستقیم"),
                    color = if (snap.routedViaTunnel) SpeedCyan else Color(0xFF94A3B8),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(10.dp))

            // Iconic Speedtest.net 3-Column Header: PING | DOWNLOAD | UPLOAD
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SpeedCardBg,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    OoklaHeaderMetric(
                        label = tr("PING ms", "پینگ ms"),
                        value = snap.pingMs?.toString() ?: "—",
                        accent = SpeedAmber,
                        active = snap.phase == SpeedTestPhase.PING,
                        modifier = Modifier.weight(1f),
                    )
                    OoklaHeaderMetric(
                        label = tr("↓ DOWNLOAD", "↓ دانلود"),
                        value = snap.downloadMbps?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                        accent = SpeedCyan,
                        active = snap.phase == SpeedTestPhase.DOWNLOAD,
                        modifier = Modifier.weight(1f),
                    )
                    OoklaHeaderMetric(
                        label = tr("↑ UPLOAD", "↑ آپلود"),
                        value = snap.uploadMbps?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                        accent = SpeedPurple,
                        active = snap.phase == SpeedTestPhase.UPLOAD,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Centerpiece: Iconic Glowing Circular "GO" Button when Idle -> Speedometer Gauge when Active/Done
            if (isIdle) {
                Box(
                    modifier = Modifier
                        .size(188.dp)
                        .clip(CircleShape)
                        .clickable { onToggleRun() },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension / 2f
                        drawCircle(
                            brush = Brush.radialGradient(listOf(SpeedCyan.copy(alpha = glowAlpha * 0.35f), Color.Transparent)),
                            radius = r,
                        )
                        drawCircle(
                            brush = Brush.sweepGradient(listOf(SpeedCyan, SpeedBlue, SpeedPurple, SpeedCyan)),
                            radius = r * 0.84f,
                            style = Stroke(width = 4.dp.toPx()),
                        )
                        drawCircle(
                            color = SpeedCardBg,
                            radius = r * 0.78f,
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "GO",
                            color = Color.White,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 3.sp,
                        )
                        Text(
                            text = tr("TAP TO START", "شروع تست"),
                            color = SpeedCyan,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            } else {
                val activeBrush = if (isUpload) {
                    Brush.sweepGradient(listOf(SpeedPurple, SpeedPink, SpeedPurple))
                } else {
                    Brush.sweepGradient(listOf(SpeedBlue, SpeedCyan, SpeedCyan))
                }
                val needleColor = if (isUpload) SpeedPurple else SpeedCyan

                Box(
                    modifier = Modifier
                        .size(224.dp)
                        .clickable { onToggleRun() },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 14.dp.toPx()
                        val pad = strokeW + 8.dp.toPx()
                        val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                        val topLeft = Offset(pad, pad)
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerR = size.minDimension / 2f - 4.dp.toPx()

                        // Speedometer tick marks (24 ticks around 260 degrees)
                        for (t in 0..24) {
                            val deg = 140.0 + (260.0 * t / 24.0)
                            val rad = Math.toRadians(deg)
                            val isMajor = t % 4 == 0
                            val innerTick = outerR - (if (isMajor) 10.dp.toPx() else 5.dp.toPx())
                            drawLine(
                                color = if (isMajor) Color(0xFF64748B) else Color(0xFF334155),
                                start = Offset(cx + (cos(rad) * innerTick).toFloat(), cy + (sin(rad) * innerTick).toFloat()),
                                end = Offset(cx + (cos(rad) * outerR).toFloat(), cy + (sin(rad) * outerR).toFloat()),
                                strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }

                        // Background track
                        drawArc(
                            color = Color(0xFF262947),
                            startAngle = 140f,
                            sweepAngle = 260f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )

                        // Glowing active sweep
                        if (animatedSweep > 0.005f) {
                            drawArc(
                                brush = activeBrush,
                                startAngle = 140f,
                                sweepAngle = 260f * animatedSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                        }

                        // Sharp needle
                        val angleRad = Math.toRadians(140.0 + 260.0 * animatedSweep)
                        val needleLen = (arcSize.minDimension / 2f) - 10.dp.toPx()
                        drawLine(
                            color = needleColor,
                            start = Offset(cx, cy),
                            end = Offset(cx + (cos(angleRad) * needleLen).toFloat(), cy + (sin(angleRad) * needleLen).toFloat()),
                            strokeWidth = 3.5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(color = needleColor, radius = 6.dp.toPx(), center = Offset(cx, cy))
                        drawCircle(color = SpeedStageBg, radius = 2.5.dp.toPx(), center = Offset(cx, cy))
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 92.dp)) {
                        Text(
                            text = String.format(Locale.US, "%.1f", snap.liveMbps),
                            color = Color.White,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            text = "Mbps",
                            color = needleColor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isFa) snap.phase.labelFa else snap.phase.labelEn,
                            color = Color(0xFF94A3B8),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Live Real-Time Waveform Sparkline (Download Cyan / Upload Purple)
                val samples = if (isUpload && snap.uploadSamples.size >= 2) snap.uploadSamples else snap.downloadSamples
                if (samples.size >= 2) {
                    Spacer(Modifier.height(6.dp))
                    OoklaLiveSparkline(
                        samples = samples,
                        lineColor = if (isUpload) SpeedPurple else SpeedCyan,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                    )
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onToggleRun,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, if (snap.isRunning) Color(0xFFEF4444) else SpeedCyan),
                ) {
                    Text(
                        text = if (snap.isRunning) tr("STOP", "توقف تست") else tr("TEST AGAIN", "تست مجدد"),
                        color = if (snap.isRunning) Color(0xFFEF4444) else SpeedCyan,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            // Server Selector: International (Cloudflare) vs Iran Domestic (Tehran)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SpeedTestServer.entries.forEach { srv ->
                    val selected = snap.server == srv
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) SpeedCyan.copy(alpha = 0.16f) else SpeedCardBg,
                        border = BorderStroke(1.dp, if (selected) SpeedCyan else Color(0xFF2E3256)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = !snap.isRunning) { onSelectServer(srv) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ir.pnifox.core.ui.PnifoxCountryFlag(
                                locationOrCode = srv.flag.ifBlank { srv.labelEn },
                                width = 18.dp,
                                height = 13.dp,
                            )
                            Text(
                                text = if (isFa) srv.labelFa else srv.labelEn,
                                color = if (selected) SpeedCyan else Color(0xFFCBD5E1),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            // Test Mode Selector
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

            Spacer(Modifier.height(10.dp))
            // Bottom Ookla-style Connection & Jitter Footer
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SpeedCardBg,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val srvFlagSource = snap.exitLocation.ifBlank { snap.server.flag.ifBlank { snap.server.labelEn } }
                            ir.pnifox.core.ui.PnifoxCountryFlag(
                                locationOrCode = srvFlagSource,
                                width = 18.dp,
                                height = 13.dp,
                            )
                            Text(
                                text = buildString {
                                    val srvLabel = snap.activeServerLabel.ifBlank {
                                        if (isFa) snap.server.labelFa else snap.server.labelEn
                                    }
                                    append(srvLabel)
                                    if (snap.exitIp.isNotBlank()) {
                                        append("  •  ")
                                        append(snap.exitIp)
                                    }
                                },
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "Jitter: ${snap.jitterMs?.let { "${it}ms" } ?: "—"} • Loss: ${snap.packetLossPct}% • ↓Load: ${snap.downloadLoadedPingMs?.let { "${it}ms" } ?: "—"} • ↑Load: ${snap.uploadLoadedPingMs?.let { "${it}ms" } ?: "—"}",
                            color = Color(0xFF94A3B8),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 2,
                        )
                    }
                }
            }

            if (!snap.errorMessage.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = snap.errorMessage.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFF87171),
                )
            }
        }
    }
}

@Composable
private fun OoklaHeaderMetric(
    label: String,
    value: String,
    accent: Color,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = if (active) accent else Color(0xFF94A3B8),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            color = if (value == "—") Color(0xFF64748B) else Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun OoklaLiveSparkline(
    samples: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (samples.size < 2) return@Canvas
        val maxVal = (samples.maxOrNull() ?: 1f).coerceAtLeast(1f)
        val stepX = size.width / (samples.size - 1).coerceAtLeast(1)
        val linePath = Path()
        val fillPath = Path()
        samples.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height - ((v / maxVal).coerceIn(0f, 1f) * (size.height * 0.85f)) - size.height * 0.08f
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.30f), Color.Transparent)),
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
private fun TrafficSevenDayChart(points: List<TrafficChartPoint>) {
    val maxBytes = points.maxOfOrNull { (it.rxBytes + it.txBytes).coerceAtLeast(1L) } ?: 1L
    val rxColor = Color(0xFF35C98A)
    val txColor = Color(0xFF32D5EE)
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
