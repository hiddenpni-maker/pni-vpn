package ir.pnifox.feature.servers

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import ir.pnifox.core.network.ConfigBackupCodec
import ir.pnifox.core.ui.PnifoxPrimaryButton
import ir.pnifox.core.ui.PnifoxSecondaryButton
import ir.pnifox.core.ui.PnifoxSpatialTokens
import ir.pnifox.core.ui.QrCodeMatrixCanvas
import ir.pnifox.core.ui.SpatialEmptyState
import ir.pnifox.core.ui.SpatialSettingDivider
import ir.pnifox.core.ui.SpatialTechnicalValueRow
import kotlinx.coroutines.launch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.pnifox.core.network.ShareLinkParser
import ir.pnifox.core.ui.PnifoxSwitchRow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import ir.pnifox.core.model.ActiveSectionEngine
import ir.pnifox.core.model.AppLanguage
import ir.pnifox.core.model.ConnectionMode
import ir.pnifox.core.model.ProxyProfile
import ir.pnifox.core.model.TransportMode
import ir.pnifox.core.model.TunnelState
import ir.pnifox.core.ui.CoreLogsModalSheet
import ir.pnifox.core.ui.FoxConnectionMascot
import ir.pnifox.core.ui.LiveActivityLogPanel
import ir.pnifox.core.ui.LocalAppLanguage
import ir.pnifox.core.ui.PnifoxBadgePill
import ir.pnifox.core.ui.PnifoxCard
import ir.pnifox.core.ui.PnifoxConnectButton
import ir.pnifox.core.ui.PnifoxSectionLabel
import ir.pnifox.core.ui.ResponsiveScreenContainer
import ir.pnifox.core.ui.RulesetsBottomSheet
import ir.pnifox.core.ui.TunnelTelemetryRow
import ir.pnifox.core.ui.responsiveListPadding
import ir.pnifox.core.ui.tr
import ir.pnifox.core.vpn.CloudflareWorkerDeployer
import ir.pnifox.core.vpn.WorkerDeployRequest
import ir.pnifox.core.vpn.WorkerDeployResult

@Composable
fun ServersRoute(
    onNavigateScanner: () -> Unit = {},
    onNavigateDns: () -> Unit = {},
    viewModel: ServersViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isFa = LocalAppLanguage.current == AppLanguage.PERSIAN
    val clipboard = LocalClipboardManager.current
    var showImportDialog by remember { mutableStateOf(false) }
    var showWorkerDeployDialog by remember { mutableStateOf(false) }
    var showSubDialog by remember { mutableStateOf(false) }
    var confirmDeleteAll by remember { mutableStateOf(false) }
    var showLogsSheet by remember { mutableStateOf(false) }
    var showRulesetsSheet by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<ProxyProfile?>(null) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var backupQrToken by remember { mutableStateOf("") }
    var backupJsonText by remember { mutableStateOf("") }
    var backupPasteInput by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    val qrLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        result.contents?.let { viewModel.importShareLinks(it) }
    }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.startServerAfterPermission()
        }
    }

    val onConnectServer = {
        val isServerActive = (state.tunnelState is TunnelState.Connected && (state.tunnelState as TunnelState.Connected).section == ActiveSectionEngine.SERVER) ||
            (state.tunnelState is TunnelState.Connecting && (state.tunnelState as TunnelState.Connecting).section == ActiveSectionEngine.SERVER)
        if (!isServerActive && state.appSettings.connectionMode == ConnectionMode.VPN) {
            val perm = viewModel.prepareVpnIntent()
            if (perm != null) {
                val launched = runCatching { vpnPermissionLauncher.launch(perm) }.isSuccess
                if (!launched) viewModel.toggleServerConnection()
            } else {
                viewModel.toggleServerConnection()
            }
        } else {
            viewModel.toggleServerConnection()
        }
    }

    val srvConnected = state.tunnelState is TunnelState.Connected && (state.tunnelState as TunnelState.Connected).section == ActiveSectionEngine.SERVER
    val srvConnecting = state.tunnelState is TunnelState.Connecting && (state.tunnelState as TunnelState.Connecting).section == ActiveSectionEngine.SERVER

    ResponsiveScreenContainer { metrics ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = responsiveListPadding(metrics),
            verticalArrangement = Arrangement.spacedBy(metrics.sectionSpacing),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = tr("Custom Servers", "اتصال با سرور دلخواه"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier.clickable { showRulesetsSheet = true },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Shield, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Text(tr("Rules", "قوانین"), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                    FilterChip(
                        selected = state.appSettings.transportMode == TransportMode.FRAGMENT,
                        onClick = viewModel::toggleFragmentMode,
                        label = { Text("Fragment", maxLines = 1) },
                    )
                }
            }

            // Dedicated Server Connection Card
            item {
                PnifoxCard(highlighted = srvConnected || srvConnecting, contentPadding = metrics.cardPadding) {
                    FoxConnectionMascot(
                        tunnelState = state.tunnelState,
                        section = ActiveSectionEngine.SERVER,
                        onSuggestionClick = { action ->
                            viewModel.applyRecoveryAction(action, onNavigateScanner, onNavigateDns)
                        },
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.activeProfile?.name ?: tr("No server selected", "هیچ سروری انتخاب نشده"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = state.activeProfile?.let { "${it.protocol.displayName} • ${it.address}:${it.port}" }
                                    ?: tr("Import a VLESS / VMess / Trojan / Hy2 / MASQUE config below", "یک لینک یا فایل JSON کانفیگ وارد و انتخاب کنید"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        PnifoxConnectButton(
                            isConnected = srvConnected,
                            isConnecting = srvConnecting,
                            onClick = { onConnectServer() },
                            size = 76.dp,
                            contentDescription = "Connect Server",
                        )
                    }
                }
            }

            // Live Download / Upload Speed + Real Delay Ping Row
            item {
                val livePing = if (srvConnected) {
                    (state.tunnelState as? TunnelState.Connected)?.pingMs ?: state.activeProfile?.lastPingMs
                } else {
                    state.activeProfile?.lastPingMs
                }
                TunnelTelemetryRow(
                    rxSpeedBps = if (srvConnected) state.rxSpeedBps else 0L,
                    txSpeedBps = if (srvConnected) state.txSpeedBps else 0L,
                    sessionRxBytes = if (srvConnected) state.sessionRxBytes else 0L,
                    sessionTxBytes = if (srvConnected) state.sessionTxBytes else 0L,
                    pingMs = livePing,
                    modeLabel = if (isFa) state.appSettings.connectionMode.labelFa else state.appSettings.connectionMode.labelEn,
                    isConnectedForSection = srvConnected,
                    isTestingPing = state.isTestingActivePing,
                    onRetestPing = viewModel::testActiveRealPing,
                )
            }

            // Live Core Log Viewer for Servers Tab
            item {
                LiveActivityLogPanel(
                    tunnelState = state.tunnelState,
                    section = ActiveSectionEngine.SERVER,
                    logs = state.logs,
                    onCopy = { clipboard.setText(AnnotatedString(viewModel.exportLogs())) },
                    onExpandAll = { showLogsSheet = true },
                    cardPadding = metrics.cardPadding,
                )
            }

            // Action Dock: Import / QR Scan / Subscriptions / Cross-Device Backup QR
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PnifoxPrimaryButton(
                        text = tr("Import", "افزودن"),
                        icon = Icons.Rounded.Add,
                        onClick = { showImportDialog = true },
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = { showWorkerDeployDialog = true },
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.Cloud, contentDescription = "Personal Worker", modifier = Modifier.size(18.dp))
                    }
                    val qrPrompt = tr("Scan Config or Backup QR", "اسکن QR کانفیگ یا بکاپ")
                    OutlinedButton(
                        onClick = {
                            qrLauncher.launch(ScanOptions().apply {
                                setPrompt(qrPrompt)
                                setBeepEnabled(false)
                            })
                        },
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan QR", modifier = Modifier.size(18.dp))
                    }
                    OutlinedButton(
                        onClick = { showSubDialog = true },
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.Link, contentDescription = "Add Subscription", modifier = Modifier.size(18.dp))
                    }
                    OutlinedButton(
                        onClick = viewModel::refreshAllSubscriptions,
                        enabled = !state.isRefreshingSubs,
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Subscriptions", modifier = Modifier.size(18.dp))
                    }
                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                backupQrToken = viewModel.exportBackupQrToken()
                                backupJsonText = viewModel.exportBackupJson()
                                backupPasteInput = ""
                                showBackupDialog = true
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.QrCode2, contentDescription = "Backup JSON / QR", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                // Batch Latency Probing (TCP vs Real Delay 204) + Maintenance (Sort / Prune Dead)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PnifoxSecondaryButton(
                        text = tr("TCP Ping", "پینگ TCP"),
                        icon = Icons.Rounded.NetworkCheck,
                        enabled = !state.isTestingAllPings && state.profiles.isNotEmpty(),
                        onClick = { viewModel.pingAllProfiles(useRealDelay = false) },
                        modifier = Modifier.weight(1f),
                    )
                    PnifoxSecondaryButton(
                        text = if (state.isTestingAllPings) tr("Stop Test", "توقف تست") else tr("Real Delay 204", "پینگ واقعی ۲۰۴"),
                        icon = Icons.Rounded.Speed,
                        enabled = state.profiles.isNotEmpty(),
                        accentTint = if (state.isTestingAllPings) PnifoxSpatialTokens.Warning else MaterialTheme.colorScheme.secondary,
                        onClick = { viewModel.pingAllProfiles(useRealDelay = true) },
                        modifier = Modifier.weight(1.15f),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedButton(
                        onClick = viewModel::sortServersByFastest,
                        enabled = state.profiles.size > 1,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.SwapVert, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Sort Fast", "مرتب‌سازی"), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = viewModel::removeDeadProfiles,
                        enabled = state.profiles.any { (it.lastPingMs ?: 0) < 0 },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.CleaningServices, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Prune Dead", "حذف خراب‌ها"), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = viewModel::importPublicFreeConfigs,
                        enabled = !state.isRefreshingSubs,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = if (state.isRefreshingSubs) tr("Testing...", "تست...") else tr("Free 4", "۴ سرور"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    OutlinedButton(
                        onClick = { confirmDeleteAll = true },
                        enabled = state.profiles.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (!state.statusMessage.isNullOrBlank()) {
                item {
                    PnifoxCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentPadding = 12.dp,
                        modifier = Modifier.clickable { viewModel.dismissMessage() },
                    ) {
                        Text(state.statusMessage.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ServerCategory.entries) { category ->
                        FilterChip(
                            selected = state.selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) },
                            label = { Text(if (isFa) category.labelFa else category.labelEn, maxLines = 1) },
                        )
                    }
                }
            }

            if (state.selectedCategory == ServerCategory.SUBSCRIPTIONS && state.subscriptions.isNotEmpty()) {
                item { PnifoxSectionLabel(title = "Subscriptions (${state.subscriptions.size})") }
                items(state.subscriptions, key = { "sub_${it.id}" }) { sub ->
                    PnifoxCard(contentPadding = metrics.cardPadding) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${sub.name} (${sub.profileCount})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(sub.url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { viewModel.deleteSubscription(sub.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }

            if (state.profiles.isEmpty()) {
                item {
                    SpatialEmptyState(
                        icon = Icons.Rounded.Dns,
                        title = tr("No server profiles added yet", "هنوز سروری اضافه نشده است"),
                        subtitle = tr(
                            "Tap Import, Scan QR, or restore a pnifox cross-device JSON/QR backup to add VLESS, Reality, VMess, Trojan, Hy2, or WireGuard configs.",
                            "از دکمه افزودن، اسکن QR یا بازیابی بکاپ JSON/QR برای وارد کردن کانفیگ‌ها (VLESS / MASQUE / Hy2 / WG) استفاده کنید.",
                        ),
                        actionLabel = tr("Import Configs", "افزودن کانفیگ"),
                        onAction = { showImportDialog = true },
                    )
                }
            } else {
                items(state.profiles, key = { it.id }) { profile ->
                    val isSelected = profile.id == state.activeProfile?.id
                    val isTestingThis = profile.id in state.pingingProfileIds
                    ServerProfileCard(
                        profile = profile,
                        selected = isSelected,
                        isTestingPing = isTestingThis,
                        cardPadding = metrics.cardPadding,
                        onSelect = { viewModel.selectProfile(profile) },
                        onPing = { viewModel.pingProfile(profile) },
                        onEdit = { editingProfile = profile },
                        onToggleSpoof = { viewModel.toggleSoldierSpoof(profile) },
                        onTogglePin = { viewModel.togglePin(profile) },
                        onDelete = { viewModel.deleteProfile(profile.id) },
                    )
                }
            }
        }
    }

    if (showLogsSheet) {
        CoreLogsModalSheet(
            logs = state.logs,
            onCopy = { clipboard.setText(AnnotatedString(viewModel.exportLogs())) },
            onClear = viewModel::clearLogs,
            onDismiss = { showLogsSheet = false },
        )
    }

    if (showRulesetsSheet) {
        RulesetsBottomSheet(
            appSettings = state.appSettings,
            onUpdateApp = viewModel::updateApp,
            isTunnelConnected = srvConnected || srvConnecting,
            onApplyAndReconnect = { showRulesetsSheet = false; viewModel.reconnectServer() },
            onDismiss = { showRulesetsSheet = false },
        )
    }


    if (showWorkerDeployDialog) {
        val uriHandler = LocalUriHandler.current
        var apiToken by remember { mutableStateOf("") }
        var accountId by remember { mutableStateOf("") }
        var workerName by remember { mutableStateOf(CloudflareWorkerDeployer.generateRandomWorkerName()) }
        var proxyIp by remember { mutableStateOf(CloudflareWorkerDeployer.proxyIpPresets.first().value) }
        var cleanEdge by remember { mutableStateOf(CloudflareWorkerDeployer.cleanEdgePresets.first().address) }
        var serverPort by remember { mutableStateOf(CloudflareWorkerDeployer.portPresets.first().port) }
        var isDeploying by remember { mutableStateOf(false) }
        var deployResult by remember { mutableStateOf<WorkerDeployResult?>(null) }
        val activeSocksPort = (state.tunnelState as? TunnelState.Connected)?.localSocksPort?.takeIf { it in 1..65535 }

        AlertDialog(
            onDismissRequest = { if (!isDeploying) showWorkerDeployDialog = false },
            title = {
                Text(
                    tr("Create Free Personal Server (Cloudflare Worker)", "ساخت سرور شخصی رایگان (Cloudflare Worker)"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                tr("0-to-100 Setup (2 Minutes) & Honest Limits", "راهنمای صفر تا صد (۲ دقیقه) و محدودیت‌های واقعی"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                tr(
                                    "1. No account yet? Tap 'Free Sign-Up' below (email only, no card), verify your email, and open 'Workers & Pages' once to activate your free workers.dev subdomain.\n" +
                                        "2. Tap '1-Tap API Token' below — permissions are already pre-checked! Just tap Continue to summary → Create Token → Copy and paste it here.\n" +
                                        "• Zero Error 1101 & Full Privacy: No KV/D1, no third-party site. Your token is sent ONLY to api.cloudflare.com and NEVER saved (you can delete it right after setup).\n" +
                                        "• Real Free Limits: 100,000 requests/day (1–3 users), TCP only / no UDP (ideal for Web, Telegram, Instagram, YouTube & AI — not gaming or static-IP crypto exchanges).\n" +
                                        "• 2026 Field Tips: Use a separate email (not your main work account), keep a neutral worker name, and if port 443 stalls on mobile data try port 8443, No-TLS 8080, or enable Fragment + Clean IP Scanner.",
                                    "۱. اکانت کلادفلر ندارید؟ دکمه «ثبت‌نام رایگان» پایین را بزنید (فقط با ایمیل و بدون کارت بانکی)، ایمیل را تأیید کنید و یک‌بار وارد Workers & Pages شوید تا ساب‌دامین رایگان workers.dev شما فعال شود.\n" +
                                        "۲. دکمه «ساخت خودکار API Token» را بزنید — دسترسی‌ها از قبل تیک خورده‌اند! فقط Continue to summary ← Create Token ← Copy را بزنید و همین‌جا پیست کنید.\n" +
                                        "• بدون ارور 1101 و امنیت کامل: بدون KV/D1 و بدون سایت واسط. توکن شما هیچ‌جا ذخیره نمی‌شود و بعد از ساخت می‌توانید حذفش کنید.\n" +
                                        "• محدودیت واقعی پلن رایگان: ۱۰۰ هزار درخواست در روز (۱ تا ۳ نفر)، فقط TCP بدون UDP (عالی برای وب، تلگرام، اینستاگرام، یوتیوب و AI؛ مناسب گیمینگ و ترید/صرافی با IP ثابت نیست).\n" +
                                        "• نکات مهم ۲۰۲۶: با ایمیل جداگانه ثبت‌نام کنید (نه ایمیل کاری اصلی)، اسم ورکر را ساده بگذارید، و اگر روی همراه اول/ایرانسل پورت ۴۴۳ وصل نشد، پورت ۸۴۴۳ یا بدون TLS (۸۰۸۰) یا Fragment + اسکنر IP تمیز pnifox را امتحان کنید.",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { runCatching { uriHandler.openUri(CloudflareWorkerDeployer.SIGNUP_URL) } },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            tr("Step 1: Free Cloudflare Sign-Up (Email only)", "قدم ۱: ثبت‌نام رایگان در کلادفلر (اگر اکانت ندارید)"),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 2,
                        )
                    }

                    Button(
                        onClick = { runCatching { uriHandler.openUri(CloudflareWorkerDeployer.TOKEN_CREATE_URL) } },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Cloud, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            tr("Step 2: 1-Tap API Token (Pre-filled — just Create & Copy)", "قدم ۲: ساخت خودکار API Token (دسترسی‌ها آماده — فقط Create & Copy)"),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 2,
                        )
                    }

                    if (activeSocksPort != null) {
                        Text(
                            text = tr(
                                "Active pnifox tunnel detected (:$activeSocksPort) — deploy will route safely through it.",
                                "تانل فعال pnifox شناسایی شد (:$activeSocksPort) — درخواست ساخت به‌صورت خودکار از داخل تانل ارسال می‌شود.",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    OutlinedTextField(
                        value = apiToken,
                        onValueChange = { apiToken = it },
                        label = { Text(tr("Cloudflare API Token *", "کد Cloudflare API Token *")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = accountId,
                        onValueChange = { accountId = it },
                        label = { Text(tr("Account ID (Optional — auto-detected)", "شناسه Account ID (اختیاری — خودکار پیدا می‌شود)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = workerName,
                        onValueChange = { workerName = it },
                        label = { Text(tr("Worker Name (English letters & digits)", "نام ورکر (حروف انگلیسی و عدد)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        tr("Proxy IP (for ChatGPT & Cloudflare sites):", "انتخاب Proxy IP (برای باز کردن ChatGPT و سایت‌های کلادفلر):"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CloudflareWorkerDeployer.proxyIpPresets) { preset ->
                            FilterChip(
                                selected = proxyIp.equals(preset.value, ignoreCase = true),
                                onClick = { proxyIp = preset.value },
                                label = { Text(if (isFa) preset.labelFa else preset.labelEn, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = proxyIp,
                        onValueChange = { proxyIp = it },
                        label = { Text(tr("Custom Proxy IP (host:port)", "آدرس Proxy IP (دلخواه یا آماده)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        tr("Clean Cloudflare Edge IP (Connection Address):", "آی‌پی تمیز کلادفلر (آدرس اتصال — قابل تعویض با اسکنر):"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CloudflareWorkerDeployer.cleanEdgePresets) { preset ->
                            FilterChip(
                                selected = cleanEdge.equals(preset.address, ignoreCase = true),
                                onClick = { cleanEdge = preset.address },
                                label = { Text(if (isFa) preset.labelFa else preset.labelEn, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = cleanEdge,
                        onValueChange = { cleanEdge = it },
                        label = { Text(tr("Clean IP / Domain (empty = worker domain)", "IP تمیز کلادفلر (خالی = دامنه خود ورکر)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        tr("Port & TLS Mode (Use 8443 or No-TLS 8080 if 443 is throttled):", "انتخاب پورت و حالت TLS (در صورت اختلال ۴۴۳، پورت ۸۴۴۳ یا بدون TLS ۸۰۸۰ را بزنید):"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CloudflareWorkerDeployer.portPresets) { preset ->
                            FilterChip(
                                selected = serverPort == preset.port,
                                onClick = { serverPort = preset.port },
                                label = { Text(if (isFa) preset.labelFa else preset.labelEn, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }

                    deployResult?.let { res ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (res.success) Color(0xFF10B981).copy(alpha = 0.14f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (isFa) res.messageFa else res.messageEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (res.success) Color(0xFF10B981) else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (res.success && res.vlessUri.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { clipboard.setText(AnnotatedString(res.vlessUri)) },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(tr("Copy VLESS Link (Share with 1–2 family/friends)", "کپی لینک VLESS (برای اشتراک با ۱ تا ۲ نفر)"), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isDeploying && apiToken.trim().length >= 16,
                    onClick = {
                        isDeploying = true
                        deployResult = null
                        coroutineScope.launch {
                            val res = CloudflareWorkerDeployer.deployPersonalWorker(
                                WorkerDeployRequest(
                                    apiToken = apiToken,
                                    accountId = accountId,
                                    workerName = workerName,
                                    proxyIp = proxyIp,
                                    cleanEdgeAddress = cleanEdge,
                                    serverPort = serverPort,
                                    activeSocksPort = activeSocksPort,
                                ),
                            )
                            deployResult = res
                            if (res.success && res.vlessUri.isNotBlank()) {
                                viewModel.importShareLinks(res.vlessUri)
                            }
                            isDeploying = false
                        }
                    },
                ) {
                    if (isDeploying) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Deploying...", "در حال ساخت..."))
                    } else {
                        Text(tr("Deploy & Add to Servers", "ساخت و افزودن خودکار"))
                    }
                }
            },
            dismissButton = {
                TextButton(enabled = !isDeploying, onClick = { showWorkerDeployDialog = false }) {
                    Text(tr("Close", "بستن"))
                }
            },
        )
    }

    if (showImportDialog) {
        var rawInput by remember { mutableStateOf(clipboard.getText()?.text.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(tr("Import Configs (URI / Base64 / JSON)", "ورود کانفیگ (لینک یا JSON)")) },
            text = {
                OutlinedTextField(
                    value = rawInput,
                    onValueChange = { rawInput = it },
                    label = { Text("vless://  vmess://  trojan://  hy2://  or {\"outbounds\":...}") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.importShareLinks(rawInput); showImportDialog = false }) {
                    Text(tr("Save Servers", "ثبت سرورها"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text(tr("Cancel", "انصراف")) }
            },
        )
    }

    if (confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAll = false },
            title = { Text(tr("Delete all servers?", "حذف همه سرورها؟")) },
            text = { Text(tr("All ${state.profiles.size} imported server profiles will be permanently removed.", "تمام ${state.profiles.size} سرور موجود در لیست به صورت همزمان حذف خواهند شد.")) },
            confirmButton = {
                Button(onClick = { viewModel.deleteAllProfiles(); confirmDeleteAll = false }) {
                    Text(tr("Delete All", "حذف همه"))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAll = false }) { Text(tr("Cancel", "انصراف")) }
            },
        )
    }

    if (showSubDialog) {
        var name by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSubDialog = false },
            title = { Text(tr("Add Subscription URL", "افزودن لینک اشتراک")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(tr("Name", "نام اشتراک")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("https://...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.addSubscription(name, url); showSubDialog = false }) {
                    Text(tr("Save & Sync", "ذخیره و همگام‌سازی"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubDialog = false }) { Text(tr("Cancel", "انصراف")) }
            },
        )
    }

    editingProfile?.let { targetProfile ->
        EditServerProfileDialog(
            profile = targetProfile,
            onSaveQuick = { name, addr, port, secret, sni, transport, path, fp, pubKey, shortId, frag, spoof, fakeSni ->
                viewModel.saveQuickEditedProfile(
                    existing = targetProfile,
                    name = name,
                    address = addr,
                    port = port,
                    secret = secret,
                    sni = sni,
                    transport = transport,
                    pathOrServiceName = path,
                    tlsFingerprint = fp,
                    realityPublicKey = pubKey,
                    realityShortId = shortId,
                    fragmentEnabled = frag,
                    spoofLocalhost40443 = spoof,
                    spoofFakeSni = fakeSni,
                )
                editingProfile = null
            },
            onSaveRawJson = { jsonText, onResult ->
                viewModel.saveRawJsonEditedProfile(targetProfile, jsonText) { res ->
                    onResult(res)
                    if (res.isSuccess) editingProfile = null
                }
            },
            onDismiss = { editingProfile = null },
        )
    }

    if (showBackupDialog) {
        val qrMatrix = remember(backupQrToken) {
            runCatching { ConfigBackupCodec.generateQrMatrix(backupQrToken, 220) }.getOrNull()
        }
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            title = { Text(tr("Cross-Device Backup (QR / JSON)", "بکاپ و انتقال سرورها (QR / JSON)"), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (qrMatrix != null && backupQrToken.length <= 2900) {
                        QrCodeMatrixCanvas(matrix = qrMatrix, size = 196.dp)
                        Text(
                            text = tr("Scan with another pnifox phone/PC, or copy token/JSON below.", "با گوشی یا ویندوز pnifox اسکن کنید یا توکن/JSON زیر را کپی کنید."),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            text = tr("Too large for a single QR code; copy full JSON or compact token below.", "به دلیل تعداد زیاد سرورها، از توکن یا فایل متنی JSON زیر استفاده کنید."),
                            style = MaterialTheme.typography.bodySmall,
                            color = PnifoxSpatialTokens.Warning,
                        )
                    }
                    SpatialTechnicalValueRow(
                        label = tr("Share Token (pnifox://backup/...)", "توکن فشرده بکاپ"),
                        value = backupQrToken,
                    )
                    PnifoxSecondaryButton(
                        text = tr("Copy Full JSON", "کپی کامل JSON"),
                        icon = Icons.Rounded.ContentCopy,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { clipboard.setText(AnnotatedString(backupJsonText)) },
                    )
                    SpatialSettingDivider()
                    OutlinedTextField(
                        value = backupPasteInput,
                        onValueChange = { backupPasteInput = it },
                        label = { Text(tr("Paste JSON or pnifox://backup token", "جای‌گذاری بکاپ JSON یا توکن")) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                PnifoxPrimaryButton(
                    text = tr("Restore Backup", "بازیابی بکاپ"),
                    enabled = backupPasteInput.isNotBlank(),
                    onClick = {
                        viewModel.importBackup(backupPasteInput)
                        showBackupDialog = false
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) { Text(tr("Close", "بستن")) }
            },
        )
    }
}

@Composable
private fun EditServerProfileDialog(
    profile: ProxyProfile,
    onSaveQuick: (
        name: String,
        address: String,
        port: Int,
        secret: String,
        sni: String,
        transport: String,
        pathOrServiceName: String,
        tlsFingerprint: String,
        realityPublicKey: String,
        realityShortId: String,
        fragmentEnabled: Boolean,
        spoofLocalhost40443: Boolean,
        spoofFakeSni: String,
    ) -> Unit,
    onSaveRawJson: (String, (Result<Unit>) -> Unit) -> Unit,
    onDismiss: () -> Unit,
) {
    val isJsonConfig = remember(profile.id, profile.rawUri) { profile.rawUri.trimStart().startsWith("{") }
    var useRawTab by remember { mutableStateOf(false) }

    var name by remember(profile.id) { mutableStateOf(profile.name) }
    var address by remember(profile.id) { mutableStateOf(profile.address) }
    var portText by remember(profile.id) { mutableStateOf(profile.port.toString()) }
    var secret by remember(profile.id) { mutableStateOf(profile.secret) }
    var sni by remember(profile.id) { mutableStateOf(profile.sni) }
    var transport by remember(profile.id) { mutableStateOf(profile.transport) }
    var path by remember(profile.id) { mutableStateOf(profile.pathOrServiceName) }
    var fingerprint by remember(profile.id) { mutableStateOf(profile.tlsFingerprint) }
    var realityPub by remember(profile.id) { mutableStateOf(profile.realityPublicKey) }
    var realitySid by remember(profile.id) { mutableStateOf(profile.realityShortId) }
    var fragmentEnabled by remember(profile.id) { mutableStateOf(profile.fragmentEnabled) }
    var spoofEnabled by remember(profile.id) { mutableStateOf(profile.spoofLocalhost40443) }
    var spoofFakeSni by remember(profile.id) { mutableStateOf(profile.spoofFakeSni) }
    var rawJsonText by remember(profile.id) {
        mutableStateOf(if (isJsonConfig) ShareLinkParser.formatPrettyJson(profile.rawUri) else "")
    }
    var jsonError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Edit Server & SNI Config", "ویرایش سرور و تنظیمات SNI"), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (isJsonConfig) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !useRawTab,
                            onClick = { useRawTab = false },
                            label = { Text(tr("Quick Fields", "ویرایش سریع"), maxLines = 1) },
                            modifier = Modifier.weight(1f),
                        )
                        FilterChip(
                            selected = useRawTab,
                            onClick = { useRawTab = true },
                            label = { Text("Raw JSON", maxLines = 1) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (isJsonConfig && useRawTab) {
                    OutlinedTextField(
                        value = rawJsonText,
                        onValueChange = { rawJsonText = it; jsonError = null },
                        label = { Text("Xray / MASQUE JSON") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        minLines = 10,
                        maxLines = 16,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!jsonError.isNullOrBlank()) {
                        Text(
                            text = jsonError.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                } else {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(tr("Name / Remarks", "نام سرور")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(tr("Address / IP", "آدرس / آی‌پی")) }, singleLine = true, modifier = Modifier.weight(1.7f))
                        OutlinedTextField(value = portText, onValueChange = { portText = it.filter(Char::isDigit) }, label = { Text(tr("Port", "پورت")) }, singleLine = true, modifier = Modifier.weight(0.9f))
                    }
                    OutlinedTextField(value = sni, onValueChange = { sni = it }, label = { Text("SNI / ServerName") }, placeholder = { Text("www.cloudflare.com") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (spoofEnabled || !isJsonConfig) {
                        OutlinedTextField(
                            value = spoofFakeSni,
                            onValueChange = { spoofFakeSni = it },
                            label = { Text(tr("SNI Spoof 40443 Fake SNI (optional)", "SNI جعلی برای تونل 40443 (اختیاری)")) },
                            placeholder = { Text(sni.ifBlank { "www.cloudflare.com" }) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    OutlinedTextField(value = secret, onValueChange = { secret = it }, label = { Text(tr("UUID / Password / Key", "کد UUID یا رمز")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = transport, onValueChange = { transport = it }, label = { Text(tr("Transport", "انتقال")) }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = fingerprint, onValueChange = { fingerprint = it }, label = { Text(tr("Fingerprint", "اثرانگشت")) }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = path, onValueChange = { path = it }, label = { Text(tr("Path / ServiceName", "مسیر WS یا gRPC")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (realityPub.isNotBlank() || transport.equals("tcp", ignoreCase = true) || profile.protocol.name == "VLESS") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = realityPub, onValueChange = { realityPub = it }, label = { Text("Reality PubKey") }, singleLine = true, modifier = Modifier.weight(1.4f))
                            OutlinedTextField(value = realitySid, onValueChange = { realitySid = it }, label = { Text("ShortId") }, singleLine = true, modifier = Modifier.weight(0.8f))
                        }
                    }
                    PnifoxSwitchRow(
                        title = tr("TLS Fragment", "قطعه‌قطعه کردن TLS"),
                        checked = fragmentEnabled,
                        onCheckedChange = { fragmentEnabled = it },
                    )
                    if (!isJsonConfig) {
                        PnifoxSwitchRow(
                            title = tr("Enable SNI Spoof (127.0.0.1:40443)", "فعال‌سازی SNI Spoof روی پورت 40443"),
                            checked = spoofEnabled,
                            onCheckedChange = { spoofEnabled = it },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isJsonConfig && useRawTab) {
                        onSaveRawJson(rawJsonText) { res ->
                            res.onFailure { jsonError = it.message ?: "Invalid JSON config" }
                        }
                    } else {
                        val parsedPort = portText.toIntOrNull()?.coerceIn(1, 65535) ?: profile.port
                        onSaveQuick(
                            name,
                            address,
                            parsedPort,
                            secret,
                            sni,
                            transport,
                            path,
                            fingerprint,
                            realityPub,
                            realitySid,
                            fragmentEnabled,
                            spoofEnabled,
                            spoofFakeSni,
                        )
                    }
                },
            ) {
                Text(tr("Save Changes", "ذخیره تغییرات"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel", "انصراف")) }
        },
    )
}

@Composable
private fun ServerProfileCard(
    profile: ProxyProfile,
    selected: Boolean,
    isTestingPing: Boolean,
    cardPadding: androidx.compose.ui.unit.Dp,
    onSelect: () -> Unit,
    onPing: () -> Unit,
    onEdit: () -> Unit,
    onToggleSpoof: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
) {
    PnifoxCard(
        highlighted = selected,
        containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.11f) else PnifoxSpatialTokens.GlassSurface,
        contentPadding = cardPadding,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Video-inspired active electric blue gradient stripe on selected item
            if (selected) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    PnifoxSpatialTokens.AccentCyan,
                                ),
                            ),
                        ),
                )
                Spacer(Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    val detectedCountry = remember(profile.name) {
                        ir.pnifox.core.model.CountryFlagHelper.extractCountryCode(profile.name)
                    }
                    if (detectedCountry != null) {
                        ir.pnifox.core.ui.PnifoxCountryFlag(
                            locationOrCode = detectedCountry,
                            width = 24.dp,
                            height = 17.dp,
                        )
                        Spacer(Modifier.width(7.dp))
                    }
                    PnifoxBadgePill(
                        text = profile.protocol.displayName,
                        containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onPing, enabled = !isTestingPing, modifier = Modifier.size(38.dp)) {
                        if (isTestingPing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Speed, contentDescription = "Real Delay Test", modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Config", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onTogglePin, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.PushPin, contentDescription = "Pin", tint = if (profile.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (profile.spoofLocalhost40443) {
                        "127.0.0.1:40443 (SNI Spoof) <- ${profile.address}:${profile.port}"
                    } else {
                        "${profile.address}:${profile.port} • ${profile.transport.uppercase()}"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = profile.spoofLocalhost40443,
                        onClick = onToggleSpoof,
                        label = { Text("SNI Spoof 40443", style = MaterialTheme.typography.labelSmall) },
                    )
                    val pingLabel = when {
                        isTestingPing -> tr("Testing...", "در حال تست...")
                        profile.lastPingMs == null -> if (selected) tr("Selected", "انتخاب‌شده") else tr("Tap to select", "لمس برای انتخاب")
                        profile.lastPingMs!! < 0 -> tr("Timeout", "تایم‌اوت")
                        else -> "${profile.lastPingMs} ms"
                    }
                    val pingColor = when {
                        profile.lastPingMs != null && profile.lastPingMs!! in 1..250 -> PnifoxSpatialTokens.Success
                        profile.lastPingMs != null && profile.lastPingMs!! > 250 -> PnifoxSpatialTokens.Warning
                        profile.lastPingMs != null && profile.lastPingMs!! < 0 -> PnifoxSpatialTokens.Error
                        else -> MaterialTheme.colorScheme.primary
                    }
                    PnifoxBadgePill(
                        text = pingLabel,
                        containerColor = pingColor.copy(alpha = 0.16f),
                        contentColor = pingColor,
                    )
                }
            }
        }
    }
}
