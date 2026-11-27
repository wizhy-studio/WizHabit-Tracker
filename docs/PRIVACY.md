# WizHabit Privacy Policy

**Effective Date:** November 28, 2026  
**Developer:** Wizhy Studio (`support@wizhy.in`)  
**Application:** WizHabit (`in.wizhy.wizhabit`)

## 1. Overview
WizHabit is designed from the ground up as an **offline-first, privacy-respecting** habit tracker. We do not require an account, login, or internet connection.

## 2. Data Storage
- All habit definitions, schedules, completion logs, measurable progress entries, XP transactions, achievements, Streak Shields, and user preferences are stored **exclusively on your device** in Android's private application sandbox (Room SQLite database and Jetpack DataStore).
- `android:allowBackup="false"` is enabled so your personal habit data is not automatically uploaded to cloud backup providers.

## 3. Data Collection and Sharing
- **Data Collected by Wizhy Studio:** None. WizHabit does not collect, transmit, sell, or share any personal or usage data.
- **Third-Party SDKs:** WizHabit includes **zero** analytics SDKs, **zero** advertising SDKs, and **zero** tracking SDKs.
- **Network Access:** WizHabit does not request the `INTERNET` permission.

## 4. Permissions
- `POST_NOTIFICATIONS` *(Optional, Android 13+)*: Requested only when you choose to configure local habit reminders. You may deny or revoke this permission at any time without affecting core habit tracking.
- `RECEIVE_BOOT_COMPLETED`: Used solely to reschedule your local habit reminders after a device reboot.

## 5. Local Backup and Restore
- You can export your data as a versioned JSON file using Android's Storage Access Framework (SAF) to a local folder or storage provider of your choice. Wizhy Studio never has access to your exported files.

## 6. Data Deletion
- You can delete individual habits (with an option to preserve or purge associated logs) inside the app, or delete all local data by uninstalling WizHabit or clearing app storage in Android Settings.

## 7. Contact
If you have questions about this Privacy Policy, contact **Wizhy Studio** at `support@wizhy.in`.
