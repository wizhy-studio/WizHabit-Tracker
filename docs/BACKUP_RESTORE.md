# WizHabit — Local Backup & Restore Specification

*(To be implemented in Phase 7.)*

- **Mechanism:** Android Storage Access Framework (`ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`), 100% local, zero cloud.
- **Format:** Versioned JSON containing `backupFormatVersion`, `createdAtIso`, `appVersionName`, `checksum` / validation metadata, and all entities + DataStore preferences.
- **Restore Safety:** Validate schema & version, display restore summary preview, require explicit user confirmation, and execute inside a single Room `withTransaction` block so failures leave existing data untouched.
