/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Strumma ships in more than 40 languages, so text people see or hear (labels, messages, queue names and
 * screen reader descriptions) has to come from string resources. This scans the app's sources for string
 * literals written where UI text goes. Text in English only was once left in toasts, the player, the search
 * bar, the offline banner and the lyrics animation settings.
 */
class HardcodedUiTextTest {
    private val sources = File("src/main/kotlin")

    // Each pattern stops just before the opening quote of a literal that would be shown or read aloud.
    private val uiTextArguments =
        listOf(
            Regex("""(?<![\w.])Text\(\s*(?:text\s*=\s*)?(?=")"""),
            Regex("""Toast\.makeText\(\s*[^,()]+(?:\([^()]*\))?\s*,\s*(?=")"""),
            Regex("""showSnackbar\(\s*(?:message\s*=\s*)?(?=")"""),
            Regex("""\b(?:contentDescription|stateDescription|text|title|subtitle|description|placeholder)\s*=\s*(?=")"""),
        )

    private val formatSpecifier = Regex("""%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[a-zA-Z%]""")
    private val word = Regex("[A-Za-z]{2,}")

    // Units read the same in every language the app ships.
    private val units = setOf("dp", "sp", "ms")

    // English labels still in the optional Discord settings. Delete an entry once it uses a string resource.
    private val knownLiterals =
        mapOf(
            "dev/akumaki/strumma/ui/screens/settings/DiscordSettings.kt" to listOf("Edit", "Save", "Cancel", "Edit \$title"),
        )

    private data class UiLiteral(
        val file: String,
        val line: Int,
        val source: String,
        val words: List<String>,
    ) {
        override fun toString() = "$file:$line: \"$source\""
    }

    private fun scan(
        text: String,
        file: String,
    ): List<UiLiteral> =
        uiTextArguments
            // Text(text = "…") matches two patterns, so each opening quote is read once.
            .flatMap { pattern -> pattern.findAll(text).map { it.range.last + 1 }.toList() }
            .toSortedSet()
            .mapNotNull { quote ->
                val (visibleText, end) = readLiteral(text, quote)
                visibleText ?: return@mapNotNull null
                UiLiteral(
                    file = file,
                    line = text.substring(0, quote).count { it == '\n' } + 1,
                    source = text.substring(quote + 1, end - 1),
                    words = word.findAll(formatSpecifier.replace(visibleText, " ")).map { it.value }.filterNot(units::contains).toList(),
                )
            }

    /**
     * Reads the string literal whose opening quote is at [start] and returns its text with the index after the
     * closing quote. Templates and escapes become spaces, so only words typed into the literal are left.
     * Raw strings hold technical text, such as the keys of the token editor, and give no text.
     */
    private fun readLiteral(
        text: String,
        start: Int,
    ): Pair<String?, Int> {
        if (text.startsWith("\"\"\"", start)) {
            val end = text.indexOf("\"\"\"", start + 3)
            return null to if (end < 0) text.length else end + 3
        }
        val visible = StringBuilder()
        var i = start + 1
        while (i < text.length) {
            val c = text[i]
            when {
                c == '\\' -> {
                    visible.append(' ')
                    i += 2
                }

                c == '"' -> {
                    return visible.toString() to i + 1
                }

                c == '\n' -> {
                    return null to i
                }

                c == '$' && text.getOrNull(i + 1) == '{' -> {
                    visible.append(' ')
                    i = skipTemplate(text, i + 2)
                }

                c == '$' && text.getOrNull(i + 1)?.let { it.isLetter() || it == '_' } == true -> {
                    visible.append(' ')
                    i++
                    while (i < text.length && (text[i].isLetterOrDigit() || text[i] == '_')) i++
                }

                else -> {
                    visible.append(c)
                    i++
                }
            }
        }
        return null to i
    }

    private fun skipTemplate(
        text: String,
        start: Int,
    ): Int {
        var depth = 1
        var i = start
        while (i < text.length && depth > 0) {
            when (text[i]) {
                '"' -> {
                    i = readLiteral(text, i).second
                    continue
                }

                '{' -> depth++

                '}' -> depth--
            }
            i++
        }
        return i
    }

    private fun appSources(): List<File> =
        sources
            .walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .sortedBy { it.path }
            .toList()

    private fun hardcodedAppText(): List<UiLiteral> =
        appSources()
            .flatMap { scan(it.readText(), it.relativeTo(sources).invariantSeparatorsPath) }
            .filter { it.words.isNotEmpty() }

    @Test
    fun `the scan finds text where it was once hard-coded`() {
        val sample =
            listOf(
                "Toast.makeText(context, \"Copied Title\", Toast.LENGTH_SHORT).show()",
                "Icon(painterResource(R.drawable.skip_next), contentDescription = \"Next\", modifier = Modifier)",
                ".semantics { stateDescription = \"Suggestions available\" }",
                "ListQueue(title = \"Selection\", items = items)",
                "PreferenceGroup(title = \"Animation Tuning\") {",
                "description = \"Adjust the glow brightness of the sung word (\${(glowFactor * 100).toInt()}%)\",",
                "Text(\"by - \$artistLine\")",
                "snackbarHostState.showSnackbar(\"Back online\")",
                // Numbers, signs and units are not words.
                "Text(\"\${if (preset > 0) \"+\" else \"\"}\$preset\")",
                "Text(text = \"x\${formatMultiplier(tempo)}\")",
                "Text(text = \"\${tempTextSize.roundToInt()} sp\")",
                "Text(text = \"\$percent%\")",
                "Text(\"@\$username\")",
                // Text from resources, comparisons and raw strings are not literals shown as UI text.
                "Text(stringResource(R.string.search))",
                "if (section.title == \"Top music videos\") {",
                "val token = \"\"\"",
                "***VISITOR DATA*** =\$visitorData",
                "\"\"\"",
            ).joinToString("\n")

        val found = scan(sample, "Sample.kt").filter { it.words.isNotEmpty() }

        assertEquals(
            listOf(
                "Copied Title",
                "Next",
                "Suggestions available",
                "Selection",
                "Animation Tuning",
                "Adjust the glow brightness of the sung word (\${(glowFactor * 100).toInt()}%)",
                "by - \$artistLine",
                "Back online",
            ),
            found.map { it.source },
        )
    }

    @Test
    fun `UI text in the app comes from string resources`() {
        assertTrue("Expected the app sources in ${sources.absolutePath}", appSources().size > 100)

        val unexpected = hardcodedAppText().filterNot { it.source in knownLiterals[it.file].orEmpty() }

        assertTrue("Move this text into string resources:\n" + unexpected.joinToString("\n"), unexpected.isEmpty())
    }

    @Test
    fun `every known English label is still in the sources`() {
        // A stale entry could hide new text added to the same file.
        val found = hardcodedAppText().map { it.file to it.source }.toSet()
        val stale = knownLiterals.flatMap { (file, literals) -> literals.map { file to it } }.filterNot { it in found }

        assertTrue("Remove these entries from knownLiterals: $stale", stale.isEmpty())
    }
}
