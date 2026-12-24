# YZ Music 2.0 — CI/CD Pipeline Documentation

## Workflows

1. **`.github/workflows/android.yml`** (Validation — no signing secrets)
   - Triggers: `push` to `main` / `migration/**`, `pull_request` to `main`, `workflow_dispatch`.
   - Permissions: `contents: read`.
   - Runs `:shared:jvmTest :sharedUi:jvmTest :app:testProdDebugUnitTest -Pbitchord.bundleWear=false`.
   - Uploads test reports as artifact `test-reports`.

2. **`.github/workflows/release.yml`** (Automated Signed Production Release)
   - Triggers: tag push `v*`, or manual `workflow_dispatch` (`tag`, `prerelease`).
   - Permissions: `contents: write`.
   - **Stage A — Validation**: runs unit tests (`:shared:jvmTest :sharedUi:jvmTest :app:testProdDebugUnitTest`) and uploads test reports.
   - **Stage B & C — Production Build & Signing**: decodes existing repository secrets into `yzmusic-release.jks` and `keystore.properties`, writes optional `local.properties` secrets if present, and executes `./gradlew :app:assembleProdRelease` (with **Wear OS bundled**).
   - **Stage D — Artifact Verification**: renames signed APKs to `YZMusic-<version>-<abi>.apk` (`arm64-v8a`, `armeabi-v7a`, `x86_64`, `universal`) plus `YZMusicWear-<version>.apk` if built, runs `apksigner verify --verbose --print-certs`, verifies `package: name='com.music.yzmusic'` via `aapt2 dump badging`, generates `SHA256SUMS.txt` **after** signing, deletes signing material in an `always()` step, and uploads verified artifacts.
   - **Stage E — Publication**: downloads verified artifacts, runs `sha256sum -c SHA256SUMS.txt`, and publishes the GitHub release via `softprops/action-gh-release@v2` (tags containing `-` such as `v2.0.0-rc.1` are automatically marked as prereleases).

## Required GitHub Repository Secrets (Names Only)

Verified present on `4shil/YZ-Music`:
- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

Optional secrets (gracefully skipped if absent):
- `LASTFM_API_KEY`, `LASTFM_SECRET`
- `ADDON_AUTH_SERVER`
- `LISTEN_TOGETHER_SERVER` (defaults to `https://yz-music-party.onrender.com`)

## Security Controls

- Untrusted pull requests run only `android.yml` (`contents: read`, zero access to signing secrets).
- Signing files are removed immediately after the build via `if: always()`.
- Checksums (`SHA256SUMS.txt`) are computed strictly on final signed artifacts and re-verified before publishing.
