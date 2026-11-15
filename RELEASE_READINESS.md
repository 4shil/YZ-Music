# YZ Music 2.0 — Release Readiness Decision

## Classification: **Release Candidate (`v2.0.0-rc.1` prerelease)**

Per Section 18 of the release criteria:
- **Stable `v2.0.0`** requires verified critical runtime smoke tests on an actual Android device/emulator and in-place upgrade verification from signed `v1.8.1`.
- Because **no Android device or emulator** is attached in this environment (and `LASTFM_API_KEY`, `LASTFM_SECRET`, `ADDON_AUTH_SERVER` are absent), this release is published as **`v2.0.0-rc.1` (GitHub prerelease)** once GitHub Actions validation, production signing, and artifact verification pass.

## Release Gate Checklist

| Gate | Status | Evidence |
| :--- | :--- | :--- |
| BitChord `v1.11.1` foundation | PASS | Commit `99f43f42ae37dedf3f5f021b1ede437662198f7b` |
| YZ Explore page preserved + upstream mood/genre sections reachable | PASS (compile/wiring) | `ExploreScreen.kt`, `MainViewModel.kt`, `MainActivity.kt` |
| `CamelotHarmonics` integrated into `MixViewPopup` | PASS (unit tested) | `CamelotHarmonicsTest.kt` |
| Pinned ONNX model URLs + exact SHA-256 verification | PASS | `AutomixModels.kt` verified against `v1.11.1` GitHub API |
| Updater isolated to `4shil/YZ-Music` | PASS | `AppUpdateChecker.kt`, `UpdateAssetSelectionTest`, `UpdateRepoChoiceTest` |
| SharedPreferences / backup schema compatibility | PASS | Identical names & `Backup.SCHEMA_VERSION = 1` |
| Unit tests passing | PASS | See `TEST_REPORT.md` |
| Production signing secrets configured | PASS (CI) | `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` present |
| Physical device runtime smoke tests | PENDING | See `MANUAL_SMOKE_TEST.md` |
| In-place upgrade over signed `v1.8.1` | PENDING | Requires owner device + signed CI APK |
| Optional secrets (`LASTFM_*`, `ADDON_AUTH_SERVER`) | BLOCKED (optional) | Not set in repository secrets |

## Promotion Path to Stable `v2.0.0`

1. Install the CI-signed `YZMusic-2.0.0-rc.1-arm64-v8a.apk` over `v1.8.1` using `adb install -r`.
2. Complete [MANUAL_SMOKE_TEST.md](MANUAL_SMOKE_TEST.md).
3. Tag `v2.0.0` on the verified commit (bump `bitchordVersionCode` to `49` if any changes are made) to trigger stable publication via `.github/workflows/release.yml`.
