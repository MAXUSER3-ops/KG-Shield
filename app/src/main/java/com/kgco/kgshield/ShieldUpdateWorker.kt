package com.kgco.kgshield

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.WorkerParameters
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ShieldUpdateWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val prefs = applicationContext.getSharedPreferences("kg_shield_updates", Context.MODE_PRIVATE)
            val manifestText = downloadText(UPDATE_MANIFEST_URL)
            val manifest = JSONObject(manifestText)

            val latestVersionCode = manifest.getInt("versionCode")
            val latestVersionName = manifest.getString("versionName")
            val apkUrl = manifest.getString("apkUrl")
            val signaturesUrl = manifest.getString("signaturesUrl")

            require(apkUrl.startsWith("https://github.com/MAXUSER3-ops/KG-Shield/releases/")) {
                "APK URL is not an official KG Shield release URL"
            }
            require(signaturesUrl == SIGNATURES_URL) {
                "Unexpected signature database URL"
            }

            val signaturesText = downloadText(signaturesUrl)
            val metadataText = downloadText(METADATA_URL)
            val metadata = JSONObject(metadataText)
            val signatureObject = JSONObject(signaturesText)
            val entries = mutableMapOf<String, String>()
            val keys = signatureObject.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                entries[key] = signatureObject.getString(key)
            }
            // Validate every entry before replacing the currently stored database.
            ThreatSignatures.fromEntries(entries)

            prefs.edit()
                .putString("signatures_json", signaturesText)
                .putInt("latest_version_code", latestVersionCode)
                .putString("latest_version_name", latestVersionName)
                .putString("latest_apk_url", apkUrl)
                .putBoolean("app_update_available", latestVersionCode > applicationContext.packageManager.getPackageInfo(applicationContext.packageName, 0).versionCode)
                .putString("last_update_check", "Update check completed")
                .putInt("signature_count", metadata.optInt("hashCount", entries.size))
                .putString("signature_source", metadata.optString("source", "Unknown source"))
                .putString("signature_updated_at", metadata.optString("updatedAt", "Unknown"))
                .remove("last_update_error")
                .apply()

            Result.success()
        } catch (e: Exception) {
            val prefs = applicationContext.getSharedPreferences("kg_shield_updates", Context.MODE_PRIVATE)
            prefs.edit().putString("last_update_error", e.message ?: e.javaClass.simpleName).apply()
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    private fun downloadText(address: String): String {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 15000
        connection.requestMethod = "GET"
        connection.setRequestProperty("User-Agent", "KG-Shield-Android")
        return try {
            require(connection.responseCode in 200..299) { "Server returned ${connection.responseCode}" }
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        const val WORK_NAME = "kg_shield_wifi_updates"
        const val UPDATE_MANIFEST_URL =
            "https://raw.githubusercontent.com/MAXUSER3-ops/KG-Shield/main/updates.json"
        const val SIGNATURES_URL =
            "https://raw.githubusercontent.com/MAXUSER3-ops/KG-Shield/main/app/src/main/assets/signatures.json"
        const val METADATA_URL =
            "https://raw.githubusercontent.com/MAXUSER3-ops/KG-Shield/main/threat-intel-meta.json"

        fun wifiOnlyConstraints() = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .build()
    }
}
