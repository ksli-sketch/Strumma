/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class FreeSpaceTest {
    @Test
    fun `space that is free now needs no clearing`() {
        assertEquals(FreeSpaceCheck.Free, freeSpaceCheck(requiredBytes = 100, usableBytes = 100, allocatableBytes = null))
        assertEquals(FreeSpaceCheck.Free, freeSpaceCheck(requiredBytes = 100, usableBytes = 500, allocatableBytes = 900))
    }

    @Test
    fun `space held by cached files counts once they can be cleared`() {
        // A Drive restore used to fail with a storage error here although the system could free the space.
        assertEquals(
            FreeSpaceCheck.AfterClearingCache,
            freeSpaceCheck(requiredBytes = 400, usableBytes = 100, allocatableBytes = 400),
        )
    }

    @Test
    fun `space that cannot be made free is insufficient`() {
        assertEquals(
            FreeSpaceCheck.Insufficient,
            freeSpaceCheck(requiredBytes = 401, usableBytes = 100, allocatableBytes = 400),
        )
        assertEquals(
            FreeSpaceCheck.Insufficient,
            freeSpaceCheck(requiredBytes = 101, usableBytes = 100, allocatableBytes = null),
        )
    }
}
