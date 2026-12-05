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
import java.util.IllegalFormatException
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Checks the translated strings against the default (English) strings they translate.
 *
 * A translation of a format string is formatted with the same arguments the app passes for the English string, so a
 * malformed specifier (such as a reversed `d%`) or one of the wrong type crashes the screen that shows it.
 */
class TranslationFormatTest {
    private val resources = File("src/main/res")

    private data class Entry(
        val file: String,
        val name: String,
        val quantity: String?,
        val text: String,
        val formatted: Boolean,
    ) {
        val label: String get() = "$file: $name${quantity?.let { "[$it]" }.orEmpty()} = \"$text\""
    }

    private data class Spec(
        val index: Int?,
        val conversion: Char,
    )

    private val specPattern = Regex("""%(\d+\$)?([-#+ 0,(<]*)(\d+)?(\.\d+)?([tT][a-zA-Z]|[bBhHsScCdoxXeEfgGaA%n])""")

    private fun entries(directory: File): List<Entry> =
        directory
            .listFiles { file -> file.isFile && file.extension == "xml" }
            .orEmpty()
            .sortedBy { it.name }
            .flatMap { file -> entries(file, "${directory.name}/${file.name}") }

    private fun entries(
        file: File,
        label: String,
    ): List<Entry> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val root = document.documentElement
        val result = mutableListOf<Entry>()
        val strings = root.getElementsByTagName("string")
        for (index in 0 until strings.length) {
            val element = strings.item(index) as Element
            if (element.parentNode !== root) continue
            result +=
                Entry(
                    file = label,
                    name = element.getAttribute("name"),
                    quantity = null,
                    text = unescape(element.textContent),
                    formatted = element.getAttribute("formatted") != "false",
                )
        }
        val plurals = root.getElementsByTagName("plurals")
        for (index in 0 until plurals.length) {
            val element = plurals.item(index) as Element
            val items = element.getElementsByTagName("item")
            for (itemIndex in 0 until items.length) {
                val item = items.item(itemIndex) as Element
                result +=
                    Entry(
                        file = label,
                        name = element.getAttribute("name"),
                        quantity = item.getAttribute("quantity"),
                        text = unescape(item.textContent),
                        formatted = true,
                    )
            }
        }
        return result
    }

    /** Applies Android's string resource escapes: backslash sequences, and unescaped double quotes are removed. */
    private fun unescape(raw: String): String {
        val out = StringBuilder(raw.length)
        var index = 0
        while (index < raw.length) {
            val char = raw[index]
            when {
                char == '\\' && index + 1 < raw.length -> {
                    val next = raw[index + 1]
                    if (next == 'u' && index + 5 < raw.length) {
                        out.append(raw.substring(index + 2, index + 6).toInt(16).toChar())
                        index += 6
                        continue
                    }
                    out.append(
                        when (next) {
                            'n' -> '\n'
                            't' -> '\t'
                            else -> next
                        },
                    )
                    index += 2
                    continue
                }
                char == '"' -> Unit
                else -> out.append(char)
            }
            index++
        }
        return out.toString()
    }

    /** The argument specifiers of [text], or null when a `%` does not start a valid specifier. */
    private fun specs(text: String): List<Spec>? {
        val specs = mutableListOf<Spec>()
        var position = 0
        var start = text.indexOf('%')
        while (start >= 0) {
            val match = specPattern.matchAt(text, start) ?: return null
            val conversion = match.groupValues[5].first()
            if (conversion != '%' && conversion != 'n') {
                val explicit = match.groupValues[1].removeSuffix("$").toIntOrNull()
                specs += Spec(explicit ?: ++position, conversion.lowercaseChar())
            }
            start = text.indexOf('%', match.range.last + 1)
        }
        return specs
    }

    private fun arguments(specs: List<Spec>): Array<Any> {
        val count = specs.maxOfOrNull { it.index ?: 0 } ?: 0
        return Array(count) { position ->
            when (specs.firstOrNull { it.index == position + 1 }?.conversion) {
                'd', 'o', 'x' -> 7
                'e', 'f', 'g', 'a' -> 1.5
                'c' -> 'x'
                'b' -> true
                else -> "x"
            }
        }
    }

    private fun englishEntries(): Map<Pair<String, String?>, Entry> =
        entries(File(resources, "values")).associateBy { it.name to it.quantity }

    private fun translationDirectories(): List<File> =
        resources
            .listFiles { file -> file.isDirectory && file.name.startsWith("values-") }
            .orEmpty()
            .sortedBy { it.name }

    @Test
    fun `translated format strings format with the arguments the app passes`() {
        val english = englishEntries()
        assertTrue("No default strings found in ${resources.absolutePath}", english.size > 100)
        val failures = mutableListOf<String>()
        translationDirectories().flatMap(::entries).forEach { entry ->
            val base = english[entry.name to (entry.quantity?.let { "other" })] ?: return@forEach
            if (!base.formatted || !entry.formatted) return@forEach
            val baseSpecs = specs(base.text)?.takeIf { it.isNotEmpty() } ?: return@forEach
            val translatedSpecs = specs(entry.text)
            if (translatedSpecs == null) {
                failures += "invalid specifier: ${entry.label}"
                return@forEach
            }
            try {
                String.format(Locale.ROOT, entry.text, *arguments(baseSpecs))
            } catch (error: IllegalFormatException) {
                failures += "${error.javaClass.simpleName}: ${entry.label}"
                return@forEach
            }
            val baseIndexes = baseSpecs.mapNotNull(Spec::index).toSet()
            val translatedIndexes = translatedSpecs.mapNotNull(Spec::index).toSet()
            val countForm = entry.quantity in setOf("few", "many", "other")
            when {
                entry.quantity == null && translatedIndexes != baseIndexes ->
                    failures += "uses arguments $translatedIndexes instead of $baseIndexes: ${entry.label}"
                countForm && translatedIndexes.isEmpty() ->
                    failures += "plural form without the count: ${entry.label}"
            }
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun `no string contains an escaped backslash`() {
        // No default string uses one; in translations "\\%2${'$'}d" shows a stray backslash before the number.
        val failures =
            (listOf(File(resources, "values")) + translationDirectories())
                .flatMap { directory -> directory.listFiles { file -> file.extension == "xml" }.orEmpty().toList() }
                .filter { file -> file.readText().contains("""\\""") }
                .map { it.path }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun `plurals define every quantity their language uses`() {
        // The forms Android's lint expects for these languages (MissingQuantity).
        val required =
            mapOf(
                "values-ar" to setOf("zero", "one", "two", "few", "many", "other"),
                "values-ar-rEG" to setOf("zero", "one", "two", "few", "many", "other"),
                "values-iw" to setOf("one", "two", "many", "other"),
                "values-it" to setOf("one", "other"),
            )
        val failures = mutableListOf<String>()
        required.forEach { (directory, quantities) ->
            entries(File(resources, directory))
                .filter { it.quantity != null }
                .groupBy { "${it.file}: ${it.name}" }
                .forEach { (plural, items) ->
                    val missing = quantities - items.mapNotNull(Entry::quantity).toSet()
                    if (missing.isNotEmpty()) failures += "$plural is missing $missing"
                }
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun `a one form that also covers zero shows the count`() {
        // In French and Portuguese "one" is used for 0 as well as 1, so a literal "1" would be shown for 0.
        val english = englishEntries()
        val failures =
            listOf("values-fr", "values-pt", "values-pt-rBR").flatMap { directory ->
                entries(File(resources, directory))
                    .filter { it.quantity == "one" }
                    .filter { entry -> specs(english[entry.name to "other"]?.text.orEmpty()).orEmpty().isNotEmpty() }
                    .filter { entry -> specs(entry.text).orEmpty().isEmpty() }
                    .map(Entry::label)
            }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
}
