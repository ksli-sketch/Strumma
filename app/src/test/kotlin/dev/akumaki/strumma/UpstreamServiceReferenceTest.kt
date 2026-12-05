/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards the rebrand: the shipped sources must not call, link to or advertise services run by the upstream
 * project. Copyright headers that credit the upstream author are kept on purpose and are not matched here.
 */
class UpstreamServiceReferenceTest {
    private val root = File("..").canonicalFile

    private val sourceRoots =
        listOf(
            "app/src/main", "app/src/gms", "app/src/foss", "app/src/mobile", "app/src/tv", "app/src/automotive",
            "core/src/main", "canvas/src/main", "modules/src/main", "morideobfuscator/src/main", "lastfm/src/main",
            "shazamkit/src/main", "spotifycore/src",
        )
            .map { File(root, it) } +
            (File(root, "lyrics").listFiles().orEmpty().map { File(it, "src/main") })

    private val extensions = setOf("kt", "kts", "java", "xml", "json", "js", "txt", "cpp", "h")

    private val forbidden =
        listOf(
            Regex("""miuka\.moe""", RegexOption.IGNORE_CASE),
            Regex("""github\.com/rukamori/""", RegexOption.IGNORE_CASE),
            Regex("""raw\.githubusercontent\.com/rukamori""", RegexOption.IGNORE_CASE),
            Regex("""raw\.githubusercontent\.com/koiverse""", RegexOption.IGNORE_CASE),
            Regex("""discord\.gg/""", RegexOption.IGNORE_CASE),
            Regex("""t\.me/""", RegexOption.IGNORE_CASE),
            Regex("""buymeacoffee""", RegexOption.IGNORE_CASE),
            Regex("""moe\.koiverse|moe\.rukamori""", RegexOption.IGNORE_CASE),
        )

    @Test
    fun `sources contain no upstream service endpoints or community links`() {
        val sources =
            sourceRoots
                .filter(File::isDirectory)
                .flatMap { directory -> directory.walkTopDown().filter { it.isFile && it.extension in extensions }.toList() }
        assertTrue("no sources were scanned from $root", sources.size > 100)

        val findings =
            sources.flatMap { file ->
                file.readLines().mapIndexedNotNull { index, line ->
                    forbidden.firstOrNull { it.containsMatchIn(line) }?.let { "${file.relativeTo(root)}:${index + 1}: ${line.trim()}" }
                }
            }
        assertTrue("Upstream references found:\n" + findings.joinToString("\n"), findings.isEmpty())
    }
}
