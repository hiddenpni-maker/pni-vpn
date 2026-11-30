package ir.pnifox.core.network

import ir.pnifox.core.model.AppUpdateInfo
import ir.pnifox.core.model.UpdateCheckState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object VersionComparator {

    fun parseNumericParts(version: String): Triple<Int, Int, Int> {
        val cleaned = version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
        val parts = cleaned.split('.')
        val major = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val minor = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val patch = parts.getOrNull(2)?.toIntOrNull() ?: 0
        return Triple(major, minor, patch)
    }

    fun isRemoteNewer(currentVersion: String, remoteTag: String): Boolean {
        val cur = parseNumericParts(currentVersion)
        val rem = parseNumericParts(remoteTag)
        if (rem.first != cur.first) return rem.first > cur.first
        if (rem.second != cur.second) return rem.second > cur.second
        if (rem.third != cur.third) return rem.third > cur.third
        val curPre = currentVersion.substringAfter('-', "")
        val remPre = remoteTag.substringAfter('-', "")
        // Stable release (no pre-release suffix) supersedes same numeric pre-release (e.g. 2.0.0 > 2.0.0-phase1)
        return curPre.isNotBlank() && remPre.isBlank()
    }
}

class AppUpdateChecker {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun checkLatestRelease(
        currentVersionName: String,
        ownerRepo: String = DEFAULT_REPO,
    ): UpdateCheckState = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("https://api.github.com/repos/$ownerRepo/releases/latest")
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "pnifox-android/$currentVersionName")
            .build()

        runCatching {
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext if (resp.code == 404) {
                        UpdateCheckState.UpToDate(currentVersionName)
                    } else {
                        UpdateCheckState.Error("HTTP ${resp.code}: ${resp.message}")
                    }
                }
                val body = resp.body?.string().orEmpty()
                val obj = json.parseToJsonElement(body) as? JsonObject
                    ?: return@withContext UpdateCheckState.Error("Invalid GitHub release JSON")

                val tagName = obj["tag_name"]?.jsonPrimitive?.content.orEmpty()
                if (tagName.isBlank()) {
                    return@withContext UpdateCheckState.UpToDate(currentVersionName)
                }

                if (!VersionComparator.isRemoteNewer(currentVersionName, tagName)) {
                    return@withContext UpdateCheckState.UpToDate(currentVersionName)
                }

                val assets = obj["assets"] as? JsonArray
                var apkUrl: String? = null
                var apkSize = 0L
                var winExeUrl: String? = null
                var winExeSize = 0L
                var winZipUrl: String? = null
                var winZipSize = 0L
                assets?.forEach { el ->
                    val asset = el as? JsonObject ?: return@forEach
                    val name = asset["name"]?.jsonPrimitive?.content.orEmpty()
                    val dlUrl = asset["browser_download_url"]?.jsonPrimitive?.content
                    val sz = asset["size"]?.jsonPrimitive?.longOrNull ?: 0L
                    when {
                        apkUrl == null && name.endsWith(".apk", ignoreCase = true) -> {
                            apkUrl = dlUrl
                            apkSize = sz
                        }
                        winExeUrl == null && name.endsWith(".exe", ignoreCase = true) -> {
                            winExeUrl = dlUrl
                            winExeSize = sz
                        }
                        winZipUrl == null && name.endsWith(".zip", ignoreCase = true) && name.contains("windows", ignoreCase = true) -> {
                            winZipUrl = dlUrl
                            winZipSize = sz
                        }
                    }
                }

                val info = AppUpdateInfo(
                    latestTag = tagName,
                    versionName = tagName.removePrefix("v").removePrefix("V"),
                    releaseName = obj["name"]?.jsonPrimitive?.content.orEmpty().ifBlank { tagName },
                    changelog = sanitizeReleaseNotes(obj["body"]?.jsonPrimitive?.content.orEmpty()),
                    releaseUrl = obj["html_url"]?.jsonPrimitive?.content
                        .orEmpty()
                        .ifBlank { "https://github.com/$ownerRepo/releases/latest" },
                    apkDownloadUrl = apkUrl,
                    apkSizeBytes = apkSize,
                    windowsExeDownloadUrl = winExeUrl,
                    windowsExeSizeBytes = winExeSize,
                    windowsZipDownloadUrl = winZipUrl,
                    windowsZipSizeBytes = winZipSize,
                    publishedAt = obj["published_at"]?.jsonPrimitive?.content.orEmpty().take(10),
                )
                UpdateCheckState.UpdateAvailable(info = info, currentVersion = currentVersionName)
            }
        }.getOrElse { err ->
            UpdateCheckState.Error(err.message ?: err::class.java.simpleName)
        }
    }

    suspend fun downloadAsset(
        url: String,
        destFile: java.io.File,
        socksPort: Int? = null,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> },
    ): Result<java.io.File> = withContext(Dispatchers.IO) {
        runCatching {
            val builder = OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
            if (socksPort != null && socksPort > 0) {
                builder.proxy(java.net.Proxy(java.net.Proxy.Type.SOCKS, java.net.InetSocketAddress("127.0.0.1", socksPort)))
            }
            val dlClient = builder.build()
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "pnifox-updater/2.7")
                .build()
            destFile.parentFile?.mkdirs()
            val tmpFile = java.io.File(destFile.parentFile, "${destFile.name}.part")
            dlClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}: ${resp.message}")
                val body = resp.body ?: error("Empty download response")
                val total = body.contentLength()
                var downloaded = 0L
                var lastEmit = 0L
                body.byteStream().use { input ->
                    tmpFile.outputStream().use { output ->
                        val buf = ByteArray(32 * 1024)
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            output.write(buf, 0, n)
                            downloaded += n
                            val now = System.currentTimeMillis()
                            if (now - lastEmit >= 120L || (total > 0L && downloaded >= total)) {
                                lastEmit = now
                                onProgress(downloaded, total)
                            }
                        }
                    }
                }
                if (destFile.exists()) destFile.delete()
                if (!tmpFile.renameTo(destFile)) {
                    tmpFile.copyTo(destFile, overwrite = true)
                    tmpFile.delete()
                }
                onProgress(downloaded, if (total > 0L) total else downloaded)
            }
            destFile
        }
    }

    companion object {
        const val DEFAULT_REPO = "hiddenpni-maker/pni-vpn"
    }

    private fun sanitizeReleaseNotes(raw: String): String {
        if (raw.isBlank()) return ""
        val noHtml = raw
            .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("</(p|div|h[1-6]|li|tr)>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
        return noHtml
            .lineSequence()
            .map { it.trim() }
            .filter { line ->
                line.isNotBlank() &&
                    !line.startsWith("---") &&
                    !line.startsWith("|") &&
                    !line.startsWith("<!--")
            }
            .map { line ->
                line.replace(Regex("^#{1,6}\\s*"), "")
                    .replace("**", "")
                    .replace("`", "")
            }
            .joinToString("\n")
            .trim()
    }
}
