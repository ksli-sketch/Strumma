/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

import dev.akumaki.strumma.viewmodels.BackupCategory

/** What the screen that restores an opened backup file shows. */
internal enum class RestoreScreenPhase {
    /** The file is being checked, or the categories to restore are being chosen. */
    Choosing,

    /** A restore is running; its progress is shown. */
    Restoring,

    /** A restore was started and has ended without restarting the app, so it failed; the screen closes. */
    Finished,
}

/**
 * [restoreStarted] is saved with the screen's state, so after the activity is recreated (for example on rotation)
 * a running restore keeps showing its progress instead of offering to restore again.
 */
internal fun restoreScreenPhase(
    restoreStarted: Boolean,
    restoreRunning: Boolean,
): RestoreScreenPhase =
    when {
        restoreRunning -> RestoreScreenPhase.Restoring
        restoreStarted -> RestoreScreenPhase.Finished
        else -> RestoreScreenPhase.Choosing
    }

/**
 * The categories selected once the backup has been checked. A selection the user already made (before the activity
 * was recreated) is kept, limited to what the backup contains; otherwise everything the backup contains is selected.
 */
internal fun restoreSelection(
    savedSelection: Set<BackupCategory>?,
    availableCategories: Set<BackupCategory>,
): Set<BackupCategory> = savedSelection?.intersect(availableCategories) ?: availableCategories
