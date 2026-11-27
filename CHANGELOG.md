# Changelog

All notable changes to **WizHabit** (`in.wizhy.wizhabit`) are documented in this file.

## [Unreleased]

### Phase 11 — Production Readiness and Google Play Preparation (2026-11-28)
- Enabled R8 minification (`isMinifyEnabled = true`), resource shrinking (`isShrinkResources = true`), and `app/proguard-rules.pro` (Room, Kotlinx Serialization, Log stripping) for `release` builds.
- Configured release signing via git-ignored `keystore.properties` and generated local upload keystore `wizhabit-upload.jks`.
- Created original WizHabit adaptive icon (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`), splash background (`colors.xml`, `themes.xml`), and monochrome notification icon (`ic_stat_wizhabit.xml`).
- Finalized `docs/PRIVACY.md`, `docs/BUILD_GUIDE.md`, and `docs/GOOGLE_PLAY_RELEASE.md` (ASO listing copy, Data Safety, Content Rating, Target Audience, Ads declaration, and closed-testing track guidance).
- Built and verified signed `app-release.apk` and signed `app-release.aab` (`testDebugUnitTest`, `lintVitalRelease`, `minifyReleaseWithR8`, `assembleRelease`, `bundleRelease`).

### Phase 10 — Data Integrity, Security and Edge-Case QA (2026-11-28)
- Hardened `AndroidManifest.xml` by setting `android:allowBackup="false"` so personal habit data is never auto-backed up to cloud (offline-first V1).
- Added Room `MigrationTestHelper` (`WizHabitMigrationTest`) verifying `1 -> 3` upgrades preserve existing data, and configured `androidTest` schema assets in `app/build.gradle.kts`.
- Added `Phase10EdgeCaseTest` covering empty datasets, leap-year/year-boundary streaks (`2024-02-28..2024-03-01`), `DailyGoalType` thresholds, and DST spring-forward reminder scheduling.

### Phase 9 — Accessibility, Performance and Device QA (2026-11-28)
- Executed `.\gradlew.bat lintDebug` (0 errors; reviewed warnings & hints).
- Increased touch targets to 48dp minimum on `CalendarDayCell` (`42dp x 48dp`) and undo `IconButton`s in `TodayScreen` and `CalendarScreen`.
- Resolved `AutoboxingStateCreation` (`mutableIntStateOf`) in `HabitEditorSheet` and `HabitDetailScreen`, and `DefaultLocale` in `HabitModels.formatQuantity`.
- Audited database indexes, LazyColumn keys, Light/Dark contrast tokens, and WorkManager battery-conscious scheduling.

### Phase 8 — Integration and UI/UX Polish (2026-11-28)
- Wired live `UserPreferences` (`dailyGoalType`, `firstDayOfWeek`, `use24HourFormat`, `hapticFeedbackEnabled`, `remindersEnabled`, `defaultReminderHour`/`Minute`) end-to-end across `TodayViewModel`, `CalendarViewModel`, `StatsViewModel`, `ProfileViewModel`, `HabitRepository`, and `ReminderWorker`.
- Updated `CalendarScreen` weekday headers to dynamically reflect Monday vs Sunday first day of week.
- Added haptic feedback on binary/measurable completions in `TodayScreen` gated by `hapticFeedbackEnabled`.
- Updated `HabitDetailScreen` to respect `use24HourFormat` and default reminder time preferences.
- Added `WizHabitSnackbarHost` directly to `SettingsScreen`'s `Scaffold` for immediate export/restore feedback.

### Phase 7 — Settings, Themes and Data Backup (2026-11-28)
- Added Jetpack DataStore `1.3.0` (`UserPreferencesRepository`) persisting theme mode (`System`/`Light`/`Dark`), 12h/24h time format, first day of week (`Monday`/`Sunday`), daily goal type, reminder toggle & default time, haptic feedback, and sound preferences.
- Added `kotlinx-serialization-json` `1.11.0` and `BackupManager` / `BackupDao` implementing Storage Access Framework (SAF) local JSON export and restore with SHA-256 checksum validation, version checks, restore preview summary, explicit destructive confirmation, and `database.withTransaction` rollback safety.
- Built `SettingsScreen` with Appearance, Calendar & Time, Daily Momentum Goal, Reminders & Feedback, Local Backup & Restore, Privacy Policy dialog, and About WizHabit (`BuildConfig.VERSION_NAME`, `support@wizhy.in`).
- Wired `UserPreferencesRepository` and `BackupManager` into `WizHabitAppContainer`, `MainActivity`, and `WizHabitAppShell`.
- Cleaned up unused imports in `ProfileScreen.kt` and added `BackupManagerTest`.

### Phase 6 — Profile, Achievements and Rewards (2026-11-28)
- Added `observeRecentTransactions` in `XpTransactionDao` and `observeProfileData` in `HabitRepository` (`ProfileModels.kt`).
- Built `ProfileViewModel` and live `ProfileScreen` (WizHabit offline-first identity, Level & XP progression bar, Daily Streak & Total Check-ins, Streak Shield inventory & history, Weekly Consistency Reward tiers, Earned & Locked Achievements with requirements, Appearance switcher, and Recent XP Ledger).
- Added animated `Daily Goal Complete!` celebration banner in `TodayScreen`.
- Removed `ProfilePlaceholderScreen` and wired `ProfileScreen` into `WizHabitAppShell`.
- Added milestone & weekly reward idempotency tests in `HabitRepositoryTest`.

### Phase 5 — Streak Engine, Points and Analytics (2026-11-28)
- Implemented centralized `GamificationConfig`, `LevelProgress`, and pure-Kotlin `StreakEngine` (configurable `DailyGoalType`, neutral rest days, individual habit streaks including weekly/monthly period streaks, and earnable Streak Shield logic).
- Upgraded `WizHabitDatabase` to v3 with `MIGRATION_2_3` (`user_achievements`, `streak_shields`, `weekly_rewards` + unique indexes to prevent duplicate awards; schema `3.json` exported).
- Wired transactional gamification sync into `HabitRepository` (daily goal bonus +20 XP, all habits bonus +10 XP, milestone achievements, weekly consistency rewards, and Streak Shield earning/consumption).
- Implemented `AnalyticsCalculator`, `StatsViewModel`, and live `StatsScreen` (Weekly/Monthly/Yearly consistency charts, overall completion rate, daily streak, total XP/level, most/least consistent habits, category breakdown, and per-habit analytics).
- Wired live daily streaks into `TodayScreen` hero card and per-habit streaks/completion rates into `HabitDetailScreen`.
- Added `StreakEngineTest` JVM unit tests and updated `HabitRepositoryTest` & `WizHabitShellTest`.

### Phase 4 — Calendar and Habit History (2026-11-28)
- Implemented `CalendarHistoryCalculator` for month grids (including leap-year Feb 29 and year boundaries), yearly 52/53-week activity heatmap intensity levels, and future-date editability checks.
- Added `observeAllHabits` in `HabitDao` and `observeCalendarScreenState` in `HabitRepository`, plus repository-level guards blocking completion edits on future dates.
- Built `CalendarViewModel` and live `CalendarScreen` with month/year navigation, Today quick jump, completion indicators, horizontally scrollable yearly heatmap, and selected-day history with safe past/today completion corrections and future-date lock.
- Added `CalendarHistoryCalculatorTest` (JVM) and historical correction / future-date block tests in `HabitRepositoryTest`.

### Phase 3 — Flexible Scheduling and Notifications (2026-11-27)
- Implemented pure-Kotlin `ScheduleEvaluator` (`DAILY`, `WEEKDAYS`, `TIMES_PER_WEEK`, `TIMES_PER_MONTH`, `EVERY_N_DAYS`, `CUSTOM`), `DayStatus` (`COMPLETED`, `SCHEDULED`, `MISSED`, `REST_DAY`, `FUTURE`), period progress calculation, and timezone-aware `nextReminderTrigger`.
- Upgraded `WizHabitDatabase` from v1 to v2 with explicit `MIGRATION_1_2` (`habit_schedules` and `reminders` tables + exported schema `2.json`).
- Added WorkManager (`2.12.0`) battery-conscious reminder scheduling (`ReminderScheduler`, `ReminderWorker`, `ReminderNotificationHelper`) without requesting `SCHEDULE_EXACT_ALARM`.
- Added `ReminderLifecycleReceiver` for `BOOT_COMPLETED`, `TIME_SET`, `TIMEZONE_CHANGED`, `MY_PACKAGE_REPLACED`, and `DATE_CHANGED`.
- Added `POST_NOTIFICATIONS` permission rationale flow and per-habit reminder management in `HabitDetailScreen`, schedule configuration in `HabitEditorSheet`, period progress display in `TodayScreen`, and notification deep-linking to `HabitDetailScreen` in `MainActivity`/`WizHabitAppShell`.
- Fixed 2 Compose AutoMirrored icon deprecation warnings (`DirectionsRun`, `Undo`).
- Added JVM unit tests (`ScheduleEvaluatorTest`) and instrumented repository reminder tests (`HabitRepositoryTest`).

### Phase 2 — Today Dashboard and Habit Management (2026-11-27)
- Added KSP (`2.3.14`) and Room (`2.8.5`) with schema export enabled (`app/schemas/`).
- Implemented `WizHabitDatabase` v1 with `CategoryEntity`, `HabitEntity`, `HabitLogEntity` (unique `(habitId, date)` index, preserved on habit deletion unless explicitly purged), `HabitProgressEntryEntity`, and `XPTransactionEntity` (unique `referenceKey` index preventing duplicate XP).
- Implemented `HabitRepository` with transactional binary completion, incremental measurable progress + undo, duplicate XP prevention, default category seeding (8 categories + custom category creation), habit CRUD, pause/resume, archive/restore, and reordering.
- Built `TodayViewModel` and live `TodayScreen` (greeting, momentum hero card, progress ring, binary & measurable habit cards, reorder mode, archived habits sheet, empty states for 0 habits and rest days).
- Built `HabitEditorSheet` (create/edit binary & measurable habits, custom categories, icon & color pickers, active date window) and `HabitDetailScreen` (stats, today's progress controls, recent logs, pause/archive/delete with history preservation option).
- Added JVM unit tests (`Phase2HabitModelTest`) and Room-backed instrumented tests (`HabitRepositoryTest`, updated `WizHabitShellTest`).
- Added `.kotlin/` to `.gitignore` and removed tracked `.kotlin/` logs from git index.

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
