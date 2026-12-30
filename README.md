# Smile Analyzer

Offline Android scaffold for analyzing observable smile features. It is not a lie detector and cannot establish whether a person is genuinely happy.

## Planned pipeline

`CameraX -> face landmarks/blendshapes -> normalized features -> temporal smoothing -> SmileAnalyzer -> Compose UI`

## Build requirements

- JDK 17
- Android SDK with platform 35 and build-tools installed
- Gradle wrapper (generate with `gradle wrapper` once Gradle is available)

The current scaffold intentionally has no network, analytics, image upload, or ML model. Add MediaPipe/TFLite only after the camera and feature interfaces are tested.

## Release build

Build an unsigned release APK with:

```bash
./gradlew assembleRelease
```

Output:

```text
app/build/outputs/apk/release/app-release-unsigned.apk
```

For distribution through Google Play, configure a private signing key outside source control and build an Android App Bundle:

```bash
./gradlew bundleRelease
```
