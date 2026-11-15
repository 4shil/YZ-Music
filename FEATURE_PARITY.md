# YZ Music 2.0 — Feature Parity Matrix

Baseline comparison:
- **Previous YZ Music**: `v1.8.1` (`3109b8ef`, `versionCode = 29`)
- **Upstream BitChord**: `v1.11.1` (`99f43f42`, `versionCode = 47`)
- **YZ Music 2.0**: `2.0.0` (`versionCode = 48`)

Legend:
- **Integrated & build/unit-verified** — Source integrated, compiled cleanly, and unit-tested where tests exist.
- **Integrated (runtime verification unavailable)** — Source integrated and compiled cleanly; no physical device/emulator attached for live UI/playback verification.
- **Replaced by superior upstream implementation** — Upstream `v1.11.1` supersedes the older YZ implementation while retaining user-visible behavior.
- **Blocked (external dependency)** — Requires credentials, server URL, or signing key unavailable locally.

## Upstream BitChord v1.11.1 Features

| Feature | Classification | Status | Notes |
| :--- | :--- | :--- | :--- |
| YouTube stream engine (InnerTubeX 0.14.0) | Upstream improved | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| IPv4 retry & network memory on refused streams | New upstream feature | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| Parallel fallback stream racing & v1.9 fallbacks | New upstream feature | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| Music video fallback sources | Upstream improved | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| Karaoke & on-device vocal separation | New upstream feature | Integrated (runtime verification unavailable) | External ONNX models downloaded from upstream release (`AutomixModels.kt`) |
| Speed Dial (`Listen again` grid on Home) | New upstream feature | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| Home customization & section reorder/hide (`HomeLayout`) | New upstream feature | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| Android Auto rebuilt (4 tabs, search/voice, moods) | Upstream improved | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| Lossless output, USB DAC bit-perfect & FFmpeg decoder | Upstream improved | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| Automix + LoopMix + waveform popup (`MixViewPopup`) | Upstream improved | Integrated & build/unit-verified | Upstream `MixViewPopup` + YZ `CamelotHarmonics.kt` |
| Live lyrics translation (with Chinese `U+E000`/`U+E001` fix) | Upstream improved | Integrated & build/unit-verified | Replaced YZ copy with upstream fix (`TranslationMarkerTest`) |
| Background vocals in LRC & syllable timing fixes | Upstream improved | Integrated & build/unit-verified | Verified by `:shared:jvmTest` |
| Lyrics share card & video export (`LyricsShareVideo`) | New upstream feature | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| Listen Together / Party mode & QR invites | Upstream improved | Integrated & build/unit-verified | Default server `https://yz-music-party.onrender.com`; portal `https://yz-music.vercel.app` |
| YZ Connect (desktop interoperability) | Upstream improved | Integrated (runtime verification unavailable) | Display-branded as `YZ Connect`; upstream wire protocol preserved |
| Google Cast, Wear OS companion & ADB installer | Upstream unchanged/improved | Integrated (runtime verification unavailable) | `wearos` `applicationId` aligned to `com.music.yzmusic` / `com.dev.yzmusic` |
| Scrobbling (Last.fm / ListenBrainz) & Discord RPC | Upstream improved | Integrated (runtime verification unavailable) | Discord hang fix from `v1.11.1` included; Last.fm keys require `local.properties` |
| Add-ons (QuickJS modules) & crash fixes | Upstream improved | Integrated (runtime verification unavailable) | Add-on auth requires `ADDON_AUTH_SERVER` secret (Blocked locally) |
| Offline downloads, DASH/HLS & playlist sync | Upstream improved | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| WebDAV & SMB file shares | Upstream unchanged | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| Widgets, Replay & Listening Stats | Upstream improved | Integrated (runtime verification unavailable) | Compatible `Backup.SCHEMA_VERSION = 1` |
| Google Drive backup | New upstream feature | Integrated (runtime verification unavailable) | Inherited from `v1.11.1` |
| External ONNX model bundling exclusion (`*.onnx`) | Upstream improved | Integrated & build/unit-verified | Keeps base APK lightweight (`ignoreAssetsPattern` in `app/build.gradle.kts`) |
| R8 optimization, resource shrinking & ABI splits | Upstream improved | Integrated & build/unit-verified | Enabled on `release` build type |

## YZ Music Exclusive & Customized Features

| Feature | Classification | Status | Notes |
| :--- | :--- | :--- | :--- |
| YZ Editorial Explore page (`ExploreScreen.kt`, 1,274 lines) | YZ-exclusive feature | Integrated (runtime verification unavailable) | Protected UI screen ported directly from `backup/yz-v1.8.1`; backed by `YtMusicRepository.explore()` merging `FEmusic_explore` + `FEmusic_charts` + `TOP_100_CHARTS_SHELF` + `GENRE_CHARTS_SHELF` |
| Upstream Moods & Genres section data (`moodGenreSections`) | New upstream feature | Integrated (runtime verification unavailable) | Preserved in `MainViewModel.moodGenreSections` alongside YZ Explore |
| Nested mood/genre back-navigation stack (`moodGenreStack`) | YZ-exclusive feature | Integrated & build/unit-verified | Ported from YZ commit `e3814ab9` |
| Camelot Wheel harmonic mapping (`CamelotHarmonics.kt`) | YZ-exclusive feature | Integrated & build/unit-verified | Restored from `backup/yz-v1.8.1` into `shared/commonMain` |
| Liquid glass enabled by default | YZ-exclusive feature | Integrated & build/unit-verified | `AppSettings.liquidGlass = true` and `LocalLiquidGlassEnabled = true` |
| Complete YZ Music branding & icons | YZ-exclusive feature | Integrated & build/unit-verified | `com.music.yzmusic`, `com.dev.yzmusic`, YZ PNG/adaptive launcher icons, `ic_logo.xml`, display strings, `SettingsSheet` colophon with upstream attribution |
| Updater isolation (`4shil/YZ-Music`) | YZ-exclusive feature | Integrated & build/unit-verified | `AppUpdateChecker.RELEASE_REPOS = listOf("4shil/YZ-Music")`, `YZMusic-` / `YZMusicTV-` prefixes, `ACTION_VIEW` fallback, upstream SHA-256 + package guard |
| YZ Party portal (`yz-music.vercel.app` & `yzmusic://party/`) | YZ-exclusive feature | Integrated & build/unit-verified | Supports new YZ portal + legacy `bitchord.kushagrasingh.in` / `bitchord://party/` |
| Production signing keystore | External dependency | Blocked (external dependency) | Not present in local workspace; CI must sign release APKs with existing YZ release key |
| Add-on hardware attestation (`ADDON_AUTH_SERVER`) | External dependency | Blocked (external dependency) | Secret not set in local `local.properties` |
| Last.fm API key/secret | External dependency | Blocked (external dependency) | Secrets not set in local `local.properties` |

## Deferred / Not Ported Separately

- **Unified playback mode pill (`8120a66b` / `a2aad9d2`) & queue/lyrics gesture tweaks (`d5e1466c` / `6e88eb29`)**: Not blindly copied over `v1.11.1`'s heavily refactored `NowPlayingScreen.kt` / `PlayerControls.kt` / `PlayerLyrics.kt` (which contain karaoke vocal sliders, MixViewPopup, lyrics video share, and redesigned controls). Left on `v1.11.1` upstream behavior to avoid regressing upstream player features; can be re-evaluated as a clean targeted patch on top of `v1.11.1` once runtime-tested on a device.
- **Desktop Electron/Compose target (`desktopApp`, `desktopUi`)**: Not part of `kushagrasinghx/BitChord` `v1.11.1` (upstream split PC into `TeamBitChord/BitChord-PC`). Preserved untouched on branch `backup/yz-v1.8.1`.
