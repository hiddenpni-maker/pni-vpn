package ir.pnifox.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import ir.pnifox.core.network.ConfigBackupCodec
import ir.pnifox.core.ui.LocalPnifoxDarkMode
import ir.pnifox.core.ui.PnifoxRadius
import ir.pnifox.core.ui.PnifoxSpatialTokens
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import ir.pnifox.core.model.TunnelState
import ir.pnifox.core.model.UpdateCheckState
import ir.pnifox.core.model.UpdateDownloadState
import ir.pnifox.core.vpn.AndroidInAppUpdater
import ir.pnifox.core.vpn.VpnController
import ir.pnifox.core.network.AppUpdateChecker
import ir.pnifox.feature.mhr.MhrRoute
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import ir.pnifox.core.database.PnifoxDataRepository
import ir.pnifox.core.database.PreferencesRepository
import ir.pnifox.core.model.AppLanguage
import ir.pnifox.core.model.AppSettings
import ir.pnifox.core.network.ShareLinkParser
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import ir.pnifox.core.model.ActiveSectionEngine
import ir.pnifox.core.ui.PnifoxTheme
import ir.pnifox.core.ui.R as UiR
import ir.pnifox.core.ui.tr
import ir.pnifox.feature.dns.DnsRoute
import ir.pnifox.feature.home.GamingRoute
import ir.pnifox.feature.home.FirefoxVpnRoute
import ir.pnifox.feature.home.HomeRoute
import ir.pnifox.feature.scanner.ScannerRoute
import ir.pnifox.feature.servers.ServersRoute
import ir.pnifox.feature.settings.SettingsRoute
import ir.pnifox.feature.stats.StatsRoute
import kotlinx.coroutines.launch
import javax.inject.Inject

private enum class BottomTab(
    val route: String,
    val labelEn: String,
    val labelFa: String,
    val icon: ImageVector,
) {
    HUB("hub", "Unblock", "رفع فیلتر", Icons.Rounded.Bolt),
    SERVERS("servers", "Servers", "سرورها", Icons.Rounded.Storage),
    DNS("dns", "DNS", "DNS", Icons.Rounded.Dns),
    SCANNER("scanner", "Scan", "اسکنر", Icons.Rounded.Radar),
    STATS("stats", "Stats", "مصرف", Icons.Rounded.BarChart),
}

private enum class HubSubSection(
    val labelEn: String,
    val labelFa: String,
    val icon: ImageVector,
) {
    UNBLOCK("Unblock", "رفع فیلتر", Icons.Rounded.Bolt),
    GAMING("Gaming", "گیمینگ", Icons.Rounded.SportsEsports),
    MHR("MHR", "MHR", Icons.Rounded.Shield),
    FIREFOX_VPN("Firefox", "فایرفاکس", Icons.Rounded.Public),
}

private const val ROUTE_SETTINGS = "settings"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var preferencesRepo: PreferencesRepository
    @Inject lateinit var dataRepo: PnifoxDataRepository
    @Inject lateinit var vpnController: VpnController

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* handled gracefully; PniVpnService posts speed updates when granted */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        handleIncomingShareIntent(intent)
        requestNotificationPermissionIfNeeded()

        setContent {
            val loadedSettings by preferencesRepo.appSettingsFlow.collectAsStateWithLifecycle(initialValue = null)
            val appSettings = loadedSettings ?: AppSettings()
            val showLanguageDialog = loadedSettings?.hasSelectedLanguage == false
            val showTelegramJoinDialog = loadedSettings != null &&
                loadedSettings?.hasSelectedLanguage == true &&
                loadedSettings?.hasPromptedTelegramJoin == false
            var availableUpdate by remember { mutableStateOf<ir.pnifox.core.model.AppUpdateInfo?>(null) }

            val installedVersion = remember {
                runCatching { packageManager.getPackageInfo(packageName, 0).versionName ?: "2.0.0" }.getOrDefault("2.0.0")
            }

            LaunchedEffect(loadedSettings?.autoCheckUpdates) {
                if (loadedSettings?.autoCheckUpdates == true) {
                    val state = AppUpdateChecker().checkLatestRelease(
                        currentVersionName = installedVersion,
                        supportedAbis = Build.SUPPORTED_ABIS.toList(),
                    )
                    if (state is UpdateCheckState.UpdateAvailable &&
                        state.info.latestTag != loadedSettings?.lastDismissedUpdateTag
                    ) {
                        availableUpdate = state.info
                    }
                }
            }

            PnifoxTheme(
                language = appSettings.language,
                themeMode = appSettings.themeMode,
                accentColor = appSettings.accentColor,
            ) {
                PnifoxRootScreen(
                    language = appSettings.language,
                    onOpenTelegram = { openTelegramAndMarkJoined(appSettings.telegramUrl) },
                )

                if (showLanguageDialog) {
                    FirstLaunchLanguageDialog(
                        onPickLanguage = { lang ->
                            lifecycleScope.launch {
                                preferencesRepo.updateAppSettings {
                                    it.copy(language = lang, hasSelectedLanguage = true)
                                }
                            }
                        },
                    )
                } else if (showTelegramJoinDialog) {
                    FirstLaunchTelegramDialog(
                        channelUrl = appSettings.telegramUrl,
                        onOpenAndComplete = { openTelegramAndMarkJoined(appSettings.telegramUrl) },
                        onDismissOnly = { markTelegramPromptSeen() },
                    )
                } else if (availableUpdate != null) {
                    val upd = availableUpdate!!
                    var dlState by remember(upd.latestTag) { mutableStateOf<UpdateDownloadState>(UpdateDownloadState.Idle) }
                    val isDownloading = dlState is UpdateDownloadState.Downloading
                    AlertDialog(
                        onDismissRequest = { if (!isDownloading) availableUpdate = null },
                        title = {
                            Text(
                                text = tr("Update Available (${upd.latestTag})", "نسخه جدید منتشر شد (${upd.latestTag})"),
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = tr(
                                        "Current: $installedVersion -> New: ${upd.versionName}",
                                        "نسخه فعلی: $installedVersion  •  نسخه جدید: ${upd.versionName}",
                                    ),
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (upd.changelog.isNotBlank()) {
                                    Text(text = upd.changelog.take(360))
                                }
                                when (val st = dlState) {
                                    is UpdateDownloadState.Downloading -> {
                                        val pct = (st.progress * 100f).toInt()
                                        val doneMb = String.format(java.util.Locale.US, "%.1f", st.downloadedBytes / 1048576.0)
                                        val totMb = if (st.totalBytes > 0L) String.format(java.util.Locale.US, "%.1f", st.totalBytes / 1048576.0) else "..."
                                        androidx.compose.material3.LinearProgressIndicator(
                                            progress = { st.progress },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        Text(
                                            text = tr("Downloading in-app: $pct% ($doneMb / $totMb MB)", "در حال دانلود درون‌برنامه‌ای: $pct% ($doneMb از $totMb مگابایت)"),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                    is UpdateDownloadState.ReadyToInstall -> {
                                        Text(
                                            text = tr("Download complete! Tap Install below.", "دانلود کامل شد! اگر صفحه نصب باز نشد دکمه «نصب» را بزنید."),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    is UpdateDownloadState.Error -> {
                                        Text(
                                            text = st.message,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                    UpdateDownloadState.Idle -> Unit
                                }
                            }
                        },
                        confirmButton = {
                            val ready = dlState as? UpdateDownloadState.ReadyToInstall
                            Button(
                                enabled = !isDownloading,
                                onClick = {
                                    if (ready != null) {
                                        AndroidInAppUpdater.launchApkInstaller(this@MainActivity, java.io.File(ready.filePath))
                                    } else {
                                        lifecycleScope.launch {
                                            val activeSocks = (vpnController.tunnelState.value as? TunnelState.Connected)?.localSocksPort
                                            AndroidInAppUpdater.downloadAndInstall(
                                                context = this@MainActivity,
                                                info = upd,
                                                activeSocksPort = activeSocks,
                                                onState = { dlState = it },
                                            )
                                        }
                                    }
                                },
                            ) {
                                Text(
                                    when {
                                        isDownloading -> tr("Downloading...", "در حال دانلود...")
                                        ready != null -> tr("Install Now", "نصب نسخه جدید")
                                        else -> tr("Download & Install", "دانلود و نصب مستقیم")
                                    },
                                )
                            }
                        },
                        dismissButton = {
                            if (!isDownloading) {
                                TextButton(
                                    onClick = {
                                        val tag = upd.latestTag
                                        availableUpdate = null
                                        lifecycleScope.launch {
                                            preferencesRepo.updateAppSettings { it.copy(lastDismissedUpdateTag = tag) }
                                        }
                                    },
                                ) {
                                    Text(tr("Later", "بعداً"))
                                }
                            }
                        },
                    )
                }
            }
        }
    }

    private fun markTelegramPromptSeen() {
        lifecycleScope.launch {
            preferencesRepo.updateAppSettings { it.copy(hasPromptedTelegramJoin = true) }
        }
    }

    private fun openTelegramAndMarkJoined(channelUrl: String) {
        markTelegramPromptSeen()
        val tgHandle = channelUrl.substringAfterLast('/').trim().removePrefix("@").ifBlank { "otaqe_pni" }
        val tgIntent = Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?domain=$tgHandle"))
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(channelUrl.ifBlank { "https://t.me/otaqe_pni" }))
        runCatching { startActivity(tgIntent) }
            .onFailure { runCatching { startActivity(webIntent) } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingShareIntent(intent)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                runCatching { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
            }
        }
    }

    private fun handleIncomingShareIntent(intent: Intent?) {
        val rawUri = intent?.dataString ?: return
        if (rawUri.startsWith("pnifox://backup/", ignoreCase = true)) {
            ConfigBackupCodec.parseBackup(rawUri).onSuccess { bundle ->
                lifecycleScope.launch {
                    if (bundle.profiles.isNotEmpty()) dataRepo.saveProfiles(bundle.profiles)
                    bundle.subscriptions.forEach { dataRepo.saveSubscription(it) }
                    preferencesRepo.updateAppSettings { cur ->
                        cur.copy(activeProfileId = cur.activeProfileId ?: bundle.profiles.firstOrNull()?.id)
                    }
                }
            }
            return
        }
        val profiles = ShareLinkParser.parseBatch(rawUri)
        if (profiles.isEmpty()) return
        lifecycleScope.launch {
            dataRepo.saveProfiles(profiles)
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun PnifoxRootScreen(
    language: AppLanguage,
    onOpenTelegram: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute != ROUTE_SETTINGS
    var activeHubSection by remember { mutableStateOf(HubSubSection.UNBLOCK) }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateBySection: (ActiveSectionEngine) -> Unit = { sec ->
        when (sec) {
            ActiveSectionEngine.AETHER -> {
                activeHubSection = HubSubSection.UNBLOCK
                navigateToTab(BottomTab.HUB.route)
            }
            ActiveSectionEngine.GAMING -> {
                activeHubSection = HubSubSection.GAMING
                navigateToTab(BottomTab.HUB.route)
            }
            ActiveSectionEngine.MHR -> {
                activeHubSection = HubSubSection.MHR
                navigateToTab(BottomTab.HUB.route)
            }
            ActiveSectionEngine.FIREFOX_VPN -> {
                activeHubSection = HubSubSection.FIREFOX_VPN
                navigateToTab(BottomTab.HUB.route)
            }
            ActiveSectionEngine.SERVER -> navigateToTab(BottomTab.SERVERS.route)
            ActiveSectionEngine.DNS -> navigateToTab(BottomTab.DNS.route)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                val isDark = LocalPnifoxDarkMode.current
                val dockColor = if (isDark) PnifoxSpatialTokens.GlassDock else MaterialTheme.colorScheme.surface
                Surface(
                    color = dockColor,
                    tonalElevation = 0.dp,
                ) {
                    Column {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.25f else 0.14f),
                        )
                        NavigationBar(
                            containerColor = androidx.compose.ui.graphics.Color.Transparent,
                            tonalElevation = 0.dp,
                        ) {
                            val hierarchy = backStackEntry?.destination?.hierarchy
                            BottomTab.entries.forEach { tab ->
                                val selected = hierarchy?.any { it.route == tab.route } == true
                                val label = if (language == AppLanguage.PERSIAN) tab.labelFa else tab.labelEn
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = { Icon(tab.icon, contentDescription = label, modifier = Modifier.size(22.dp)) },
                                    label = { Text(text = label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.HUB.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            composable(BottomTab.HUB.route) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Spatial frosted glass Hub section selector pills
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(PnifoxRadius.lg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            HubSubSection.entries.forEach { sub ->
                                val isSelected = activeHubSection == sub
                                val lbl = if (language == AppLanguage.PERSIAN) sub.labelFa else sub.labelEn
                                Surface(
                                    onClick = { activeHubSection = sub },
                                    shape = RoundedCornerShape(PnifoxRadius.md),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else androidx.compose.ui.graphics.Color.Transparent,
                                    border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)) else null,
                                    modifier = Modifier.heightIn(min = 34.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            sub.icon,
                                            null,
                                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            lbl,
                                            maxLines = 1,
                                            softWrap = false,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (activeHubSection) {
                            HubSubSection.UNBLOCK -> HomeRoute(
                                onNavigateServers = { navigateToTab(BottomTab.SERVERS.route) },
                                onNavigateScanner = { navigateToTab(BottomTab.SCANNER.route) },
                                onNavigateDns = { navigateToTab(BottomTab.DNS.route) },
                                onNavigateSettings = { navController.navigate(ROUTE_SETTINGS) },
                                onNavigateStats = { navigateToTab(BottomTab.STATS.route) },
                                onNavigateSection = navigateBySection,
                                onOpenTelegram = onOpenTelegram,
                            )
                            HubSubSection.GAMING -> GamingRoute(
                                onNavigateSection = navigateBySection,
                                onNavigateServers = { navigateToTab(BottomTab.SERVERS.route) },
                                onNavigateSettings = { navController.navigate(ROUTE_SETTINGS) },
                                onOpenTelegram = onOpenTelegram,
                            )
                            HubSubSection.MHR -> MhrRoute()
                            HubSubSection.FIREFOX_VPN -> FirefoxVpnRoute()
                        }
                    }
                }
            }
            composable(BottomTab.SERVERS.route) {
                ServersRoute(
                    onNavigateScanner = { navigateToTab(BottomTab.SCANNER.route) },
                    onNavigateDns = { navigateToTab(BottomTab.DNS.route) },
                )
            }
            composable(BottomTab.SCANNER.route) {
                ScannerRoute()
            }
            composable(BottomTab.DNS.route) {
                DnsRoute(onNavigateScanner = { navigateToTab(BottomTab.SCANNER.route) })
            }
            composable(BottomTab.STATS.route) {
                StatsRoute()
            }
            composable(ROUTE_SETTINGS) {
                SettingsRoute(onBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
private fun FirstLaunchTelegramDialog(
    channelUrl: String,
    onOpenAndComplete: () -> Unit,
    onDismissOnly: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissOnly,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(UiR.drawable.pnifox_makima_logo),
                    contentDescription = "pnifox",
                    modifier = Modifier.size(36.dp).clip(CircleShape),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = tr("Join pnifox Telegram", "عضویت در کانال تلگرام pnifox"),
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr(
                        "Welcome to pnifox! Join our Telegram channel for latest app updates, MASQUE/VLESS configs, and guides:",
                        "به pnifox خوش آمدید! برای دریافت آخرین نسخه‌ها، کانفیگ‌های جدید (MASQUE / VLESS) و آموزش‌ها، در کانال تلگرام ما عضو شوید:",
                    ),
                )
                Text(
                    text = channelUrl.ifBlank { "https://t.me/otaqe_pni" },
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        confirmButton = {
            Button(onClick = onOpenAndComplete) {
                Text(tr("Join Channel", "جوین در کانال"))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismissOnly) {
                Text(tr("OK", "اوکی"))
            }
        },
    )
}

@Composable
private fun FirstLaunchLanguageDialog(
    onPickLanguage: (AppLanguage) -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(UiR.drawable.pnifox_makima_logo),
                    contentDescription = "pnifox",
                    modifier = Modifier.size(36.dp).clip(CircleShape),
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Choose Language • انتخاب زبان",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Please select your preferred app language:\nلطفاً زبان برنامه را انتخاب کنید:")
                Button(
                    onClick = { onPickLanguage(AppLanguage.PERSIAN) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("🇮🇷  فارسی (Persian)")
                }
                OutlinedButton(
                    onClick = { onPickLanguage(AppLanguage.ENGLISH) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("🇺🇸  English")
                }
            }
        },
        confirmButton = {},
    )
}
