package com.zdari.darijuegos.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class UpdateManager(private val context: Context) {

    private val repoUrl = "https://api.github.com/repos/eldarioqueprograma/darijuegos/releases/latest"

    data class UpdateInfo(
        val tagName: String,
        val downloadUrl: String,
    )

    suspend fun checkForUpdates(currentVersion: String): UpdateInfo? {
        return withContext(Dispatchers.IO) {
            try {
                val connection = (URL(repoUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "Darijuegos-Updater")
                    connectTimeout = 10_000
                    readTimeout = 10_000
                }

                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext null
                }

                val json = connection.inputStream.bufferedReader().use { it.readText() }
                val release = JSONObject(json)
                val latestTag = release.optString("tag_name")

                if (latestTag.isBlank() || compareVersions(latestTag, currentVersion) <= 0) {
                    return@withContext null
                }

                val assets = release.optJSONArray("assets") ?: return@withContext null
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        return@withContext UpdateInfo(
                            tagName = latestTag,
                            downloadUrl = asset.getString("browser_download_url")
                        )
                    }
                }

                null
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    suspend fun downloadAndInstall(downloadUrl: String) {
        withContext(Dispatchers.IO) {
            try {
                val connection = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "Darijuegos-Updater")
                    connectTimeout = 15_000
                    readTimeout = 30_000
                }
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext
                }

                val apkFile = File(context.cacheDir, "update.apk")
                connection.inputStream.use { input ->
                    apkFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                withContext(Dispatchers.Main) {
                    installApk(apkFile)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun installApk(file: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }

    private fun compareVersions(remote: String, local: String): Int {
        val remoteParts = normalizeVersion(remote)
        val localParts = normalizeVersion(local)
        val maxSize = maxOf(remoteParts.size, localParts.size)

        for (i in 0 until maxSize) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r != l) {
                return r.compareTo(l)
            }
        }
        return 0
    }

    private fun normalizeVersion(raw: String): List<Int> {
        return raw
            .trim()
            .removePrefix("v")
            .split('.', '-', '_')
            .mapNotNull { token -> token.filter(Char::isDigit).toIntOrNull() }
            .ifEmpty { listOf(0) }
    }
}
