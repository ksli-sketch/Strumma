# Strumma alternative launcher icons

This folder holds the alternative launcher icons that users can pick in
**Settings → Appearance → App icon**. The build turns them into launcher
resources; nothing here is loaded at runtime.

| Id | Name | Preview |
| --- | --- | --- |
| `strumma-midnight` | Midnight | ![Midnight](previews/strumma-midnight.png) |
| `strumma-daylight` | Daylight | ![Daylight](previews/strumma-daylight.png) |
| `strumma-neon` | Neon | ![Neon](previews/strumma-neon.png) |
| `strumma-mono` | Mono | ![Mono](previews/strumma-mono.png) |

All four icons are variants of the Strumma logo, created by Akumaki.

## Layout

| Path | Purpose |
| --- | --- |
| `metadata.json` | One entry per icon. Read by the `generate<Variant>IconPack` Gradle task in `buildSrc`. |
| `svg/` | Source artwork, one SVG per icon, referenced by the entry's `Source`. |
| `previews/` | PNG previews used by this README only. |
| `LICENSE` | License text inherited from the ArchiveTune icon pack this folder replaced. It is kept unchanged as that license requires; none of the ArchiveTune icon pack artwork remains in this folder. |

## Adding an icon

1. Put the artwork in `svg/<id>.svg`. Use a 108 × 108 view box, the size of an
   Android adaptive icon, and keep the important shapes inside the central
   72 × 72 safe zone.
2. Add an entry to `metadata.json`:

   ```json
   {
     "Id": "my-icon",
     "Name": "My icon",
     "Author": "Your name",
     "Source": "my-icon.svg",
     "BackgroundMode": "integrated"
   }
   ```

   `Id`, `Name`, `Author` and `Source` are required. `Id` must be unique and
   must not be `default`. `BackgroundMode` is optional: `integrated` when the
   SVG paints its own full-bleed background, `transparent` when it does not;
   without it the build detects which applies. The optional `BackgroundColor`
   (a literal hex colour such as `#101820`) overrides the background colour the
   build would otherwise choose.
3. Build the app. The task fails with a message that names the entry if the
   metadata or the SVG cannot be converted.
