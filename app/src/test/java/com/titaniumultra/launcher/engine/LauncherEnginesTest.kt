package com.titaniumultra.launcher.engine

import com.titaniumultra.launcher.data.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherEnginesTest {

    @Test
    fun mathEvaluator_handlesArithmeticParenthesesAndFunctions() {
        assertEquals("42", MathExpressionEvaluator.evaluateOrNull("6 * 7"))
        assertEquals("174", MathExpressionEvaluator.evaluateOrNull("150 * 1.16"))
        assertEquals("20", MathExpressionEvaluator.evaluateOrNull("(45 + 15) / 3"))
        assertEquals("1024", MathExpressionEvaluator.evaluateOrNull("2^10"))
        assertEquals("12", MathExpressionEvaluator.evaluateOrNull("sqrt(144)"))
        assertEquals("7", MathExpressionEvaluator.evaluateOrNull("abs(-7)"))
        assertNull(MathExpressionEvaluator.evaluateOrNull("10 / 0"))
        assertNull(MathExpressionEvaluator.evaluateOrNull("whatsapp"))
        assertNull(MathExpressionEvaluator.evaluateOrNull("2026"))
    }

    @Test
    fun universalSearch_ranksAppsAndEvaluatesMathAndCommands() {
        val sampleApps = listOf(
            AppEntry("com.whatsapp", "Main", "WhatsApp", launchCount = 12),
            AppEntry("com.sec.android.app.camera", "Cam", "Cámara", launchCount = 8),
            AppEntry("com.samsung.android.app.notes", "Notes", "Samsung Notes", launchCount = 5),
            AppEntry("com.spotify.music", "Main", "Spotify", launchCount = 20)
        )

        val accentMatch = UniversalSearchEngine.search("camara", sampleApps)
        assertEquals("Cámara", accentMatch.matchingApps.firstOrNull()?.label)

        val acronymMatch = UniversalSearchEngine.search("sn", sampleApps)
        assertEquals("Samsung Notes", acronymMatch.matchingApps.firstOrNull()?.label)

        val mathQuery = UniversalSearchEngine.search("128 * 4", sampleApps)
        assertEquals("512", mathQuery.mathResult)

        val cmdQuery = UniversalSearchEngine.search(">linterna", sampleApps)
        assertTrue(cmdQuery.matchingCommands.any { it.id == "flashlight" })
    }

    @Test
    fun vaultCrypto_hashesAndVerifiesSaltedPin() {
        val salt = VaultCrypto.generateSalt()
        val hash = VaultCrypto.hashPin("2580", salt)
        assertNotEquals("2580", hash)
        assertTrue(VaultCrypto.verifyPin("2580", salt, hash))
        assertFalse(VaultCrypto.verifyPin("0000", salt, hash))
        assertFalse(VaultCrypto.verifyPin("2580", null, hash))
    }
}
