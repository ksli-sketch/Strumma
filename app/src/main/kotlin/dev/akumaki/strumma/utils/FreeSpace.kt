/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.utils

import android.content.Context
import android.os.storage.StorageManager
import java.io.File
import java.io.IOException

internal enum class FreeSpaceCheck {
    /** The space is free already. */
    Free,

    /** The space is free once the system deletes cached files it may delete. */
    AfterClearingCache,

    /** Not enough space, even after clearing cached files. */
    Insufficient,
}

/**
 * Whether [requiredBytes] fit in [usableBytes] (free now) or in [allocatableBytes] (free once the system clears cached
 * files; null when the volume cannot report it).
 */
internal fun freeSpaceCheck(
    requiredBytes: Long,
    usableBytes: Long,
    allocatableBytes: Long?,
): FreeSpaceCheck =
    when {
        requiredBytes <= usableBytes -> FreeSpaceCheck.Free
        allocatableBytes != null && requiredBytes <= allocatableBytes -> FreeSpaceCheck.AfterClearingCache
        else -> FreeSpaceCheck.Insufficient
    }

/**
 * Makes sure [requiredBytes] can be written to the volume holding [directory]. When they are not free now but would be
 * once cached files are deleted, asks the system to delete them. Returns false when the space cannot be made free.
 */
internal fun Context.ensureFreeSpace(
    directory: File,
    requiredBytes: Long,
): Boolean {
    val usableBytes = directory.usableSpace
    if (requiredBytes <= usableBytes) return true
    val storageManager = getSystemService(StorageManager::class.java) ?: return false
    return try {
        val volume = storageManager.getUuidForPath(directory)
        when (freeSpaceCheck(requiredBytes, usableBytes, storageManager.getAllocatableBytes(volume))) {
            FreeSpaceCheck.Free -> true
            FreeSpaceCheck.AfterClearingCache -> {
                storageManager.allocateBytes(volume, requiredBytes)
                true
            }
            FreeSpaceCheck.Insufficient -> false
        }
    } catch (_: IOException) {
        false
    }
}
