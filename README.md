# Chromatica — Native Android Color Studio

Chromatica is a native Kotlin + Jetpack Compose Android color workspace. The current build is an offline-first release; palette creation, image sampling, accessibility previews and exports run locally on the device.

## Available in version 0.2.0

- HEX color input and five harmony modes
- Five curated palette presets, regenerate and lock individual colors
- Local palette library with save, open and delete
- Gradient playground with angle control and live typography preview
- Extract dominant colors from a photo selected through Android's photo picker
- WCAG contrast ratio checks and approximate color-vision simulations
- Export HEX, RGB, HSL, CSS, JSON and SVG
- Share gradient previews as PNG
- Light and dark appearance, remembered locally
- No account or network connection required for these local features

## Cloud milestone status

Supabase authentication, cloud projects, sharing and cross-device sync are not activated in this repository build. They require a Supabase project owned by the app owner and its Project URL plus publishable/anon key. Never put a Supabase service-role key in the Android app or GitHub Actions. Until the project is configured, saved palettes remain on the device.

## Build a signed release APK

The project uses one persistent Android signing keystore. Keep the same keystore for every update or Android will reject the update as having a different signing identity.

GitHub repository secrets:
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS` (value: `chromatica`)
- `ANDROID_KEY_PASSWORD`

The Actions workflow builds `assembleRelease`, verifies the APK signature and certificate fingerprint, then uploads the signed APK as an artifact. Never commit the keystore or passwords to the repository. Keep a secure offline backup.

## Technical configuration

- Application ID: `com.chromatica.studio`
- Kotlin 2.0.21 / Android Gradle Plugin 8.7.3
- Gradle 8.9 / JDK 17
- compileSdk 35 / minSdk 26
- Release signing: persistent Chromatica keystore

## Roadmap

1. Foundation and offline color engine — completed
2. Design studio — implemented in 0.2.0
3. Pro tools — implemented locally in 0.2.0
4. Supabase auth and cloud sync — awaiting owner-created Supabase project credentials
5. Release QA — CI build and signing verification; device-level testing remains recommended
