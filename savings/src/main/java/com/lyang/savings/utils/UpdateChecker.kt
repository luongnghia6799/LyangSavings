package com.lyang.savings.utils

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class UpdateInfo(
    val tagName: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val remoteSha256: String?,
    val localSha256: String,
    val currentVersion: String,
    val hasUpdate: Boolean
)

object GitHubUpdateChecker {
    private const val REPO_OWNER = "luongnghia6799"
    private const val REPO_NAME = "LyangSavings"
    private const val LATEST_RELEASE_URL = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"

    fun getCurrentVersionName(context: Context): String {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.versionName ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }
    }

    fun computeInstalledApkSha256(context: Context): String {
        return try {
            val apkFile = File(context.applicationInfo.sourceDir)
            computeFileSha256(apkFile)
        } catch (_: Exception) {
            ""
        }
    }

    fun computeFileSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { fis ->
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (fis.read(buffer).also { bytesRead = it } != -1) {
                digest.update(buffer, 0, bytesRead)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    suspend fun checkForUpdate(context: Context): Result<UpdateInfo> = withContext(Dispatchers.IO) {
        try {
            val localSha = computeInstalledApkSha256(context)
            val currentVersion = getCurrentVersionName(context)

            val conn = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "LyangSavings-Android")
            }

            val responseCode = conn.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                conn.disconnect()
                return@withContext Result.failure(Exception("Không thể kiểm tra cập nhật (HTTP $responseCode)"))
            }

            val bodyText = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val json = JSONObject(bodyText)
            val tagName = json.optString("tag_name", "")
            val notes = json.optString("body", "")
            val assets = json.optJSONArray("assets")

            var downloadUrl = ""
            var assetDigest: String? = null

            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        downloadUrl = asset.optString("browser_download_url", "")
                        val digestRaw = asset.optString("digest", "")
                        if (digestRaw.startsWith("sha256:", ignoreCase = true)) {
                            assetDigest = digestRaw.substringAfter(":").trim().lowercase()
                        }
                        break
                    }
                }
            }

            // Fallback: parse "SHA256: <64-hex>" from release notes
            val bodyShaRegex = Regex("SHA256\\s*[:=]\\s*([a-fA-F0-9]{64})", RegexOption.IGNORE_CASE)
            val remoteSha = assetDigest ?: bodyShaRegex.find(notes)?.groupValues?.getOrNull(1)?.lowercase()

            val normalizedTag = tagName.removePrefix("v").removePrefix("V").trim()
            val normalizedCurrent = currentVersion.removePrefix("v").removePrefix("V").trim()

            // Compare by SHA-256 first (if available), otherwise fallback to version tag
            val hasUpdate = if (!remoteSha.isNullOrEmpty() && localSha.isNotEmpty()) {
                !remoteSha.equals(localSha, ignoreCase = true)
            } else {
                normalizedTag.isNotEmpty() && normalizedTag != normalizedCurrent
            }

            Result.success(
                UpdateInfo(
                    tagName = tagName.ifEmpty { "v$normalizedCurrent" },
                    releaseNotes = notes.replace(bodyShaRegex, "").trim(),
                    downloadUrl = downloadUrl,
                    remoteSha256 = remoteSha,
                    localSha256 = localSha,
                    currentVersion = currentVersion,
                    hasUpdate = hasUpdate && downloadUrl.isNotEmpty()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val outFile = File(updatesDir, "LyangSavings-update.apk")
            if (outFile.exists()) outFile.delete()

            val conn = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "LyangSavings-Android")
            }

            val totalBytes = conn.contentLengthLong
            conn.inputStream.use { input ->
                FileOutputStream(outFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0) {
                            onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                }
            }
            conn.disconnect()
            onProgress(1f)
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun installApk(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }
}
