<div align="center">

  <img src="assets/strumma-logo-256.png" width="160" height="160" alt="Strumma logo">

  <h1>Strumma</h1>

  <p>
    <a href="README.md">English</a> · <a href="README_JA.md">日本語</a>
  </p>

  <p>
    <strong>Your music, beautifully played.</strong>
    <br />
    <em>A fast, private, deeply customizable YouTube Music client for Android, built with Kotlin and Jetpack Compose.</em>
  </p>

  <p>
    <a href="#download"><b>Download</b></a> •
    <a href="#features"><b>Features</b></a> •
    <a href="#screenshots"><b>Screenshots</b></a> •
    <a href="#building"><b>Building</b></a> •
    <a href="PRIVACY.md"><b>Privacy</b></a> •
    <a href="#license"><b>License</b></a>
  </p>

</div>

<hr />

**Strumma** is a custom-built music player for Android. Your listening stays private, the interface stays clean, and playback works the way you expect.

Strumma is created by **Akumaki**. It is a modified version of ArchiveTune, © Rukamori and the ArchiveTune contributors, and is distributed under the GNU General Public License v3.0. See [NOTICE](NOTICE) for details.

> [!IMPORTANT]
> **Geographic availability:** If YouTube Music is not supported in your region, a VPN or proxy set to a supported region is required for initial data fetching.

---

## 📥 Download

<a id="download"></a>

Download the APK for your device from the [latest release](https://github.com/ksli-sketch/Strumma/releases/latest). Strumma needs Android 8.0 or newer.

| Device | File |
| --- | --- |
| Most phones and tablets | `app-gms-mobile-arm64-release.apk` |
| Not sure | `app-gms-mobile-universal-release.apk` |
| Without Google Play services | `app-foss-mobile-universal-release.apk` |
| Android TV | `app-gms-tv-universal-release.apk` |
| Older 32-bit devices | `app-gms-mobile-armeabi-release.apk` |
| x86 devices and emulators | `app-gms-mobile-x86_64-release.apk` or `app-gms-mobile-x86-release.apk` |

The build without Google Play services has no Cast support and doesn't download updates inside the app.

Strumma has its own app ID (`dev.akumaki.strumma`), so it installs as a separate app and doesn't replace ArchiveTune.

**Updates:** the app checks this repository for new releases. When your version is two or more releases behind, it asks you to update before you continue.

**Verify the download:** every release APK is signed with the same key. The SHA-256 fingerprint of its signing certificate is:

```
B0:57:8E:E5:C0:12:A3:C3:48:56:2B:5F:03:DF:CA:A8:08:55:DD:B4:89:7A:8A:FF:06:20:53:C1:72:63:6B:2D
```

To check a file, run `apksigner verify --print-certs <file>.apk` from the Android SDK build tools. It prints the same value in lowercase, without colons, as `certificate SHA-256 digest`.

---

## 📸 Screenshots

<div align="center" id="screenshots">

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_1.jpg" alt="My top 50 playlist" width="30%" />
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_2.jpg" alt="Player" width="30%" />
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_3.jpg" alt="YouTube Music playlist" width="30%" />
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_4.jpg" alt="Artist" width="30%" />
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_5.jpg" alt="Listening statistics" width="30%" />
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_6.jpg" alt="Live lyrics with romanization" width="30%" />

</div>

---

## ✨ Features

<div align="center" id="features">

<table>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Playback</h3>
        <ul>
          <li>Multiple account support with quick switching</li>
          <li>Ad-free playback with background listening</li>
          <li>SponsorBlock support</li>
          <li>Your playlists, liked songs, and subscriptions appear after sign-in</li>
          <li>Local file and local song playback</li>
          <li>Customizable player and notification interface</li>
          <li>Android Auto support</li>
          <li>Fast startup and lightweight performance</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Audio</h3>
        <ul>
          <li>EBU R128 loudness normalization</li>
          <li>Bit-perfect USB DAC output</li>
          <li>Tempo, pitch, and playback speed controls</li>
          <li>Crossfade between tracks</li>
          <li>Equalizer, system equalizer and spatial audio integration</li>
          <li>Hi-res audio playback modules</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Lyrics &amp; Discovery</h3>
        <ul>
          <li>Live synced and word-by-word lyrics</li>
          <li>Lyrics translation, AI lyrics translation and romanization</li>
          <li>Music recognition for songs around you</li>
          <li>Listening statistics whenever you want them</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Sync &amp; Social</h3>
        <ul>
          <li>Playlist import from Spotify</li>
          <li>Local and Google Drive backup and restore</li>
          <li>YouTube Music account integration</li>
          <li>Last.fm, Libre.fm and custom scrobbling</li>
          <li>ListenBrainz history sync</li>
          <li>Discord Rich Presence (when a Discord application is configured at build time)</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Interface</h3>
        <ul>
          <li>Material 3 Expressive design</li>
          <li>Album-art powered dynamic colors</li>
          <li>Eleven player styles and eight player background styles</li>
          <li>Responsive layouts for phones, tablets, TV and cars</li>
          <li>Animated artwork while playing</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Customization</h3>
        <ul>
          <li>Deep playback and interface settings</li>
          <li>Alternative launcher icons</li>
          <li>Gesture customization</li>
          <li>Animation and layout tuning</li>
        </ul>
      </div>
    </td>
  </tr>
</table>

</div>

---

## 🧩 Modules

Strumma supports `.arch` provider packages installed from a file, a direct URL, or a catalog. See the [module authoring guide](MODULES.md) for the package specification, JavaScript API, configuration schema, lossless stream results and packaging command.

## 🛠️ Building

<a id="building"></a>

See the [build and contribution guide](CONTRIBUTING.md). Optional online services (update checks, Discord Rich Presence, Listen Together, news) are switched off unless you configure them at build time; the guide lists the settings.

## 🌍 Translations

Strumma ships with the community translations it inherited from ArchiveTune. Translation fixes are welcome as pull requests that edit the files under `app/src/main/res/values-*`.

---

## 🙏 Open-source acknowledgments

Strumma builds on the work of many open-source projects and people:

- **ArchiveTune** by Rukamori and contributors, the project Strumma is derived from.
- **Metrolist** by Mostafa Alagamy, the base framework ArchiveTune grew from.
- **InnerTune** by Zion Huang, the original YouTube Music client.
- **SimpMusic** by maxrave-dev, for the lyrics API provider.
- **BetterLyrics** by Boidushya, for word-by-word lyrics, unison and artwork provider support.
- **Material Color Utilities**, **Read You** and **Seal**, for libraries and UI inspiration.
- Every translator and contributor whose work is carried in this codebase.

The full list of third-party libraries and their licenses is available in the app under **Settings → About → Open-source licenses**.

---

## ⚖️ Legal disclaimer

Strumma is an independent third-party client.
- It is not affiliated with Google LLC or YouTube.
- It does not bypass YouTube's technical protections.
- Please support artists by purchasing music through official channels.

<a id="license"></a>

## ⚖️ License

Strumma is licensed under the **GNU General Public License v3.0**. See [`LICENSE`](LICENSE) for the full terms and [`NOTICE`](NOTICE) for copyright and attribution.

Copyright © Akumaki for the Strumma modifications.
Copyright © Rukamori and the ArchiveTune contributors for their original contributions.

Strumma is not an official ArchiveTune release, and it is not endorsed by the ArchiveTune maintainers.
