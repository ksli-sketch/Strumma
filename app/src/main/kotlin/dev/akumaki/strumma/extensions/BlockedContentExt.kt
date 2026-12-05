/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.akumaki.strumma.extensions

import dev.akumaki.strumma.innertube.models.AlbumItem
import dev.akumaki.strumma.innertube.models.ArtistItem
import dev.akumaki.strumma.innertube.models.EpisodeItem
import dev.akumaki.strumma.innertube.models.PlaylistItem
import dev.akumaki.strumma.innertube.models.PodcastItem
import dev.akumaki.strumma.innertube.models.SongItem
import dev.akumaki.strumma.innertube.models.YTItem
import dev.akumaki.strumma.innertube.pages.BrowseResult

fun <T : YTItem> List<T>.filterBlockedArtists(blockedArtistIds: Set<String>): List<T> {
    if (blockedArtistIds.isEmpty()) return this

    return filter { item ->
        when (item) {
            is ArtistItem -> item.id !in blockedArtistIds
            is SongItem -> item.artists.none { it.id in blockedArtistIds }
            is AlbumItem -> item.artists.orEmpty().none { it.id in blockedArtistIds }
            is PlaylistItem -> item.author?.id !in blockedArtistIds
            is PodcastItem -> item.author?.id !in blockedArtistIds
            is EpisodeItem -> item.podcast?.id !in blockedArtistIds
        }
    }
}

fun BrowseResult.filterBlockedArtists(blockedArtistIds: Set<String>): BrowseResult {
    if (blockedArtistIds.isEmpty()) return this

    return copy(
        items =
            items.mapNotNull { section ->
                section.copy(
                    items =
                        section.items
                            .filterBlockedArtists(blockedArtistIds)
                            .ifEmpty { return@mapNotNull null },
                )
            },
    )
}
