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
 * Every link from the repository's documents and GitHub templates to a section of one of its Markdown documents,
 * such as `CONTRIBUTING.md#building`, must name a heading that exists in that document.
 */
class DocumentationAnchorTest {
    private val root = File("..").canonicalFile

    private val linkPattern = Regex("""([A-Za-z0-9_./-]*?([A-Za-z0-9_-]+\.md))#([A-Za-z0-9_-]+)""")

    private fun sources(): List<File> =
        (root.listFiles().orEmpty().filter { it.isFile && it.extension == "md" } +
            File(root, ".github").walkTopDown().filter { it.isFile && it.extension in setOf("md", "yml", "yaml") })
            .sortedBy { it.path }

    private fun headingSlugs(document: File): Set<String> {
        val slugs = mutableSetOf<String>()
        var inFence = false
        document.readLines().forEach { line ->
            if (line.trimStart().startsWith("```")) inFence = !inFence
            if (!inFence && line.startsWith("#")) slugs += slug(line.trimStart('#'))
        }
        Regex("""\bid="([^"]+)"""").findAll(document.readText()).forEach { slugs += it.groupValues[1] }
        return slugs
    }

    @Test
    fun slugFollowsGitHubRules() {
        assertEquals("no-ai--no-llm-policy", slug(" NO AI / NO LLM POLICY"))
        assertEquals("before-you-send-a-change", slug(" Before you send a change"))
        assertEquals("rebuilding-the-youtubejs-bundle", slug(" Rebuilding the YouTube.js bundle"))
    }

    @Test
    fun sectionLinksResolveToExistingHeadings() {
        val files = sources()
        assertTrue("Expected the repository documents to be found from ${root.path}", files.any { it.name == "CONTRIBUTING.md" })
        val broken =
            files.flatMap { source ->
                linkPattern.findAll(source.readText()).mapNotNull { match ->
                    val document = File(root, match.groupValues[2])
                    val anchor = match.groupValues[3]
                    when {
                        !document.isFile -> null
                        anchor in headingSlugs(document) -> null
                        else -> "${source.relativeTo(root).path}: ${match.value}"
                    }
                }.toList()
            }
        assertTrue("Links to missing sections:\n" + broken.joinToString("\n"), broken.isEmpty())
    }

    @Test
    fun inPageLinksResolveToAnchorsInTheSameDocument() {
        val documents = root.listFiles().orEmpty().filter { it.isFile && it.extension == "md" }.sortedBy { it.name }
        assertTrue("Expected README.md to be found in ${root.path}", documents.any { it.name == "README.md" })
        val broken =
            documents.flatMap { document ->
                val anchors = headingSlugs(document)
                inPageLinkPattern.findAll(document.readText()).mapNotNull { match ->
                    val anchor = match.groupValues[1].ifEmpty { match.groupValues[2] }
                    if (anchor in anchors) null else "${document.name}: #$anchor"
                }.toList()
            }
        assertTrue("In-page links to missing anchors:\n" + broken.joinToString("\n"), broken.isEmpty())
    }

    private val inPageLinkPattern = Regex("""href="#([A-Za-z0-9_-]+)"|\]\(#([A-Za-z0-9_-]+)\)""")

    private companion object {
        fun slug(heading: String): String =
            heading
                .trim()
                .lowercase()
                .filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '_' }
                .replace(' ', '-')
    }
}
