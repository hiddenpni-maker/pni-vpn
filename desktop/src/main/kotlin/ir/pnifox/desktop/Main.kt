package ir.pnifox.desktop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import ir.pnifox.desktop.ui.DesktopSpatialTokens
import ir.pnifox.desktop.ui.LocalDesktopDarkMode
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import ir.pnifox.core.model.ActiveSectionEngine
import ir.pnifox.core.model.AppLanguage
import ir.pnifox.core.model.TunnelState
import ir.pnifox.desktop.core.WindowsSecurityHelper
import ir.pnifox.desktop.model.DesktopTab
import ir.pnifox.desktop.model.WindowsTunnelMode
import ir.pnifox.desktop.ui.DesktopBadgePill
import ir.pnifox.desktop.ui.DesktopCard
import ir.pnifox.desktop.ui.DesktopLiveLogConsole
import ir.pnifox.desktop.ui.DesktopStateHolder
import ir.pnifox.desktop.ui.DesktopTelemetryBar
import ir.pnifox.desktop.ui.PnifoxDesktopTheme
import ir.pnifox.desktop.ui.dtr
import ir.pnifox.desktop.ui.tabs.AetherDesktopTab
import ir.pnifox.desktop.ui.tabs.DnsDesktopTab
import ir.pnifox.desktop.ui.tabs.GamingDesktopTab
import ir.pnifox.desktop.ui.tabs.FirefoxVpnDesktopTab
import ir.pnifox.desktop.ui.tabs.MhrDesktopTab
import ir.pnifox.desktop.ui.tabs.ScannerDesktopTab
import ir.pnifox.desktop.ui.tabs.ServersDesktopTab
import ir.pnifox.desktop.ui.tabs.SettingsDesktopTab

fun main() = application {
    val holder = remember { DesktopStateHolder() }
    val instanceLock = remember { WindowsSecurityHelper.acquireSingleInstanceLock(holder.store.dataDir) }
    val state by holder.uiState.collectAsState()
    var windowVisible by remember { mutableStateOf(true) }

    if (instanceLock == null) {
        Window(
            onCloseRequest = { exitApplication() },
            title = "pnifox — Already Running",
            state = rememberWindowState(width = 420.dp, height = 210.dp),
        ) {
            AlertDialog(
                onDismissRequest = { exitApplication() },
                title = { Text("pnifox is already running") },
                text = { Text("Another pnifox window is already open (check the system tray near the clock).") },
                confirmButton = { Button(onClick = { exitApplication() }) { Text("OK") } },
            )
        }
        return@application
    }

    val logoPainter = remember {
        val stream = DesktopStateHolder::class.java.classLoader.getResourceAsStream("pnifox_logo.png")
        stream?.use { BitmapPainter(loadImageBitmap(it)) }
    }
    val trayPainters = remember { buildTrayStatusPainters() }
    val activeTrayIcon = when (state.tunnelState) {
        is TunnelState.Connected -> trayPainters.connected ?: logoPainter
        is TunnelState.Connecting -> trayPainters.connecting ?: logoPainter
        is TunnelState.Disconnected, is TunnelState.Error -> trayPainters.disconnected ?: logoPainter
    }

    val isTunnelActive = state.tunnelState is TunnelState.Connected || state.tunnelState is TunnelState.Connecting

    if (activeTrayIcon != null) {
        Tray(
            icon = activeTrayIcon,
            tooltip = when (state.tunnelState) {
                is TunnelState.Connected -> "pnifox • Connected ✓"
                is TunnelState.Connecting -> "pnifox • Connecting..."
                else -> "pnifox • Disconnected ✕"
            },
            onAction = { windowVisible = true },
            menu = {
                Item(
                    text = if (windowVisible) "Hide Window" else "Show pnifox",
                    onClick = { windowVisible = !windowVisible },
                )
                Item(
                    text = if (isTunnelActive) "Disconnect" else "Connect",
                    onClick = { holder.toggleConnect(state.persisted.appSettings.activeSection) },
                )
                Separator()
                Item(
                    text = "Exit",
                    onClick = {
                        holder.controller.disconnectSync()
                        exitApplication()
                    },
                )
            },
        )
    }

    Window(
        visible = windowVisible,
        onCloseRequest = {
            if (isTunnelActive) {
                // Keep tunnel alive in system tray when active; otherwise exit cleanly
                windowVisible = false
            } else {
                holder.controller.disconnectSync()
                exitApplication()
            }
        },
        title = "pnifox — Windows VPN & Anti-Sanction Client",
        icon = logoPainter,
        state = rememberWindowState(width = 1120.dp, height = 760.dp),
    ) {
        val app = state.persisted.appSettings
        val clipboard = LocalClipboardManager.current

        PnifoxDesktopTheme(
            language = app.language,
            themeMode = app.themeMode,
            accent = app.accentColor,
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Futuristic Spatial Left Navigation Rail
                    Surface(
                        modifier = Modifier.width(236.dp).fillMaxHeight(),
                        color = if (LocalDesktopDarkMode.current) DesktopSpatialTokens.RailBg else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
                                if (logoPainter != null) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Image(
                                            painter = logoPainter,
                                            contentDescription = "pnifox",
                                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                }
                                Column {
                                    Text("pnifox", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text("v${state.appVersion} Spatial OS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }

                            val tabs = listOf(
                                DesktopTab.AETHER to Icons.Rounded.Bolt,
                                DesktopTab.SERVERS to Icons.Rounded.Storage,
                                DesktopTab.DNS to Icons.Rounded.Dns,
                                DesktopTab.SCANNER to Icons.Rounded.Radar,
                                DesktopTab.STATS to Icons.Rounded.BarChart,
                                DesktopTab.SETTINGS to Icons.Rounded.Settings,
                            )
                            tabs.forEach { (tab, icon) ->
                                val selected = state.selectedTab == tab
                                val isFa = app.language == AppLanguage.PERSIAN
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else Color.Transparent,
                                    border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { holder.selectTab(tab) },
                                ) {
                                    Row(
                                        modifier = Modifier.height(IntrinsicSize.Min).padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (selected) {
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                MaterialTheme.colorScheme.primary,
                                                                DesktopSpatialTokens.AccentCyan,
                                                            ),
                                                        ),
                                                    ),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                        }
                                        Icon(
                                            icon,
                                            contentDescription = null,
                                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = if (isFa) tab.labelFa else tab.labelEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.weight(1f))

                            OutlinedButton(
                                onClick = { holder.openTelegramChannel() },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = dtr("Telegram Channel", "کانال تلگرام"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(14.dp))
                            }

                            val statusColor = when (state.tunnelState) {
                                is TunnelState.Connected -> DesktopSpatialTokens.Success
                                is TunnelState.Connecting -> DesktopSpatialTokens.AccentCyan
                                is TunnelState.Error -> DesktopSpatialTokens.Error
                                TunnelState.Disconnected -> DesktopSpatialTokens.TextDisabled
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = when (state.tunnelState) {
                                                is TunnelState.Connected -> dtr("Connected", "متصل")
                                                is TunnelState.Connecting -> dtr("Connecting...", "در حال اتصال...")
                                                is TunnelState.Error -> dtr("Error", "خطا")
                                                TunnelState.Disconnected -> dtr("Disconnected", "قطع")
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = statusColor,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    val modeText = if (app.activeSection == ActiveSectionEngine.MHR && state.persisted.mhrSettings.proxyOnly) {
                                        dtr("MHR Proxy Only", "فقط پروکسی MHR")
                                    } else {
                                        if (app.language == AppLanguage.PERSIAN) state.persisted.windowsTunnelMode.labelFa else state.persisted.windowsTunnelMode.labelEn
                                    }
                                    Text(
                                        text = modeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val portLabel = if (app.activeSection == ActiveSectionEngine.MHR) {
                                        "HTTP :${state.persisted.mhrSettings.listenPort}  SOCKS5 :${state.persisted.mhrSettings.socks5Port}"
                                    } else {
                                        "SOCKS5 :${state.persisted.aetherSettings.localSocksPort}  HTTP :${app.httpProxyPort}"
                                    }
                                    Text(
                                        text = portLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }

                    // Main Content + Spatial Header Strip + Telemetry + Live Log Panel
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (state.selectedTab == DesktopTab.AETHER || state.selectedTab == DesktopTab.GAMING || state.selectedTab == DesktopTab.MHR || state.selectedTab == DesktopTab.FIREFOX_VPN) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        listOf(
                                            DesktopTab.AETHER to dtr("Unblock", "رفع فیلتر"),
                                            DesktopTab.GAMING to dtr("Gaming", "گیمینگ"),
                                            DesktopTab.MHR to dtr("MHR Relay", "رله MHR"),
                                            DesktopTab.FIREFOX_VPN to dtr("Firefox VPN", "فایرفاکس VPN"),
                                        ).forEach { (t, lbl) ->
                                            val sel = state.selectedTab == t
                                            Surface(
                                                onClick = { holder.selectTab(t) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else Color.Transparent,
                                                border = if (sel) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)) else null,
                                            ) {
                                                Text(
                                                    text = lbl,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = if (app.language == AppLanguage.PERSIAN) state.selectedTab.labelFa else state.selectedTab.labelEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            val headerConnected = state.tunnelState as? TunnelState.Connected
                            val headerConnecting = state.tunnelState is TunnelState.Connecting
                            if (headerConnected != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ir.pnifox.desktop.ui.DesktopSpatialTokens.Success.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, ir.pnifox.desktop.ui.DesktopSpatialTokens.Success.copy(alpha = 0.45f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        ir.pnifox.desktop.ui.DesktopCountryFlag(
                                            locationOrCode = headerConnected.exitLocation,
                                            width = 20.dp,
                                            height = 14.dp,
                                        )
                                        Text(
                                            text = headerConnected.exitIp ?: dtr("Protected", "متصل و امن"),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ir.pnifox.desktop.ui.DesktopSpatialTokens.Success,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            } else if (headerConnecting) {
                                ir.pnifox.desktop.ui.DesktopBadgePill(
                                    text = dtr("Connecting...", "در حال اتصال..."),
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    contentColor = MaterialTheme.colorScheme.primary,
                                )
                            } else {
                                ir.pnifox.desktop.ui.DesktopBadgePill(
                                    text = dtr("Ready", "آماده اتصال"),
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (!state.statusBanner.isNullOrBlank()) {
                            DesktopCard(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                padding = 10.dp,
                                modifier = Modifier.clickable { holder.dismissBanner() },
                            ) {
                                Text(state.statusBanner.orEmpty(), style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        val connected = state.tunnelState as? TunnelState.Connected
                        val showTelemetryBar = (connected != null || state.tunnelState is TunnelState.Connecting) &&
                            state.selectedTab != DesktopTab.SETTINGS &&
                            state.selectedTab != DesktopTab.STATS
                        if (showTelemetryBar) {
                            DesktopTelemetryBar(
                                rxSpeedBps = state.rxSpeedBps,
                                txSpeedBps = state.txSpeedBps,
                                sessionRxBytes = state.sessionRxBytes,
                                sessionTxBytes = state.sessionTxBytes,
                                pingMs = connected?.pingMs,
                                isConnected = connected != null,
                                isTestingPing = state.isTestingPing,
                                onRetestPing = { holder.testActiveRealPing() },
                                exitIp = connected?.exitIp.orEmpty(),
                                exitLocation = connected?.exitLocation.orEmpty(),
                                networkChangeSummary = connected?.networkChangeSummary.orEmpty(),
                            )
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (state.selectedTab) {
                                DesktopTab.AETHER -> AetherDesktopTab(state, holder)
                                DesktopTab.GAMING -> GamingDesktopTab(state, holder)
                                DesktopTab.SERVERS -> ServersDesktopTab(state, holder)
                                DesktopTab.MHR -> MhrDesktopTab(state, holder)
                                DesktopTab.FIREFOX_VPN -> FirefoxVpnDesktopTab(state, holder)
                                DesktopTab.DNS -> DnsDesktopTab(state, holder)
                                DesktopTab.SCANNER -> ScannerDesktopTab(state, holder)
                                DesktopTab.STATS -> androidx.compose.foundation.lazy.LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    item {
                                        val speedReportCopiedMsg = dtr("Speed test report copied.", "گزارش تست سرعت کپی شد.")
                                        ir.pnifox.desktop.ui.DesktopSpeedTestCard(
                                            snap = state.speedTest,
                                            history = state.speedTestHistory,
                                            onSelectMode = holder::selectSpeedTestMode,
                                            onSelectServer = holder::selectSpeedTestServer,
                                            onSelectHistory = holder::viewSpeedTestHistorySnapshot,
                                            onClearHistory = holder::clearSpeedTestHistory,
                                            onCopyReport = { report ->
                                                clipboard.setText(AnnotatedString(report))
                                                holder.setBanner(speedReportCopiedMsg)
                                            },
                                            onToggleRun = holder::startOrStopSpeedTest,
                                        )
                                    }
                                    item {
                                        DesktopCard {
                                    Text(dtr("Session & Lifetime Traffic", "نمودار و آمار مصرف"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(10.dp))
                                    Text(dtr("Session Download: ", "دانلود نشست فعلی: ") + ir.pnifox.core.model.TrafficFormatters.formatBytes(state.sessionRxBytes))
                                    Text(dtr("Session Upload: ", "آپلود نشست فعلی: ") + ir.pnifox.core.model.TrafficFormatters.formatBytes(state.sessionTxBytes))
                                    Spacer(Modifier.height(8.dp))
                                    Text(dtr("Total Download: ", "کل دانلود ثبت‌شده: ") + ir.pnifox.core.model.TrafficFormatters.formatBytes(state.persisted.totalRxBytes + state.sessionRxBytes))
                                    Text(dtr("Total Upload: ", "کل آپلود ثبت‌شده: ") + ir.pnifox.core.model.TrafficFormatters.formatBytes(state.persisted.totalTxBytes + state.sessionTxBytes))
                                        }
                                    }
                                }
                                DesktopTab.SETTINGS -> SettingsDesktopTab(state, holder)
                            }
                        }

                        val logsCopiedMsg = dtr("Logs copied to clipboard.", "لاگ‌ها کپی شدند.")
                        DesktopLiveLogConsole(
                            logs = state.logs,
                            onCopy = {
                                clipboard.setText(AnnotatedString(holder.logs.exportPlainText()))
                                holder.setBanner(logsCopiedMsg)
                            },
                            onClear = { holder.logs.clear() },
                        )
                    }
                }
            }

            // First-launch dialogs: Language -> Telegram Channel -> Update Available
            if (!app.hasSelectedLanguage) {
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("Choose Language • انتخاب زبان", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Please select your preferred app language:\nلطفاً زبان برنامه را انتخاب کنید:")
                            Button(onClick = { holder.pickFirstLaunchLanguage(AppLanguage.PERSIAN) }, modifier = Modifier.fillMaxWidth()) {
                                Text("🇮🇷  فارسی (Persian)")
                            }
                            OutlinedButton(onClick = { holder.pickFirstLaunchLanguage(AppLanguage.ENGLISH) }, modifier = Modifier.fillMaxWidth()) {
                                Text("🇺🇸  English")
                            }
                        }
                    },
                    confirmButton = {},
                )
            } else if (!app.hasPromptedTelegramJoin) {
                val url = app.telegramUrl.ifBlank { "https://t.me/otaqe_pni" }
                AlertDialog(
                    onDismissRequest = { holder.markTelegramPromptSeen() },
                    title = { Text(dtr("Join pnifox Telegram", "عضویت در کانال تلگرام pnifox"), fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            dtr(
                                "Join $url for latest Windows & Android updates, configs, and guides.",
                                "برای دریافت آخرین آپدیت‌های ویندوز و اندروید و کانفیگ‌های جدید در کانال ما عضو شوید:\n$url",
                            ),
                        )
                    },
                    confirmButton = {
                        Button(onClick = {
                            holder.markTelegramPromptSeen()
                            holder.openTelegramChannel()
                        }) { Text(dtr("Join Channel", "عضویت در کانال")) }
                    },
                    dismissButton = {
                        OutlinedButton(onClick = { holder.markTelegramPromptSeen() }) {
                            Text(dtr("OK", "اوکی"))
                        }
                    },
                )
            } else if (state.startupUpdateModal != null) {
                val upd = state.startupUpdateModal!!
                val dl = state.updateDownloadState
                val isDownloading = dl is ir.pnifox.core.model.UpdateDownloadState.Downloading
                AlertDialog(
                    onDismissRequest = { if (!isDownloading) holder.dismissStartupUpdate(null) },
                    title = { Text(dtr("Update Available (${upd.latestTag})", "نسخه جدید منتشر شد (${upd.latestTag})")) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${upd.releaseName}\n${upd.changelog.take(350)}")
                            when (dl) {
                                is ir.pnifox.core.model.UpdateDownloadState.Downloading -> {
                                    val pct = (dl.progress * 100f).toInt()
                                    val doneMb = String.format(java.util.Locale.US, "%.1f", dl.downloadedBytes / 1048576.0)
                                    val totMb = if (dl.totalBytes > 0L) String.format(java.util.Locale.US, "%.1f", dl.totalBytes / 1048576.0) else "..."
                                    LinearProgressIndicator(progress = { dl.progress }, modifier = Modifier.fillMaxWidth())
                                    Text(dtr("Downloading: $pct% ($doneMb / $totMb MB)", "در حال دانلود مستقیم: $pct% ($doneMb از $totMb مگابایت)"), style = MaterialTheme.typography.labelSmall)
                                }
                                is ir.pnifox.core.model.UpdateDownloadState.Error -> {
                                    Text(dl.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                                }
                                else -> Unit
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            enabled = !isDownloading,
                            onClick = { holder.downloadAndInstallUpdate(upd) },
                        ) {
                            Text(if (isDownloading) dtr("Downloading...", "در حال دانلود...") else dtr("Download & Install", "دانلود و نصب مستقیم"))
                        }
                    },
                    dismissButton = {
                        if (!isDownloading) {
                            TextButton(onClick = { holder.dismissStartupUpdate(upd.latestTag) }) { Text(dtr("Later", "بعداً")) }
                        }
                    },
                )
            }
        }
    }
}


private data class TrayStatusPainters(
    val connecting: BitmapPainter?,
    val connected: BitmapPainter?,
    val disconnected: BitmapPainter?,
)

private fun buildTrayStatusPainters(): TrayStatusPainters {
    val rawBytes = DesktopStateHolder::class.java.classLoader.getResourceAsStream("pnifox_logo.png")?.use { it.readBytes() }
        ?: return TrayStatusPainters(null, null, null)
    val baseImg = runCatching { javax.imageio.ImageIO.read(java.io.ByteArrayInputStream(rawBytes)) }.getOrNull()
        ?: return TrayStatusPainters(null, null, null)

    fun renderVariant(badgeType: Int): BitmapPainter? = runCatching {
        val sz = 64
        val canvas = java.awt.image.BufferedImage(sz, sz, java.awt.image.BufferedImage.TYPE_INT_ARGB)
        val g = canvas.createGraphics()
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC)
        g.drawImage(baseImg, 0, 0, sz, sz, null)
        if (badgeType != 0) {
            val bSize = 26
            val bx = sz - bSize - 2
            val by = sz - bSize - 2
            g.color = java.awt.Color(15, 23, 42, 240)
            g.fillOval(bx - 2, by - 2, bSize + 4, bSize + 4)
            g.color = if (badgeType > 0) java.awt.Color(16, 185, 129) else java.awt.Color(239, 68, 68)
            g.fillOval(bx, by, bSize, bSize)
            g.color = java.awt.Color.WHITE
            g.stroke = java.awt.BasicStroke(3.4f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND)
            if (badgeType > 0) {
                // Green checkmark
                g.drawLine(bx + 6, by + 13, bx + 11, by + 18)
                g.drawLine(bx + 11, by + 18, bx + 20, by + 8)
            } else {
                // Red X
                g.drawLine(bx + 7, by + 7, bx + 19, by + 19)
                g.drawLine(bx + 19, by + 7, bx + 7, by + 19)
            }
        }
        g.dispose()
        val out = java.io.ByteArrayOutputStream()
        javax.imageio.ImageIO.write(canvas, "png", out)
        BitmapPainter(loadImageBitmap(java.io.ByteArrayInputStream(out.toByteArray())))
    }.getOrNull()

    return TrayStatusPainters(
        connecting = renderVariant(0),
        connected = renderVariant(1),
        disconnected = renderVariant(-1),
    )
}
