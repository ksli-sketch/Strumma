/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Images shown by the repository's Markdown documents must exist, and the store images under `fastlane/` must not
 * carry EXIF metadata, which in phone screenshots records the device build and the capture time and time zone.
 */
class DocumentationImageTest {
    private val root = File("..").canonicalFile

    private val imagePattern = Regex("""<img\s[^>]*src="([^"]+)"|!\[[^\]]*]\(([^)\s]+)""")

    @Test
    fun localImagesShownByDocumentsExist() {
        val documents = root.listFiles().orEmpty().filter { it.isFile && it.extension == "md" }.sortedBy { it.name }
        assertTrue("Expected README.md to be found in ${root.path}", documents.any { it.name == "README.md" })
        val missing =
            documents.flatMap { document ->
                imagePattern.findAll(document.readText()).mapNotNull { match ->
                    val source = match.groupValues[1].ifEmpty { match.groupValues[2] }
                    when {
                        Regex("^[A-Za-z][A-Za-z0-9+.-]*:").containsMatchIn(source) -> null
                        File(document.parentFile, source).isFile -> null
                        else -> "${document.name}: $source"
                    }
                }.toList()
            }
        assertTrue("Images that do not exist:\n" + missing.joinToString("\n"), missing.isEmpty())
    }

    @Test
    fun storeImagesCarryNoExifMetadata() {
        val images =
            File(root, "fastlane").walkTopDown()
                .filter { it.isFile && it.extension.lowercase() in setOf("jpg", "jpeg", "png") }
                .sortedBy { it.path }
                .toList()
        assertTrue("Expected store screenshots under fastlane/", images.any { it.path.contains("phoneScreenshots") })
        val withExif = images.filter { hasExif(it.readBytes()) }.map { it.relativeTo(root).path }
        assertTrue("Remove the EXIF metadata from:\n" + withExif.joinToString("\n"), withExif.isEmpty())
    }

    @Test
    fun exifDetectionFindsJpegAndPngMetadata() {
        val exifHeader = "Exif".toByteArray() + byteArrayOf(0, 0)
        val jpegWithExif = jpeg(segment(0xE1, exifHeader + ByteArray(8)))
        val jpegWithoutExif = jpeg(segment(0xE0, "JFIF".toByteArray() + ByteArray(10)))
        assertTrue(hasExif(jpegWithExif))
        assertFalse(hasExif(jpegWithoutExif))
        assertTrue(hasExif(png("eXIf")))
        assertFalse(hasExif(png("IDAT")))
    }

    private fun hasExif(bytes: ByteArray): Boolean =
        when {
            bytes.startsWith(JPEG_SIGNATURE) -> jpegHasExif(bytes)
            bytes.startsWith(PNG_SIGNATURE) -> pngHasExif(bytes)
            else -> false
        }

    private fun jpegHasExif(bytes: ByteArray): Boolean {
        var offset = 2
        while (offset + 4 <= bytes.size && bytes.u8(offset) == 0xFF) {
            val marker = bytes.u8(offset + 1)
            if (marker == 0xDA || marker == 0xD9) return false
            val length = (bytes.u8(offset + 2) shl 8) or bytes.u8(offset + 3)
            val dataStart = offset + 4
            if (marker == 0xE1 && bytes.regionMatches(dataStart, EXIF_HEADER)) return true
            offset += 2 + length
        }
        return false
    }

    private fun pngHasExif(bytes: ByteArray): Boolean {
        var offset = PNG_SIGNATURE.size
        while (offset + 8 <= bytes.size) {
            val length =
                (bytes.u8(offset) shl 24) or (bytes.u8(offset + 1) shl 16) or
                    (bytes.u8(offset + 2) shl 8) or bytes.u8(offset + 3)
            val type = String(bytes, offset + 4, 4, Charsets.US_ASCII)
            if (type == "eXIf") return true
            if (type == "IEND" || length < 0) return false
            offset += 12 + length
        }
        return false
    }

    private fun ByteArray.u8(index: Int): Int = this[index].toInt() and 0xFF

    private fun ByteArray.startsWith(prefix: ByteArray): Boolean = regionMatches(0, prefix)

    private fun ByteArray.regionMatches(
        start: Int,
        expected: ByteArray,
    ): Boolean = start + expected.size <= size && expected.indices.all { this[start + it] == expected[it] }

    private fun segment(
        marker: Int,
        data: ByteArray,
    ): ByteArray {
        val length = data.size + 2
        return byteArrayOf(0xFF.toByte(), marker.toByte(), (length shr 8).toByte(), length.toByte()) + data
    }

    private fun jpeg(vararg segments: ByteArray): ByteArray =
        segments.fold(JPEG_SIGNATURE) { bytes, segment -> bytes + segment } +
            byteArrayOf(0xFF.toByte(), 0xDA.toByte(), 0, 2)

    private fun png(chunkType: String): ByteArray =
        PNG_SIGNATURE + byteArrayOf(0, 0, 0, 0) + chunkType.toByteArray(Charsets.US_ASCII) + ByteArray(4) +
            byteArrayOf(0, 0, 0, 0) + "IEND".toByteArray(Charsets.US_ASCII) + ByteArray(4)

    private companion object {
        val JPEG_SIGNATURE = byteArrayOf(0xFF.toByte(), 0xD8.toByte())
        val PNG_SIGNATURE = byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte(), 13, 10, 26, 10)
        val EXIF_HEADER = "Exif".toByteArray(Charsets.US_ASCII) + byteArrayOf(0, 0)
    }
}
