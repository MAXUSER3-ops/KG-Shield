package com.kgco.kgshield

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ThreatSignaturesTest {
    private val knownHash = "a".repeat(64)

    @Test fun findsKnownSignatureCaseInsensitively() {
        val signatures = ThreatSignatures.fromEntries(mapOf(knownHash to "Test label"))
        assertEquals("Test label", signatures.findLabel(knownHash.uppercase()))
    }

    @Test fun unknownHashReturnsNull() {
        val signatures = ThreatSignatures.fromEntries(emptyMap())
        assertNull(signatures.findLabel(knownHash))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidHash() {
        ThreatSignatures.fromEntries(mapOf("not-a-hash" to "Invalid"))
    }
}
