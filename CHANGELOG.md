# Changelog

All notable changes to **WizHabit** (`in.wizhy.wizhabit`) are documented in this file.

## [Unreleased]

### Phase 0 — Project Audit and Setup (2026-11-27)
- Audited local environment (Java 17.0.20.1, `adb`, GitHub CLI authenticated as `wizhy-studio`).
- Installed Android CLI (`1.1.16919734`) and Android SDK Platform 36 (`platforms/android-36`, `build-tools/36.0.0`, `platform-tools`).
- Initialized native Android project (`in.wizhy.wizhabit`, `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`, Kotlin `2.3.20`, AGP `9.0.1`, Compose BOM `2026.03.01`, Navigation 3).
- Initialized Git repository on `main` and linked remote `https://github.com/wizhy-studio/WizHabit-Tracker.git`.
- Updated `.gitignore` to exclude backups, archives, local properties, and signing credentials.
- Created complete initial documentation suite (`README.md`, `CHANGELOG.md`, `KNOWN_ISSUES.md`, `RELEASE_CHECKLIST.md`, and `docs/*`).
