# WizHabit — Google Play Release Package

## 1. Release Identity & Configuration
- **Application Name:** WizHabit
- **Developer / Brand:** Wizhy Studio
- **Application ID / Namespace:** `in.wizhy.wizhabit`
- **Version Code:** `1` | **Version Name:** `1.0.0`
- **Min SDK:** `26` (Android 8.0) | **Target/Compile SDK:** `36` (Android 16)
- **R8 & Resource Shrinking:** Enabled in `release` buildType (`app/proguard-rules.pro`)
- **Signing:** Signed via local upload keystore (`wizhabit-upload.jks`, git-ignored) for Play App Signing.

## 2. Google Play Store Listing (ASO Copy)
- **App Title (30 chars max):** `WizHabit: Daily Habit Tracker`
- **Category:** Health & Fitness
- **Contact Email:** `support@wizhy.in`
- **Short Description (78/80 chars):**
  `Build lasting routines with binary & measurable habits, streaks, and reminders.`
- **Full Description:**
  > **Small daily actions. Consistent progress. Meaningful rewards.**
  >
  > **WizHabit** by Wizhy Studio is a calm, offline-first habit tracker designed to help you build positive daily routines, hit measurable goals, and stay consistent without clutter, accounts, or ads.
  >
  > **Track Habits Your Way**
  > - **Binary & Measurable Targets:** Check off daily habits or log incremental progress (glasses of water, pages read, steps walked, study minutes).
  > - **Flexible Scheduling:** Every day, selected weekdays, X times per week, X times per month, every N days, or custom start/end date ranges.
  > - **Custom Per-Habit Reminders:** Set local reminders on the days and times that work for you.
  >
  > **Visual Progress & Momentum**
  > - **Today Dashboard:** Track daily progress rings, completion rates, and XP earned today.
  > - **Calendar & Activity Heatmap:** Review monthly history, make safe past-day corrections, and inspect your yearly consistency heatmap.
  > - **Analytics & Breakdowns:** Weekly, monthly, and yearly charts with category and per-habit insights.
  >
  > **Meaningful, Fair Gamification**
  > - **Daily & Habit Streaks:** Neutral rest days never punish your schedule.
  > - **XP, Levels & Milestones:** Earn XP for completions, daily goals, and 3-to-365-day milestones.
  > - **Earnable Streak Shields:** Unlock Streak Shields through consistency—never sold or paywalled.
  >
  > **Private & Offline-First**
  > - No login required. No ads. No tracking SDKs.
  > - Local JSON Backup & Restore via Android Storage Access Framework.

## 3. Policy & Declarations (Verified Against Code)
- **Ads Declaration:** **No**, WizHabit does not contain ads.
- **Data Safety Declaration:**
  - Does your app collect or share any of the required user data types? **No** (all data stays locally on device; `INTERNET` permission is not requested; zero analytics/ad SDKs).
- **Permissions:**
  - `POST_NOTIFICATIONS` (optional local habit reminders)
  - `RECEIVE_BOOT_COMPLETED` (reschedule local reminders after reboot)
- **Target Audience:** General audience (ages 13+ / not specifically directed at children).
- **Content Rating:** Standard utility/productivity/health tracker (no violence, no user-generated public content, no IAP).
- **Privacy Policy URL:** Host `docs/PRIVACY.md` at a public HTTPS URL (e.g., `https://wizhy.in/wizhabit/privacy` or GitHub Pages) before submitting in Play Console.

## 4. Graphics & Store Assets Checklist
- **In-App Adaptive Icon:** Implemented (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`).
- **In-App Monochrome Notification Icon:** Implemented (`ic_stat_wizhabit.xml`).
- **Play Console Upload Assets (Prepare externally before submission):**
  - App Icon: `512 x 512 px` PNG (32-bit, no alpha)
  - Feature Graphic: `1024 x 500 px` PNG/JPG
  - Phone Screenshots: Minimum 2–8 screenshots (`1080 x 1920 px` or `1080 x 2400 px`) in Light & Dark themes (Today, Calendar/Heatmap, Stats, Profile, Habit Detail).

## 5. Testing Tracks & Publication Gate
1. Upload signed `app-release.aab` to **Internal Testing** track first to verify Play App Signing & pre-launch report.
2. If publishing from a **personal Google Play developer account**, complete the **Closed Testing** requirement (**at least 12 continuously opted-in testers for 14 consecutive days**) before applying for Production access.
3. Submit to **Production** only after Privacy Policy URL is live and all Play Console declarations are complete.
