# YZ Music 2.0 — Upstream Migration Guide

## Baseline & Upstream Provenance

| Field | Value |
| :--- | :--- |
| **Previous YZ Music baseline** | `v1.8.1` (tag `backup-yz-v1.8.1` / branch `backup/yz-v1.8.1`, commit `3109b8efd6d506db8f621e609897ce145919a152`, `versionCode = 29`) |
| **Upstream repository** | `https://github.com/kushagrasinghx/BitChord` (remote `upstream`) |
| **Selected upstream stable release** | **`v1.11.1`** (commit `99f43f42ae37dedf3f5f021b1ede437662198f7b`, `versionCode = 47`) |
| **Post-release `upstream/main` delta** | Tree-identical to `v1.11.1` (only merge commits `c767ced1`, `7fea3d11`; zero code diff) |
| **Target YZ Music release** | **`2.0.0`** (`versionCode = 48`) |
| **Migration branch** | `migration/yz-2.0-bitchord-1.11.1` |

> Note: `TeamBitChord/BitChord-PC` is the desktop PC repository; `kushagrasinghx/BitChord` is the canonical Android upstream repository at execution time.

## Selected Strategy: Strategy B (Upstream Foundation + Minimal YZ Layer)

- **Why not A (rebase/merge)?** `git merge-base backup/yz-v1.8.1 v1.11.1` is empty — YZ Music and BitChord share no common Git commit ancestry (1,778 vs 2,093 unrelated commits). Merging or rebasing would cause massive conflict churn and divergence.
- **Why B?** Starting directly from the verified stable tag `v1.11.1` and transplanting the minimal YZ customization layer preserves 100% of upstream playback, lyrics, karaoke, Android Auto, Connect, Cast, Wear OS, and bug-fix improvements while isolating every YZ modification to a small, auditable set of files.

## YZ Customization Layer (Complete File List)

1. **Identity & Build Configuration**
   - `build.gradle.kts` — `bitchordVersionCode = 48`, `bitchordVersionName = "2.0.0"`.
   - `app/build.gradle.kts` — `applicationId = "com.music.yzmusic"` (`prod`), `"com.dev.yzmusic"` (`dev`), `UPDATE_APK_PREFIX = "YZMusic-"`, `LISTEN_TOGETHER_SERVER = "https://yz-music-party.onrender.com"`.
   - `wearos/build.gradle.kts` — matched `applicationId = "com.music.yzmusic"` / `"com.dev.yzmusic"` (required by Wearable Data Layer pairing).
   - `tv/build.gradle.kts` — `UPDATE_APK_PREFIX = "YZMusicTV-"`, `LISTEN_TOGETHER_SERVER = "https://yz-music-party.onrender.com"`, `app_name = "YZ Music TV"`.
   - `namespace` intentionally kept as `com.music.bitchord` (and `com.music.bitchord.wear`) to avoid renaming 400+ Kotlin package declarations and keep future upstream upgrades trivial.

2. **Branding & Assets**
   - Restored YZ Music launcher icons (`mipmap-anydpi/`, `mipmap-*/ic_launcher*.png`, `drawable/ic_launcher_background.png`, `drawable/ic_launcher_foreground.png`, `drawable/ic_launcher_monochrome.png`), `drawable/ic_logo.xml`, `drawable/ic_notification_logo.xml`, `sharedUi/.../ic_logo.xml`, `wearos/.../ic_logo.xml`.
   - Updated display strings in `app/src/main/res/values/strings.xml`, `wearos/src/main/res/values/strings.xml`, and `sharedUi/src/commonMain/composeResources/values/strings.xml` (`BitChord` → `YZ Music`, `BitChord Connect` → `YZ Connect`) without touching protocol/deep-link/package identifiers.
   - Updated `SettingsSheet.kt` colophon to display YZ Music links alongside legally required attribution to BitChord `v1.11.1` by `kushagrasinghx`.

3. **Updater Isolation**
   - `app/src/main/java/com/music/bitchord/data/AppUpdateChecker.kt`:
     - `RELEASE_REPOS = listOf("4shil/YZ-Music")` (never offers official BitChord APKs).
     - `TV_APK_PREFIX = "YZMusicTV-"`, downloaded filename `yzmusic-${info.version}.apk`.
     - Preserves upstream HTTP Range resume, SHA-256 + size verification, and package-name check.
     - Supports both upstream `_$abi` and YZ `-$abi` / `universal` APK asset names (ABI split preferred, universal fallback).
     - Adds `ACTION_VIEW` fallback for APK installation.

4. **YZ Explore Page (Protected Custom Screen)**
   - `shared/src/commonMain/kotlin/com/music/bitchord/data/model/Models.kt` — added `ShelfType` enum and optional defaulted fields on `ShelfItem` (`params`, `stripeColor`, `customIndex`, `badge`) and `HomeShelf` (`type`, `strapline`).
   - `shared/src/jvmSharedMain/kotlin/com/music/bitchord/data/YtMusicRepository.kt` — added `TOP_100_CHARTS_SHELF`, `GENRE_CHARTS_SHELF`, and `suspend fun explore(): Result<List<HomeShelf>>` merging `FEmusic_explore` + `FEmusic_charts`.
   - `sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/components/Common.kt` — added `HERO_CARD_RATIO` and `heroCardWidth`.
   - `sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/screens/ExploreScreen.kt` — restored full 1,274-line YZ editorial Explore screen.
   - `app/src/main/java/com/music/bitchord/ui/MainViewModel.kt` — serves YZ `explore: StateFlow<UiState<List<HomeShelf>>>`, retains upstream `moodGenreSections` in the background, and adds `moodGenreStack` back-navigation.
   - `app/src/main/java/com/music/bitchord/MainActivity.kt` — wired `ExploreScreen` callbacks and added `MoodGenre` import.

5. **YZ-Exclusive Enhancements & Party Portal**
   - `shared/src/commonMain/kotlin/com/music/bitchord/playback/smart/CamelotHarmonics.kt` — preserved YZ Camelot Wheel harmonic mapping & pitch-shift helper.
   - `app/src/main/java/com/music/bitchord/data/settings/AppSettings.kt` & `LiquidGlass.kt` — preserved `liquidGlass = true` default.
   - `app/src/main/java/com/music/bitchord/data/listentogether/JamInviteLink.kt`, `shared/.../JamInvite.kt`, `app/src/main/AndroidManifest.xml`, `app/src/test/.../JamInviteLinkTest.kt` — supports `https://yz-music.vercel.app`, `https://yz-music.vercel.com`, `yzmusic://party/`, plus legacy `bitchord.kushagrasingh.in` / `bitchord://party/`.
   - **External ONNX models**: `AutomixModels.kt` intentionally retains `https://github.com/kushagrasinghx/BitChord/releases/latest/download/model_` so Karaoke and Automix model downloads remain functional and external to the base APK.

## Existing User Upgrade & Signing Compatibility

- **SharedPreferences / storage compatibility**: All preference file names (`bitchord_settings`, `innertubex_player_config`, `bitchord_widget`, `EncryptedPrefs`, `LocalPlaylistStore`, `BoundedContextPersistence`, `LastPlayed`, `OriginalVersion`, `Downloads`, `SearchHistory`) and schema versions (`Backup.SCHEMA_VERSION = 1`) match `v1.8.1` identically — **no destructive fallback or migration shortcut**.
- **Version code**: `48` > `29` (YZ `v1.8.1`) and > `47` (BitChord `v1.11.1`).
- **Signing status**: Production `keystore.properties` and `.jks` are **not** present in this local environment. Local release APKs are **unsigned** (never signed with a replacement key claiming upgrade compatibility). Sign in CI with the existing YZ Music release keystore before distributing upgrades to existing users.

## Future Upstream Synchronization Procedure

1. Ensure `upstream` remote points to `https://github.com/kushagrasinghx/BitChord.git` (or `TeamBitChord/BitChord` once migrated).
2. `git fetch --no-tags upstream` and check out the new stable release tag onto a new migration branch `migration/yz-X.Y-bitchord-Z.W`.
3. Re-apply the isolated YZ customization commit(s) from this branch (`git cherry-pick` or patch series).
4. Bump `bitchordVersionCode` above both the previous YZ release and the new upstream `versionCode`.
5. Run `./gradlew :shared:jvmTest :sharedUi:jvmTest :app:testProdDebugUnitTest :app:assembleProdDebug :app:assembleProdRelease`.
6. Verify updater isolation (`AppUpdateChecker.RELEASE_REPOS == listOf("4shil/YZ-Music")`) and `ExploreScreen` behavior before tagging.
