# Velox Player — Android Video Player

A smooth, hardware-accelerated Android video player built with **Kotlin**, **Jetpack Compose**, and **AndroidX Media3 (ExoPlayer)**, styled with a **Tactile Neo-Brutalist Dark UI**.

## Features
- **Local Media Access**: Scans device videos via `MediaStore` (`READ_MEDIA_VIDEO` on Android 13+, `READ_EXTERNAL_STORAGE` on Android 12 and below).
- **All-Format Smooth Playback**: Powered by Media3 ExoPlayer with hardware decoding, adaptive buffering, and multi-track support (MP4, MKV, WebM, AVI, MOV, HEVC, VP9, AV1, etc.).
- **MX Player / PLAYit-Style Gestures**:
  - **Left Vertical Swipe**: Brightness control with live HUD.
  - **Right Vertical Swipe**: Volume control with live HUD.
  - **Horizontal Swipe**: Fine-grained seek scrubbing with timestamp delta preview.
  - **Double-Tap Left / Right**: Rewind or fast-forward 10 seconds.
  - **Pinch-to-Zoom & Aspect Ratio**: Cycle Fit, Fill, Zoom, 16:9, and 4:3.
- **Pro Player Controls**:
  - Screen Lock / Unlock toggle.
  - Playback Speed (`0.25x` to `3.0x`).
  - Audio Track & Subtitle selector (embedded + external `.srt`/`.vtt`/`.ass` file picker).
  - Picture-in-Picture (PiP) mode & Auto-Resume from last played position (`DataStore`).
  - Folder View, All Videos View, Search, and Sort (Name, Date, Size, Duration).

## Build & Run
1. Open the unzipped `velox-video-player` folder in **Android Studio (Ladybug or newer)**.
2. Let Gradle sync (`compileSdk 35`, `minSdk 26`, `Java 17`).
3. Connect an Android device or start an emulator and click **Run**.

## Push to GitHub
```bash
cd velox-video-player
git init
git add .
git commit -m "Initial commit: Velox Android Video Player"
git branch -M main
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```
