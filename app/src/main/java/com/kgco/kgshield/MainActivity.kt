package com.kgco.kgshield

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.documentfile.provider.DocumentFile
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    private lateinit var output: TextView

    private val folderPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri == null) {
            output.text = "No folder selected."
        } else {
            try {
                contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                scanSelectedFolder(uri)
            } catch (e: Exception) {
                output.text = "Could not access selected folder: ${e.message}"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        output = TextView(this).apply {
            textSize = 16f
            text = "KG Shield\n\nChoose a folder to scan its accessible files."
            setPadding(24, 24, 24, 24)
        }
        val button = Button(this).apply {
            text = "Choose folder and scan"
            setOnClickListener { folderPicker.launch(null) }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            addView(button)
            addView(output)
        }
        setContentView(ScrollView(this).apply { addView(layout) })
    }

    private fun scanSelectedFolder(uri: Uri) {
        output.text = "Scanning selected folder…"
        Thread {
            val lines = mutableListOf<String>()
            var scanned = 0
            var errors = 0
            try {
                val signaturesJson = assets.open("signatures.json")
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
                                    is ScanResult.KnownThreat ->
                                        lines += "KNOWN THREAT: ${file.name} — ${result.label}"
                                    ScanResult.NoKnownMatch ->
                                        lines += "No known match: ${file.name}"
                                    is ScanResult.Error ->
                                        lines += "SCAN ERROR: ${file.name} — ${result.message}"
                                }
                            } catch (e: Exception) {
                                errors++
                                lines += "SCAN ERROR: ${file.name} — ${e.message}"
                            }
                        }
                    }
                }
                visit(root)
            } catch (e: Exception) {
                lines += "Scan could not be completed: ${e.message}"
            }

            runOnUiThread {
                output.text = buildString {
                    append("KG Shield scan complete\n")
                    append("Files hashed: $scanned\nErrors: $errors\n\n")
                    append(lines.joinToString("\n"))
                    append("\n\nIMPORTANT: This scans only the folder you selected and files Android allowed the app to read. No known match does NOT prove your device or files are safe.")
                }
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
}
