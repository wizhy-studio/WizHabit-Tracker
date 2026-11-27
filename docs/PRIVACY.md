# WizHabit — Privacy & Security Architecture

- **Offline-First:** Core features work 100% offline. No login, no backend, no analytics SDKs, no ad SDKs, no cloud sync.
- **Permissions:** Only `POST_NOTIFICATIONS` (optional, Android 13+) and `RECEIVE_BOOT_COMPLETED` (for rescheduling local reminders). No `INTERNET`, `LOCATION`, `CONTACTS`, `CAMERA`, or `MICROPHONE` permissions.
- **Data Protection:** Stored inside Android's private app sandbox; habit names, notes, and backup payloads are never written to Logcat.
- **Public Privacy Policy:** Will be finalized and hosted publicly in Phase 11, matching exact app behavior.
