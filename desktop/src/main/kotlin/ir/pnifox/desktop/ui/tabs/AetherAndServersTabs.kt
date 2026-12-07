package ir.pnifox.desktop.ui.tabs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Surface
import ir.pnifox.core.model.CountryFlagHelper
import ir.pnifox.desktop.ui.DesktopCountryFlag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.AnnotatedString
import ir.pnifox.core.network.ConfigBackupCodec
import ir.pnifox.desktop.ui.DesktopEmptyState
import ir.pnifox.desktop.ui.DesktopPrimaryButton
import ir.pnifox.desktop.ui.DesktopQrMatrixCanvas
import ir.pnifox.desktop.ui.DesktopSecondaryButton
import ir.pnifox.desktop.ui.DesktopSettingDivider
import ir.pnifox.desktop.ui.DesktopSpatialTokens
import ir.pnifox.desktop.ui.DesktopTechnicalCopyRow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.pnifox.core.model.ActiveSectionEngine
import ir.pnifox.core.model.AetherIdentityTarget
import ir.pnifox.core.model.AetherNoizeProfile
import ir.pnifox.core.model.AetherProtocol
import ir.pnifox.core.model.AetherScanMode
import ir.pnifox.core.model.AppLanguage
import ir.pnifox.core.model.ExitNode
import ir.pnifox.core.model.IpVersionMode
import ir.pnifox.core.vpn.MasqueSniProbeResult
import ir.pnifox.core.vpn.CloudflareWorkerDeployer
import ir.pnifox.core.vpn.MasqueSniScanner
import ir.pnifox.core.vpn.WorkerDeployRequest
import ir.pnifox.core.vpn.WorkerDeployResult
import kotlinx.coroutines.launch
import ir.pnifox.core.model.MasqueTransport
import ir.pnifox.core.model.OneTapPreset
import ir.pnifox.core.model.PnifoxRegionsCatalog
import ir.pnifox.core.model.ProxyProfile
import ir.pnifox.core.model.PsiphonCdnCatalog
import ir.pnifox.core.model.PsiphonChainMode
import ir.pnifox.core.model.TunnelState
import ir.pnifox.core.network.ShareLinkParser
import ir.pnifox.desktop.model.DesktopTab
import ir.pnifox.desktop.model.WindowsTunnelMode
import ir.pnifox.desktop.ui.DesktopBadgePill
import ir.pnifox.desktop.ui.DesktopCard
import ir.pnifox.desktop.ui.DesktopConnectButton
import ir.pnifox.desktop.ui.DesktopDropdownButton
import ir.pnifox.desktop.ui.DesktopFoxMascot
import ir.pnifox.desktop.ui.DesktopInfoPopupButton
import ir.pnifox.desktop.ui.DesktopStateHolder
import ir.pnifox.desktop.ui.DesktopSwitchRow
import ir.pnifox.desktop.ui.DesktopUiState
import ir.pnifox.desktop.ui.LocalDesktopLanguage
import ir.pnifox.desktop.ui.dtr

private enum class DesktopExitChainOption(
    val labelEn: String,
    val labelFa: String,
) {
    DIRECT_WARP("WARP Direct (Fast)", "مستقیم WARP (سریع)"),
    CHAIN_PSIPHON("+ Psiphon Exit", "+ زنجیره سایفون"),
    REVERSE_PSIPHON("Psiphon -> WARP", "سایفون به WARP"),
    CHAIN_TOR("+ Tor Exit", "+ زنجیره Tor"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherDesktopTab(
    state: DesktopUiState,
    holder: DesktopStateHolder,
) {
    val isFa = LocalDesktopLanguage.current == AppLanguage.PERSIAN
    val app = state.persisted.appSettings
    val aether = state.persisted.aetherSettings
    val isConnected = state.tunnelState is TunnelState.Connected && state.tunnelState.section == ActiveSectionEngine.AETHER
    val isConnecting = state.tunnelState is TunnelState.Connecting && state.tunnelState.section == ActiveSectionEngine.AETHER

    val isAkamaiStandalone = aether.psiphonEnabled &&
        (aether.psiphonMode == PsiphonChainMode.STANDALONE_CDN || app.activePreset == OneTapPreset.PSIPHON_AKAMAI_CDN)

    val activeChain = when {
        aether.torEnabled || app.exitNode == ExitNode.TOR -> DesktopExitChainOption.CHAIN_TOR
        aether.psiphonEnabled && aether.psiphonMode == PsiphonChainMode.PSIPHON_TO_WARP -> DesktopExitChainOption.REVERSE_PSIPHON
        aether.psiphonEnabled -> DesktopExitChainOption.CHAIN_PSIPHON
        else -> DesktopExitChainOption.DIRECT_WARP
    }
    val activeRegion = PnifoxRegionsCatalog.findByCode(aether.psiphonExitCountry)
    val hasAppliedIp = aether.endpointIp.isNotBlank() || aether.psiphonCdnFrontingIps.isNotBlank()
    val connectedExit = (state.tunnelState as? TunnelState.Connected)?.exitLocation.orEmpty()
    var showAdvanced by remember { mutableStateOf(false) }

    val isGoalFastDaily = !isAkamaiStandalone && !aether.psiphonEnabled && !aether.torEnabled &&
        aether.protocol != AetherProtocol.WIREGUARD_OVER_MASQUE
    val isGoalCountryUnblock = !isAkamaiStandalone && aether.psiphonEnabled
    val isGoalDualHop = !isAkamaiStandalone && !aether.psiphonEnabled && !aether.torEnabled &&
        aether.protocol == AetherProtocol.WIREGUARD_OVER_MASQUE

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Hero Connect Card (Uncluttered: Orange Fox + Red/Green Orb + 1-Line Active Route Pill)
        item {
            val showTunHint = state.persisted.windowsTunnelMode == WindowsTunnelMode.SYSTEM_PROXY && !state.persisted.tunPromptDismissed
            DesktopCard(highlighted = isConnected || isConnecting) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        DesktopFoxMascot(
                            tunnelState = state.tunnelState,
                            section = ActiveSectionEngine.AETHER,
                            onFallbackSystemProxy = { holder.connectViaSystemProxyFallback(ActiveSectionEngine.AETHER) },
                            onRestartAdmin = { holder.relaunchAsAdmin() },
                            showTunSuggestion = showTunHint,
                            onEnableTunMode = { holder.enableTunAndReconnect(ActiveSectionEngine.AETHER) },
                            onDismissTunSuggestion = { holder.dismissTunSuggestion() },
                            onRecoveryAction = holder::applyRecoveryAction,
                        )
                        Spacer(Modifier.height(10.dp))
                        val regionLabel = if (isFa) activeRegion.nameFa else activeRegion.nameEn
                        val friendlySummary = when {
                            isAkamaiStandalone -> dtr("Heavy Anti-Filter (Akamai CDN)", "حالت ضدفیلتر شدید (اکامای • بدون نیاز به کلید)")
                            isGoalCountryUnblock -> dtr("Sanctions Bypass • Exit: $regionLabel", "تغییر کشور و رفع تحریم • مقصد: $regionLabel")
                            isGoalDualHop -> dtr("Dual-Hop Fast Foreign IP", "تغییر IP پرسرعت (دولایه وایرگارد)")
                            aether.torEnabled -> dtr("Anonymous Tor Onion Chain", "اتصال امن با شبکه Tor")
                            else -> dtr("Fast Daily Unblock (YouTube, Instagram, Web)", "اتصال سریع روزمره (یوتیوب، اینستاگرام، وب)")
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DesktopCountryFlag(
                                locationOrCode = if (connectedExit.isNotBlank()) connectedExit
                                else if (isGoalCountryUnblock) activeRegion.code else "AUTO",
                                width = 22.dp,
                                height = 15.dp,
                            )
                            Text(
                                text = friendlySummary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    DesktopConnectButton(
                        isConnected = isConnected,
                        isConnecting = isConnecting,
                        onClick = { holder.toggleConnect(ActiveSectionEngine.AETHER) },
                    )
                }

                // Only prompt first-time users for free WARP keys when not yet registered
                if (!isAkamaiStandalone && !aether.masqueAccountRegistered) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF97316).copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color(0xFFF97316).copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Rounded.Key, null, tint = Color(0xFFF97316), modifier = Modifier.size(18.dp))
                            Text(
                                text = dtr(
                                    "First-time setup: create a free connection key before tapping Connect.",
                                    "فقط برای بار اول: یک بار دکمه «ساخت کلید رایگان» را بزنید و بعد وصل شوید.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                onClick = { holder.registerAetherKeys(AetherIdentityTarget.ALL) },
                                enabled = !state.isRegisteringWarp,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                if (state.isRegisteringWarp) CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                else Icon(Icons.Rounded.Key, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(dtr("Create Free Key", "ساخت کلید رایگان"), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 2. Plain-Language Beginner Goal Grid (2x2 Cards)
        item {
            DesktopCard {
                Text(
                    text = dtr("What do you want to do?", "چه کاری می‌خوای انجام بدی؟ (یه گزینه انتخاب کن)"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DesktopBeginnerGoalTile(
                            title = dtr("Fast Daily Internet", "اتصال سریع روزمره (پیشنهادی)"),
                            subtitle = dtr("Best for YouTube, Instagram, Telegram & browsing", "عالی برای یوتیوب، اینستاگرام، تلگرام و وب‌گردی"),
                            accent = Color(0xFFF97316),
                            selected = isGoalFastDaily,
                            onClick = {
                                holder.updateApp { it.copy(activePreset = OneTapPreset.WARP_FAST_MASQUE_H2, exitNode = ExitNode.DEFAULT) }
                                holder.updateAether {
                                    it.copy(
                                        protocol = AetherProtocol.MASQUE,
                                        masqueTransport = MasqueTransport.HTTP2,
                                        psiphonEnabled = false,
                                        torEnabled = false,
                                    )
                                }
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Bolt, null, tint = Color(0xFFF97316), modifier = Modifier.size(20.dp))
                            },
                            modifier = Modifier.weight(1f),
                        )
                        DesktopBeginnerGoalTile(
                            title = dtr("Bypass Sanctions + Country", "رفع تحریم و تغییر کشور"),
                            subtitle = dtr("Best for ChatGPT, AI apps & choosing a country flag", "مناسب ChatGPT، هوش مصنوعی و انتخاب پرچم کشور دلخواه"),
                            accent = DesktopSpatialTokens.AccentCyan,
                            selected = isGoalCountryUnblock,
                            onClick = {
                                holder.updateApp { it.copy(activePreset = OneTapPreset.WARP_TO_PSIPHON, exitNode = ExitNode.PSIPHON) }
                                holder.updateAether {
                                    it.copy(
                                        protocol = AetherProtocol.MASQUE,
                                        masqueTransport = MasqueTransport.HTTP2,
                                        psiphonEnabled = true,
                                        psiphonMode = PsiphonChainMode.WARP_TO_PSIPHON,
                                        torEnabled = false,
                                    )
                                }
                            },
                            leadingIcon = {
                                DesktopCountryFlag(locationOrCode = activeRegion.code, width = 26.dp, height = 18.dp)
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DesktopBeginnerGoalTile(
                            title = dtr("Fast Foreign IP (2-Hop)", "تغییر IP پرسرعت (دولایه)"),
                            subtitle = dtr("Clean foreign IP without Psiphon slowdown", "تغییر آی‌پی سریع بدون افت سرعت برای سایت‌های حساس"),
                            accent = DesktopSpatialTokens.Success,
                            selected = isGoalDualHop,
                            onClick = {
                                holder.updateApp { it.copy(activePreset = OneTapPreset.WG_OVER_MASQUE, exitNode = ExitNode.DEFAULT) }
                                holder.updateAether {
                                    it.copy(
                                        protocol = AetherProtocol.WIREGUARD_OVER_MASQUE,
                                        masqueTransport = MasqueTransport.HTTP2,
                                        psiphonEnabled = false,
                                        torEnabled = false,
                                    )
                                }
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Shield, null, tint = DesktopSpatialTokens.Success, modifier = Modifier.size(20.dp))
                            },
                            modifier = Modifier.weight(1f),
                        )
                        DesktopBeginnerGoalTile(
                            title = dtr("Extreme Anti-Filter (Akamai)", "ضدفیلتر شدید (نت خیلی محدود)"),
                            subtitle = dtr("Works without WARP keys when other modes fail", "وقتی هیچ روشی وصل نمی‌شود • بدون نیاز به کلید"),
                            accent = Color(0xFF8B5CF6),
                            selected = isAkamaiStandalone,
                            onClick = {
                                holder.updateApp { it.copy(activePreset = OneTapPreset.PSIPHON_AKAMAI_CDN, exitNode = ExitNode.PSIPHON) }
                                holder.updateAether {
                                    it.copy(
                                        psiphonEnabled = true,
                                        psiphonMode = PsiphonChainMode.STANDALONE_CDN,
                                        torEnabled = false,
                                    )
                                }
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Hub, null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(20.dp))
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // 3. Quick One-Tap Country Flag Strip (always colorful vector flags!)
        item {
            val quickCodes = remember { listOf("AUTO", "DE", "NL", "US", "GB", "FR", "FI", "SE", "CA", "TR") }
            val quickRegions = remember { quickCodes.map { PnifoxRegionsCatalog.findByCode(it) }.distinctBy { it.code } }
            DesktopCard(padding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = dtr("Exit Country (Tap any flag)", "انتخاب کشور خروجی (روی پرچم بزنید)"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    DesktopDropdownButton(
                        label = dtr("All Countries", "همه کشورها"),
                        selectedText = if (isFa) activeRegion.nameFa else activeRegion.nameEn,
                        options = PnifoxRegionsCatalog.regions.take(18),
                        selectedItem = activeRegion,
                        optionLabel = { r -> if (isFa) r.nameFa else r.nameEn },
                        onSelect = { reg ->
                            holder.updateApp {
                                it.copy(
                                    regionCode = reg.code,
                                    exitNode = ExitNode.PSIPHON,
                                    activePreset = if (isAkamaiStandalone) OneTapPreset.PSIPHON_AKAMAI_CDN else OneTapPreset.WARP_TO_PSIPHON,
                                )
                            }
                            holder.updateAether {
                                it.copy(
                                    psiphonExitCountry = reg.code,
                                    psiphonEnabled = true,
                                    psiphonMode = if (isAkamaiStandalone) PsiphonChainMode.STANDALONE_CDN else PsiphonChainMode.WARP_TO_PSIPHON,
                                    torEnabled = false,
                                )
                            }
                        },
                        optionIcon = { reg -> DesktopCountryFlag(locationOrCode = reg.code, width = 22.dp, height = 15.dp) },
                    )
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    quickRegions.forEach { reg ->
                        val isFlagSelected = activeRegion.code.equals(reg.code, ignoreCase = true) && (isGoalCountryUnblock || isAkamaiStandalone)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isFlagSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (isFlagSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    holder.updateApp {
                                        it.copy(
                                            regionCode = reg.code,
                                            exitNode = ExitNode.PSIPHON,
                                            activePreset = if (isAkamaiStandalone) OneTapPreset.PSIPHON_AKAMAI_CDN else OneTapPreset.WARP_TO_PSIPHON,
                                        )
                                    }
                                    holder.updateAether {
                                        it.copy(
                                            psiphonExitCountry = reg.code,
                                            psiphonEnabled = true,
                                            psiphonMode = if (isAkamaiStandalone) PsiphonChainMode.STANDALONE_CDN else PsiphonChainMode.WARP_TO_PSIPHON,
                                            torEnabled = false,
                                        )
                                    }
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                DesktopCountryFlag(locationOrCode = reg.code, width = 20.dp, height = 14.dp)
                                Text(
                                    text = if (isFa) reg.nameFa else reg.nameEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isFlagSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isFlagSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Single Collapsible Pro / Advanced Tuning Accordion
        item {
            DesktopCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showAdvanced = !showAdvanced }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Tune, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dtr("Advanced & Manual Engine Controls", "تنظیمات تخصصی و دستی (مخصوص حرفه‌ای‌ها)"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (isAkamaiStandalone) "Akamai CDN • Auto Edge"
                            else "${aether.protocol.label} (${aether.masqueTransport.label}) • ${aether.scanMode.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = if (showAdvanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                AnimatedVisibility(visible = showAdvanced) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Maintenance action bar (moved cleanly out of Hero!)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!isAkamaiStandalone) {
                                Button(
                                    onClick = { holder.registerAetherKeys(AetherIdentityTarget.ALL) },
                                    enabled = !state.isRegisteringWarp,
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    if (state.isRegisteringWarp) CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                                    else Icon(Icons.Rounded.Key, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        if (aether.masqueAccountRegistered) dtr("Refresh WARP Keys", "ساخت مجدد کلید WARP")
                                        else dtr("Generate WARP Keys", "ساخت کلید WARP"),
                                        maxLines = 1,
                                    )
                                }
                                OutlinedButton(
                                    onClick = { holder.rescanAndReconnectAether() },
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Icon(Icons.Rounded.Search, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(dtr("Re-scan IP", "اسکن مجدد"), maxLines = 1)
                                }
                            }
                            if (hasAppliedIp) {
                                OutlinedButton(
                                    onClick = { holder.clearAllAppliedIps() },
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Icon(Icons.Rounded.Clear, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(dtr("Clear Applied IPs", "پاک کردن IPها"), maxLines = 1)
                                }
                            }
                            OutlinedButton(
                                onClick = { holder.clearAetherCache() },
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(dtr("Clear Cache", "پاکسازی کش"), maxLines = 1)
                            }
                        }

                        DesktopSettingDivider()
                        ScenarioPresetsDesktopCard(state = state, holder = holder)
                        DesktopSettingDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                dtr("Connection Core & Protocol", "نوع هسته و پروتکل"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            DesktopInfoPopupButton(
                                title = dtr("AETHER & Akamai Guide", "توضیحات پروتکل‌ها و Akamai"),
                                body = dtr(
                                    "• AETHER (WARP): Pick Protocol (MASQUE/WireGuard) + Transport (HTTP/2 or HTTP/3) independently, then optionally chain Psiphon & exit country on top.\n• Akamai / Psiphon CDN: Runs standalone without WARP keys or country lock so reachable Akamai CDN nodes connect cleanly.",
                                    "• حالت AETHER (WARP): پروتکل (MASQUE یا WireGuard) و نوع انتقال (HTTP/2 یا HTTP/3) را جداگانه انتخاب کنید.\n• حالت Akamai CDN: بدون نیاز به WARP مستقیم از طریق CDNهای اکامای متصل می‌شود.",
                                ),
                            )
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = !isAkamaiStandalone,
                                onClick = {
                                    holder.updateApp { it.copy(activePreset = OneTapPreset.WARP_FAST_MASQUE_H2, exitNode = ExitNode.DEFAULT) }
                                    holder.updateAether { it.copy(psiphonEnabled = false, psiphonMode = PsiphonChainMode.WARP_TO_PSIPHON, torEnabled = false) }
                                },
                                label = { Text(dtr("AETHER (WARP / MASQUE)", "AETHER (وارپ و زنجیره)"), maxLines = 1) },
                            )
                            FilterChip(
                                selected = isAkamaiStandalone,
                                onClick = {
                                    holder.updateApp { it.copy(activePreset = OneTapPreset.PSIPHON_AKAMAI_CDN, exitNode = ExitNode.PSIPHON) }
                                    holder.updateAether { it.copy(psiphonEnabled = true, psiphonMode = PsiphonChainMode.STANDALONE_CDN, torEnabled = false) }
                                },
                                label = { Text(dtr("Akamai / Psiphon CDN", "اکامای / سایفون CDN"), maxLines = 1) },
                            )
                        }

                        if (isAkamaiStandalone) {
                            val setOptions = listOf("" to dtr("All Sets (Auto)", "همه پکیج‌ها (خودکار)")) + PsiphonCdnCatalog.availableCdnSets
                            val activeSet = setOptions.firstOrNull { it.first.equals(aether.psiphonCdnSets.trim(), ignoreCase = true) }
                                ?: setOptions.first()
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                DesktopDropdownButton(
                                    label = "CDN Set",
                                    selectedText = activeSet.second,
                                    options = setOptions,
                                    selectedItem = activeSet,
                                    optionLabel = { it.second },
                                    onSelect = { pair -> holder.updateAether { it.copy(psiphonCdnSets = pair.first) } },
                                    icon = Icons.Rounded.Cloud,
                                )
                                OutlinedButton(
                                    onClick = { holder.deepScanAkamaiForModem() },
                                    enabled = !state.isScanning,
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(
                                        text = if (state.isScanning) dtr("Scanning TLS...", "اسکن TLS...") else dtr("Deep Modem Scan", "اسکن عمیق مودم / نت ملی"),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                }
                                OutlinedButton(
                                    onClick = { holder.testAndSortPsiphonCdnEdges() },
                                    enabled = !state.isScanning && aether.psiphonCdnFrontingIps.isNotBlank(),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(dtr("Verify TLS IPs", "تست TLS من"), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { holder.selectTab(DesktopTab.SCANNER) },
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(dtr("Full Scanner", "اسکنر کامل"), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                            if (aether.lastWorkingCdnIps.isNotBlank()) {
                                Text(
                                    text = dtr(
                                        "Saved fast edge (${aether.lastWorkingCdnSet.ifBlank { "auto" }}): ${aether.lastWorkingCdnIps.substringBefore(',')}",
                                        "کش سالم مودم (${aether.lastWorkingCdnSet.ifBlank { "auto" }}): ${aether.lastWorkingCdnIps.substringBefore(',')}",
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = aether.psiphonCdnFrontingIps,
                                    onValueChange = { v -> holder.updateAether { it.copy(psiphonCdnFrontingIps = v) } },
                                    label = { Text(dtr("CDN Edge IPs / CIDRs", "آی‌پی / رنج‌های Akamai و CDN")) },
                                    trailingIcon = if (aether.psiphonCdnFrontingIps.isNotBlank()) {
                                        {
                                            IconButton(onClick = { holder.clearAppliedCdnIps() }) {
                                                Icon(Icons.Rounded.Clear, contentDescription = "Clear CDN IPs", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    } else null,
                                    minLines = 2,
                                    maxLines = 3,
                                    modifier = Modifier.weight(1.2f),
                                )
                                OutlinedTextField(
                                    value = aether.psiphonCdnSniHostnames,
                                    onValueChange = { v -> holder.updateAether { it.copy(psiphonCdnSniHostnames = v) } },
                                    label = { Text(dtr("CDN SNI Hostnames (optional)", "SNIهای فرانتینگ (اختیاری)")) },
                                    minLines = 2,
                                    maxLines = 3,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        } else {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                DesktopDropdownButton(
                                    label = dtr("Protocol", "پروتکل"),
                                    selectedText = aether.protocol.label,
                                    options = AetherProtocol.entries,
                                    selectedItem = aether.protocol,
                                    optionLabel = { it.label },
                                    onSelect = { proto ->
                                        val nextPreset = when (proto) {
                                            AetherProtocol.WIREGUARD_OVER_MASQUE -> OneTapPreset.WG_OVER_MASQUE
                                            AetherProtocol.MASQUE_IN_MASQUE -> OneTapPreset.MASQUE_IN_MASQUE
                                            else -> OneTapPreset.WARP_FAST_MASQUE_H2
                                        }
                                        holder.updateApp { it.copy(activePreset = if (aether.psiphonEnabled) OneTapPreset.WARP_TO_PSIPHON else nextPreset) }
                                        holder.updateAether { it.copy(protocol = proto) }
                                    },
                                    optionIcon = { proto -> ir.pnifox.desktop.ui.AnimatedProtocolBrandLogo(ir.pnifox.desktop.ui.logoForProtocol(proto), size = 18.dp) },
                                )
                                if (aether.protocol == AetherProtocol.MASQUE ||
                                    aether.protocol == AetherProtocol.MASQUE_IN_MASQUE ||
                                    aether.protocol == AetherProtocol.WIREGUARD_OVER_MASQUE
                                ) {
                                    DesktopDropdownButton(
                                        label = dtr("Transport", "انتقال"),
                                        selectedText = aether.masqueTransport.label,
                                        options = MasqueTransport.entries,
                                        selectedItem = aether.masqueTransport,
                                        optionLabel = { it.label },
                                        onSelect = { tr -> holder.updateAether { it.copy(masqueTransport = tr) } },
                                        optionIcon = { tr -> ir.pnifox.desktop.ui.AnimatedProtocolBrandLogo(ir.pnifox.desktop.ui.logoForTransport(tr), size = 18.dp) },
                                    )
                                }
                                DesktopDropdownButton(
                                    label = dtr("Chain", "زنجیره"),
                                    selectedText = if (isFa) activeChain.labelFa else activeChain.labelEn,
                                    options = DesktopExitChainOption.entries,
                                    selectedItem = activeChain,
                                    optionLabel = { ch -> if (isFa) ch.labelFa else ch.labelEn },
                                    onSelect = { opt ->
                                        when (opt) {
                                            DesktopExitChainOption.DIRECT_WARP -> {
                                                holder.updateApp { it.copy(exitNode = ExitNode.DEFAULT, activePreset = OneTapPreset.WARP_FAST_MASQUE_H2) }
                                                holder.updateAether { it.copy(psiphonEnabled = false, torEnabled = false) }
                                            }
                                            DesktopExitChainOption.CHAIN_PSIPHON -> {
                                                holder.updateApp { it.copy(exitNode = ExitNode.PSIPHON, activePreset = OneTapPreset.WARP_TO_PSIPHON) }
                                                holder.updateAether { it.copy(psiphonEnabled = true, psiphonMode = PsiphonChainMode.WARP_TO_PSIPHON, torEnabled = false) }
                                            }
                                            DesktopExitChainOption.REVERSE_PSIPHON -> {
                                                holder.updateApp { it.copy(exitNode = ExitNode.PSIPHON, activePreset = OneTapPreset.WARP_TO_PSIPHON) }
                                                holder.updateAether { it.copy(psiphonEnabled = true, psiphonMode = PsiphonChainMode.PSIPHON_TO_WARP, torEnabled = false) }
                                            }
                                            DesktopExitChainOption.CHAIN_TOR -> {
                                                holder.updateApp { it.copy(exitNode = ExitNode.TOR, activePreset = OneTapPreset.WARP_TO_TOR) }
                                                holder.updateAether { it.copy(psiphonEnabled = false, torEnabled = true) }
                                            }
                                        }
                                    },
                                    optionIcon = { ch ->
                                        val kind = when (ch) {
                                            DesktopExitChainOption.DIRECT_WARP -> ir.pnifox.desktop.ui.BrandLogoKind.WARP_DIRECT
                                            DesktopExitChainOption.CHAIN_PSIPHON, DesktopExitChainOption.REVERSE_PSIPHON -> ir.pnifox.desktop.ui.BrandLogoKind.PSIPHON
                                            DesktopExitChainOption.CHAIN_TOR -> ir.pnifox.desktop.ui.BrandLogoKind.TOR
                                        }
                                        ir.pnifox.desktop.ui.AnimatedProtocolBrandLogo(kind, size = 18.dp)
                                    },
                                )
                                if (activeChain == DesktopExitChainOption.CHAIN_PSIPHON || activeChain == DesktopExitChainOption.REVERSE_PSIPHON) {
                                    DesktopDropdownButton(
                                        label = dtr("Country", "کشور"),
                                        selectedText = if (isFa) activeRegion.nameFa else activeRegion.nameEn,
                                        options = PnifoxRegionsCatalog.regions.take(18),
                                        selectedItem = activeRegion,
                                        optionLabel = { r -> if (isFa) r.nameFa else r.nameEn },
                                        onSelect = { reg ->
                                            holder.updateApp { it.copy(regionCode = reg.code) }
                                            holder.updateAether { it.copy(psiphonExitCountry = reg.code) }
                                        },
                                        optionIcon = { reg -> DesktopCountryFlag(locationOrCode = reg.code, width = 20.dp, height = 14.dp) },
                                    )
                                }
                            }

                            DesktopSettingDivider()
                            Text(
                                dtr("Endpoint & Anti-DPI", "اندپوینت و ضد فیلتر"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                DesktopDropdownButton(
                                    label = dtr("Scan", "سبک اسکن"),
                                    selectedText = aether.scanMode.label,
                                    options = AetherScanMode.entries,
                                    selectedItem = aether.scanMode,
                                    optionLabel = { it.label },
                                    onSelect = { sm -> holder.updateAether { it.copy(scanMode = sm) } },
                                    icon = Icons.Rounded.Radar,
                                )
                                DesktopDropdownButton(
                                    label = "IP",
                                    selectedText = aether.ipVersion.label,
                                    options = IpVersionMode.entries,
                                    selectedItem = aether.ipVersion,
                                    optionLabel = { it.label },
                                    onSelect = { iv -> holder.updateAether { it.copy(ipVersion = iv) } },
                                )
                                DesktopDropdownButton(
                                    label = "Noize",
                                    selectedText = aether.noizeProfile.label,
                                    options = AetherNoizeProfile.entries,
                                    selectedItem = aether.noizeProfile,
                                    optionLabel = { it.label },
                                    onSelect = { nz -> holder.updateAether { it.copy(noizeProfile = nz) } },
                                    icon = Icons.Rounded.Shield,
                                )
                            }
                            DesktopSwitchRow(
                                title = dtr("Auto-Scan Diverse Endpoint", "اسکن خودکار و متنوع اندپوینت"),
                                checked = aether.scanForEndpoint,
                                onCheckedChange = { c -> holder.updateAether { it.copy(scanForEndpoint = c) } },
                            )
                            if (!aether.scanForEndpoint || aether.endpointIp.isNotBlank()) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = aether.endpointIp,
                                        onValueChange = { v -> holder.updateAether { it.copy(endpointIp = v, scanForEndpoint = v.isBlank()) } },
                                        label = { Text(dtr("Saved Endpoint IP", "آی‌پی اندپوینت")) },
                                        trailingIcon = if (aether.endpointIp.isNotBlank()) {
                                            {
                                                IconButton(onClick = { holder.clearAppliedEndpointIp() }) {
                                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear IP", modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        } else null,
                                        singleLine = true,
                                        modifier = Modifier.weight(1.5f),
                                    )
                                    OutlinedTextField(
                                        value = aether.endpointPort.toString(),
                                        onValueChange = { v -> v.toIntOrNull()?.let { p -> holder.updateAether { it.copy(endpointPort = p) } } },
                                        label = { Text(dtr("Port", "پورت")) },
                                        singleLine = true,
                                        modifier = Modifier.weight(0.7f),
                                    )
                                }
                            }
                            val sniScope = rememberCoroutineScope()
                            var sniScanning by remember { mutableStateOf(false) }
                            var sniResults by remember { mutableStateOf<List<MasqueSniProbeResult>>(emptyList()) }
                            var sniStatusMsg by remember { mutableStateOf<String?>(null) }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedTextField(
                                    value = aether.sni,
                                    onValueChange = { v -> holder.updateAether { it.copy(sni = v) } },
                                    label = { Text("MASQUE SNI (--masque-sni)") },
                                    placeholder = { Text("chatgpt.com") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (sniScanning) return@OutlinedButton
                                        sniScanning = true
                                        sniStatusMsg = null
                                        sniScope.launch {
                                            val targetIp = aether.endpointIp.ifBlank {
                                                aether.lastScannedEndpointIp
                                            }
                                            val results = MasqueSniScanner.scanBestSnis(
                                                endpointIp = targetIp,
                                                endpointPort = aether.endpointPort,
                                                currentSni = aether.sni,
                                            )
                                            sniResults = results
                                            val best = results.firstOrNull { it.reachable }
                                            if (best != null) {
                                                holder.updateAether { it.copy(sni = best.sni) }
                                                sniStatusMsg = "${best.sni} (${best.latencyMs}ms)"
                                            } else {
                                                sniStatusMsg = "BLOCKED"
                                            }
                                            sniScanning = false
                                        }
                                    },
                                    enabled = !sniScanning,
                                ) {
                                    if (sniScanning) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(dtr("Testing...", "در حال تست..."))
                                    } else {
                                        Icon(Icons.Rounded.Radar, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(dtr("Auto-Test SNI", "تست خودکار SNI"))
                                    }
                                }
                            }
                            if (sniStatusMsg != null) {
                                val isBlocked = sniStatusMsg == "BLOCKED"
                                Text(
                                    text = if (isBlocked) {
                                        dtr(
                                            "No clean IPv4 SNI responded — try Fragment or IPv6.",
                                            "هیچ SNI بازی روی IPv4 جواب نداد — تکه‌سازی TLS یا IPv6 را تست کنید.",
                                        )
                                    } else {
                                        dtr(
                                            "Best SNI applied: $sniStatusMsg",
                                            "بهترین SNI انتخاب شد: $sniStatusMsg",
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isBlocked) MaterialTheme.colorScheme.error else Color(0xFF10B981),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            if (sniResults.isNotEmpty()) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    sniResults.forEach { res ->
                                        val selected = aether.sni.trim().equals(res.sni, ignoreCase = true)
                                        FilterChip(
                                            selected = selected,
                                            onClick = { holder.updateAether { it.copy(sni = res.sni) } },
                                            label = {
                                                Text(
                                                    text = if (res.reachable && res.latencyMs != null) {
                                                        "${res.sni} (${res.latencyMs}ms)"
                                                    } else {
                                                        "${res.sni} ✕"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (res.reachable) {
                                                        if (selected) MaterialTheme.colorScheme.primary else Color(0xFF10B981)
                                                    } else {
                                                        MaterialTheme.colorScheme.error.copy(alpha = 0.75f)
                                                    },
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                            DesktopSwitchRow(
                                title = dtr("Fragment TLS ClientHello", "تکه‌تکه کردن TLS (Fragment)"),
                                checked = aether.fragmentEnabled,
                                onCheckedChange = { c -> holder.updateAether { it.copy(fragmentEnabled = c) } },
                            )
                            DesktopSwitchRow(
                                title = dtr("Enable ECH (Default Off)", "فعال‌سازی ECH (پیش‌فرض خاموش)"),
                                checked = aether.echEnabled,
                                onCheckedChange = { c -> holder.updateAether { it.copy(echEnabled = c) } },
                            )
                            if (aether.echEnabled) {
                                DesktopSwitchRow(
                                    title = dtr("Smart ECH Bootstrap (DoH/DoT/53)", "دریافت هوشمند ECH"),
                                    checked = aether.smartEchBootstrap,
                                    onCheckedChange = { c -> holder.updateAether { it.copy(smartEchBootstrap = c) } },
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedButton(
                                        onClick = { holder.fetchEchConfigNow() },
                                        enabled = !state.isFetchingEch,
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        if (state.isFetchingEch) CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(6.dp))
                                        Text(dtr("Fetch ECH Now", "دریافت ECH"), maxLines = 1)
                                    }
                                    if (aether.echBase64Override.isNotBlank()) {
                                        DesktopBadgePill(
                                            text = dtr("ECH Ready ✓", "ECH آماده ✓"),
                                            containerColor = Color(0xFF10B981).copy(alpha = 0.16f),
                                            contentColor = Color(0xFF10B981),
                                        )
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

@Composable
private fun DesktopBeginnerGoalTile(
    title: String,
    subtitle: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    leadingIcon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                leadingIcon()
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServersDesktopTab(
    state: DesktopUiState,
    holder: DesktopStateHolder,
) {
    val isFa = LocalDesktopLanguage.current == AppLanguage.PERSIAN
    val clipboard = LocalClipboardManager.current
    val persisted = state.persisted
    val app = persisted.appSettings
    val activeProfile = persisted.profiles.firstOrNull { it.id == app.activeProfileId }
    val isConnected = state.tunnelState is TunnelState.Connected && state.tunnelState.section == ActiveSectionEngine.SERVER
    val isConnecting = state.tunnelState is TunnelState.Connecting && state.tunnelState.section == ActiveSectionEngine.SERVER

    var showImportDialog by remember { mutableStateOf(false) }
    var showWorkerDeployDialog by remember { mutableStateOf(false) }
    var showSubDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<ProxyProfile?>(null) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var backupQrToken by remember { mutableStateOf("") }
    var backupJsonText by remember { mutableStateOf("") }
    var backupPasteInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            val showTunHint = state.persisted.windowsTunnelMode == WindowsTunnelMode.SYSTEM_PROXY && !state.persisted.tunPromptDismissed
            DesktopCard(highlighted = isConnected || isConnecting) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        DesktopFoxMascot(
                            tunnelState = state.tunnelState,
                            section = ActiveSectionEngine.SERVER,
                            onFallbackSystemProxy = { holder.connectViaSystemProxyFallback(ActiveSectionEngine.SERVER) },
                            onRestartAdmin = { holder.relaunchAsAdmin() },
                            showTunSuggestion = showTunHint,
                            onEnableTunMode = { holder.enableTunAndReconnect(ActiveSectionEngine.SERVER) },
                            onDismissTunSuggestion = { holder.dismissTunSuggestion() },
                            onRecoveryAction = holder::applyRecoveryAction,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = activeProfile?.let { "${it.name} (${it.address}:${it.port})" }
                                ?: dtr("No server selected", "سروری انتخاب نشده است"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    DesktopConnectButton(
                        isConnected = isConnected,
                        isConnecting = isConnecting,
                        onClick = { holder.toggleConnect(ActiveSectionEngine.SERVER) },
                    )
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DesktopPrimaryButton(
                        text = dtr("Import Config", "ورود کانفیگ"),
                        icon = Icons.Rounded.Add,
                        onClick = { showImportDialog = true },
                    )
                    DesktopSecondaryButton(
                        text = dtr("Backup / QR", "بکاپ QR / JSON"),
                        icon = Icons.Rounded.QrCode2,
                        accentTint = DesktopSpatialTokens.AccentCyan,
                        onClick = {
                            backupQrToken = holder.exportBackupQrToken()
                            backupJsonText = holder.exportBackupJson()
                            backupPasteInput = ""
                            showBackupDialog = true
                        },
                    )
                    OutlinedButton(onClick = { showSubDialog = true }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.Link, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(dtr("Add Sub", "افزودن ساب"), maxLines = 1)
                    }
                    OutlinedButton(onClick = { holder.refreshAllSubscriptions() }, enabled = !state.isSyncingSubs, shape = RoundedCornerShape(10.dp)) {
                        if (state.isSyncingSubs) CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(if (state.isSyncingSubs) dtr("Syncing...", "دریافت...") else dtr("Sync Subs", "بروزرسانی ساب"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { holder.pingAllProfiles(useRealDelay = false) },
                        enabled = !state.isTestingAllServers && persisted.profiles.isNotEmpty(),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Rounded.NetworkCheck, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(dtr("TCP Ping", "پینگ TCP"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { holder.pingAllProfiles(useRealDelay = true) },
                        enabled = persisted.profiles.isNotEmpty(),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        if (state.isTestingAllServers) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Speed, null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(5.dp))
                        Text(if (state.isTestingAllServers) dtr("Stop Test", "توقف تست") else dtr("Real Delay 204", "پینگ واقعی ۲۰۴"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { holder.sortProfilesByFastest() },
                        enabled = persisted.profiles.size > 1,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Rounded.SwapVert, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(dtr("Sort Fast", "مرتب‌سازی"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { holder.removeDeadProfiles() },
                        enabled = persisted.profiles.any { (it.lastPingMs ?: 0) < 0 },
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Rounded.CleaningServices, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(dtr("Prune Dead", "حذف خراب‌ها"), maxLines = 1)
                    }
                    OutlinedButton(onClick = { showWorkerDeployDialog = true }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.Cloud, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(dtr("Create Free Worker", "ساخت سرور رایگان (Worker)"), maxLines = 1)
                    }
                    OutlinedButton(onClick = { holder.importPublicFreeConfigs() }, enabled = !state.isSyncingSubs, shape = RoundedCornerShape(10.dp)) {
                        Text(dtr("4 Working Servers", "۴ سرور سالم"), maxLines = 1)
                    }
                    OutlinedButton(onClick = { holder.deleteAllProfiles() }, enabled = persisted.profiles.isNotEmpty(), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(dtr("Delete All", "حذف همه"), color = MaterialTheme.colorScheme.error, maxLines = 1)
                    }
                }
            }
        }

        if (persisted.subscriptions.isNotEmpty()) {
            item {
                DesktopCard(padding = 10.dp) {
                    Text(dtr("Subscriptions (${persisted.subscriptions.size})", "لینک‌های اشتراک (${persisted.subscriptions.size})"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    persisted.subscriptions.forEach { sub ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sub.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${sub.profileCount} servers • ${sub.url}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { holder.syncSingleSubscription(sub) }, enabled = !state.isSyncingSubs, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Sync Subscription", modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { holder.deleteSubscription(sub.id) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Subscription", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        if (persisted.profiles.isEmpty()) {
            item {
                DesktopEmptyState(
                    icon = Icons.Rounded.Dns,
                    title = dtr("No server configs yet", "هنوز سروری اضافه نشده است"),
                    subtitle = dtr(
                        "Click 'Import Config' or restore a pnifox cross-device JSON/QR backup to add VLESS, Reality, VMess, Trojan, Hy2, WireGuard, or JSON.",
                        "روی «ورود کانفیگ» کلیک کنید یا بکاپ JSON/QR خود را از اندروید بازیابی نمایید.",
                    ),
                    actionLabel = dtr("Import Config", "ورود کانفیگ"),
                    onAction = { showImportDialog = true },
                )
            }
        } else {
            items(persisted.profiles, key = { it.id }) { profile ->
                val selected = profile.id == app.activeProfileId
                val isPinging = profile.id in state.pingingProfileIds
                DesktopCard(
                    highlighted = selected,
                    containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else DesktopSpatialTokens.GlassSurface,
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { holder.selectProfile(profile) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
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
                                                DesktopSpatialTokens.AccentCyan,
                                            ),
                                        ),
                                    ),
                            )
                            Spacer(Modifier.width(10.dp))
                        }
                        val serverCountry = remember(profile.name) {
                            CountryFlagHelper.extractCountryCode(profile.name)
                        }
                        if (serverCountry != null) {
                            DesktopCountryFlag(
                                locationOrCode = serverCountry,
                                width = 22.dp,
                                height = 15.dp,
                            )
                            Spacer(Modifier.width(7.dp))
                        }
                        DesktopBadgePill(
                            text = profile.protocol.displayName,
                            containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = if (profile.spoofLocalhost40443) {
                                    "127.0.0.1:40443 <- ${profile.address}:${profile.port}"
                                } else {
                                    "${profile.address}:${profile.port} • ${profile.transport.uppercase()}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        val pingLabel = when {
                            isPinging -> dtr("Testing...", "در حال تست...")
                            profile.lastPingMs == null -> if (selected) dtr("Active", "فعال") else ""
                            profile.lastPingMs!! < 0 -> dtr("Timeout", "تایم‌اوت")
                            else -> "${profile.lastPingMs} ms"
                        }
                        if (pingLabel.isNotBlank()) {
                            val pingColor = when {
                                isPinging -> DesktopSpatialTokens.AccentCyan
                                (profile.lastPingMs ?: 0) in 1..250 -> DesktopSpatialTokens.Success
                                (profile.lastPingMs ?: 0) > 250 -> DesktopSpatialTokens.Warning
                                (profile.lastPingMs ?: 0) < 0 -> DesktopSpatialTokens.Error
                                else -> MaterialTheme.colorScheme.primary
                            }
                            DesktopBadgePill(
                                text = pingLabel,
                                containerColor = pingColor.copy(alpha = 0.16f),
                                contentColor = pingColor,
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        FilterChip(
                            selected = profile.spoofLocalhost40443,
                            onClick = { holder.toggleSpoof(profile) },
                            label = { Text("Spoof 40443", style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                        )
                        IconButton(onClick = { holder.pingProfile(profile) }, enabled = !isPinging) {
                            if (isPinging) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            else Icon(Icons.Rounded.Speed, "Real Ping")
                        }
                        IconButton(onClick = { editingProfile = profile }) { Icon(Icons.Rounded.Edit, "Edit") }
                        IconButton(onClick = { holder.togglePin(profile) }) {
                            Icon(Icons.Rounded.PushPin, "Pin", tint = if (profile.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { holder.deleteProfile(profile.id) }) { Icon(Icons.Rounded.DeleteOutline, "Delete") }
                    }
                }
            }
        }
    }

    if (showBackupDialog) {
        val qrMatrix = remember(backupQrToken) {
            runCatching { ConfigBackupCodec.generateQrMatrix(backupQrToken, 220) }.getOrNull()
        }
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            title = { Text(dtr("Cross-Device Backup (QR / JSON)", "بکاپ و همگام‌سازی (QR / JSON)"), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (qrMatrix != null && backupQrToken.length <= 2900) {
                        DesktopQrMatrixCanvas(matrix = qrMatrix, size = 196.dp)
                        Text(
                            text = dtr("Scan this QR using pnifox on Android to transfer all servers & rulesets.", "این کد QR را با اپلیکیشن اندروید pnifox اسکن کنید تا سرورها منتقل شوند."),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            text = dtr("Backup size is large for 1 QR code — copy token or JSON below.", "حجم بکاپ برای یک QR زیاد است؛ توکن یا JSON زیر را کپی کنید."),
                            style = MaterialTheme.typography.labelSmall,
                            color = DesktopSpatialTokens.Warning,
                        )
                    }
                    DesktopTechnicalCopyRow(
                        label = dtr("Compact Token (pnifox://backup/...)", "توکن فشرده بکاپ"),
                        value = backupQrToken,
                    )
                    val jsonCopiedBanner = dtr("Full JSON backup copied to clipboard.", "بکاپ کامل JSON در کلیپ‌بورد کپی شد.")
                    DesktopSecondaryButton(
                        text = dtr("Copy Full JSON", "کپی کامل JSON بکاپ"),
                        icon = Icons.Rounded.ContentCopy,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            clipboard.setText(AnnotatedString(backupJsonText))
                            holder.setBanner(jsonCopiedBanner)
                        },
                    )
                    DesktopSettingDivider()
                    OutlinedTextField(
                        value = backupPasteInput,
                        onValueChange = { backupPasteInput = it },
                        label = { Text(dtr("Paste JSON or pnifox://backup token", "جای‌گذاری JSON یا توکن بکاپ")) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                DesktopPrimaryButton(
                    text = dtr("Restore Backup", "بازیابی بکاپ"),
                    enabled = backupPasteInput.isNotBlank(),
                    onClick = {
                        holder.importBackup(backupPasteInput)
                        showBackupDialog = false
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) { Text(dtr("Close", "بستن")) }
            },
        )
    }


    if (showWorkerDeployDialog) {
        val uriHandler = LocalUriHandler.current
        val workerScope = rememberCoroutineScope()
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
                    dtr("Create Free Personal Server (Cloudflare Worker)", "ساخت سرور شخصی رایگان (Cloudflare Worker)"),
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
                                dtr("0-to-100 Setup (2 Minutes) & Honest Limits", "راهنمای صفر تا صد (۲ دقیقه) و محدودیت‌های واقعی"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                dtr(
                                    "1. No account yet? Click 'Free Sign-Up' below (email only, no card), verify your email, and open 'Workers & Pages' once to activate your free workers.dev subdomain.\n" +
                                        "2. Click '1-Tap API Token' below — permissions are already pre-checked! Just click Continue to summary → Create Token → Copy and paste it here.\n" +
                                        "• Zero Error 1101 & Full Privacy: No KV/D1, no third-party site. Your token is sent ONLY to api.cloudflare.com and NEVER saved (delete it anytime after setup).\n" +
                                        "• Real Free Limits: 100,000 requests/day (1–3 users), TCP only / no UDP (ideal for Web, Telegram, YouTube & AI — not gaming or static-IP crypto exchanges).\n" +
                                        "• 2026 Field Tips: Use a separate email (not your main work account), keep a neutral worker name, and if port 443 stalls try port 8443, No-TLS 8080, or enable Fragment + Clean IP Scanner.",
                                    "۱. اکانت کلادفلر ندارید؟ دکمه «ثبت‌نام رایگان» پایین را بزنید (فقط با ایمیل و بدون کارت بانکی)، ایمیل را تأیید کنید و یک‌بار وارد Workers & Pages شوید تا ساب‌دامین رایگان workers.dev شما فعال شود.\n" +
                                        "۲. دکمه «ساخت خودکار API Token» را بزنید — دسترسی‌ها از قبل تیک خورده‌اند! فقط Continue to summary ← Create Token ← Copy را بزنید و همین‌جا پیست کنید.\n" +
                                        "• بدون ارور 1101 و امنیت کامل: بدون KV/D1 و بدون سایت واسط. توکن شما هیچ‌جا ذخیره نمی‌شود و بعد از ساخت می‌توانید حذفش کنید.\n" +
                                        "• محدودیت واقعی پلن رایگان: ۱۰۰ هزار درخواست در روز (۱ تا ۳ نفر)، فقط TCP بدون UDP (عالی برای وب، تلگرام، اینستاگرام، یوتیوب و AI؛ مناسب گیمینگ و ترید/صرافی با IP ثابت نیست).\n" +
                                        "• نکات مهم ۲۰۲۶: با ایمیل جداگانه ثبت‌نام کنید (نه ایمیل کاری اصلی)، اسم ورکر را ساده بگذارید، و اگر پورت ۴۴۳ اختلال داشت، پورت ۸۴۴۳ یا بدون TLS (۸۰۸۰) یا Fragment + اسکنر IP تمیز pnifox را امتحان کنید.",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { runCatching { uriHandler.openUri(CloudflareWorkerDeployer.SIGNUP_URL) } },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                dtr("1. Free Sign-Up", "۱. ثبت‌نام رایگان کلادفلر"),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        Button(
                            onClick = { runCatching { uriHandler.openUri(CloudflareWorkerDeployer.TOKEN_CREATE_URL) } },
                            modifier = Modifier.weight(1.4f),
                        ) {
                            Icon(Icons.Rounded.Cloud, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                dtr("2. 1-Tap API Token (Pre-filled)", "۲. ساخت خودکار API Token (آماده)"),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }

                    if (activeSocksPort != null) {
                        Text(
                            text = dtr(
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
                        label = { Text(dtr("Cloudflare API Token *", "کد Cloudflare API Token *")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = accountId,
                            onValueChange = { accountId = it },
                            label = { Text(dtr("Account ID (Optional — auto)", "Account ID (اختیاری — خودکار)")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = workerName,
                            onValueChange = { workerName = it },
                            label = { Text(dtr("Worker Name", "نام ورکر")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Text(
                        dtr("Proxy IP (for ChatGPT & Cloudflare sites):", "انتخاب Proxy IP (برای باز کردن ChatGPT و سایت‌های کلادفلر):"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CloudflareWorkerDeployer.proxyIpPresets.forEach { preset ->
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
                        label = { Text(dtr("Custom Proxy IP (host:port)", "آدرس Proxy IP (دلخواه یا آماده)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        dtr("Clean Cloudflare Edge IP (Connection Address):", "آی‌پی تمیز کلادفلر (آدرس اتصال — قابل تعویض با اسکنر):"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CloudflareWorkerDeployer.cleanEdgePresets.forEach { preset ->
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
                        label = { Text(dtr("Clean IP / Domain (empty = worker domain)", "IP تمیز کلادفلر (خالی = دامنه خود ورکر)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        dtr("Port & TLS Mode (Use 8443 or No-TLS 8080 if 443 is throttled):", "انتخاب پورت و حالت TLS (در صورت اختلال ۴۴۳، پورت ۸۴۴۳ یا بدون TLS ۸۰۸۰ را بزنید):"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CloudflareWorkerDeployer.portPresets.forEach { preset ->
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
                                        Text(dtr("Copy VLESS Link (Share with 1–2 family/friends)", "کپی لینک VLESS (برای اشتراک با ۱ تا ۲ نفر)"), style = MaterialTheme.typography.labelSmall)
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
                        workerScope.launch {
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
                                holder.importServerConfigs(res.vlessUri)
                            }
                            isDeploying = false
                        }
                    },
                ) {
                    if (isDeploying) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(dtr("Deploying...", "در حال ساخت..."))
                    } else {
                        Text(dtr("Deploy & Add to Servers", "ساخت و افزودن خودکار"))
                    }
                }
            },
            dismissButton = {
                TextButton(enabled = !isDeploying, onClick = { showWorkerDeployDialog = false }) {
                    Text(dtr("Close", "بستن"))
                }
            },
        )
    }

    if (showImportDialog) {
        var raw by remember { mutableStateOf(clipboard.getText()?.text.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(dtr("Import Configs or Subscription", "ورود کانفیگ یا لینک اشتراک")) },
            text = {
                OutlinedTextField(
                    value = raw,
                    onValueChange = { raw = it },
                    label = { Text("vless://, vmess://, trojan://, hy2://, https://..., JSON") },
                    minLines = 5,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = { holder.importServerConfigs(raw); showImportDialog = false }) { Text(dtr("Import", "ثبت")) }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text(dtr("Cancel", "انصراف")) } },
        )
    }

    if (showSubDialog) {
        var name by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSubDialog = false },
            title = { Text(dtr("Add Subscription URL", "افزودن لینک اشتراک")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(dtr("Name", "نام")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("https://...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { holder.addSubscription(name, url); showSubDialog = false }) { Text(dtr("Save & Sync", "ذخیره")) }
            },
            dismissButton = { TextButton(onClick = { showSubDialog = false }) { Text(dtr("Cancel", "انصراف")) } },
        )
    }

    editingProfile?.let { target ->
        val isJson = remember(target.id, target.rawUri) { target.rawUri.trimStart().startsWith("{") }
        var useRaw by remember { mutableStateOf(false) }
        var name by remember(target.id) { mutableStateOf(target.name) }
        var address by remember(target.id) { mutableStateOf(target.address) }
        var portText by remember(target.id) { mutableStateOf(target.port.toString()) }
        var secret by remember(target.id) { mutableStateOf(target.secret) }
        var sni by remember(target.id) { mutableStateOf(target.sni) }
        var fakeSni by remember(target.id) { mutableStateOf(target.spoofFakeSni) }
        var transport by remember(target.id) { mutableStateOf(target.transport) }
        var path by remember(target.id) { mutableStateOf(target.pathOrServiceName) }
        var fp by remember(target.id) { mutableStateOf(target.tlsFingerprint) }
        var pubKey by remember(target.id) { mutableStateOf(target.realityPublicKey) }
        var shortId by remember(target.id) { mutableStateOf(target.realityShortId) }
        var fragment by remember(target.id) { mutableStateOf(target.fragmentEnabled) }
        var spoof by remember(target.id) { mutableStateOf(target.spoofLocalhost40443) }
        var rawJson by remember(target.id) { mutableStateOf(if (isJson) ShareLinkParser.formatPrettyJson(target.rawUri) else "") }
        var jsonErr by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { editingProfile = null },
            title = { Text(dtr("Edit Server & SNI Config", "ویرایش کانفیگ و SNI"), fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isJson) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = !useRaw, onClick = { useRaw = false }, label = { Text(dtr("Quick Fields", "ویرایش سریع")) })
                            FilterChip(selected = useRaw, onClick = { useRaw = true }, label = { Text("Raw JSON") })
                        }
                    }
                    if (isJson && useRaw) {
                        OutlinedTextField(
                            value = rawJson,
                            onValueChange = { rawJson = it; jsonErr = null },
                            label = { Text("Xray / MASQUE JSON") },
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            minLines = 10,
                            maxLines = 16,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        jsonErr?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall) }
                    } else {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(dtr("Name", "نام")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(dtr("Address", "آدرس")) }, singleLine = true, modifier = Modifier.weight(1.6f))
                            OutlinedTextField(value = portText, onValueChange = { portText = it.filter(Char::isDigit) }, label = { Text(dtr("Port", "پورت")) }, singleLine = true, modifier = Modifier.weight(0.9f))
                        }
                        OutlinedTextField(value = sni, onValueChange = { sni = it }, label = { Text("SNI") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        if (spoof || !isJson) {
                            OutlinedTextField(value = fakeSni, onValueChange = { fakeSni = it }, label = { Text(dtr("SNI Spoof 40443 Fake SNI", "SNI جعلی برای 40443")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                        OutlinedTextField(value = secret, onValueChange = { secret = it }, label = { Text(dtr("UUID / Password", "کلید / رمز")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = transport, onValueChange = { transport = it }, label = { Text(dtr("Transport", "انتقال")) }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = fp, onValueChange = { fp = it }, label = { Text("Fingerprint") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = path, onValueChange = { path = it }, label = { Text(dtr("Path / ServiceName", "مسیر")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = pubKey, onValueChange = { pubKey = it }, label = { Text("Reality PubKey") }, singleLine = true, modifier = Modifier.weight(1.4f))
                            OutlinedTextField(value = shortId, onValueChange = { shortId = it }, label = { Text("ShortId") }, singleLine = true, modifier = Modifier.weight(0.8f))
                        }
                        DesktopSwitchRow(dtr("TLS Fragment", "قطعه‌قطعه کردن TLS"), checked = fragment, onCheckedChange = { fragment = it })
                        if (!isJson) {
                            DesktopSwitchRow(dtr("Enable SNI Spoof 40443", "فعال‌سازی SNI Spoof 40443"), checked = spoof, onCheckedChange = { spoof = it })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isJson && useRaw) {
                            holder.saveRawJsonEdit(target, rawJson)
                                .onSuccess { editingProfile = null }
                                .onFailure { jsonErr = it.message }
                        } else {
                            holder.saveQuickEdit(
                                existing = target,
                                name = name,
                                address = address,
                                port = portText.toIntOrNull()?.coerceIn(1, 65535) ?: target.port,
                                secret = secret,
                                sni = sni,
                                transport = transport,
                                pathOrServiceName = path,
                                tlsFingerprint = fp,
                                realityPublicKey = pubKey,
                                realityShortId = shortId,
                                fragmentEnabled = fragment,
                                spoofLocalhost40443 = spoof,
                                spoofFakeSni = fakeSni,
                            )
                            editingProfile = null
                        }
                    },
                ) { Text(dtr("Save", "ذخیره")) }
            },
            dismissButton = { TextButton(onClick = { editingProfile = null }) { Text(dtr("Cancel", "انصراف")) } },
        )
    }
}
