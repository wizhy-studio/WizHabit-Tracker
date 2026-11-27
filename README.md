# WizHabit — Habit Tracker for Android

**Developer / Brand:** Wizhy Studio  
**Package / Application ID:** `in.wizhy.wizhabit`  
**Platform:** Native Android (Kotlin + Jetpack Compose + Material 3)  
**Architecture:** Offline-first MVVM + Repository + Room + DataStore

---

## Overview

**WizHabit** is an offline-first, privacy-respecting Android habit tracker built around the philosophy:

> *Small daily actions. Consistent progress. Meaningful rewards.*

### Key Capabilities (Planned Across Phases 0–11)
- **Flexible Habit Tracking:** Binary (complete/incomplete) and measurable numeric targets (e.g., 8 glasses of water, 30 pages, 8,000 steps) with incremental logging.
- **Flexible Scheduling:** Daily, selected weekdays, X times per week, X times per month, every N days, and custom start/end date ranges.
- **Custom Per-Habit Reminders:** Battery-conscious local notifications with reboot/timezone resilience.
- **Calendar & Activity Heatmap:** Monthly calendar, daily history with safe corrections, and yearly GitHub-style activity heatmap.
- **Streak Engine & Gamification:** Daily momentum streak, individual habit streaks, XP ledger, levels, milestones, weekly consistency rewards, and earnable Streak Shields (zero IAP, zero ads).
- **Analytics & Insights:** Weekly, monthly, and yearly completion trends and category breakdowns.
- **Local Backup & Restore:** Versioned JSON export/import via Android Storage Access Framework (SAF).
- **Themes:** Light, Dark, and System Default with semantic design tokens.

---

## Technology Stack

- **Language:** Kotlin 2.3.20
- **UI:** Jetpack Compose (BOM 2026.03.01) + Material 3
- **Navigation:** AndroidX Navigation 3 (`navigation3-runtime`, `navigation3-ui`)
- **Database:** Room (SQLite) with explicit migrations
- **Preferences:** Jetpack DataStore
- **Background Work:** WorkManager
- **Date/Time:** `java.time` (`LocalDate`, `ZoneId`, `ZonedDateTime`)
- **Build System:** Gradle (AGP 9.0.1, Java 17 toolchain)
- **Min SDK:** 26 (Android 8.0) | **Target/Compile SDK:** 36 (Android 16)

---

## Documentation Index

- [CHANGELOG.md](CHANGELOG.md) — Phase-by-phase change history
- [KNOWN_ISSUES.md](KNOWN_ISSUES.md) — Tracked issues and limitations
- [RELEASE_CHECKLIST.md](RELEASE_CHECKLIST.md) — Google Play production readiness checklist
- [docs/PROJECT_RULES.md](docs/PROJECT_RULES.md) — Development rules, backup policy, and phase workflow
- [docs/PRODUCT_SPEC.md](docs/PRODUCT_SPEC.md) — Confirmed product scope and non-negotiable requirements
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — Package structure, MVVM layers, and module boundaries
- [docs/DATA_MODEL.md](docs/DATA_MODEL.md) — Room database schema, entities, and historical integrity rules
- [docs/DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md) — Bento Momentum visual tokens, typography, and components
- [docs/UX_FLOW.md](docs/UX_FLOW.md) — Navigation graph and core user journeys
- [docs/STREAK_ENGINE.md](docs/STREAK_ENGINE.md) — Streak, XP, milestone, weekly reward, and Streak Shield rules
- [docs/NOTIFICATION_SYSTEM.md](docs/NOTIFICATION_SYSTEM.md) — Reminder scheduling and lifecycle handling
- [docs/BACKUP_RESTORE.md](docs/BACKUP_RESTORE.md) — SAF JSON backup format and safe restore protocol
- [docs/PRIVACY.md](docs/PRIVACY.md) — Offline-first privacy architecture and policy draft
- [docs/QA_REPORT.md](docs/QA_REPORT.md) — Test execution log and QA verification
- [docs/BUILD_GUIDE.md](docs/BUILD_GUIDE.md) — Local build, test, and signing setup
- [docs/GOOGLE_PLAY_RELEASE.md](docs/GOOGLE_PLAY_RELEASE.md) — Store listing, Data Safety, and release process
