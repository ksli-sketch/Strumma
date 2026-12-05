/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.lyrics

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * JVM unit tests see Build.VERSION.SDK_INT as 0, the same as a device below API 29,
 * where android.icu.text.Transliterator does not exist and touching it crashes.
 */
class LyricsRomanizationCompatibilityTest {
    private val icuScriptsOnly =
        LyricsRomanizationPreferences(
            romanizeJapanese = false,
            romanizeKorean = false,
            romanizeChinese = true,
            romanizeHindi = true,
            romanizeOther = true,
        )

    @Test
    fun icuScriptsAreNotOfferedForRomanizationWithoutTransliterator() {
        assertFalse(LyricsUtils.shouldRomanizeLyricsLine("你好世界", icuScriptsOnly))
        assertFalse(LyricsUtils.shouldRomanizeLyricsLine("नमस्ते दुनिया", icuScriptsOnly))
        assertFalse(LyricsUtils.shouldRomanizeLyricsLine("Привет мир", icuScriptsOnly))
    }

    @Test
    fun romanizingIcuScriptsWithoutTransliteratorReturnsNullInsteadOfCrashing() =
        runBlocking {
            assertNull(LyricsUtils.romanizeLyricsLine("你好世界", icuScriptsOnly))
            assertNull(
                LyricsUtils.romanizeLyricsWordWithLineContext(
                    word = "नमस्ते",
                    lineText = "नमस्ते दुनिया",
                    preferences = icuScriptsOnly,
                ),
            )
        }
}
