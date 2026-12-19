# Camma Photo Studio

**Camma** is a 100% on-device Android photo editor, pro camera studio, and portrait retouching suite built with Kotlin and Jetpack Compose (Material 3). Every edit, skin analysis, 3D LUT color grade, and optical lens effect runs locally on your phone—no images or facial metrics are ever uploaded to external servers.

**Current Version:** `v1.0.0` (Build `1`)  
**Min SDK:** Android 7.0 (API 24) · **Target / Compile SDK:** Android 16 (API 36)

---

## Features

### Camera Studio & Quick Review
- **Hardware-Accelerated Viewfinder & Dual-Region Autofocus:** Smooth low-latency CameraX `PreviewView` with `ResolutionSelector` luminance analysis, `Camera2Interop` `AF-C` / `AF-S` focus modes, dual-region weighted AF + AE/AWB tap-to-focus, fixed-focus `AE Spot` fallback, haptic focus-lock confirmation, pinch & preset zoom pills scoped per lens, live EV exposure slider, horizon level indicator, and aspect framing (`Full`, `4:3`, `16:9`, `1:1`).
- **Camera Beauty Mode & Upgraded Night Mode:** Skin-aware Beauty Mode (`Off / Subtle / Pro` + `0–100%` slider) for natural skin smoothing, pearlescent glow, tone brightening, and blemish softening; plus a dedicated Night Mode toggle with shadow color-cast neutralization, deep YCbCr chroma denoising, highlight-clipping shoulder protection, dark viewfinder EV balance, and steady-hold HUD feedback.
- **Front & Rear Capture Accuracy & 2-Line Frame Stamps:** Decoupled physical sensor orientation capture, per-lens state isolation, automatic fallback when a lens is unavailable, smooth Quick Review to Darkroom handoff, and adaptive 2-line auto-scaling Shot-On Studio Stamps inside photo frames.

### Creative Film Looks, Borders, Collage Studio & Optical Lens Effects
- **Analog Film Looks & 3D LUTs:** Curated signature presets including **Amber Dusk 160**, **Silver Gelatin 100**, **Harbor Cyan 400**, **Matinee Fade 200**, **Botanical Mist 80**, **Porcelain Bloom 50**, Tungsten 800T, Vivid Chrome 50, Archival 400, and Golden 200 alongside calibrated 3D `.cube` LUTs (`CinePrint 2383`, `Nordic Mist`, `Sunlit Gold`) synced across Camera, Editor, Batch Export, and Collage Studio.
- **Editorial Studio Borders & Collage Grid Studio:** Four new studio borders (`Editorial Matte`, `35mm Filmstrip`, `Warm Sepia`, `Midnight Brass`) with adaptive 2-line Shot-On stamp polarity, plus an on-device **Collage & Grid Studio** (`2–6` photos, 7 layouts, spacing/margin/radius controls, Fit/Fill, unified film looks, tap-to-swap, zero-permission Photo Picker).
- **Optical Film Halation & Anamorphic Streak:** On-device 35mm red-amber Film Halation, horizontal Anamorphic Lens Streak flares, and 1-tap Lens Mood quick chips inside **Adjust → Effects**.

### Portrait Retouching, Privacy & Security
- **Gaussian Mask Skin Smoothing & Sculpt:** Localized skin smoothing with detail preservation, Teeth Whiten, Eye Pop, directional **Sculpt & Warp**, Detail Sharpen, Highlighter Glow, and an interactive **Restore** brush.
- **Background Blur & Motion Blur:** Two-pass optical bokeh and directional Motion Blur with subject focus protection.
- **Smart Enhance, Tone Curves & HSL:** Faster 4K quality engine, intensity-adjustable on-device Smart Enhance scenes, cubic spline RGB Curves with live histogram, 3-way Color Grading wheels, and 8-channel selective HSL.
- **App Lock, EXIF Privacy & HTTPS-Only Updates:** Optional on-device Biometric / salted PBKDF2 Studio PIN App Lock, automatic JPEG APP1 EXIF/GPS metadata scrubbing on export, hardened backup exclusions, and strict HTTPS-only release checks alongside Room Projects, Batch Export, and **English** + **Khmer (`ភាសាខ្មែរ`)** UI.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material Design 3
- **Camera:** AndroidX CameraX (`camera-core`, `camera2`, `lifecycle`, `view`)
- **Storage & Image Processing:** Room Database, DataStore, Native Android `Bitmap` / `ColorMatrix` / custom multi-pass DSP
- **Networking & Updates:** OkHttp + Moshi (`AppUpdateChecker`)
- **Testing:** JUnit 4 & Robolectric

---

## Building Locally

### Prerequisites
- **JDK 21**
- **Android SDK 36** (`platforms;android-36.1`, `build-tools;36.0.0`)
- **Gradle 9.9.1** (via included `./gradlew` wrapper)

### Commands
```bash
# Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build debug APK
./gradlew :app:assembleDebug
```
The generated APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

---

## GitHub Actions APK Releases & In-App Updates

This repository includes an automated release workflow (`.github/workflows/release-apk.yml`) triggered by pushing changes to `version.json` / `app/build.gradle.kts`, pushing a `v*` tag (e.g. `v3.0.0-beta.4`), or manually from **Actions → Release Camma APK → Run workflow**.

### 1. Consistent Signing Key (for In-Place APK Updates)
To allow users to install new APK releases directly over older versions without uninstalling:
1. Encode your keystore (`debug.keystore.base64`) as a single-line base64 string.
2. In your GitHub repo, open **Settings → Secrets and variables → Actions → New repository secret**.
3. Create a secret named **`DEBUG_KEYSTORE_BASE64`** and paste the base64 string.

### 2. Customizing Release Name / Tag
When running **Release Camma APK** manually via **Run workflow**, you can set:
- **`tag`:** Release tag (e.g. `v3.0.0-beta.4`)
- **`apk_name`:** Optional APK asset filename (default `Camma.apk`)
- **`release_title`:** Optional GitHub Release title

### 3. Built-In Release Checker (Play-Compliant)
In the app, open **Settings → Check for Updates** (or tap the **Check for Updates** button on the Home screen). The official release feed (`https://github.com/jobicam/Camma-photo-studio`) checks version availability and opens the release page in your external browser with 1-tap link copy (no in-app APK sideloading).
*(Requires the repository to be Public with at least one published Release.)*
