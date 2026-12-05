/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.akumaki.strumma.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.akumaki.strumma.BuildConfig
import dev.akumaki.strumma.updates.AppUpdateRelease
import dev.akumaki.strumma.musicrecognition.MusicRecognitionRoute
import dev.akumaki.strumma.musicrecognition.MusicRecognitionDetailsRoute
import dev.akumaki.strumma.ui.screens.BrowseScreen
import dev.akumaki.strumma.ui.screens.artist.ArtistAlbumsScreen
import dev.akumaki.strumma.ui.screens.artist.ArtistItemsScreen
import dev.akumaki.strumma.ui.screens.artist.ArtistScreen
import dev.akumaki.strumma.ui.screens.artist.ArtistSongsScreen
import dev.akumaki.strumma.ui.screens.library.LibraryScreen
import dev.akumaki.strumma.ui.screens.library.LocalSongScreen
import dev.akumaki.strumma.ui.screens.musicrecognition.MusicRecognitionScreen
import dev.akumaki.strumma.ui.screens.musicrecognition.MusicRecognitionDetailsScreen
import dev.akumaki.strumma.ui.screens.playlist.AutoPlaylistScreen
import dev.akumaki.strumma.ui.screens.playlist.CachePlaylistScreen
import dev.akumaki.strumma.ui.screens.playlist.LocalPlaylistScreen
import dev.akumaki.strumma.ui.screens.playlist.OnlinePlaylistScreen
import dev.akumaki.strumma.ui.screens.playlist.SpotifyLikedSongsScreen
import dev.akumaki.strumma.ui.screens.playlist.SpotifyPlaylistScreen
import dev.akumaki.strumma.ui.screens.playlist.TopPlaylistScreen
import dev.akumaki.strumma.ui.screens.podcast.PodcastRoute
import dev.akumaki.strumma.ui.screens.podcast.PodcastScreen
import dev.akumaki.strumma.ui.screens.search.OnlineSearchResult
import dev.akumaki.strumma.ui.screens.search.OnlineSearchResultArgument
import dev.akumaki.strumma.ui.screens.search.OnlineSearchResultRoute
import dev.akumaki.strumma.ui.screens.search.OnlineSearchResultRoutePrefix
import dev.akumaki.strumma.ui.screens.search.SearchScreen
import dev.akumaki.strumma.ui.screens.settings.AboutScreen
import dev.akumaki.strumma.ui.screens.settings.AccountSettings
import dev.akumaki.strumma.ui.screens.settings.AiIntegrationSettings
import dev.akumaki.strumma.ui.screens.settings.AodCustomizedScreen
import dev.akumaki.strumma.ui.screens.settings.AndroidAutoSettings
import dev.akumaki.strumma.ui.screens.settings.AppUpdateRoute
import dev.akumaki.strumma.ui.screens.settings.AppUpdateScreen
import dev.akumaki.strumma.ui.screens.settings.CanvasSettings
import dev.akumaki.strumma.ui.screens.settings.AppearanceSettings
import dev.akumaki.strumma.ui.screens.settings.BackupAndRestore
import dev.akumaki.strumma.ui.screens.settings.ChangelogScreen
import dev.akumaki.strumma.ui.screens.settings.ContentSettings
import dev.akumaki.strumma.ui.screens.settings.CustomizeBackground
import dev.akumaki.strumma.ui.screens.settings.DebugSettings
import dev.akumaki.strumma.ui.screens.settings.DiscordSettings
import dev.akumaki.strumma.ui.screens.settings.HiddenPlaylistsScreen
import dev.akumaki.strumma.ui.screens.settings.IconScreen
import dev.akumaki.strumma.ui.screens.settings.IntegrationScreen
import dev.akumaki.strumma.ui.screens.settings.InternetSettings
import dev.akumaki.strumma.ui.screens.settings.LastFMSettings
import dev.akumaki.strumma.ui.screens.settings.LocalSongSettings
import dev.akumaki.strumma.ui.screens.settings.LocalSongSettingsRoute
import dev.akumaki.strumma.ui.screens.settings.LogcatScreen
import dev.akumaki.strumma.ui.screens.settings.LyricsAnimationSettings
import dev.akumaki.strumma.ui.screens.settings.LyricsSettings
import dev.akumaki.strumma.ui.screens.settings.MediaNotificationSettings
import dev.akumaki.strumma.ui.screens.settings.MusicTogetherScreen
import dev.akumaki.strumma.ui.screens.settings.PalettePickerScreen
import dev.akumaki.strumma.ui.screens.settings.PlayerSettings
import dev.akumaki.strumma.ui.screens.settings.PrivacySettings
import dev.akumaki.strumma.ui.screens.settings.SettingsScreen
import dev.akumaki.strumma.ui.screens.settings.StorageSettings
import dev.akumaki.strumma.ui.screens.settings.ThemeCreatorScreen
import dev.akumaki.strumma.ui.screens.settings.UpdateScreen
import dev.akumaki.strumma.viewmodels.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
fun NavGraphBuilder.navigationBuilder(
    navController: NavHostController,
    scrollBehavior: TopAppBarScrollBehavior,
    homeViewModel: HomeViewModel,
    latestVersionName: () -> String?,
    disableAnimations: Boolean = false,
    onUpdateReleaseChecked: (AppUpdateRelease?) -> Unit = {},
    homeScrollConnection: NestedScrollConnection? = null,
    searchScrollConnection: NestedScrollConnection? = null,
    libraryScrollBehavior: TopAppBarScrollBehavior,
) {
    composable(Screens.Home.route) {
        HomeScreen(
            navController = navController,
            viewModel = homeViewModel,
            headerScrollConnection = homeScrollConnection,
        )
    }
    composable(
        Screens.Library.route,
    ) {
        LibraryScreen(navController = navController, scrollBehavior = libraryScrollBehavior)
    }
    composable(Screens.Search.route) {
        SearchScreen(
            navController = navController,
            onSearchClick = {
                navController.currentBackStackEntry
                    ?.savedStateHandle
                    ?.set("openSearch", true)
            },
            headerScrollConnection = searchScrollConnection,
        )
    }
    composable("local_songs") {
        LocalSongScreen(navController)
    }
    composable(LocalSongSettingsRoute) { backStackEntry ->
        val localSongsEntry = remember(backStackEntry) { navController.getBackStackEntry("local_songs") }
        LocalSongSettings(navController, hiltViewModel(localSongsEntry))
    }
    composable("history") {
        HistoryScreen(navController)
    }
    composable("stats") {
        StatsScreen(navController)
    }
    composable("news") {
        NewsScreen(navController)
    }
    composable(
        route = "view_news/{newsId}",
        arguments =
            listOf(
                navArgument("newsId") { type = NavType.StringType },
            ),
    ) {
        ViewNewsScreen(navController)
    }
    composable(
        route = "year_in_music?year={year}",
        arguments =
            listOf(
                navArgument("year") {
                    type = NavType.IntType
                    defaultValue = -1
                },
            ),
    ) { backStackEntry ->
        val selectedYear = backStackEntry.arguments?.getInt("year")?.takeIf { it > 0 }
        YearInMusicScreen(
            navController = navController,
            initialYear = selectedYear,
        )
    }
    composable(MusicRecognitionRoute) {
        MusicRecognitionScreen(navController)
    }
    composable(MusicRecognitionDetailsRoute) {
        MusicRecognitionDetailsScreen(navController)
    }
    composable(Screens.MoodAndGenres.route) {
        MoodAndGenresScreen(navController)
    }
    composable("account") {
        AccountScreen(navController, scrollBehavior)
    }
    composable("new_release") {
        NewReleaseScreen(navController, scrollBehavior)
    }
    composable("charts_screen") {
        ChartsScreen(navController)
    }
    composable(
        route = "browse/{browseId}",
        arguments =
            listOf(
                navArgument("browseId") {
                    type = NavType.StringType
                },
            ),
    ) {
        BrowseScreen(
            navController,
            scrollBehavior,
        )
    }
    composable(
        route = OnlineSearchResultRoute,
        arguments =
            listOf(
                navArgument(OnlineSearchResultArgument) {
                    type = NavType.StringType
                },
            ),
        enterTransition = {
            if (disableAnimations) {
                fadeIn(tween(0))
            } else {
                fadeIn(tween(250))
            }
        },
        exitTransition = {
            if (disableAnimations) {
                fadeOut(tween(0))
            } else if (targetState.destination.route?.startsWith(OnlineSearchResultRoutePrefix) == true) {
                fadeOut(tween(200))
            } else {
                fadeOut(tween(200)) + slideOutHorizontally { -it / 2 }
            }
        },
        popEnterTransition = {
            if (disableAnimations) {
                fadeIn(tween(0))
            } else if (initialState.destination.route?.startsWith(OnlineSearchResultRoutePrefix) == true) {
                fadeIn(tween(250))
            } else {
                fadeIn(tween(250)) + slideInHorizontally { -it / 2 }
            }
        },
        popExitTransition = {
            if (disableAnimations) {
                fadeOut(tween(0))
            } else {
                fadeOut(tween(200))
            }
        },
    ) {
        OnlineSearchResult(navController = navController)
    }
    composable(
        route = "album/{albumId}",
        arguments =
            listOf(
                navArgument("albumId") {
                    type = NavType.StringType
                },
            ),
    ) {
        AlbumScreen(navController, scrollBehavior)
    }
    composable(
        route = PodcastRoute,
        arguments =
            listOf(
                navArgument("browseId") {
                    type = NavType.StringType
                },
            ),
    ) {
        PodcastScreen(navController)
    }
    composable(
        route = "artist/{artistId}",
        arguments =
            listOf(
                navArgument("artistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        ArtistScreen(navController, scrollBehavior)
    }
    composable(
        route = "artist/{artistId}/songs",
        arguments =
            listOf(
                navArgument("artistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        ArtistSongsScreen(navController, scrollBehavior)
    }
    composable(
        route = "artist/{artistId}/albums",
        arguments =
            listOf(
                navArgument("artistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        ArtistAlbumsScreen(navController, scrollBehavior)
    }
    composable(
        route = "artist/{artistId}/items?browseId={browseId}&params={params}",
        arguments =
            listOf(
                navArgument("artistId") {
                    type = NavType.StringType
                },
                navArgument("browseId") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("params") {
                    type = NavType.StringType
                    nullable = true
                },
            ),
    ) {
        ArtistItemsScreen(navController, scrollBehavior)
    }
    composable(
        route = "online_playlist/{playlistId}",
        arguments =
            listOf(
                navArgument("playlistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        OnlinePlaylistScreen(navController, scrollBehavior)
    }
    composable(
        route = "local_playlist/{playlistId}",
        arguments =
            listOf(
                navArgument("playlistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        LocalPlaylistScreen(navController, scrollBehavior)
    }
    composable(
        route = "spotify_playlist/{playlistId}",
        arguments =
            listOf(
                navArgument("playlistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        SpotifyPlaylistScreen(navController, scrollBehavior)
    }
    composable(route = "spotify_liked_songs") {
        SpotifyLikedSongsScreen(navController, scrollBehavior)
    }
    composable(
        route = "auto_playlist/{playlist}?tab={tab}",
        arguments =
            listOf(
                navArgument("playlist") {
                    type = NavType.StringType
                },
                navArgument("tab") {
                    type = NavType.StringType
                    defaultValue = "downloaded"
                },
            ),
    ) {
        AutoPlaylistScreen(navController, scrollBehavior)
    }
    composable(
        route = "cache_playlist/{playlist}",
        arguments =
            listOf(
                navArgument("playlist") {
                    type = NavType.StringType
                },
            ),
    ) {
        CachePlaylistScreen(navController, scrollBehavior)
    }
    composable(
        route = "top_playlist/{top}",
        arguments =
            listOf(
                navArgument("top") {
                    type = NavType.StringType
                },
            ),
    ) {
        TopPlaylistScreen(navController, scrollBehavior)
    }
    composable(
        route = "youtube_browse/{browseId}?params={params}&genreTitle={genreTitle}",
        arguments =
            listOf(
                navArgument("browseId") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("params") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("genreTitle") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) {
        YouTubeBrowseScreen(navController)
    }
    composable("settings") {
        SettingsScreen(
            navController = navController,
            latestVersionName = latestVersionName() ?: BuildConfig.VERSION_NAME,
            viewModel = homeViewModel,
        )
    }
    composable("settings/account") {
        AccountSettings(
            navController = navController,
            latestVersionName = latestVersionName() ?: BuildConfig.VERSION_NAME,
            viewModel = homeViewModel,
        )
    }
    composable("settings/hidden_playlists") {
        HiddenPlaylistsScreen(navController)
    }
    composable("settings/appearance") {
        AppearanceSettings(navController)
    }
    composable("settings/appearance/icon") {
        IconScreen(navController)
    }
    composable("settings/appearance/aod_customized") {
        AodCustomizedScreen(navController)
    }
    composable("settings/appearance/palette_picker") {
        PalettePickerScreen(navController)
    }
    composable("settings/appearance/lyrics_animations") {
        LyricsAnimationSettings(navController)
    }
    composable("settings/appearance/theme_creator") {
        ThemeCreatorScreen(navController)
    }
    composable("settings/content") {
        ContentSettings(navController)
    }
    composable("settings/lyrics") {
        LyricsSettings(navController)
    }
    composable("settings/internet") {
        InternetSettings(navController)
    }
    composable("settings/player") {
        PlayerSettings(navController)
    }
    composable("settings/media_notification") {
        MediaNotificationSettings(navController)
    }
    composable("settings/modules") {
        dev.akumaki.strumma.ui.screens.settings.ModulesSettings(navController)
    }
    composable("settings/canvas") {
        CanvasSettings(navController)
    }
    composable("settings/android_auto") {
        AndroidAutoSettings(navController)
    }
    composable("settings/storage") {
        StorageSettings(navController)
    }
    composable("settings/privacy") {
        PrivacySettings(navController)
    }
    composable("settings/backup_restore") {
        BackupAndRestore(navController)
    }
    composable("settings/discord") {
        DiscordSettings(navController)
    }
    composable("settings/integration") {
        IntegrationScreen(navController)
    }
    composable("settings/ai_integration") {
        AiIntegrationSettings(navController)
    }
    composable("settings/music_together") {
        MusicTogetherScreen(navController)
    }
    composable("settings/lastfm") {
        LastFMSettings(navController)
    }
    composable("settings/discord/experimental") {
        dev.akumaki.strumma.ui.screens.settings
            .DiscordExperimental(navController)
    }
    composable("settings/misc") {
        DebugSettings(navController)
    }
    composable("settings/logcat") {
        LogcatScreen(navController)
    }
    if (BuildConfig.UPDATER_AVAILABLE) {
        composable(
            route = "$AppUpdateRoute?forceRefresh={forceRefresh}",
            arguments = listOf(
                navArgument("forceRefresh") {
                    type = NavType.BoolType
                    defaultValue = false
                },
            ),
        ) {
            AppUpdateScreen(navController, onReleaseChecked = onUpdateReleaseChecked)
        }
        composable("settings/update") {
            UpdateScreen(navController, latestVersion = latestVersionName())
        }
    }
    composable("settings/changelog") {
        ChangelogScreen(navController)
    }
    composable("settings/about") {
        AboutScreen(navController)
    }
    composable("customize_background") {
        CustomizeBackground(navController)
    }
    composable(
        route = "$LOGIN_ROUTE?$LOGIN_URL_ARGUMENT={$LOGIN_URL_ARGUMENT}",
        arguments =
            listOf(
                navArgument(LOGIN_URL_ARGUMENT) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) { backStackEntry ->
        LoginScreen(
            navController,
            // Navigation has already decoded the argument once; decoding again would corrupt escaped characters.
            startUrl = backStackEntry.arguments?.getString(LOGIN_URL_ARGUMENT),
        )
    }
}
