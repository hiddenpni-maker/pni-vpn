package ir.pnifox.core.vpn

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import ir.pnifox.core.model.AppUpdateInfo
import ir.pnifox.core.model.UpdateDownloadState
import ir.pnifox.core.network.AppUpdateChecker
import ir.pnifox.core.network.VersionComparator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Genuine in-app Android APK downloader & installer (zero browser / GitHub redirect required).
 * Downloads the release APK with live byte progress and triggers Android's native PackageInstaller
 * via FileProvider (`${packageName}.fileprovider`).
 */
object AndroidInAppUpdater {

    suspend fun downloadAndInstall(
        context: Context,
        info: AppUpdateInfo,
        activeSocksPort: Int? = null,
        onState: (UpdateDownloadState) -> Unit,
    ) {
        val url = info.apkDownloadUrl
        if (url.isNullOrBlank()) {
            onState(UpdateDownloadState.Error("فایل APK در این ریلیز پیدا نشد"))
            return
        }
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val destFile = File(updatesDir, "pnifox-${info.versionName}.apk")
        val partFile = File(updatesDir, "${destFile.name}.part")
        // Remove only older versions so the current version's partial/complete download can resume
        updatesDir.listFiles()?.forEach { f ->
            if (f.isFile && !f.name.startsWith(destFile.name)) runCatching { f.delete() }
        }
        val resumedBytes = when {
            destFile.exists() -> destFile.length()
            partFile.exists() -> partFile.length()
            else -> 0L
        }
        val initFrac = if (info.apkSizeBytes > 0L) (resumedBytes.toFloat() / info.apkSizeBytes.toFloat()).coerceIn(0f, 1f) else 0f
        onState(UpdateDownloadState.Downloading(initFrac, resumedBytes, info.apkSizeBytes))
        val checker = AppUpdateChecker()
        val expectedSha256 = checker.fetchExpectedSha256(
            sumsUrl = info.apkSha256SumsUrl,
            assetName = info.apkAssetName,
            socksPort = activeSocksPort,
        )
        val res = checker.downloadAsset(
            url = url,
            destFile = destFile,
            socksPort = activeSocksPort,
            expectedSha256 = expectedSha256,
            onProgress = { done, total ->
                val effectiveTotal = if (total > 0L) total else info.apkSizeBytes
                val frac = if (effectiveTotal > 0L) (done.toFloat() / effectiveTotal.toFloat()).coerceIn(0f, 1f) else 0f
                onState(UpdateDownloadState.Downloading(frac, done, effectiveTotal))
            },
        )
        res.onSuccess { apkFile ->
            onState(UpdateDownloadState.ReadyToInstall(apkFile.absolutePath))
            withContext(Dispatchers.Main) {
                launchApkInstaller(context, apkFile)
            }
        }.onFailure { err ->
            onState(UpdateDownloadState.Error(err.message ?: "خطا در دانلود آپدیت"))
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(permIntent) }
            return false
        }
        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(installIntent)
            true
        }.getOrDefault(false)
    }

    /**
     * Removes already-installed or older APK files in `cacheDir/updates` and orphaned `ping-*.json` temp configs
     * without touching connection caches (`psiphon-cache`, `tor-cache`, WARP keys, or geo routing files).
     */
    fun cleanupStaleCaches(context: Context, currentVersionName: String): Long {
        var reclaimedBytes = 0L
        val cutoffMs = System.currentTimeMillis() - 3_600_000L
        runCatching {
            val updatesDir = File(context.cacheDir, "updates")
            if (updatesDir.exists() && updatesDir.isDirectory) {
                updatesDir.listFiles()?.forEach { f ->
                    if (!f.isFile) return@forEach
                    val shouldDelete = VersionComparator.isStaleCachedInstaller(f.name, currentVersionName) ||
                        f.lastModified() < System.currentTimeMillis() - 7L * 86_400_000L
                    if (shouldDelete) {
                        val len = f.length()
                        if (f.delete()) reclaimedBytes += len
                    }
                }
            }
        }
        runCatching {
            context.cacheDir.listFiles()?.forEach { f ->
                if (f.isFile && f.name.startsWith("ping-") && f.name.endsWith(".json") && f.lastModified() < cutoffMs) {
                    val len = f.length()
                    if (f.delete()) reclaimedBytes += len
                }
            }
        }
        return reclaimedBytes
    }
}
