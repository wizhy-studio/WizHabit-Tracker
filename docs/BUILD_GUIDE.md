# WizHabit — Build & Signing Guide

## Prerequisites
- **JDK:** 17 (`openjdk 17.0.20.1` or equivalent)
- **Android SDK:** `platforms/android-36`, `build-tools/36.0.0`, `platform-tools`
- **Local SDK Path:** Configured in `local.properties` (git-ignored)

## Debug & Test Commands (Windows PowerShell)
```powershell
# Debug APK
.\gradlew.bat assembleDebug

# All JVM unit tests
.\gradlew.bat testDebugUnitTest

# Compile Android instrumented tests
.\gradlew.bat compileDebugAndroidTestKotlin

# Android Lint
.\gradlew.bat lintDebug
```

## Release Signing & Build
Release builds use R8 minification (`isMinifyEnabled = true`), resource shrinking (`isShrinkResources = true`), and `app/proguard-rules.pro`.

1. **Keystore Setup (Local Only — NEVER Commit):**
   - `keystore.properties` in the repository root references your local `.jks` upload keystore:
     ```properties
     storeFile=../wizhabit-upload.jks
     storePassword=<your-store-password>
     keyAlias=wizhabit_upload
     keyPassword=<your-key-password>
     ```
   - Both `*.jks` and `keystore.properties` are excluded by `.gitignore`. Keep a secure offline backup of your upload keystore and passwords.

2. **Build Signed Release APK & AAB:**
   ```powershell
   .\gradlew.bat assembleRelease bundleRelease
   ```
   - Release APK: `app/build/outputs/apk/release/app-release.apk`
   - Signed AAB (for Google Play): `app/build/outputs/bundle/release/app-release.aab`

3. **Verify Signature:**
   ```powershell
   jarsigner -verify -verbose -certs app\build\outputs\bundle\release\app-release.aab
   ```
