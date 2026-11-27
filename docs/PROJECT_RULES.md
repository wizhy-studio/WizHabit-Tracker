# WizHabit — Project Rules & Development Workflow

## 1. Phased Execution
Development strictly follows Phases 0 through 11 in order.
- Execute only the currently approved phase.
- Stop after completing each phase, run Gradle build and tests, update docs and `CHANGELOG.md`, and wait for `PROCEED`.
- Never skip requirements or introduce unapproved features (no login, no ads, no IAP/subscriptions, no cloud sync).

## 2. Backup & Safety Rules
- Before modifying or overwriting existing production files, create a local backup snapshot using:
  `backup_DD_Month_YYYY_HH-MM_b4_short_reason`
- Never overwrite previous backups.
- Never commit or push `backup_*/`, `Archive/`, `*.bak`, or signing credentials to GitHub.

## 3. Code & Architecture Standards
- Native Android: Kotlin, Jetpack Compose, Material 3, MVVM, Repository pattern, Room, DataStore, `java.time`.
- Business logic (streaks, XP, scheduling, completion percentages) must be isolated from UI and unit-tested.
- No mock functionality or non-functional buttons in production screens.
- Preserve historical habit logs when habit definitions or schedules change.
- Never log personal habit names, notes, or backup contents.
