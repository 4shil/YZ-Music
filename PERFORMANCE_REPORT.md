# YZ Music 2.0 — Performance & APK Size Report

## Measured APK Sizes (Exact Local Build Output)

All builds were compiled with `-Pbitchord.bundleWear=false` (Wear OS APK not bundled into phone APK in this local build), `compileSdk = 37`, `targetSdk = 36`, `minSdk = 26`, Kotlin `2.4.21`, AGP `8.10.1`, R8 `8.13.23`.

### `prodRelease` (R8 Minified + Resource Shrunk + ART Baseline Profile, Unsigned)

| Variant / ABI | Bytes | Size (MB) |
| :--- | ---: | ---: |
| `app-prod-arm64-v8a-release-unsigned.apk` | 48,275,827 | **46.04 MB** |
| `app-prod-armeabi-v7a-release-unsigned.apk` | 41,542,725 | **39.62 MB** |
| `app-prod-x86_64-release-unsigned.apk` | 50,756,708 | **48.41 MB** |
| `app-prod-universal-release-unsigned.apk` | 89,064,874 | **84.94 MB** |

### `prodDebug` (Unminified Debug Key Signed)

| Variant / ABI | Bytes | Size (MB) |
| :--- | ---: | ---: |
| `app-prod-arm64-v8a-debug.apk` | 102,700,688 | **97.94 MB** |
| `app-prod-armeabi-v7a-debug.apk` | 95,951,202 | **91.51 MB** |
| `app-prod-x86_64-debug.apk` | 105,181,569 | **100.31 MB** |
| `app-prod-universal-debug.apk` | 143,768,263 | **137.11 MB** |

### `arm64-v8a` Release APK Internal Breakdown (46.04 MiB)

| Category | Compressed | Uncompressed |
| :--- | ---: | ---: |
| `lib/arm64-v8a` (native libs) | **19.86 MiB** (`20,820,600` B) | 19.86 MiB |
| `res` (fonts, icons, drawables) | **12.28 MiB** (`12,877,882` B) | 16.25 MiB |
| `dex` (R8-optimized bytecode) | **9.96 MiB** (`10,440,945` B) | 23.31 MiB |
| `resources.arsc` | **3.30 MiB** (`3,464,520` B) | 3.30 MiB |
| `assets` (ONNX excluded) | **0.23 MiB** (`240,286` B) | 0.54 MiB |
| `other` + `META-INF` | **0.12 MiB** (`123,344` B) | 0.37 MiB |

Top native libraries in `lib/arm64-v8a`:
- `libonnxruntime.so` — **12.97 MiB** (Automix & Karaoke inference)
- `libffmpegJNI.so` — **2.01 MiB** (ALAC / AC-4 / Dolby Atmos / TrueHD / DTS)
- `libconscrypt_jni.so` — **2.01 MiB** (TLS / Wear OS ADB wireless debugging)
- `libquickjs.so` — **0.75 MiB** (JS module add-ons)
- `libbitchord_exclusive.so` — **0.55 MiB**, `libbitchord_analysis.so` — **0.45 MiB**, `libbitchord_loopmix.so` — **0.40 MiB**, `libbitchord_usb.so` — **0.33 MiB**, `libbitchord_dsd.so` — **0.26 MiB**

Top resource files in `res/`: 5 bundled `.otf` typography fonts totaling **7.54 MiB compressed** (10.95 MiB uncompressed), kept to preserve exact UI typography parity.

## Optimization Status

- **R8 optimization & resource shrinking**: Enabled on `release` (`isMinifyEnabled = true`, `isShrinkResources = true`). Cuts `arm64-v8a` size by **53%** (97.94 MB → 46.04 MB) and compiles Compose + Media3 + coroutines into optimized dex.
- **External AI models**: `*.onnx` excluded from base APK assets via `androidResources.ignoreAssetsPattern` in `app/build.gradle.kts`; Automix & Karaoke models download on demand from `https://github.com/kushagrasinghx/BitChord/releases/latest/download/model_`.
- **Packaging exclusions**: Unused BouncyCastle post-quantum tables (`org/bouncycastle/pqc/**`) and duplicate `CertPathReviewerMessages*.properties` / OSGi manifests are excluded.
- **ABI splits**: Enabled for `armeabi-v7a`, `arm64-v8a`, `x86_64`, plus `universal`.
- **Note on ~25 MB reference target**: BitChord `v1.11.1` ships native libraries (`onnxruntime-android 1.28.0`, `quickjs-kt-android 1.0.14`, `libffmpegJNI.so` with ALAC/AC-4/Atmos/TrueHD/DTS decoding, and native DSD/audio DSP). These native libraries account for the difference relative to the older ~25 MB target and are retained intentionally to preserve full upstream feature parity (Karaoke, Automix, Lossless/Atmos, QuickJS add-ons).

## Notes & Warnings Observed During Build

- R8 `8.13.23` emitted Kotlin metadata version warnings against Kotlin `2.4.21` (expected with upstream's pinned R8/AGP pairing; does not fail the build).
- Gradle `8.11.1` emitted a deprecation warning regarding future Kotlin `2.5.0` requiring Gradle `8.14.4+`.
- Runtime metrics (startup latency, frame time/jank, memory, battery) were **not** measured because no Android device or emulator was attached.
