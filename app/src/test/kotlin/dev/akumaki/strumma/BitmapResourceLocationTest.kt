/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BitmapResourceLocationTest {
    @Test
    fun `no bitmap sits in a folder without a density`() {
        // Android treats a bitmap in drawable/ as mdpi and scales it up for denser screens: the 718x1518 player
        // preview was decoded at 2872x6072 (about 70 MB) on an xxxhdpi screen. Bitmaps drawn at a set size belong in
        // drawable-nodpi.
        val bitmaps =
            File("src")
                .listFiles { file -> file.isDirectory }
                .orEmpty()
                .mapNotNull { sourceSet -> File(sourceSet, "res/drawable").takeIf(File::isDirectory) }
                .flatMap { folder -> folder.listFiles().orEmpty().toList() }
                .filter { file -> file.extension.lowercase() in setOf("png", "jpg", "jpeg", "webp", "gif") }
                .map(File::getPath)
        assertTrue(bitmaps.joinToString("\n"), bitmaps.isEmpty())
    }
}
