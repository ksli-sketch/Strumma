/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Checks translated wording that was found wrong in review, so a translation sync does not bring it back. */
class TranslationContentTest {
    private val resources = File("src/main/res")

    private fun strings(directory: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        File(resources, directory)
            .listFiles { file -> file.extension == "xml" }
            .orEmpty()
            .forEach { file ->
                val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
                val elements = root.getElementsByTagName("string")
                for (index in 0 until elements.length) {
                    val element = elements.item(index) as Element
                    result[element.getAttribute("name")] = element.textContent
                }
            }
        return result
    }

    @Test
    fun `known misspellings are not used`() {
        val misspellings =
            mapOf(
                "values-es" to listOf(Regex("""\blinea\b"""), Regex("""\bpagina\b"""), Regex("""\bsera\b"""), Regex("""\binvalido\b""")),
                "values-hu" to listOf(Regex("""muszály""")),
                "values-tr" to listOf(Regex("""\byada\b""")),
            )
        val failures =
            misspellings.flatMap { (directory, patterns) ->
                strings(directory).flatMap { (name, text) ->
                    patterns.filter { it.containsMatchIn(text) }.map { "$directory: $name contains ${it.pattern}" }
                }
            }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun `the Hungarian top mixes message says what the English one says`() {
        // It used to mock the reader ("you who know nothing of art and music") instead of translating the message.
        val text = strings("values-hu").getValue("library_top_mixes_ai_not_configured_desc")
        assertTrue(text, text.contains("AI-integráció") && text.contains("Strumma") && text.contains("mix"))
        assertFalse(text, text.contains("Vízpazarló"))
    }

    @Test
    fun `the Azerbaijani short songs title names the setting`() {
        // It used to read "Your changes apply at this device's next scan", the text of another string.
        assertEquals("Qısa mahnıları xaric et", strings("values-az").getValue("local_songs_scan_duration_title"))
    }
}
