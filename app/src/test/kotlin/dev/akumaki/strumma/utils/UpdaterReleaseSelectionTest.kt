/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdaterReleaseSelectionTest {
    private fun release(
        tag: String,
        publishedAt: String = "2026-12-01T00:00:00Z",
        prerelease: Boolean = false,
        draft: Boolean = false,
    ) = ReleaseInfo(
        tagName = tag,
        name = "Strumma ${tag.removePrefix("v")}",
        body = null,
        publishedAt = publishedAt,
        htmlUrl = "https://github.com/octo-org/Strumma/releases/tag/$tag",
        isDraft = draft,
        isPrerelease = prerelease,
    )

    @Test
    fun `a release GitHub marks as a pre-release is not offered while a stable release exists`() {
        val releases =
            listOf(
                release("v16.1.0"),
                release("v16.2.0", publishedAt = "2026-12-05T00:00:00Z", prerelease = true),
            )

        assertEquals("v16.1.0", Updater.findLatestRelease(releases)?.tagName)
        // The forced-update rule counts the same releases, so it cannot disagree with the version offered.
        assertEquals(0, Updater.newerStableReleaseCount(releases, "16.1.0"))
    }

    @Test
    fun `drafts are never offered`() {
        assertEquals("v16.1.0", Updater.findLatestRelease(listOf(release("v16.1.0"), release("v17.0.0", draft = true)))?.tagName)
        assertNull(Updater.findLatestRelease(listOf(release("v17.0.0", draft = true))))
        assertNull(Updater.findLatestRelease(emptyList()))
    }

    @Test
    fun `the newest stable version wins and pre-releases are a fallback`() {
        assertEquals(
            "v16.10.0",
            Updater.findLatestRelease(listOf(release("v16.9.0"), release("v16.10.0"), release("v16.11.0-beta.1")))?.tagName,
        )
        assertEquals(
            "v17.0.0-beta.2",
            Updater
                .findLatestRelease(
                    listOf(release("v17.0.0-beta.1", prerelease = true), release("v17.0.0-beta.2", prerelease = true)),
                )?.tagName,
        )
    }
}
