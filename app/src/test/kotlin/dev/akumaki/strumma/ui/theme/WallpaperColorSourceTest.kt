/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class WallpaperColorSourceTest {
    @Test
    fun `Android 8_0 reads the wallpaper image, which needs no permission there`() {
        assertEquals(WallpaperColorSource.Image, wallpaperColorSource(sdkInt = 26, canReadWallpaperImage = false))
    }

    @Test
    fun `without storage access the system wallpaper colours are used`() {
        for (sdkInt in 27..30) {
            assertEquals(WallpaperColorSource.PlatformColors, wallpaperColorSource(sdkInt, canReadWallpaperImage = false))
        }
    }

    @Test
    fun `with storage access the wallpaper image is still used`() {
        for (sdkInt in 26..32) {
            assertEquals(WallpaperColorSource.Image, wallpaperColorSource(sdkInt, canReadWallpaperImage = true))
        }
    }

    @Test
    fun `from Android 13 storage access no longer reads the wallpaper image`() {
        // Android 13 requires MANAGE_EXTERNAL_STORAGE for the image, which the app does not request.
        for (sdkInt in 33..37) {
            assertEquals(WallpaperColorSource.PlatformColors, wallpaperColorSource(sdkInt, canReadWallpaperImage = true))
        }
    }
}
