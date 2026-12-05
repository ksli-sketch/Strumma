/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GitHubRepositoryTest {
    @Test
    fun buildsUrlsFromTheConfiguredRepository() {
        val repository = GitHubRepository.parseOrNull(" octo-org ", "Strumma.git")!!

        assertEquals("https://github.com/octo-org/Strumma", repository.webUrl)
        assertEquals("https://api.github.com/repos/octo-org/Strumma", repository.apiUrl)
        assertEquals(
            "https://raw.githubusercontent.com/octo-org/Strumma/main/fastlane/icon.png",
            repository.rawFileUrl("main", "/fastlane/icon.png"),
        )
    }

    @Test
    fun rejectsMissingOrMalformedCoordinates() {
        assertNull(GitHubRepository.parseOrNull("", "Strumma"))
        assertNull(GitHubRepository.parseOrNull("owner", " "))
        assertNull(GitHubRepository.parseOrNull(null, null))
        assertNull(GitHubRepository.parseOrNull("-owner", "repo"))
        assertNull(GitHubRepository.parseOrNull("owner/evil", "repo"))
        assertNull(GitHubRepository.parseOrNull("owner", "../repo"))
        assertNull(GitHubRepository.parseOrNull("owner", ".."))
        assertNull(GitHubRepository.parseOrNull("owner", "repo?x=1"))
    }
}
