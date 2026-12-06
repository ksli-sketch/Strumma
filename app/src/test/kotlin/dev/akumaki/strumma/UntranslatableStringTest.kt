/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * `translatable="false"` keeps a string out of every translation, so it must only mark names and technical terms.
 * Playback error messages were once marked this way, which left them in English in every language but Japanese.
 */
class UntranslatableStringTest {
    private val resources = File("src/main/res")

    private fun stringElements(directory: File): List<Element> =
        directory
            .listFiles { file -> file.extension == "xml" }
            .orEmpty()
            .sortedBy { it.name }
            .flatMap { file ->
                val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
                val elements = root.getElementsByTagName("string")
                (0 until elements.length).map { elements.item(it) as Element }
            }

    private val defaultStrings = stringElements(File(resources, "values"))

    private val untranslatable =
        defaultStrings
            .filter { it.getAttribute("translatable") == "false" }
            .map { it.getAttribute("name") }
            .toSet()

    private val localeDirectories =
        resources
            .listFiles { file -> file.isDirectory && file.name.startsWith("values-") }
            .orEmpty()
            .filter { directory -> directory.listFiles { file -> file.name.endsWith("strings.xml") }.orEmpty().isNotEmpty() }
            .sortedBy { it.name }

    @Test
    fun `playback error messages can be translated`() {
        val messages =
            listOf(
                "error_no_stream",
                "error_timeout",
                "error_malformed_stream",
                "playback_confirmation_required",
                "playback_requires_youtube_music_confirmation",
                "playback_login_refresh_required",
                "playback_requires_youtube_music_login_refresh",
                "playback_error_unknown",
                "playback_error_no_internet",
                "playback_error_details",
                "playback_error_app_version",
                "playback_error_app_version_label",
                "playback_error_code",
                "playback_error_message",
                "playback_error_cause",
            )
        val defined = defaultStrings.map { it.getAttribute("name") }.toSet()
        assertTrue("Missing: " + (messages - defined), defined.containsAll(messages))
        val blocked = messages.filter { it in untranslatable }
        assertTrue("Marked translatable=\"false\": $blocked", blocked.isEmpty())
    }

    @Test
    fun `translations do not override untranslatable strings`() {
        assertTrue("Expected locale folders under ${resources.path}", localeDirectories.size > 10)
        val overrides =
            localeDirectories.flatMap { directory ->
                stringElements(directory)
                    .map { it.getAttribute("name") }
                    .filter { it in untranslatable }
                    .map { "${directory.name}: $it" }
            }
        assertTrue("Remove these translations of untranslatable strings:\n" + overrides.joinToString("\n"), overrides.isEmpty())
    }

    @Test
    fun `translations do not use the translatable attribute`() {
        val marked =
            localeDirectories.flatMap { directory ->
                stringElements(directory)
                    .filter { it.hasAttribute("translatable") }
                    .map { "${directory.name}: ${it.getAttribute("name")}" }
            }
        assertTrue("Only values/ decides what is translatable:\n" + marked.joinToString("\n"), marked.isEmpty())
    }
}
