# WizHabit — Build & Signing Guide

## Prerequisites
- **JDK:** 17 (Microsoft OpenJDK 17.0.20.1 or equivalent)
- **Android SDK:** `platforms/android-36`, `build-tools/36.0.0`, `platform-tools`
- **Local SDK Path:** Configured in `local.properties` (git-ignored)

## Common Commands (Windows PowerShell)
```powershell
# Debug APK build
.\gradlew.bat assembleDebug

# Run JVM unit tests
.\gradlew.bat testDebugUnitTest

# Clean build
.\gradlew.bat clean assembleDebug
```

## Release Signing (Phase 11)
- Release keystores (`*.jks`, `*.keystore`) and `keystore.properties` are strictly git-ignored and must never be committed.
