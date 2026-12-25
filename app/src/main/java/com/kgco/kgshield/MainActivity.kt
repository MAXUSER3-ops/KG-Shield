package com.kgco.kgshield

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.documentfile.provider.DocumentFile
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    private lateinit var resultText: TextView
    private lateinit var statusText: TextView
    private lateinit var scanButton: Button
    private lateinit var countText: TextView
    private lateinit var updateStatusText: TextView
    private lateinit var updateDownloadButton: Button
    private lateinit var updateHelpButton: Button
    private lateinit var scanHelpButton: Button
    private val navy = Color.rgb(7, 11, 20)
    private val panel = Color.rgb(16, 26, 43)
    private val blue = Color.rgb(37, 131, 255)
    private val muted = Color.rgb(157, 174, 198)
    private val white = Color.WHITE

    private val folderPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri == null) {
            setStatus("READY", "No folder selected. Choose a folder when you're ready.")
        } else {
            try {
                contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                scanSelectedFolder(uri)
            } catch (e: Exception) {
                setStatus("ACCESS ERROR", "Could not access that folder: ${e.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy
        window.decorView.systemUiVisibility = 0

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setBackgroundColor(navy)
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(navy)
            addView(page)
        }

        val brand = TextView(this).apply {
            text = "KG co.  /  DEVICE PROTECTION"
            textSize = 11f
            letterSpacing = 0.13f
            setTextColor(blue)
            typeface = Typeface.DEFAULT_BOLD
        }
        page.addView(brand)

        val heading = TextView(this).apply {
            text = "KG SHIELD"
            textSize = 31f
            letterSpacing = 0.04f
            setTextColor(white)
            typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
            setPadding(0, dp(8), 0, 0)
        }
        page.addView(heading)

        val subtitle = TextView(this).apply {
            text = "A clearer view of the files you choose to scan."
            textSize = 14f
            setTextColor(muted)
            setPadding(0, dp(5), 0, dp(20))
        }
        page.addView(subtitle)

        val statusCard = card()
        statusCard.orientation = LinearLayout.VERTICAL
        statusCard.setPadding(dp(18), dp(18), dp(18), dp(18))
        statusText = TextView(this).apply {
            text = "●  READY TO SCAN"
            textSize = 13f
            letterSpacing = 0.04f
            setTextColor(Color.rgb(85, 190, 255))
            typeface = Typeface.DEFAULT_BOLD
        }
        statusCard.addView(statusText)
        val statusDescription = TextView(this).apply {
            text = "KG Shield is waiting for you to select a folder."
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(9), 0, 0)
            tag = "status_description"
        }
        statusCard.addView(statusDescription)
        page.addView(statusCard, matchWrap())

        val scanTitle = sectionTitle("QUICK SCAN")
        page.addView(scanTitle)
        val scanCard = card()
        scanCard.orientation = LinearLayout.VERTICAL
        scanCard.setPadding(dp(18), dp(18), dp(18), dp(18))
        val scanInfo = TextView(this).apply {
            text = "Select a folder on your device. KG Shield will calculate file hashes and compare them with its local threat-signature list."
            textSize = 14f
            setTextColor(white)
            setLineSpacing(dp(4).toFloat(), 1f)
        }
        scanCard.addView(scanInfo)
        scanButton = Button(this).apply {
            text = "Choose folder  →"
            textSize = 15f
            isAllCaps = false
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(blue, 14)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setOnClickListener { folderPicker.launch(null) }
        }
        val buttonParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(52)
        ).apply { topMargin = dp(18) }
        scanCard.addView(scanButton, buttonParams)
        page.addView(scanCard, matchWrap())

        page.addView(sectionTitle("LATEST SCAN"))
        val resultCard = card()
        resultCard.orientation = LinearLayout.VERTICAL
        resultCard.setPadding(dp(18), dp(16), dp(18), dp(16))
        countText = TextView(this).apply {
            text = "No scan performed yet"
            textSize = 14f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        }
        resultCard.addView(countText)
        resultText = TextView(this).apply {
            text = "Your scan summary and file results will appear here."
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(10), 0, 0)
            setLineSpacing(dp(3).toFloat(), 1f)
        }
        resultCard.addView(resultText)
        scanHelpButton = Button(this).apply {
            text = "Open error help guide"
            textSize = 13f
            isAllCaps = false
            setTextColor(white)
            background = rounded(Color.rgb(47, 66, 91), 12)
            visibility = View.GONE
            setOnClickListener { openErrorGuide() }
        }
        resultCard.addView(scanHelpButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(44)
        ).apply { topMargin = dp(12) })
        page.addView(resultCard, matchWrap())

        page.addView(sectionTitle("IMPORTANT"))
        val note = TextView(this).apply {
            text = "KG Shield only scans the folder you select and files Android allows it to read. A “no known match” result does not prove a file or device is safe. Threat signatures come from a limited community feed and may miss current threats."
            textSize = 12f
            setTextColor(muted)
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(dp(2), dp(2), dp(2), dp(8))
        }
        page.addView(note)

        page.addView(sectionTitle("WI-FI UPDATES"))
        val updateCard = card().apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        updateStatusText = TextView(this).apply {
            text = "Updates are checked automatically when Wi-Fi is available."
            textSize = 13f
            setTextColor(muted)
        }
        updateCard.addView(updateStatusText)
        updateHelpButton = Button(this).apply {
            text = "Open error help guide"
            textSize = 13f
            isAllCaps = false
            setTextColor(white)
            background = rounded(Color.rgb(47, 66, 91), 12)
            visibility = View.GONE
            setOnClickListener { openErrorGuide() }
        }
        updateCard.addView(updateHelpButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(44)
        ).apply { topMargin = dp(10) })
        updateDownloadButton = Button(this).apply {
            text = "Download app update"
            textSize = 14f
            isAllCaps = false
            setTextColor(white)
            background = rounded(blue, 14)
            visibility = View.GONE
            setOnClickListener {
                val url = getSharedPreferences("kg_shield_updates", MODE_PRIVATE)
                    .getString("latest_apk_url", null)
                if (url != null) {
                    startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }
        }
        updateCard.addView(updateDownloadButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(48)
        ).apply { topMargin = dp(12) })
        val updateButton = Button(this).apply {
            text = "Check for updates"
            textSize = 14f
            isAllCaps = false
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(blue, 14)
            setOnClickListener {
                val request = OneTimeWorkRequestBuilder<ShieldUpdateWorker>()
                    .setConstraints(ShieldUpdateWorker.wifiOnlyConstraints())
                    .build()
                WorkManager.getInstance(this@MainActivity).enqueueUniqueWork(
                    "kg_shield_manual_update_check", ExistingWorkPolicy.REPLACE, request
                )
                updateStatusText.text = "Update check queued. Connect to Wi-Fi; results appear here when complete."
            }
        }
        updateCard.addView(updateButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(48)
        ).apply { topMargin = dp(12) })
        page.addView(updateCard, matchWrap())

        val footer = TextView(this).apply {
            text = "KG SHIELD  •  EARLY ACCESS  •  KG co."
            textSize = 10f
            letterSpacing = 0.1f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(92, 113, 143))
            setPadding(0, dp(14), 0, 0)
        }
        page.addView(footer)
        setContentView(scroll)
        scheduleWifiUpdates()
        refreshUpdateStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::updateStatusText.isInitialized) refreshUpdateStatus()
    }

    private fun scheduleWifiUpdates() {
        val periodic = PeriodicWorkRequestBuilder<ShieldUpdateWorker>(6, TimeUnit.HOURS)
            .setConstraints(ShieldUpdateWorker.wifiOnlyConstraints())
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            ShieldUpdateWorker.WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, periodic
        )
        val initial = OneTimeWorkRequestBuilder<ShieldUpdateWorker>()
            .setConstraints(ShieldUpdateWorker.wifiOnlyConstraints())
            .build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            "kg_shield_initial_update_check", ExistingWorkPolicy.KEEP, initial
        )
    }

    private fun refreshUpdateStatus() {
        val prefs = getSharedPreferences("kg_shield_updates", MODE_PRIVATE)
        val checked = prefs.getString("last_update_check", null)
        val latest = prefs.getString("latest_version_name", null)
        val available = prefs.getBoolean("app_update_available", false)
        val error = prefs.getString("last_update_error", null)
        val hashCount = prefs.getInt("signature_count", 0)
        val updatedAt = prefs.getString("signature_updated_at", null)
        updateStatusText.text = when {
            error != null -> "UPDATE ERROR: $error\n${ErrorHelp.explain(error)}"
            checked == null -> "Waiting for Wi-Fi to check for updates."
            available -> "KG Shield $latest is available. Android must confirm app installation.\nThreat database: $hashCount hashes."
            else -> "Security database checked. $hashCount hashes from MalwareBazaar. Last feed refresh: ${updatedAt ?: "unknown"}. App version: $latest."
        }
        updateDownloadButton.visibility = if (available) View.VISIBLE else View.GONE
        updateHelpButton.visibility = if (error != null) View.VISIBLE else View.GONE
    }

    private fun openErrorGuide() {
        startActivity(android.content.Intent(
            android.content.Intent.ACTION_VIEW, Uri.parse(ErrorHelp.GUIDE_URL)
        ))
    }

    private fun setStatus(label: String, description: String) {
        statusText.text = "●  $label"
        if (label.contains("ERROR", ignoreCase = true) && ::scanHelpButton.isInitialized) {
            scanHelpButton.visibility = View.VISIBLE
        }
        val desc = (statusText.parent as? LinearLayout)?.getChildAt(1) as? TextView
        desc?.text = description
    }

    private fun scanSelectedFolder(uri: Uri) {
        scanButton.isEnabled = false
        scanButton.alpha = 0.65f
        setStatus("SCANNING", "Checking accessible files in your selected folder…")
        countText.text = "Scan in progress…"
        resultText.text = "Please keep KG Shield open while the scan runs."
        Thread {
            val lines = mutableListOf<String>()
            var scanned = 0
            var errors = 0
            var threats = 0
            try {
                val prefs = getSharedPreferences("kg_shield_updates", MODE_PRIVATE)
                val updatedSignatures = prefs.getString("signatures_json", null)
                val signaturesJson = updatedSignatures ?: assets.open("signatures.json")
                    .bufferedReader().use { it.readText() }
                val signatures = loadSignatures(signaturesJson)
                val root = DocumentFile.fromTreeUri(this, uri)
                    ?: error("Selected folder could not be opened.")

                fun visit(folder: DocumentFile) {
                    folder.listFiles().forEach { file ->
                        if (file.isDirectory) {
                            visit(file)
                        } else if (file.isFile) {
                            try {
                                val stream = contentResolver.openInputStream(file.uri)
                                    ?: error("File could not be read")
                                val hash = FileScanner.sha256(stream)
                                scanned++
                                when (val result = FileScanner.classify(hash, signatures)) {
                                    is ScanResult.KnownThreat -> {
                                        threats++
                                        lines += "KNOWN THREAT  •  ${file.name} — ${result.label}"
                                    }
                                    ScanResult.NoKnownMatch ->
                                        lines += "NO KNOWN MATCH  •  ${file.name}"
                                    is ScanResult.Error ->
                                        lines += "SCAN ERROR  •  ${file.name} — ${result.message}"
                                }
                            } catch (e: Exception) {
                                errors++
                                lines += "SCAN ERROR  •  ${file.name} — ${e.message ?: "Unable to read file"}. ${ErrorHelp.explain(e.message ?: e.javaClass.simpleName)}"
                            }
                        }
                    }
                }
                visit(root)
            } catch (e: Exception) {
                errors++
                val raw = e.message ?: e.javaClass.simpleName
                lines += "Scan could not be completed: $raw. ${ErrorHelp.explain(raw)}"
            }

            runOnUiThread {
                scanButton.isEnabled = true
                scanButton.alpha = 1f
                countText.text = "$scanned files checked  •  $threats known matches  •  $errors errors"
                resultText.text = if (lines.isEmpty()) "No readable files were found in this folder." else lines.take(120).joinToString("\n")
                scanHelpButton.visibility = if (errors > 0) View.VISIBLE else View.GONE
                setStatus(
                    when {
                        threats > 0 -> "REVIEW REQUIRED"
                        errors > 0 -> "SCAN INCOMPLETE"
                        else -> "SCAN COMPLETE"
                    },
                    when {
                        threats > 0 -> "Known signature matches were found. Review the results carefully."
                        errors > 0 -> "Some files could not be checked. Open the error help guide for next steps."
                        else -> "Scan finished. No known signature matches were reported."
                    }
                )
            }
        }.start()
    }

    private fun loadSignatures(json: String): ThreatSignatures {
        val obj = JSONObject(json)
        val entries = mutableMapOf<String, String>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            entries[key] = obj.getString(key)
        }
        return ThreatSignatures.fromEntries(entries)
    }

    private fun card() = LinearLayout(this).apply {
        background = rounded(panel, 18)
        elevation = dp(2).toFloat()
    }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 11f
        letterSpacing = 0.12f
        setTextColor(Color.rgb(105, 157, 222))
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(2), dp(22), 0, dp(10))
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
