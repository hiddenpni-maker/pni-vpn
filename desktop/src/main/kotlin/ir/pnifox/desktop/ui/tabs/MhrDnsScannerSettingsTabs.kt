package ir.pnifox.desktop.ui.tabs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.pnifox.core.model.AccentColorPref
import ir.pnifox.core.model.ActiveSectionEngine
import ir.pnifox.core.model.AppLanguage
import ir.pnifox.core.model.DnsEngineType
import ir.pnifox.core.model.DnsInnerProtocol
import ir.pnifox.core.model.DnsTunnelMode
import ir.pnifox.core.model.IranPresetsCatalog
import ir.pnifox.core.model.MhrDefaultSniPool
import ir.pnifox.core.model.MhrMode
import ir.pnifox.core.model.PnifoxUsageGuideCatalog
import ir.pnifox.core.model.ScanStyle
import ir.pnifox.core.model.ThemeModePref
import ir.pnifox.core.model.TunnelState
import ir.pnifox.core.model.UpdateCheckState
import ir.pnifox.desktop.model.WindowsTunnelMode
import ir.pnifox.desktop.ui.DesktopBadgePill
import ir.pnifox.desktop.ui.DesktopCard
import ir.pnifox.desktop.ui.DesktopConnectButton
import ir.pnifox.desktop.ui.DesktopDropdownButton
import ir.pnifox.desktop.ui.DesktopFoxMascot
import ir.pnifox.desktop.ui.DesktopStateHolder
import ir.pnifox.desktop.ui.DesktopSwitchRow
import ir.pnifox.desktop.ui.DesktopUiState
import ir.pnifox.desktop.ui.LocalDesktopLanguage
import ir.pnifox.desktop.ui.dtr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MhrDesktopTab(
    state: DesktopUiState,
    holder: DesktopStateHolder,
) {
    val isFa = LocalDesktopLanguage.current == AppLanguage.PERSIAN
    val clipboard = LocalClipboardManager.current
    val mhr = state.persisted.mhrSettings
    val isConnected = state.tunnelState is TunnelState.Connected && state.tunnelState.section == ActiveSectionEngine.MHR
    val isConnecting = state.tunnelState is TunnelState.Connecting && state.tunnelState.section == ActiveSectionEngine.MHR

    var scriptInput by remember { mutableStateOf("") }
    var customSni by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            val showTunHint = state.persisted.windowsTunnelMode == WindowsTunnelMode.SYSTEM_PROXY &&
                !mhr.proxyOnly &&
                !state.persisted.tunPromptDismissed
            DesktopCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        DesktopFoxMascot(
                            tunnelState = state.tunnelState,
                            section = ActiveSectionEngine.MHR,
                            onFallbackSystemProxy = { holder.connectViaSystemProxyFallback(ActiveSectionEngine.MHR) },
                            onRestartAdmin = { holder.relaunchAsAdmin() },
                            showTunSuggestion = showTunHint,
                            onEnableTunMode = { holder.enableTunAndReconnect(ActiveSectionEngine.MHR) },
                            onDismissTunSuggestion = { holder.dismissTunSuggestion() },
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            MhrMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = mhr.mode == mode,
                                    onClick = { holder.updateMhr { it.copy(mode = mode) } },
                                    label = { Text(if (isFa) mode.labelFa else mode.labelEn) },
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(if (isFa) mhr.mode.descFa else mhr.mode.descEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(16.dp))
                    DesktopConnectButton(
                        isConnected = isConnected,
                        isConnecting = isConnecting,
                        onClick = { holder.toggleConnect(ActiveSectionEngine.MHR) },
                    )
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { showImportDialog = true }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.ContentPaste, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(dtr("Import mhrv-rs://", "ورود کانفیگ"))
                    }
                    val shareCopiedMsg = dtr("Copied mhrv-rs:// share link.", "لینک mhrv-rs:// کپی شد.")
                    OutlinedButton(onClick = {
                        clipboard.setText(AnnotatedString(holder.exportMhrShareLink()))
                        holder.setBanner(shareCopiedMsg)
                    }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.Share, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(dtr("Copy Share Link", "کپی لینک اشتراک"))
                    }
                    DesktopBadgePill(
                        text = if (state.isMhrCaInstalled) dtr("MITM CA Installed ✓", "گواهی CA نصب است ✓") else dtr("CA Not Installed", "گواهی نصب نیست"),
                        containerColor = if (state.isMhrCaInstalled) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (state.isMhrCaInstalled) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(onClick = { holder.installMhrCaCert() }, enabled = !state.isCaActionRunning, shape = RoundedCornerShape(10.dp)) {
                        if (state.isCaActionRunning) CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Rounded.LockOpen, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(dtr("Install CA Cert", "نصب گواهی CA"))
                    }
                    OutlinedButton(onClick = { holder.removeMhrCaCert() }, enabled = !state.isCaActionRunning, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(6.dp))
                        Text(dtr("Remove CA Cert", "حذف گواهی CA"), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // MHR Proxy & Network Settings (HTTP + SOCKS5 ports, Proxy Only vs System Proxy, Share on LAN)
        item {
            DesktopCard {
                Text(dtr("MHR Proxy & Network Settings", "پروکسی و تنظیمات شبکه MHR"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !mhr.proxyOnly,
                        onClick = { holder.updateMhr { it.copy(proxyOnly = false) } },
                        label = { Text(dtr("System Proxy / TUN + Speed Meter", "پروکسی سیستم / TUN + نمایش سرعت")) },
                    )
                    FilterChip(
                        selected = mhr.proxyOnly,
                        onClick = { holder.updateMhr { it.copy(proxyOnly = true) } },
                        label = { Text(dtr("Proxy Only (Manual HTTP & SOCKS5)", "فقط پروکسی (تنظیم دستی مرورگر/تلگرام)")) },
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = mhr.listenPort.toString(),
                        onValueChange = { txt ->
                            txt.filter(Char::isDigit).toIntOrNull()?.let { p ->
                                holder.updateMhr { it.copy(listenPort = p.coerceIn(1024, 65535)) }
                            }
                        },
                        label = { Text(dtr("HTTP Proxy Port", "پورت پروکسی HTTP")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = mhr.socks5Port.toString(),
                        onValueChange = { txt ->
                            txt.filter(Char::isDigit).toIntOrNull()?.let { p ->
                                holder.updateMhr { it.copy(socks5Port = p.coerceIn(1024, 65535)) }
                            }
                        },
                        label = { Text(dtr("SOCKS5 Proxy Port", "پورت پروکسی SOCKS5")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (mhr.listenPort == mhr.socks5Port) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = dtr("HTTP and SOCKS5 ports differ automatically if equal; pick distinct ports (e.g. 8085 & 8086).", "پورت HTTP و SOCKS5 باید متفاوت باشند (مثلاً 8085 و 8086)."),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Spacer(Modifier.height(6.dp))
                DesktopSwitchRow(
                    title = dtr("Share MHR proxy with other devices on my Wi-Fi / network", "اشتراک‌گذاری پروکسی MHR با گوشی/آیفون روی همین شبکه وای‌فای"),
                    subtitle = dtr("Binds MHR HTTP/SOCKS5 on 0.0.0.0 when ON; strictly 127.0.0.1 (safer) when OFF.", "در صورت روشن بودن روی 0.0.0.0 باز می‌شود؛ در حالت خاموش فقط روی localhost امن باقی می‌ماند."),
                    checked = mhr.shareOnLan,
                    onCheckedChange = { c -> holder.updateMhr { it.copy(shareOnLan = c) } },
                )
                val lanIp = state.lanIps.firstOrNull() ?: "127.0.0.1"
                val displayHost = if (mhr.shareOnLan || state.persisted.appSettings.allowLan) lanIp else "127.0.0.1"
                val httpAddr = "$displayHost:${mhr.listenPort}"
                val socksAddr = "$displayHost:${mhr.socks5Port}"
                val httpCopied = dtr("Copied HTTP proxy $httpAddr", "پروکسی HTTP کپی شد: $httpAddr")
                val socksCopied = dtr("Copied SOCKS5 proxy $socksAddr", "پروکسی SOCKS5 کپی شد: $socksAddr")
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { clipboard.setText(AnnotatedString(httpAddr)); holder.setBanner(httpCopied) }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("HTTP: $httpAddr")
                    }
                    OutlinedButton(onClick = { clipboard.setText(AnnotatedString(socksAddr)); holder.setBanner(socksCopied) }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("SOCKS5: $socksAddr")
                    }
                }
            }
        }

        if (mhr.mode != MhrMode.DIRECT) {
            item {
                DesktopCard {
                    Text(dtr("Google Apps Script Relay", "تنظیمات رله گوگل اسکریپت"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = scriptInput,
                            onValueChange = { scriptInput = it },
                            label = { Text(dtr("Deployment URL(s) or Script ID(s)", "لینک یا ID دیپلویمنت")) },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier.weight(1f),
                        )
                        Button(onClick = { holder.addMhrScriptIds(scriptInput); scriptInput = "" }, shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(dtr("Add", "افزودن"))
                        }
                    }
                    if (mhr.scriptIds.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            mhr.scriptIds.forEachIndexed { i, id ->
                                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("#${i + 1} ${id.take(18)}...", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace))
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.Rounded.Close, null, modifier = Modifier.size(15.dp).clickable {
                                            holder.updateMhr { cur -> cur.copy(scriptIds = cur.scriptIds.filterNot { it == id }) }
                                        })
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = mhr.authKey,
                        onValueChange = { v -> holder.updateMhr { it.copy(authKey = v) } },
                        label = { Text(dtr("auth_key (shared secret inside Code.gs)", "کلید امنیتی (auth_key داخل اسکریپت)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item {
            DesktopCard {
                Text(dtr("Google Fronting IP & SNI Tester", "آی‌پی گوگل و تستر SNI"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = mhr.googleIp,
                        onValueChange = { v -> holder.updateMhr { it.copy(googleIp = v) } },
                        label = { Text("google_ip") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = mhr.frontDomain,
                        onValueChange = { v -> holder.updateMhr { it.copy(frontDomain = v) } },
                        label = { Text("front_domain") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(onClick = { holder.autoDetectGoogleIp() }, enabled = !state.isDetectingGoogleIp, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.AutoFixHigh, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(dtr("Auto IP", "تشخیص IP"))
                    }
                    Button(onClick = { holder.testAllSnis() }, enabled = !state.isTestingAllSnis, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.Speed, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.isTestingAllSnis) dtr("Probing...", "تست...") else dtr("Test SNIs", "تست SNIها"))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customSni,
                        onValueChange = { customSni = it },
                        label = { Text(dtr("Add Custom SNI", "افزودن SNI دلخواه")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(onClick = {
                        val s = customSni.trim()
                        if (s.isNotBlank()) holder.updateMhr { it.copy(sniHosts = (it.sniHosts + s).distinct()) }
                        customSni = ""
                    }) { Text(dtr("Add SNI", "افزودن")) }
                    OutlinedButton(onClick = { holder.updateMhr { it.copy(sniHosts = MhrDefaultSniPool.defaults) } }) {
                        Text(dtr("Reset Pool", "بازنشانی"))
                    }
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    mhr.sniHosts.forEach { sni ->
                        val res = state.sniTestResults[sni]
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { holder.updateMhr { it.copy(frontDomain = sni) } },
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(sni, style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace))
                                if (res != null) {
                                    Spacer(Modifier.width(6.dp))
                                    DesktopBadgePill(
                                        text = if (res.ok) "${res.latencyMs}ms" else "Fail",
                                        containerColor = if (res.ok) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                                        contentColor = if (res.ok) Color(0xFF10B981) else MaterialTheme.colorScheme.error,
                                    )
                                }
                                IconButton(onClick = { holder.testSingleSni(sni) }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Rounded.Speed, null, modifier = Modifier.size(14.dp))
                                }
                                IconButton(onClick = { holder.updateMhr { cur -> cur.copy(sniHosts = cur.sniHosts.filterNot { it == sni }) } }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Rounded.Close, null, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            DesktopCard {
                Text(dtr("Setup Guide & Code.gs Copy", "آموزش راه‌اندازی MHR + دریافت کد"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = dtr(
                        "1. If script.google.com is blocked, connect Mode = Direct first.\n2. Visit script.google.com -> New project -> paste Code.gs -> set AUTH_KEY -> Deploy Web app (Access: Anyone).\n3. Paste Deployment ID & AUTH_KEY above -> click 'Install Windows CA Cert' -> Connect!",
                        "۱. اگر سایت script.google.com باز نمی‌شود، اول با حالت Direct وصل شوید.\n۲. در script.google.com پروژه جدید بسازید و کد Code.gs را جایگزین کنید، AUTH_KEY بگذارید و Web app (دسترسی Anyone) را Deploy کنید.\n۳. ID و AUTH_KEY را بالا وارد کنید، دکمه «نصب گواهی CA ویندوز» را بزنید و متصل شوید!",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(8.dp))
                val codeGsCopiedMsg = dtr("Copied Code.gs to clipboard!", "کد Code.gs کپی شد!")
                val codeFullGsCopiedMsg = dtr("Copied CodeFull.gs to clipboard!", "کد CodeFull.gs کپی شد!")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        clipboard.setText(AnnotatedString(holder.readMhrScript(fullTunnel = false)))
                        holder.setBanner(codeGsCopiedMsg)
                    }) {
                        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Code.gs")
                    }
                    OutlinedButton(onClick = {
                        clipboard.setText(AnnotatedString(holder.readMhrScript(fullTunnel = true)))
                        holder.setBanner(codeFullGsCopiedMsg)
                    }) {
                        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy CodeFull.gs")
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        var raw by remember { mutableStateOf(clipboard.getText()?.text.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import mhrv-rs://") },
            text = { OutlinedTextField(value = raw, onValueChange = { raw = it }, minLines = 3, modifier = Modifier.fillMaxWidth()) },
            confirmButton = { Button(onClick = { holder.importMhrShareLink(raw); showImportDialog = false }) { Text(dtr("Import", "ورود")) } },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text(dtr("Cancel", "انصراف")) } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DnsDesktopTab(
    state: DesktopUiState,
    holder: DesktopStateHolder,
) {
    val isFa = LocalDesktopLanguage.current == AppLanguage.PERSIAN
    val dns = state.persisted.dnsSettings
    val isConnected = state.tunnelState is TunnelState.Connected && state.tunnelState.section == ActiveSectionEngine.DNS
    val isConnecting = state.tunnelState is TunnelState.Connecting && state.tunnelState.section == ActiveSectionEngine.DNS
    var customScanIps by remember { mutableStateOf("") }
    val showTunHint = state.persisted.windowsTunnelMode == WindowsTunnelMode.SYSTEM_PROXY && !state.persisted.tunPromptDismissed

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            DesktopCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        DesktopFoxMascot(
                            tunnelState = state.tunnelState,
                            section = ActiveSectionEngine.DNS,
                            onFallbackSystemProxy = { holder.connectViaSystemProxyFallback(ActiveSectionEngine.DNS) },
                            onRestartAdmin = { holder.relaunchAsAdmin() },
                            showTunSuggestion = showTunHint,
                            onEnableTunMode = { holder.enableTunAndReconnect(ActiveSectionEngine.DNS) },
                            onDismissTunSuggestion = { holder.dismissTunSuggestion() },
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            DnsEngineType.entries.forEach { et ->
                                FilterChip(
                                    selected = dns.engineType == et,
                                    onClick = { holder.updateDns { it.copy(engineType = et) } },
                                    label = { Text(if (isFa) et.labelFa else et.labelEn) },
                                )
                            }
                            ir.pnifox.desktop.ui.DesktopInfoPopupButton(
                                title = dtr("DNS Modes & Scanner Guide", "راهنمای بخش DNS و اسکنر"),
                                body = dtr(
                                    "• Auto DNS Firewall Tunnel: Connects automatically without needing a custom DNSTT key.\n\n• DNSTT Anti-Censorship Tunnel: Tunnels traffic inside encrypted DNS queries (Port 53) for severe shutdowns; adjust Multi-Frequency (1-8 channels) below for higher speed.\n\n• Anti-Sanction DNS Changer: Zero-speed-loss DNS switch for games & sanctioned services (Shecan, Electro, 403, Radar). Does NOT unblock filtered sites.\n\n• Port-53 Scanner: Ranks clean anti-sanction DNSes by real UDP/53 latency in DNS Changer mode, and detects ISP 10.10.34.x poisoning in Tunnel modes.",
                                    "• تونل از فایروال DNS (خودکار): بدون نیاز به سرور یا کلید اختصاصی، به‌صورت خودکار متصل می‌شود.\n\n• تونل ضدفیلتر DNSTT: برای زمان‌های محدودیت شدید اینترنت؛ ترافیک را داخل کوئری‌های DNS رمزنگاری‌شده می‌فرستد. می‌توانید تعداد کانال‌های چندفرکانسه (۱ تا ۸) را برای سرعت بهتر تنظیم کنید.\n\n• فقط تغییر DNS ضدتحریم (مناسب گیم): بدون افت سرعت فقط DNS سیستم را تغییر می‌دهد تا تحریم بازی‌ها و سرویس‌ها رفع شود (برای رفع فیلتر یوتیوب/تلگرام نیست).\n\n• اسکنر پورت ۵۳: در حالت تغییر DNS، سرعت واقعی DNSهای ضدتحریم (شکن، الکترو، ۴۰۳، رادار، بگذر...) را رتبه‌بندی می‌کند؛ در حالت‌های تونل، مسموم‌سازی اپراتور (10.10.34.x) را بررسی می‌کند.",
                                ),
                            )
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    DesktopConnectButton(
                        isConnected = isConnected,
                        isConnecting = isConnecting,
                        onClick = { holder.toggleConnect(ActiveSectionEngine.DNS) },
                    )
                }
            }
        }

        item {
            DesktopCard {
                Text(dtr("DNS Resolver Presets", "پیش‌تنظیم‌های سرور DNS"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                val activePreset = IranPresetsCatalog.dnsPresets.firstOrNull { it.id == dns.selectedPresetId } ?: IranPresetsCatalog.dnsPresets.first()
                DesktopDropdownButton(
                    label = dtr("DNS Server List", "لیست سرورهای DNS"),
                    selectedText = "${if (isFa) activePreset.titleFa else activePreset.titleEn} (${activePreset.address})",
                    options = IranPresetsCatalog.dnsPresets,
                    selectedItem = activePreset,
                    optionLabel = { p -> "${if (isFa) p.titleFa else p.titleEn} (${p.address})" },
                    onSelect = { preset ->
                        holder.updateDns {
                            it.copy(
                                selectedPresetId = preset.id,
                                mode = preset.mode,
                                resolverAddress = preset.address,
                                secondaryResolverAddress = ir.pnifox.core.vpn.DnsE2EScanner.pairedSecondaryFor(preset.address),
                            )
                        }
                    },
                )
                Spacer(Modifier.height(8.dp))
                DesktopDropdownButton(
                    label = dtr("DNS Protocol", "پروتکل DNS"),
                    selectedText = "${dns.mode.label} — ${if (isFa) dns.mode.subtitleFa else dns.mode.subtitleEn}",
                    options = DnsTunnelMode.entries,
                    selectedItem = dns.mode,
                    optionLabel = { m -> "${m.label} — ${if (isFa) m.subtitleFa else m.subtitleEn}" },
                    onSelect = { m -> holder.updateDns { it.copy(mode = m) } },
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dns.resolverAddress,
                        onValueChange = { v -> holder.updateDns { it.copy(resolverAddress = v) } },
                        label = { Text(dtr("Primary DNS (Preferred)", "DNS اول / اصلی")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = dns.secondaryResolverAddress,
                        onValueChange = { v -> holder.updateDns { it.copy(secondaryResolverAddress = v) } },
                        label = { Text(dtr("Alternate DNS (Failover, Optional)", "DNS دوم / جایگزین (پشتیبان اختیاری)")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (dns.engineType == DnsEngineType.CUSTOM_DNSTT) {
            item {
                DesktopCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(dtr("Custom DNSTT / SlowDNS Credentials", "مشخصات سرور DNSTT / SlowDNS"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(dtr("Channels:", "کانال موازی:"), style = MaterialTheme.typography.labelMedium)
                            OutlinedButton(
                                onClick = { holder.updateDns { it.copy(tunnelFrequency = (it.tunnelFrequency - 1).coerceAtLeast(1)) } },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            ) { Text("-") }
                            Text(dns.tunnelFrequency.toString(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            OutlinedButton(
                                onClick = { holder.updateDns { it.copy(tunnelFrequency = (it.tunnelFrequency + 1).coerceAtMost(8)) } },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            ) { Text("+") }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dns.nameserver,
                            onValueChange = { v -> holder.updateDns { it.copy(nameserver = v) } },
                            label = { Text("Nameserver Domain") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = dns.publicKeyHex,
                            onValueChange = { v -> holder.updateDns { it.copy(publicKeyHex = v) } },
                            label = { Text("Public Key (Hex)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DnsInnerProtocol.entries.forEach { proto ->
                            FilterChip(
                                selected = dns.innerProtocol == proto,
                                onClick = { holder.updateDns { it.copy(innerProtocol = proto) } },
                                label = { Text(proto.label) },
                            )
                        }
                    }
                    if (dns.innerProtocol == DnsInnerProtocol.SSH) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = dns.sshUsername, onValueChange = { v -> holder.updateDns { it.copy(sshUsername = v) } }, label = { Text("SSH Username") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = dns.sshPassword, onValueChange = { v -> holder.updateDns { it.copy(sshPassword = v) } }, label = { Text("SSH Password") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { holder.testPort53AndTxt() }, enabled = !state.isProbingDns) {
                            Text(if (state.isProbingDns) dtr("Probing...", "در حال تست...") else dtr("Test UDP/53 & TXT", "تست پورت ۵۳ و TXT"))
                        }
                        if (state.dnsProbeStatus.isNotBlank()) {
                            Text(state.dnsProbeStatus, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Zero-ICMP Port-53 End-to-End DNS Scanner (rejects 10.10.34.34-36 sinkhole poisoning)
        item {
            DesktopCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            dtr("Zero-ICMP Port-53 E2E DNS Scanner", "اسکنر واقعی پورت ۵۳ DNS (بدون پینگ ICMP)"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            dtr(
                                "Tests real UDP/53 resolution instead of ICMP ping and detects ISP DNS poisoning (10.10.34.34-36).",
                                "به جای پینگ عادی، رزولوشن واقعی روی پورت ۵۳ را می‌سنجد و سرورهای مسموم (10.10.34.x) را جدا می‌کند.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = { holder.runDnsE2EScan(customScanIps) },
                        enabled = !state.isScanningDnsE2e,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        if (state.isScanningDnsE2e) CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.isScanningDnsE2e) dtr("Scanning...", "در حال اسکن...") else dtr("Scan Clean DNS", "اسکن DNS سالم"))
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = customScanIps,
                    onValueChange = { customScanIps = it },
                    label = { Text(dtr("Extra Custom Resolver IPs (comma-separated, optional)", "آی‌پی‌های دلخواه اضافه (با کاما جدا کنید)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state.dnsE2eProgressText.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(state.dnsE2eProgressText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                if (state.dnsE2eResults.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.dnsE2eResults.forEach { res ->
                            val statusColor = when {
                                res.isPoisoned -> Color(0xFFEF4444)
                                res.isReachable -> Color(0xFF10B981)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${res.label} (${res.ip})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (isFa) res.statusNoteFa else res.statusNoteEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor,
                                        )
                                    }
                                    if (res.isReachable) {
                                        Text("${res.latencyMs}ms", style = MaterialTheme.typography.labelMedium, color = statusColor, fontWeight = FontWeight.Bold)
                                    }
                                    if (res.isReachable && !res.isPoisoned) {
                                        OutlinedButton(
                                            onClick = {
                                                holder.updateDns { it.copy(mode = DnsTunnelMode.UDP, resolverAddress = "${res.ip}:53", secondaryResolverAddress = ir.pnifox.core.vpn.DnsE2EScanner.pairedSecondaryFor(res.ip)) }
                                                holder.updateGaming { it.copy(selectedDnsIp = res.ip) }
                                                holder.setBanner("Applied clean DNS ${res.ip}:53")
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                        ) {
                                            Text(dtr("Apply", "اعمال"), style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScannerDesktopTab(
    state: DesktopUiState,
    holder: DesktopStateHolder,
) {
    val isFa = LocalDesktopLanguage.current == AppLanguage.PERSIAN
    var provider by remember { mutableStateOf("cloudflare" to "cf_v4.txt") }
    var scanStyle by remember { mutableStateOf(ScanStyle.TURBO_FAST) }
    var sni by remember { mutableStateOf("speed.cloudflare.com") }
    var customTargets by remember { mutableStateOf("") }
    var countFloat by remember { mutableStateOf(80f) }
    var gentleMode by remember { mutableStateOf(true) }
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current

    val providers = listOf(
        "cloudflare" to "cf_v4.txt",
        "warp" to "warp_cidrs.txt",
        "fastly" to "fastly_v4.txt",
        "gcore" to "gcore_v4.txt",
        "akamai" to "akamai_v4.txt",
        "ipv6" to "cf_v6.txt",
    )

    val aether = state.persisted.aetherSettings
    val hasAppliedIp = aether.endpointIp.isNotBlank() || aether.psiphonCdnFrontingIps.isNotBlank()

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            DesktopCard {
                Text(dtr("Multi-CDN Clean IP Scanner", "اسکنر آی‌پی تمیز (وارپ / کلودفلر / اکامای)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DesktopDropdownButton(
                        label = "CDN",
                        selectedText = provider.first.uppercase(),
                        options = providers,
                        selectedItem = provider,
                        optionLabel = { it.first.uppercase() },
                        onSelect = {
                            provider = it
                            sni = when (it.first) {
                                "akamai" -> "www.akamai.com"
                                "fastly" -> "www.fastly.com"
                                "gcore" -> "gcore.com"
                                "warp" -> "consumer-masque.cloudflareclient.com"
                                else -> "speed.cloudflare.com"
                            }
                        },
                        icon = Icons.Rounded.Radar,
                    )
                    DesktopDropdownButton(
                        label = dtr("Style", "سبک اسکن"),
                        selectedText = if (isFa) scanStyle.labelFa else scanStyle.labelEn,
                        options = ScanStyle.entries,
                        selectedItem = scanStyle,
                        optionLabel = { if (isFa) it.labelFa else it.labelEn },
                        onSelect = { scanStyle = it },
                    )
                    if (hasAppliedIp) {
                        OutlinedButton(
                            onClick = { holder.clearAllAppliedIps() },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Rounded.Close, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(dtr("Clear Applied IPs", "پاک کردن IPهای اعمال‌شده"), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sni, onValueChange = { sni = it }, label = { Text("TLS SNI") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = customTargets, onValueChange = { customTargets = it }, label = { Text(dtr("Custom IPs / CIDRs (optional)", "رنج IP دلخواه (اختیاری)")) }, singleLine = true, modifier = Modifier.weight(1.4f))
                }
                Spacer(Modifier.height(6.dp))
                Text(dtr("Diverse Sample IPs: ${countFloat.toInt()}", "تعداد تست متنوع: ${countFloat.toInt()}"), style = MaterialTheme.typography.labelMedium)
                Slider(value = countFloat, onValueChange = { countFloat = it }, valueRange = 20f..250f)
                DesktopSwitchRow(
                    title = dtr("Gentle ISP Mode (6 workers)", "حالت ملایم ضدبلاک اپراتور"),
                    checked = gentleMode,
                    onCheckedChange = { gentleMode = it },
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!state.isScanning) {
                        Button(onClick = { holder.startScan(provider.first, provider.second, customTargets, sni, countFloat.toInt(), scanStyle, gentleMode) }) {
                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(dtr("Start Scan", "شروع اسکن"), maxLines = 1)
                        }
                    } else {
                        Button(onClick = { holder.stopScan() }) {
                            Icon(Icons.Rounded.Stop, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(dtr("Stop", "توقف"), maxLines = 1)
                        }
                    }
                    if (state.scanProgressText.isNotBlank()) {
                        Text(state.scanProgressText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    val healthyIps = state.scanResults.filter { it.lossPct <= 35.0 }.take(25).map { it.ip }
                    if (healthyIps.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { holder.applyScannedIpsToPsiphonCdn(healthyIps, provider.first) },
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(dtr("Apply Top ${healthyIps.size} to Akamai", "اعمال ${healthyIps.size} IP به اکامای"), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(androidx.compose.ui.text.AnnotatedString(healthyIps.joinToString("\n")))
                                holder.setBanner(if (isFa) "لیست TXT کپی شد." else "Copied TXT IP list.")
                            },
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(dtr("Copy TXT", "کپی TXT"), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val csv = ir.pnifox.core.vpn.JvmCdnScanner.exportResultsCsv(state.scanResults.take(50))
                                clipboard.setText(androidx.compose.ui.text.AnnotatedString(csv))
                                holder.setBanner(if (isFa) "خروجی CSV کپی شد." else "Copied CSV results.")
                            },
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(dtr("Copy CSV", "کپی CSV"), maxLines = 1)
                        }
                    }
                }
            }
        }

        items(state.scanResults.take(40)) { res ->
            DesktopCard(padding = 10.dp) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    DesktopBadgePill(
                        text = res.grade,
                        containerColor = if (res.grade in listOf("S+", "A")) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (res.grade in listOf("S+", "A")) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("${res.ip}:${res.port}", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${res.latencyMs}ms • Loss ${res.lossPct.toInt()}% • Jitter ${res.jitterMs}ms", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { holder.applyScannedIp(res.ip, res.port) }, shape = RoundedCornerShape(8.dp)) {
                        Text(dtr("Apply IP", "اعمال IP"), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                    Spacer(Modifier.width(6.dp))
                    OutlinedButton(onClick = { holder.applyScannedIpsToPsiphonCdn(listOf(res.ip), provider.first) }, shape = RoundedCornerShape(8.dp)) {
                        Text(dtr("Akamai", "اکامای"), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDesktopTab(
    state: DesktopUiState,
    holder: DesktopStateHolder,
) {
    val isFa = LocalDesktopLanguage.current == AppLanguage.PERSIAN
    val app = state.persisted.appSettings

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Windows Connection Mode (System Proxy vs Wintun TUN)
        item {
            DesktopCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(dtr("Windows Connection Mode", "نحوه اتصال در ویندوز"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    DesktopBadgePill(
                        text = if (state.isAdmin) dtr("Running as Admin ✓", "اجرا با دسترسی ادمین ✓") else dtr("Standard User", "کاربر عادی"),
                        containerColor = if (state.isAdmin) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (state.isAdmin) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WindowsTunnelMode.entries.forEach { m ->
                        FilterChip(
                            selected = state.persisted.windowsTunnelMode == m,
                            onClick = { holder.setWindowsTunnelMode(m) },
                            label = { Text(if (isFa) m.labelFa else m.labelEn) },
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isFa) state.persisted.windowsTunnelMode.descFa else state.persisted.windowsTunnelMode.descEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.persisted.windowsTunnelMode == WindowsTunnelMode.TUN_WINTUN && !state.isAdmin) {
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { holder.relaunchAsAdmin() }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.AdminPanelSettings, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(dtr("Restart pnifox as Administrator", "اجرای مجدد به عنوان ادمین"))
                    }
                }
            }
        }

        // 2. Language, Theme & Accent
        item {
            DesktopCard {
                Text(dtr("Language, Theme & Appearance", "زبان و ظاهر برنامه"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DesktopDropdownButton(
                        label = dtr("Language", "زبان"),
                        selectedText = app.language.displayLabel,
                        options = AppLanguage.entries,
                        selectedItem = app.language,
                        optionLabel = { it.displayLabel },
                        onSelect = { lang -> holder.updateApp { it.copy(language = lang, hasSelectedLanguage = true) } },
                    )
                    val themeOpts = ThemeModePref.entries.filter { it != ThemeModePref.SYSTEM }
                    DesktopDropdownButton(
                        label = dtr("Theme", "پوسته"),
                        selectedText = if (isFa) app.themeMode.labelFa else app.themeMode.labelEn,
                        options = themeOpts,
                        selectedItem = app.themeMode,
                        optionLabel = { if (isFa) it.labelFa else it.labelEn },
                        onSelect = { tm -> holder.updateApp { it.copy(themeMode = tm) } },
                    )
                    DesktopDropdownButton(
                        label = dtr("Accent", "رنگ اصلی"),
                        selectedText = if (isFa) app.accentColor.labelFa else app.accentColor.labelEn,
                        options = AccentColorPref.entries,
                        selectedItem = app.accentColor,
                        optionLabel = { if (isFa) it.labelFa else it.labelEn },
                        onSelect = { ac -> holder.updateApp { it.copy(accentColor = ac) } },
                    )
                }
            }
        }

        // 3. Rulesets
        item {
            DesktopCard {
                Text(dtr("Rulesets · Whitelist Iran & AdBlock", "قوانین مسیریابی · وایت‌لیست ایران و AdBlock"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                DesktopSwitchRow(
                    title = dtr("Auto-Reconnect on Internet Drop / Network Change", "اتصال مجدد خودکار هنگام قطع و وصل اینترنت"),
                    subtitle = dtr("Automatically refreshes the tunnel when Wi-Fi/hotspot reconnects without manual Off/On.", "اگر اینترنت قطع و دوباره وصل شد، برنامه خودش اتصال را رفرش و مجددا برقرار می‌کند."),
                    checked = app.autoReconnectOnNetworkChange,
                    onCheckedChange = { c -> holder.updateApp { it.copy(autoReconnectOnNetworkChange = c) } },
                )
                DesktopSwitchRow(dtr("Whitelist Iran Sites (Bypass VPN)", "عبور مستقیم سایت‌های ایرانی و بانکی"), checked = app.bypassIranEnabled, onCheckedChange = { c -> holder.updateApp { it.copy(bypassIranEnabled = c) } })
                DesktopSwitchRow(dtr("Block Ads & Trackers (AdBlock)", "بلاک کردن تبلیغات"), checked = app.blockAdsEnabled, onCheckedChange = { c -> holder.updateApp { it.copy(blockAdsEnabled = c) } })
                DesktopSwitchRow(dtr("Bypass Private LAN / Router", "عبور مستقیم شبکه محلی و مودم"), checked = app.bypassPrivateLanEnabled, onCheckedChange = { c -> holder.updateApp { it.copy(bypassPrivateLanEnabled = c) } })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = app.customDirectRules, onValueChange = { v -> holder.updateApp { it.copy(customDirectRules = v) } }, label = { Text(dtr("Custom Direct Rules", "دامنه/IP مستقیم")) }, minLines = 2, maxLines = 4, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = app.customBlockRules, onValueChange = { v -> holder.updateApp { it.copy(customBlockRules = v) } }, label = { Text(dtr("Custom Block Rules", "دامنه/IP مسدود")) }, minLines = 2, maxLines = 4, modifier = Modifier.weight(1f))
                }
            }
        }

        // 3b. Per-App Proxy (Windows WinTUN Split Tunneling by Process .exe)
        item {
            var procSearch by remember { mutableStateOf("") }
            var manualProc by remember { mutableStateOf("") }
            var runningProcs by remember {
                mutableStateOf(
                    runCatching {
                        ProcessHandle.allProcesses()
                            .map { it.info().command().orElse("") }
                            .filter { it.isNotBlank() }
                            .map { java.io.File(it).name }
                            .filter { it.endsWith(".exe", ignoreCase = true) }
                            .distinct()
                            .sorted()
                            .toList()
                    }.getOrDefault(emptyList()),
                )
            }
            DesktopCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Apps, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(dtr("Per-App Proxy (WinTUN Split Tunneling)", "پروکسی جداگانه برنامه‌ها (Per-App Proxy در WinTUN)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = {
                        runningProcs = runCatching {
                            ProcessHandle.allProcesses()
                                .map { it.info().command().orElse("") }
                                .filter { it.isNotBlank() }
                                .map { java.io.File(it).name }
                                .filter { it.endsWith(".exe", ignoreCase = true) }
                                .distinct()
                                .sorted()
                                .toList()
                        }.getOrDefault(emptyList())
                    }) { Icon(Icons.Rounded.Refresh, null) }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !app.perAppProxyEnabled,
                        onClick = { holder.updateApp { it.copy(perAppProxyEnabled = false) } },
                        label = { Text(dtr("Off (All Apps)", "خاموش (همه)")) },
                    )
                    FilterChip(
                        selected = app.perAppProxyEnabled && app.perAppWhitelistMode,
                        onClick = { holder.updateApp { it.copy(perAppProxyEnabled = true, perAppWhitelistMode = true) } },
                        label = { Text(dtr("Allow Only (Tunnel)", "فقط مجازها (تونل)")) },
                    )
                    FilterChip(
                        selected = app.perAppProxyEnabled && !app.perAppWhitelistMode,
                        onClick = { holder.updateApp { it.copy(perAppProxyEnabled = true, perAppWhitelistMode = false) } },
                        label = { Text(dtr("Bypass (Direct)", "مستثنی (مستقیم)")) },
                    )
                }
                if (app.perAppProxyEnabled) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = procSearch,
                            onValueChange = { procSearch = it },
                            label = { Text(dtr("Search running apps (.exe)...", "جستجوی برنامه در حال اجرا...")) },
                            leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(16.dp)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = manualProc,
                            onValueChange = { manualProc = it },
                            label = { Text(dtr("Add .exe (e.g. chrome.exe)", "افزودن دستی (مثلاً chrome.exe)")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                val clean = manualProc.trim()
                                if (clean.isNotBlank()) {
                                    holder.updateApp { it.copy(perAppPackages = it.perAppPackages + clean) }
                                    manualProc = ""
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                        ) { Text(dtr("Add", "افزودن")) }
                    }
                    if (app.perAppPackages.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            app.perAppPackages.sorted().forEach { proc ->
                                FilterChip(
                                    selected = true,
                                    onClick = { holder.updateApp { it.copy(perAppPackages = it.perAppPackages - proc) } },
                                    label = { Text("$proc ×", style = MaterialTheme.typography.labelSmall) },
                                )
                            }
                            TextButton(onClick = { holder.updateApp { it.copy(perAppPackages = emptySet()) } }) {
                                Text(dtr("Clear All", "پاک کردن همه"), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    val filteredProcs = remember(runningProcs, procSearch, app.perAppPackages) {
                        val q = procSearch.trim().lowercase()
                        runningProcs
                            .filter { it !in app.perAppPackages && (q.isEmpty() || it.lowercase().contains(q)) }
                            .take(18)
                    }
                    if (filteredProcs.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            filteredProcs.forEach { proc ->
                                FilterChip(
                                    selected = false,
                                    onClick = { holder.updateApp { it.copy(perAppPackages = it.perAppPackages + proc) } },
                                    label = { Text("+ $proc", style = MaterialTheme.typography.labelSmall) },
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Hotspot / LAN Sharing
        item {
            DesktopCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WifiTethering, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(dtr("Allow LAN / Share Windows VPN to Phone/iPhone", "اشتراک VPN کامپیوتر روی گوشی و آیفون"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = { holder.refreshLanIps() }) { Icon(Icons.Rounded.Refresh, null) }
                }
                DesktopSwitchRow(dtr("Allow LAN Connections (0.0.0.0)", "باز کردن پورت روی شبکه محلی (Allow LAN)"), checked = app.allowLan, onCheckedChange = { c -> holder.updateApp { it.copy(allowLan = c) } })
                val ip = state.lanIps.firstOrNull() ?: "192.168.x.x"
                Text(
                    text = dtr(
                        "Detected PC LAN IP: ${state.lanIps.joinToString(", ").ifBlank { "Turn on Wi-Fi / Hotspot" }}\nOn iPhone/Android (same Wi-Fi): Manual HTTP Proxy -> $ip:${app.httpProxyPort} (SOCKS5: ${state.persisted.aetherSettings.localSocksPort})",
                        "IP کامپیوتر در شبکه: ${state.lanIps.joinToString(", ").ifBlank { "به وای‌فای یا هات‌اسپات وصل شوید" }}\nدر گوشی یا آیفون (متصل به همین مودم/هات‌اسپات): HTTP Proxy -> $ip:${app.httpProxyPort}",
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 5. App Updates & Telegram
        item {
            DesktopCard {
                Text(dtr("App Updates & Community", "به‌روزرسانی برنامه و کانال تلگرام"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                DesktopSwitchRow(dtr("Auto-check updates on launch", "بررسی خودکار آپدیت هنگام باز شدن"), checked = app.autoCheckUpdates, onCheckedChange = { c -> holder.updateApp { it.copy(autoCheckUpdates = c) } })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(dtr("Installed: v${state.appVersion}", "نسخه نصب‌شده: v${state.appVersion}"), modifier = Modifier.weight(1f))
                    val stMsg = when (val u = state.updateState) {
                        is UpdateCheckState.UpToDate -> dtr("Up to date ✓", "به‌روز است ✓")
                        is UpdateCheckState.UpdateAvailable -> dtr("New release: ${u.info.latestTag}", "نسخه جدید: ${u.info.latestTag}")
                        is UpdateCheckState.Checking -> dtr("Checking...", "در حال بررسی...")
                        is UpdateCheckState.Error -> u.message
                        UpdateCheckState.Idle -> ""
                    }
                    if (stMsg.isNotBlank()) DesktopBadgePill(stMsg)
                    Button(onClick = { holder.checkForUpdates() }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.SystemUpdate, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(dtr("Check Updates", "بررسی آپدیت"))
                    }
                    OutlinedButton(onClick = { holder.openTelegramChannel() }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.Send, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("@otaqe_pni")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(14.dp))
                    }
                }
                val avail = state.updateState as? UpdateCheckState.UpdateAvailable
                if (avail != null) {
                    val dl = state.updateDownloadState
                    val isDownloading = dl is ir.pnifox.core.model.UpdateDownloadState.Downloading
                    Spacer(Modifier.height(8.dp))
                    when (dl) {
                        is ir.pnifox.core.model.UpdateDownloadState.Downloading -> {
                            val pct = (dl.progress * 100f).toInt()
                            val doneMb = String.format(java.util.Locale.US, "%.1f", dl.downloadedBytes / 1048576.0)
                            val totMb = if (dl.totalBytes > 0L) String.format(java.util.Locale.US, "%.1f", dl.totalBytes / 1048576.0) else "..."
                            LinearProgressIndicator(progress = { dl.progress }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(4.dp))
                            Text(dtr("Downloading: $pct% ($doneMb / $totMb MB)", "در حال دانلود مستقیم: $pct% ($doneMb از $totMb مگابایت)"), style = MaterialTheme.typography.labelSmall)
                            Spacer(Modifier.height(6.dp))
                        }
                        is ir.pnifox.core.model.UpdateDownloadState.Error -> {
                            Text(dl.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                            Spacer(Modifier.height(6.dp))
                        }
                        else -> Unit
                    }
                    Button(
                        enabled = !isDownloading,
                        onClick = { holder.downloadAndInstallUpdate(avail.info) },
                    ) {
                        Icon(Icons.Rounded.Download, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isDownloading) dtr("Downloading...", "در حال دانلود...") else dtr("Download & Install ${avail.info.latestTag}", "دانلود و نصب مستقیم ${avail.info.latestTag}"))
                    }
                }
            }
        }

        // Security Protection Summary Card
        item {
            DesktopCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, null, tint = Color(0xFF10B981))
                    Spacer(Modifier.width(8.dp))
                    Text(dtr("Security & Privacy Protection", "تضمین امنیت و حریم خصوصی"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = dtr(
                        "• User-only NTFS ACLs on %APPDATA%\\pnifox\n• Zero-byte wipe of temporary configs on disconnect\n• Strict 127.0.0.1 bind unless Allow LAN is explicitly enabled\n• Random per-session Bearer secret on internal Clash API\n• Secret redaction in Live Core Logs & strict TLS verification",
                        "• محدودسازی دسترسی پوشه %APPDATA%\\pnifox فقط به کاربر فعلی ویندوز\n• پاکسازی امن فایل‌های موقت تنظیمات هنگام قطع اتصال\n• باز نشدن پورت روی شبکه مگر با روشن کردن صریح Allow LAN\n• توکن تصادفی هر نشست برای کنترلر داخلی\n• سانسور خودکار کلیدها و پسوردها در کنسول لاگ",
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 6. Bundled Core Binaries Status
        item {
            DesktopCard {
                Text(dtr("Windows Native Cores Status", "وضعیت فایل‌های هسته ویندوز"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                state.binaries.forEach { bin ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bin.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(bin.role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        DesktopBadgePill(
                            text = if (bin.available) dtr("Ready", "آماده") else dtr("Missing", "یافت نشد"),
                            containerColor = if (bin.available) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                            contentColor = if (bin.available) Color(0xFF10B981) else MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }

        // 7. Usage Guides
        item {
            DesktopCard {
                Text(dtr("Simple Usage Guides", "آموزش ساده استفاده از بخش‌ها"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                PnifoxUsageGuideCatalog.cards.forEach { card ->
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            DesktopBadgePill(if (isFa) card.badgeFa else card.badgeEn)
                            Spacer(Modifier.height(4.dp))
                            Text(if (isFa) card.titleFa else card.titleEn, fontWeight = FontWeight.Bold)
                            Text(if (isFa) card.howToUseFa else card.howToUseEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun FirefoxVpnDesktopTab(
    state: DesktopUiState,
    holder: DesktopStateHolder,
) {
    val isConnected = state.tunnelState is TunnelState.Connected && state.tunnelState.section == ActiveSectionEngine.FIREFOX_VPN
    val isConnecting = state.tunnelState is TunnelState.Connecting && state.tunnelState.section == ActiveSectionEngine.FIREFOX_VPN
    val showTunHint = state.persisted.windowsTunnelMode == WindowsTunnelMode.SYSTEM_PROXY && !state.persisted.tunPromptDismissed

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            DesktopCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        DesktopFoxMascot(
                            tunnelState = state.tunnelState,
                            section = ActiveSectionEngine.FIREFOX_VPN,
                            onFallbackSystemProxy = { holder.connectViaSystemProxyFallback(ActiveSectionEngine.FIREFOX_VPN) },
                            onRestartAdmin = { holder.relaunchAsAdmin() },
                            showTunSuggestion = showTunHint,
                            onEnableTunMode = { holder.enableTunAndReconnect(ActiveSectionEngine.FIREFOX_VPN) },
                            onDismissTunSuggestion = { holder.dismissTunSuggestion() },
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            DesktopBadgePill(dtr("50 GB/mo Free (Fastly HTTP/2-3)", "۵۰ گیگ رایگان ماهانه • Fastly"))
                            ir.pnifox.desktop.ui.DesktopInfoPopupButton(
                                title = dtr("Firefox VPN Guide", "راهنمای فایرفاکس VPN (موزیلا)"),
                                body = dtr(
                                    "• Uses Mozilla's built-in Firefox VPN (IP Protection) over Fastly HTTP/2 & HTTP/3 — no VPS required.\n• Free 50 GB/month per Mozilla account (promo unlimited until Jan 31, 2027), with automatic multi-account rotation.\n• Supports web & app ports (TCP 80/443/8080/8443 & UDP 80/443/3478/8080/8443/49152-65534).\n• Step 1: Click 'Sign In & Manage Mozilla Accounts' below to log into your Firefox account.\n• Step 2: Click Connect here to tunnel all Windows apps through WinTUN with Bypass Iran & Per-App Proxy.",
                                    "• از سرورهای Fastly سرویس رایگان فایرفاکس (موزیلا) با تونل رمزنگاری‌شده HTTP/2 و HTTP/3 استفاده می‌کند و نیازی به خرید سرور ندارد.\n• هر حساب رایگان موزیلا ماهانه ۵۰ گیگ حجم دارد (تا ۳۱ ژانویه ۲۰۲۷ موقتاً نامحدود است) و می‌توانید چند اکانت اضافه کنید تا خودکار جابه‌جا شوند.\n• مناسب وب‌گردی، تلگرام، یوتیوب و هوش مصنوعی (پورت‌های 80/443/8080/8443)؛ برای بازی‌های با پورت خاص یا SSH/22 نیست.\n• مرحله ۱: روی دکمه «ورود به حساب موزیلا و انتخاب سرور» کلیک کنید و وارد حسابتان شوید.\n• مرحله ۲: اینجا دکمه اتصال را بزنید تا کل ویندوز (همراه با Bypass Iran و Per-App Proxy) از طریق آن متصل شود.",
                                ),
                            )
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    DesktopConnectButton(
                        isConnected = isConnected,
                        isConnecting = isConnecting,
                        onClick = { holder.toggleConnect(ActiveSectionEngine.FIREFOX_VPN) },
                    )
                }
            }
        }

        item {
            DesktopCard {
                Text(dtr("Mozilla Account, Quota & Fastly Servers", "مدیریت حساب موزیلا، حجم و انتخاب سرور"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = dtr(
                        "Click below to open the local management dashboard (http://127.0.0.1:10820/app/) in your browser. Add one or more Mozilla/Firefox accounts, check remaining 50GB/unlimited quota, pick a server or Auto, and switch HTTP/2 vs HTTP/3.",
                        "با کلیک روی دکمه زیر پنل محلی مدیریت حساب (http://127.0.0.1:10820/app/) در مرورگر باز می‌شود؛ آنجا با یک یا چند حساب رایگان فایرفاکس وارد شوید، حجم باقی‌مانده را ببینید و سرور یا پروتکل HTTP/2-3 را انتخاب کنید.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Button(onClick = { holder.openFirefoxAccountPanel() }) {
                    Icon(Icons.Rounded.Public, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(dtr("Sign In & Manage Mozilla Accounts / Servers", "ورود به حساب موزیلا و انتخاب سرور"))
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
