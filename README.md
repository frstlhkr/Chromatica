# Chromatica — Native Android Color Studio

Chromatica is a Kotlin + Jetpack Compose Android app. Milestone 1 is an offline-first color studio foundation.

## Milestone 1 features
- HEX color entry
- Analogous, complementary, triadic, split-complementary and monochromatic palettes
- Automatic black/white text recommendation
- Contrast ratio check
- Live design preview
- Copy individual colors or the complete palette
- Light and dark appearance

## Build a signed release APK

The project uses a persistent Android signing keystore. **Keep the same keystore for every future update** or Android will reject an update as having a different signing identity.

Add these four repository secrets in GitHub:
Settings → Secrets and variables → Actions → New repository secret

| Secret | Value |
|---|---|
| ANDROID_KEYSTORE_BASE64 | Base64 contents of your private .jks keystore |
| ANDROID_KEYSTORE_PASSWORD | Keystore password |
| ANDROID_KEY_ALIAS | chromatica |
| ANDROID_KEY_PASSWORD | Key password |

Then open Actions → Chromatica Signed Release APK → Run workflow.

The workflow builds assembleRelease, verifies the APK signature with Android's apksigner, and uploads app-release.apk as the artifact chromatica-milestone-1-signed-release.

Never commit the keystore or its passwords to the repository. Store a secure backup of the .jks file and its passwords. Do not lose them.

## Technical configuration
- Application ID: com.chromatica.studio
- Kotlin 2.0.21
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- JDK 17
- compileSdk 35 / minSdk 26

## Roadmap
1. Foundation and offline color engine
2. Design studio: gradients, lock/regenerate, presets, typography and templates
3. Pro tools: image color extraction, accessibility simulation and exports
4. Supabase authentication, cloud palettes and sharing
5. QA, optimization and production release
