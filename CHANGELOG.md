# Changelog

All notable changes to **WizHabit** (`in.wizhy.wizhabit`) are documented in this file.

## [Unreleased]

### Phase 1 — Visual Foundation and Application Shell (2026-11-27)
- Bundled offline variable fonts (`outfit_variable.ttf`, `plus_jakarta_sans_variable.ttf`) in `app/src/main/res/font/`.
- Implemented Bento Momentum semantic design system in `core/designsystem/theme/` (`Color.kt`, `Type.kt`, `Spacing.kt`, `Theme.kt`) with Light, Dark, and System theme modes.
- Built reusable Bento UI components in `core/designsystem/components/`: `BentoCard`, `StatBentoCard`, `EmptyStateCard`, `CompletionSquircle`, `ProgressRing`, `StreakCounterBadge`, `CategoryPill`, `AchievementBadgeChip`, `CalendarDayCell`, `HeatmapCell`, `WeeklyBarChartPreview`, `WizHabitPrimaryButton`, `WizHabitSecondaryButton`, `WizHabitBottomBar`, `WizHabitConfirmationDialog`, and `WizHabitSnackbarHost`.
- Implemented 4-tab navigation shell (`WizHabitAppShell` + `TopLevelDestination`: Today, Calendar, Stats, Profile) with Add Habit FAB bottom-sheet entry point, state preservation (`rememberSaveable`), and back-button handling.
- Added placeholder screens (`TodayPlaceholderScreen`, `CalendarPlaceholderScreen`, `StatsPlaceholderScreen`, `ProfilePlaceholderScreen`) with interactive theme switcher and clearly labeled preview data.
- Added JVM unit tests (`Phase1DesignAndNavigationTest`) and Compose UI test (`WizHabitShellTest`).

### Phase 0 — Project Audit and Setup (2026-11-27)
- Audited local environment (Java 17.0.20.1, `adb`, GitHub CLI authenticated as `wizhy-studio`).
- Installed Android CLI (`1.1.16919734`) and Android SDK Platform 36 (`platforms/android-36`, `build-tools/36.0.0`, `platform-tools`).
- Initialized native Android project (`in.wizhy.wizhabit`, `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`, Kotlin `2.3.20`, AGP `9.0.1`, Compose BOM `2026.03.01`, Navigation 3).
- Initialized Git repository on `main` and linked remote `https://github.com/wizhy-studio/WizHabit-Tracker.git`.
- Updated `.gitignore` to exclude backups, archives, local properties, and signing credentials.
- Created complete initial documentation suite (`README.md`, `CHANGELOG.md`, `KNOWN_ISSUES.md`, `RELEASE_CHECKLIST.md`, and `docs/*`).
