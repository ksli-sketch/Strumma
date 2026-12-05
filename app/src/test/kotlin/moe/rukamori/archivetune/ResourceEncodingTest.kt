/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction

class ResourceEncodingTest {
    @Test
    fun everyResourceXmlFileIsValidUtf8() {
        val resourceFiles =
            File("src")
                .walkTopDown()
                .filter { it.isFile && it.extension == "xml" && it.invariantSeparatorsPath.contains("/res/values") }
                .toList()
        assertTrue("Expected to find value resources", resourceFiles.size > 10)

        val invalid =
            resourceFiles
                .filterNot { file -> file.isValidUtf8() }
                .map { it.invariantSeparatorsPath }

        assertEquals(emptyList<String>(), invalid)
    }

    private fun File.isValidUtf8(): Boolean {
        val decoder =
            Charsets.UTF_8
                .newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
        return try {
            decoder.decode(ByteBuffer.wrap(readBytes()))
            true
        } catch (_: CharacterCodingException) {
            false
        }
    }
}
