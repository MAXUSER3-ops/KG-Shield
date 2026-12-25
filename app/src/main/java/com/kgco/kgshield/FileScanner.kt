package com.kgco.kgshield

import java.io.InputStream
import java.security.MessageDigest

object FileScanner {
    fun sha256(input: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(8 * 1024)
        input.use { stream ->
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun classify(sha256: String, signatures: ThreatSignatures): ScanResult {
        val label = signatures.findLabel(sha256)
        return if (label != null) ScanResult.KnownThreat(label) else ScanResult.NoKnownMatch
    }
}

sealed class ScanResult {
    data class KnownThreat(val label: String) : ScanResult()
    data object NoKnownMatch : ScanResult()
    data class Error(val message: String) : ScanResult()
}
