# YZ Music 2.0 — Test & Verification Report

## Summary

- **Unit test suites**: **259 suites / 2,108 tests** executed
- **Result**: **0 failures, 0 errors, 1 skipped** (`GeniusTest`, requires `LIVE_TESTS=1` network opt-in)
- **Android debug build (`:app:assembleProdDebug`)**: **SUCCEEDED** (all 4 ABI variants: `universal`, `arm64-v8a`, `armeabi-v7a`, `x86_64`)
- **Android release build (`:app:assembleProdRelease`)**: see `PERFORMANCE_REPORT.md` for measured R8-optimized APK sizes (unsigned — production keystore unavailable locally).

## Unit Test Results (Exact XML Report Totals)

| Module / Task | Suites | Tests | Failures | Errors | Skipped |
| :--- | ---: | ---: | ---: | ---: | ---: |
| `:shared:jvmTest` | 42 | 265 | 0 | 0 | 0 |
| `:sharedUi:jvmTest` | 16 | 114 | 0 | 0 | 0 |
| `:app:testProdDebugUnitTest` | 201 | 1,729 | 0 | 0 | 1 |
| **Total** | **259** | **2,108** | **0** | **0** | **1** |

### Migration-Specific Test Fix

- `com.music.bitchord.data.listentogether.JamInviteTest` initially failed on case-insensitive host matching (`HTTPS://BITCHORD.KUSHAGRASINGH.IN/INVITE/ABC123`) because `removePrefix` is case-sensitive in Kotlin. Fixed in `JamInvite.kt` using `text.substring(prefix.length)` after `startsWith(..., ignoreCase = true)`.
- Restored `app/src/test/java/com/music/bitchord/JamInviteLinkTest.kt` from `backup/yz-v1.8.1` to match the YZ Music invite portal (`https://yz-music.vercel.app`) while continuing to validate legacy `bitchord.kushagrasingh.in` links.
- Verified `UpdateAssetSelectionTest` (7/7), `UpdateRepoChoiceTest` (6/6), and `TranslationMarkerTest` pass.

## Static & Integration Verification

- Verified `AppUpdateChecker.RELEASE_REPOS == listOf("4shil/YZ-Music")` (no BitChord APK can be offered as a YZ update).
- Verified `BuildConfig.UPDATE_APK_PREFIX == "YZMusic-"` (phone) and `"YZMusicTV-"` (TV).
- Verified `applicationId`: `com.music.yzmusic` (`prod`), `com.dev.yzmusic` (`dev`), matching `wearos` module for Wearable Data Layer pairing.
- Verified SharedPreferences names and `Backup.SCHEMA_VERSION = 1` match `backup/yz-v1.8.1` identically.
- Verified `ExploreScreen.kt` (1,274 lines) compiles cleanly on Android and JVM with `YtMusicRepository.explore()`, `MainViewModel.explore`, and `MainActivity` wiring.
- Verified `CamelotHarmonics.kt` compiles cleanly in `shared/commonMain`.
- Verified no `BitChord` / `bitchord` display strings remain in `app`, `wearos`, or `sharedUi` `values/strings.xml` (only preserved protocol/attribution identifiers).

## Runtime Verification Limitations (Unverified / Blocked)

No Android device or emulator was connected (`adb devices` returned empty), and no local signing keystore or external API secrets were present. The following therefore remain **unverified at runtime** and should be smoke-tested on a physical Android device (including Android 16) / CI before public release:

- Clean install and in-place upgrade from a signed YZ Music `v1.8.1` APK (requires production release keystore).
- Live UI navigation, visual screenshot comparison of `ExploreScreen` against `v1.8.1`, and theme/liquid-glass rendering.
- Live playback, stream recovery, lossless/USB DAC output, FFmpeg decoding, Automix transitions, and Karaoke ONNX model download/inference.
- Live lyrics synchronization and translation against network endpoints.
- Offline downloads, Android Auto, Listen Together live server connection, YZ Connect LAN handoff, Google Cast, Wear OS companion pairing, widgets, and Google Drive backup.
- Last.fm scrobbling (`LASTFM_API_KEY` / `LASTFM_SECRET` absent locally).
- Add-on hardware attestation (`ADDON_AUTH_SERVER` absent locally).
