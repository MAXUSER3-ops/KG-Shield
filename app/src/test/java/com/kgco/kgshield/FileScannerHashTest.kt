package com.kgco.kgshield

import java.io.ByteArrayInputStream
import org.junit.Assert.assertEquals
import org.junit.Test

class FileScannerHashTest {
    @Test fun computesKnownSha256ForHello() {
        val input = ByteArrayInputStream("hello".toByteArray())
        assertEquals(
            "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
            FileScanner.sha256(input)
        )
    }

    @Test fun labelsMatchingHashAsKnownThreat() {
        val hash = "b".repeat(64)
        val signatures = ThreatSignatures.fromEntries(mapOf(hash to "Test threat"))
        assertEquals(ScanResult.KnownThreat("Test threat"), FileScanner.classify(hash, signatures))
    }
}
