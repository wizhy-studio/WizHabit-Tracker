# WizHabit — Notification System Specification

*(To be implemented in Phase 3.)*

- **Permission:** Request `POST_NOTIFICATIONS` only at an appropriate, user-explained moment on Android 13+ (API 33+); never block core app usage if denied.
- **Scheduling:** Battery-conscious inexact scheduling (`WorkManager` / `AlarmManager.setAndAllowWhileIdle` without requesting `SCHEDULE_EXACT_ALARM`).
- **Lifecycle:** Handle `BOOT_COMPLETED`, `TIME_SET`, `TIMEZONE_CHANGED`, `MY_PACKAGE_REPLACED`, habit deletion, archiving, and reminder edits without duplicate notifications.
- **Deep Link:** Tapping a notification opens `HabitDetailRoute(habitId)`.
