/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

import dev.akumaki.strumma.viewmodels.BackupCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class RestoreBackupScreenPhaseTest {
    @Test
    fun `a running restore keeps showing progress after the screen is recreated`() {
        // Recreated with the saved flag, or before the first frame after confirming: either way progress is shown.
        assertEquals(RestoreScreenPhase.Restoring, restoreScreenPhase(restoreStarted = true, restoreRunning = true))
        assertEquals(RestoreScreenPhase.Restoring, restoreScreenPhase(restoreStarted = false, restoreRunning = true))
    }

    @Test
    fun `a restore that ended without restarting the app closes the screen`() {
        assertEquals(RestoreScreenPhase.Finished, restoreScreenPhase(restoreStarted = true, restoreRunning = false))
    }

    @Test
    fun `the categories are chosen until a restore starts`() {
        assertEquals(RestoreScreenPhase.Choosing, restoreScreenPhase(restoreStarted = false, restoreRunning = false))
    }

    @Test
    fun `a selection made before the screen was recreated is kept`() {
        val available = setOf(BackupCategory.SETTINGS, BackupCategory.LIBRARY)
        assertEquals(available, restoreSelection(null, available))
        assertEquals(setOf(BackupCategory.LIBRARY), restoreSelection(setOf(BackupCategory.LIBRARY), available))
        assertEquals(
            setOf(BackupCategory.LIBRARY),
            restoreSelection(setOf(BackupCategory.LIBRARY, BackupCategory.DOWNLOADS), available),
        )
        assertEquals(emptySet<BackupCategory>(), restoreSelection(emptySet(), available))
    }
}
