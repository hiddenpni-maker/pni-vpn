package ir.pnifox.feature.home

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.pnifox.core.database.PreferencesRepository
import ir.pnifox.core.model.ActiveSectionEngine
import ir.pnifox.core.model.AppSettings
import ir.pnifox.core.model.ConnectionMode
import ir.pnifox.core.model.LogEntry
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import ir.pnifox.core.model.TunnelState
import ir.pnifox.core.ui.CoreLogsModalSheet
import ir.pnifox.core.ui.FoxConnectionMascot
import ir.pnifox.core.ui.LiveActivityLogPanel
import ir.pnifox.core.ui.PnifoxBadgePill
import ir.pnifox.core.ui.PnifoxCard
import ir.pnifox.core.ui.PnifoxConnectButton
import ir.pnifox.core.ui.ResponsiveScreenContainer
import ir.pnifox.core.ui.RulesetsBottomSheet
import ir.pnifox.core.ui.TunnelTelemetryRow
import ir.pnifox.core.ui.responsiveListPadding
import ir.pnifox.core.ui.tr
import ir.pnifox.core.vpn.LogRingBuffer
import ir.pnifox.core.model.NativeBinaryId
import ir.pnifox.core.vpn.NativeBinaryRegistry
import ir.pnifox.core.vpn.NativeProcessManager
import ir.pnifox.core.vpn.VpnController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FirefoxVpnUiState(
    val appSettings: AppSettings = AppSettings(),
    val tunnelState: TunnelState = TunnelState.Disconnected,
    val rxSpeedBps: Long = 0L,
    val txSpeedBps: Long = 0L,
    val sessionRxBytes: Long = 0L,
    val sessionTxBytes: Long = 0L,
    val logs: List<LogEntry> = emptyList(),
    val isTestingPing: Boolean = false,
    val isCoreAvailable: Boolean = true,
    val statusNote: String = "",
)

@HiltViewModel
class FirefoxVpnViewModel @Inject constructor(
    private val preferencesRepo: PreferencesRepository,
    private val vpnController: VpnController,
    private val processManager: NativeProcessManager,
    private val binaryRegistry: NativeBinaryRegistry,
    private val logRingBuffer: LogRingBuffer,
) : ViewModel() {

    private val isTestingPingFlow = MutableStateFlow(false)
    private val statusNoteFlow = MutableStateFlow("")

    private val trafficFlow = combine(vpnController.rxSpeedBps, vpnController.txSpeedBps, vpnController.sessionRxBytes, vpnController.sessionTxBytes) { rx, tx, sRx, sTx -> longArrayOf(rx, tx, sRx, sTx) }

    val uiState: StateFlow<FirefoxVpnUiState> = combine(
        preferencesRepo.appSettingsFlow,
        vpnController.tunnelState,
        trafficFlow,
        logRingBuffer.logsFlow,
        combine(isTestingPingFlow, statusNoteFlow) { p, n -> p to n },
    ) { app, tunnel, traffic, logs, extra ->
        val coreOk = binaryRegistry.inspectAll().firstOrNull { it.binary == NativeBinaryId.FIREFOX_VPN }?.isAvailable ?: false
        FirefoxVpnUiState(
            appSettings = app,
            tunnelState = tunnel,
            rxSpeedBps = traffic[0],
            txSpeedBps = traffic[1],
            sessionRxBytes = traffic[2],
            sessionTxBytes = traffic[3],
            logs = logs.takeLast(80),
            isTestingPing = extra.first,
            isCoreAvailable = coreOk,
            statusNote = extra.second,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FirefoxVpnUiState())

    fun prepareVpnIntent(): Intent? = vpnController.prepareVpnPermissionIntent()

    fun toggleConnect() {
        viewModelScope.launch {
            vpnController.connectOrToggle(ActiveSectionEngine.FIREFOX_VPN)
        }
    }

    fun startAfterPermission() {
        viewModelScope.launch {
            vpnController.startConnection(ActiveSectionEngine.FIREFOX_VPN)
        }
    }

    fun openAccountPanel(onOpenUrl: (String) -> Unit) {
        viewModelScope.launch {
            val ok = processManager.ensureFirefoxPanelDaemon()
            if (ok) {
                statusNoteFlow.value = "پنل حساب موزیلا روی 127.0.0.1:10820 باز شد"
                onOpenUrl("http://127.0.0.1:10820/app/")
            } else {
                statusNoteFlow.value = "هسته libfirefoxvpn.so در این بیلد پیدا نشد"
            }
        }
    }

    fun testActivePing() {
        if (isTestingPingFlow.value) return
        viewModelScope.launch {
            isTestingPingFlow.value = true
            vpnController.refreshActiveRealDelay()
            isTestingPingFlow.value = false
        }
    }

    fun updateApp(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { preferencesRepo.updateAppSettings(transform) }
    }

    fun reconnect() {
        viewModelScope.launch { vpnController.startConnection(ActiveSectionEngine.FIREFOX_VPN) }
    }

    fun clearLogs() = logRingBuffer.clear()
    fun exportLogs(): String = logRingBuffer.exportPlainText()
}

@Composable
fun FirefoxVpnRoute(
    viewModel: FirefoxVpnViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var showGuideDialog by remember { mutableStateOf(false) }
    var showLogsSheet by remember { mutableStateOf(false) }
    var showRulesetsSheet by remember { mutableStateOf(false) }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.startAfterPermission()
        }
    }

    val isConnected = state.tunnelState is TunnelState.Connected &&
        (state.tunnelState as TunnelState.Connected).section == ActiveSectionEngine.FIREFOX_VPN
    val isConnecting = state.tunnelState is TunnelState.Connecting &&
        (state.tunnelState as TunnelState.Connecting).section == ActiveSectionEngine.FIREFOX_VPN

    val onConnect = {
        if (!isConnected && !isConnecting && state.appSettings.connectionMode == ConnectionMode.VPN) {
            val perm = viewModel.prepareVpnIntent()
            if (perm != null) {
                vpnPermissionLauncher.launch(perm)
            } else {
                viewModel.toggleConnect()
            }
        } else {
            viewModel.toggleConnect()
        }
    }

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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = tr("Firefox VPN (Mozilla)", "فایرفاکس VPN (موزیلا)"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            PnifoxBadgePill(text = "50GB / Fastly")
                        }
                        Text(
                            text = tr("Mozilla IP Protection • Fastly HTTP/2 & HTTP/3", "زیرساخت Fastly موزیلا • ۵۰ گیگ رایگان ماهانه"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier.clickable { showGuideDialog = true },
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Text(tr("Guide", "توضیحات"), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier.clickable { showRulesetsSheet = true },
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Shield, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Text(tr("Rules", "قوانین"), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            item {
                PnifoxCard(contentPadding = metrics.cardPadding) {
                    FoxConnectionMascot(
                        tunnelState = state.tunnelState,
                        section = ActiveSectionEngine.FIREFOX_VPN,
                        onSuggestionClick = { _ -> viewModel.openAccountPanel { url -> runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } } },
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("Mozilla Fastly Tunnel", "تونل Fastly فایرفاکس"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (isConnected) {
                                    tr("Connected via 127.0.0.1:10810", "متصل از طریق Fastly HTTP/2-3")
                                } else {
                                    tr("Sign in with Mozilla account first, then tap Connect", "ابتدا با حساب موزیلا وارد شوید، سپس دکمه اتصال را بزنید")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        PnifoxConnectButton(
                            isConnected = isConnected,
                            isConnecting = isConnecting,
                            onClick = onConnect,
                        )
                    }
                }
            }

            item {
                val connected = (state.tunnelState as? TunnelState.Connected)?.takeIf { it.section == ActiveSectionEngine.FIREFOX_VPN }
                TunnelTelemetryRow(
                    rxSpeedBps = state.rxSpeedBps,
                    txSpeedBps = state.txSpeedBps,
                    sessionRxBytes = state.sessionRxBytes,
                    sessionTxBytes = state.sessionTxBytes,
                    pingMs = connected?.pingMs,
                    modeLabel = "Fastly HTTP/2-3",
                    isConnectedForSection = connected != null,
                    isTestingPing = state.isTestingPing,
                    onRetestPing = viewModel::testActivePing,
                    exitIp = connected?.exitIp.orEmpty(),
                    exitLocation = connected?.exitLocation.orEmpty(),
                    networkChangeSummary = connected?.networkChangeSummary.orEmpty(),
                )
            }

            item {
                PnifoxCard(contentPadding = metrics.cardPadding) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AccountCircle, null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = tr("Mozilla Account & Server Panel", "مدیریت حساب موزیلا، حجم و سرورها"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = tr(
                            "Open the local built-in panel (127.0.0.1:10820) to sign in with one or more free Firefox/Mozilla accounts, view remaining 50GB/unlimited quota, test latency, and choose exit location or HTTP/2 vs HTTP/3.",
                            "با زدن دکمه زیر، پنل محلی مدیریت حساب باز می‌شود؛ آنجا می‌توانید با یک یا چند حساب رایگان فایرفاکس (موزیلا) وارد شوید، حجم باقی‌مانده را ببینید، سرورها را پینگ بگیرید و بین HTTP/2 و HTTP/3 انتخاب کنید.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (state.statusNote.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(state.statusNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            viewModel.openAccountPanel { url ->
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.Public, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Sign In & Manage Accounts / Servers", "ورود به حساب موزیلا و انتخاب سرور"))
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                    }
                }
            }

            item {
                LiveActivityLogPanel(
                    tunnelState = state.tunnelState,
                    section = ActiveSectionEngine.FIREFOX_VPN,
                    logs = state.logs,
                    onCopy = { clipboard.setText(AnnotatedString(viewModel.exportLogs())) },
                    onExpandAll = { showLogsSheet = true },
                    cardPadding = metrics.cardPadding,
                )
            }
        }
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            title = { Text(tr("Firefox VPN Guide", "راهنمای فایرفاکس VPN (موزیلا)")) },
            text = {
                Text(
                    text = tr(
                        "• Uses Mozilla's built-in Firefox VPN (IP Protection) over Fastly HTTP/2 & HTTP/3 servers — no VPS needed.\n• Free 50 GB/month per Mozilla account (currently unlimited promo until Jan 31, 2027), with automatic multi-account rotation.\n• Supports web & app ports (TCP 80/443/8080/8443 and UDP 80/443/3478/8080/8443/49152-65534). Great for browsing, Telegram, YouTube & AI; not for games on custom ports or SSH/22.\n• Step 1: Tap 'Sign In & Manage Accounts' and add your Mozilla account.\n• Step 2: Return here and tap Connect — Bypass Iran & Per-App Proxy work automatically.",
                        "• از سرورهای Fastly سرویس رایگان فایرفاکس (موزیلا) با تونل رمزنگاری‌شده HTTP/2 و HTTP/3 استفاده می‌کند و نیازی به خرید سرور ندارد.\n• هر حساب رایگان موزیلا ماهانه ۵۰ گیگابایت حجم دارد (و تا ۳۱ ژانویه ۲۰۲۷ موقتاً نامحدود است) و می‌توانید چند اکانت اضافه کنید تا خودکار جابه‌جا شوند.\n• مناسب وب‌گردی، تلگرام، یوتیوب و هوش مصنوعی (پورت‌های 80/443/8080/8443)؛ برای بازی‌های با پورت خاص یا SSH/22 طراحی نشده است.\n• مرحله ۱: دکمه «ورود به حساب موزیلا» را بزنید و وارد اکانت فایرفاکس خود شوید.\n• مرحله ۲: برگردید و دکمه اتصال را بزنید — Bypass Iran و Per-App Proxy خودکار روی آن اعمال می‌شود.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            confirmButton = {
                TextButton(onClick = { showGuideDialog = false }) {
                    Text(tr("Got it", "متوجه شدم"))
                }
            },
        )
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
            isTunnelConnected = isConnected || isConnecting,
            onApplyAndReconnect = { showRulesetsSheet = false; viewModel.reconnect() },
            onDismiss = { showRulesetsSheet = false },
        )
    }
}
