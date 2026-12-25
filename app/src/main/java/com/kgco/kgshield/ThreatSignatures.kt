package com.kgco.kgshield

class ThreatSignatures private constructor(private val entries: Map<String, String>) {
    fun findLabel(sha256: String): String? = entries[sha256.lowercase()]

    companion object {
        fun fromEntries(entries: Map<String, String>): ThreatSignatures {
            require(entries.keys.all { it.matches(Regex("[a-fA-F0-9]{64}")) }) {
                "Every signature must be a 64-character SHA-256 hash"
            }
            return ThreatSignatures(entries.mapKeys { it.key.lowercase() })
        }
    }
}
