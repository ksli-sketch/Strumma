/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.about

import dev.akumaki.strumma.utils.GitHubRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContributorsCachePolicyTest {
    private val repository = GitHubRepository("Akumaki", "Strumma")
    private val day = ContributorsCachePolicy.REFRESH_INTERVAL_MS

    @Test
    fun `a cached list is refreshed once it is a day old`() {
        val checkedAt = 1_000_000L
        assertTrue(ContributorsCachePolicy.isFresh(checkedAt, checkedAt))
        assertTrue(ContributorsCachePolicy.isFresh(checkedAt, checkedAt + day - 1))
        assertFalse(ContributorsCachePolicy.isFresh(checkedAt, checkedAt + day))
        assertFalse(ContributorsCachePolicy.isFresh(checkedAt, checkedAt + 30 * day))
    }

    @Test
    fun `a list never checked or checked in the future is not fresh`() {
        assertFalse(ContributorsCachePolicy.isFresh(null, 5_000L))
        assertFalse(ContributorsCachePolicy.isFresh(10_000L, 5_000L))
    }

    @Test
    fun `a list cached for another repository is not used`() {
        val key = ContributorsCachePolicy.repositoryKey(repository)
        assertEquals("akumaki/strumma", key)
        assertTrue(ContributorsCachePolicy.cacheBelongsTo(key, repository))
        assertTrue(ContributorsCachePolicy.cacheBelongsTo("akumaki/strumma", GitHubRepository("akumaki", "STRUMMA")))
        assertFalse(ContributorsCachePolicy.cacheBelongsTo(null, repository))
        assertFalse(ContributorsCachePolicy.cacheBelongsTo("someone/strumma", repository))
        assertFalse(ContributorsCachePolicy.cacheBelongsTo("akumaki/strumma-fork", repository))
    }
}
