# YZ Music 2.0 — Manual Device Smoke-Test Checklist

No Android device or emulator was attached in the build environment. Run this checklist on a physical Android device (ideally including Android 16) before promoting `v2.0.0-rc.1` to stable `v2.0.0`.

## Install / Upgrade Commands

```bash
# Clean install (only if not testing upgrade over v1.8.1)
adb install YZMusic-2.0.0-rc.1-arm64-v8a.apk

# In-place upgrade over signed v1.8.1 (DO NOT uninstall first!)
adb install -r YZMusic-2.0.0-rc.1-arm64-v8a.apk

# Verify installed package & version
adb shell dumpsys package com.music.yzmusic | grep -E "versionCode|versionName"

# Capture launch logs / crashes
adb logcat -c
adb shell am start -n com.music.yzmusic/com.music.bitchord.MainActivity
adb logcat -d | grep -E "FATAL|AndroidRuntime|VerifyError|BitChord|YZMusic" | head -n 80
```

## Smoke-Test Matrix

- [ ] **Cold launch**: Opens cleanly with YZ Music branding, splash/logo, and no crash/VerifyError.
- [ ] **Legacy data preservation (upgrade)**: Playlists, favorites, search history, listening stats, downloads, and settings remain intact after `adb install -r`.
- [ ] **Explore page**: Original YZ editorial layout loads (hero cards, Top 100 & Viral Charts, Genre Charts, trending videos, ranked songs/artists). Upstream Moods & Genres sections appear cleanly below YZ shelves. Pull-to-refresh and nested mood/genre back-navigation work.
- [ ] **Search & playback**: Search returns results; song plays smoothly; background playback + media notification + lock-screen controls work.
- [ ] **Lyrics & translation**: Synchronized lyrics scroll smoothly; background vocals render; live translation works (including non-Latin scripts / Chinese).
- [ ] **Karaoke & Automix ONNX models**: Enabling Automix/Karaoke triggers download from pinned `v1.11.1` URLs, shows progress, survives cancellation/retry, and gracefully falls back to normal playback when models are absent.
- [ ] **Camelot & MixViewPopup**: Tapping the mixing indicator shows Camelot codes computed by `CamelotHarmonics.toCamelot` with matching colors.
- [ ] **Theme & liquid glass**: Liquid glass nav bar defaults ON on Android 12+; light/dark themes switch cleanly.
- [ ] **Listen Together & YZ Connect**: Party portal links (`https://yz-music.vercel.app/invite/<code>`, `yzmusic://party/<code>`) open correctly; `YZ Connect` appears in output settings.
- [ ] **Updater isolation**: App update check queries only `4shil/YZ-Music` and never offers an official BitChord APK.
- [ ] **Hardware-dependent** (separate verification): USB DAC bit-perfect output, Android Auto, Google Cast, Wear OS companion pairing.
