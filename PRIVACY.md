# Strumma Privacy Notice

Last updated: 2026-12-06

## Scope

This notice covers the Android Strumma app in this repository. It explains what the app stores on your device, what it can send to external services when you use specific features, and what Android permissions it requests.

This notice is based on the current source code and build configuration. It does not replace the privacy terms of YouTube or YouTube Music, Last.fm, ListenBrainz, Discord, GitHub, lyrics providers, animated-artwork providers, or any Together or news server configured in the build you use.

Strumma does not operate any server. Services that need infrastructure outside the app (update checks, Discord Rich Presence, online Listen Together, and news) are switched off unless whoever builds the app configures them; see `CONTRIBUTING.md`. In a build without that configuration, the app never contacts those services.

## Privacy Summary

- Most core app data is stored locally on your device.
- Strumma does not secretly harvest, sell, or broker your personal data.
- Strumma does not silently send your data to unrelated third-party services.
- Optional network features send only the data needed to provide those features.
- If data leaves your device, it is because you used a specific online feature or integration that requires that transfer.
- Android backup and device-transfer features may copy part of the app's local data unless excluded by the app's backup rules.
- The app also includes a user-triggered backup export feature.
- The current Android build configuration does not show mobile advertising SDKs, third-party analytics SDKs, or automatic crash-reporting SDKs.
- The current Android manifest does not request location, contacts, camera, calendar, SMS, or call log permissions.

## Data the App May Store on Your Device

The app stores data locally to provide playback, library, search, lyrics, sync, and customization features.

| Category | Examples visible in the codebase | Why it is stored |
| --- | --- | --- |
| Library and playback data | Song, artist, album, playlist, like state, download state, total play time, audio format metadata | Library management, playback, downloads, and statistics |
| Search and lyrics data | Search queries and cached lyrics | Search history and lyrics features |
| Listening history data | Playback event records with song ID, timestamp, and play time | Listening stats and history-related features |
| App settings | Language, country, UI settings, audio settings, proxy settings, cache settings, history pause toggles, Together settings | Personalization and feature configuration |
| Optional account and session data | YouTube account name, email, channel handle, visitor data, data sync ID, cookie, PO token values | Signed-in YouTube and YouTube Music functionality |
| Optional third-party integration data | Last.fm session and username, ListenBrainz token, Discord OAuth access and refresh tokens plus related profile fields, Together display name, Together client ID, last join link | External integrations you choose to enable |
| Cached files | Streaming cache, download cache, and other app-managed files | Faster playback, offline use, and feature performance |

## Data the App May Send Off Your Device

Strumma does not silently forward your data to unrelated services. It only contacts external services when you use online features, and the exact payload depends on the feature you use and how you configure it.

| Service or feature | Data that may be sent | When it happens |
| --- | --- | --- |
| YouTube or YouTube Music | Search terms, media playback requests, library or playlist requests, and signed-in session values such as visitor data, sync identifiers, cookies, or token values | When you browse, stream, sync, or sign in |
| Lyrics providers | Song title, artist name, album identifiers, or similar lookup data needed to fetch lyrics | When lyrics features are enabled or lyrics are requested |
| Animated-artwork providers (the BetterLyrics artwork service, Apple Music, Tidal, Spotify, and installed modules) | Song and artist names, album identifiers, or album URLs needed to find animated artwork | When animated artwork (canvas) is enabled and a song plays |
| AI content filter lists | A download request for the public channel lists on `raw.githubusercontent.com` | When the AI content filter is enabled and the lists are refreshed |
| Last.fm | Now playing and scrobble metadata, plus your Last.fm session information | When Last.fm scrobbling is enabled |
| ListenBrainz | Playback history or scrobble metadata and your ListenBrainz token | When ListenBrainz sync is enabled |
| Discord Rich Presence | Current track, artist, album, images, configured URLs or labels for presence cards, and Discord OAuth tokens required by the official Social SDK | When the build has a Discord application configured and you enable Rich Presence |
| GitHub | Update-check, commit-history, and contributor-list requests to the repository named in the build, and cached release metadata used to show new versions | When the build names a repository and the app checks for updates or you open the About or Updates screens |
| Together | Display name, client ID, session code or keys, playback state, queue metadata, and room actions | When you host or join a Together session; local sessions stay on your local network, and online sessions also need a server configured in the build |
| News | A request for the news list and for the item you open | When the build names a news server and you open News |

## Android Permissions

The app declares the following Android permissions in the current manifest.

| Permission | Why the app requests it |
| --- | --- |
| `INTERNET` | Connect to YouTube, lyrics services, artwork providers, Together, and other network-backed features |
| `POST_NOTIFICATIONS` | Show playback and download notifications |
| `ACCESS_NETWORK_STATE` | Detect connectivity and adapt network behavior |
| `READ_MEDIA_AUDIO` | Read local audio files on supported Android versions |
| `READ_EXTERNAL_STORAGE` on Android 12 and below | Support local audio access on older Android versions |
| `RECORD_AUDIO`, `FOREGROUND_SERVICE_MICROPHONE` | Support music-recognition features (removed from the automotive build) |
| `MODIFY_AUDIO_SETTINGS` | Apply audio effects such as the equalizer |
| `BLUETOOTH_CONNECT`, and `BLUETOOTH` on Android 11 and below | Integrate with Bluetooth audio devices and playback controls |
| `VIBRATE` | Haptic feedback |
| `RECEIVE_BOOT_COMPLETED` | Restore playback-related behavior after a device restart when supported by the app |
| `WAKE_LOCK` | Keep playback-related work running when needed |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `FOREGROUND_SERVICE_DATA_SYNC` | Support background playback, downloads, and related foreground work |

The Google Play services build (`gms`) also declares:

- `REQUEST_INSTALL_PACKAGES`: installing app updates you download.
- `BLUETOOTH_SCAN` and `NEARBY_WIFI_DEVICES` (both declared as not used for location), `ACCESS_WIFI_STATE`, `CHANGE_WIFI_MULTICAST_STATE` and `ACCESS_LOCAL_NETWORK`: discovering Cast devices. When you open the Cast device picker, the app asks for `NEARBY_WIFI_DEVICES` on Android 13 to 16 and for `ACCESS_LOCAL_NETWORK` on Android 17 and later.
- `SYSTEM_ALERT_WINDOW`: the floating music-recognition button.

The automotive build removes all of these.

If you deny a permission, the related feature may stop working or provide reduced functionality.

## Backups, Device Transfer, and Local Retention

Strumma currently enables Android backup support. The backup and data-transfer rules exclude some cache and download paths, including the ExoPlayer cache, the download directory, and `exoplayer_internal.db`. Other app data, including local database content and app preferences, may still be included in Android cloud backup or device transfer depending on your Android settings and device behavior.

The app also provides a manual backup feature that creates a ZIP archive containing app settings and database files. This is a user-triggered export action.

Unless you remove it, app data can remain on your device until one of the following happens:

- you clear app data,
- you uninstall the app,
- you remove or overwrite it through app actions, or
- Android backup or device-transfer systems copy it to another device or restore it.

For Together and other third-party services, remote retention depends on the service you use. This notice focuses on the Android app behavior in this repository.

## User Controls and Choices

You can control a significant amount of privacy-related behavior from the app and from Android itself.

- You can use many core features without enabling optional third-party integrations.
- You can choose whether to sign in to YouTube or YouTube Music.
- You can enable or disable Last.fm scrobbling, ListenBrainz sync, Discord Rich Presence, lyrics providers, and Together features.
- You can grant or deny Android runtime permissions such as media access, notifications, and microphone access.
- You can configure or disable proxy-related settings.
- The codebase includes settings to pause search history and listening history.
- You can create a local backup export.
- You can clear app data or uninstall the app to remove local app storage from your device.
- If you connected external services, you may also need to revoke access or rotate tokens with those external providers.

## Security Notes and Limitations

- The app's network security configuration does not permit cleartext HTTP, so network features use HTTPS. Servers configured at build time must use `https://` URLs.
- Listen Together on a local network is the one exception. The host and its guests talk over unencrypted WebSockets (`ws://`), so other devices on the same network could read the session key, display names, and queue. Guests only connect to local-network IPv4 addresses (private, link-local, shared, or loopback ranges), never to hosts on the internet, and the host closes connections that do not present the session key.
- The current Android manifest also enables Android audio playback capture. Under Android platform rules, compatible system features or authorized apps may be able to capture app audio playback.
- This repository does not clearly document encryption at rest for the app database, preferences, or cache files, so this notice does not promise local encryption.
- This notice is limited to what can be supported from the current repository contents. Third-party services and any Together or news server configured in a build may have their own logging, retention, and security practices.
- If future code changes add new integrations, SDKs, or data flows, this notice should be updated with them.

## Changes to This Notice

This file should be reviewed whenever Strumma changes its permissions, storage model, external integrations, backup behavior, or network architecture.

## Project Contact

For questions or corrections, use the issue tracker of the repository you obtained Strumma from.

## Technical Appendix

This appendix maps the main statements above to concrete implementation surfaces in the codebase.

| Topic | What the code shows | Main files |
| --- | --- | --- |
| Permissions and backup behavior | The manifest declares network, media, microphone, Bluetooth, notification, boot, wake-lock, and foreground-service permissions. It also enables backup and audio playback capture, and its network security config disallows cleartext traffic. Separate XML files exclude selected caches and internal playback database files from Android backup and device transfer. | `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/network_security_config.xml`, `app/src/main/res/xml/data_extraction_rules.xml`, `app/src/main/res/xml/backup_rules.xml` |
| Local database contents | The Room schema includes songs, artists, albums, playlists, search history, lyrics, audio format metadata, and playback event records. | `app/schemas/dev.akumaki.strumma.db.InternalDatabase/9.json` |
| Settings and tokens stored locally | DataStore preference keys include UI settings, proxy settings, history toggles, Together values, YouTube session values, account name or email fields, Last.fm session values, ListenBrainz token values, Discord values, and update-cache keys. | `app/src/main/kotlin/dev/akumaki/strumma/constants/PreferenceKeys.kt` |
| YouTube signed-in state | The Innertube layer exposes visitor data, data sync ID, cookie, PO token values, proxy state, and login-for-browse behavior as part of the current playback auth state. | `core/src/main/kotlin/dev/akumaki/strumma/innertube/YouTube.kt` |
| Manual backup export | The backup view model writes app settings plus database files into a ZIP archive chosen by the user. | `app/src/main/kotlin/dev/akumaki/strumma/viewmodels/BackupRestoreViewModel.kt` |
| External network integrations | Build configuration defines the optional keys for Last.fm, GitHub, Discord, Together, and news. Each service stays off when its key is empty. The updater fetches release information and caches related metadata in app preferences. | `app/build.gradle.kts`, `app/src/main/kotlin/dev/akumaki/strumma/utils/ServiceConfig.kt`, `app/src/main/kotlin/dev/akumaki/strumma/utils/Updater.kt` |
| Animated-artwork requests | The canvas module sends song and artist names, album IDs, or album URLs to the BetterLyrics artwork service and to the Apple Music, Tidal, and Spotify providers. | `canvas/src/main/kotlin/dev/akumaki/strumma/canvas/` |
| Public feature claims | The repository README and store metadata describe privacy, YouTube integration, lyrics, music recognition, Last.fm, ListenBrainz, Discord Rich Presence, and other network-backed features that must stay aligned with this notice. | `README.md`, `fastlane/metadata/android/en-US/full_description.txt` |
| Current dependency posture | The current Android dependency declarations show Compose, Room, Hilt, Ktor, Media3, Coil, Timber, and related libraries. They do not currently show Firebase, Crashlytics, Sentry, mobile ad SDKs, or mobile analytics SDKs in the Android app dependency definitions reviewed for this notice. | `app/build.gradle.kts`, `gradle/libs.versions.toml` |

## Open Documentation Boundaries

The following areas should be documented carefully in the future if the project wants stronger privacy claims.

- Whether a Together or news server configured in a build logs IP addresses, user agents, or participant history outside the Android app itself.
- Whether local app storage is encrypted at rest on all supported devices and configurations.
- Whether canvas, lyrics, or future service providers apply their own independent retention or profiling practices.
