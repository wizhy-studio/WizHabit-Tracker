# WizHabit — Google Play Release Checklist

## Phase Gate Progress
- [x] **Phase 0:** Project Audit and Setup
- [x] **Phase 1:** Visual Foundation and Application Shell
- [x] **Phase 2:** Today Dashboard and Habit Management
- [x] **Phase 3:** Flexible Scheduling and Notifications
- [x] **Phase 4:** Calendar and Habit History
- [x] **Phase 5:** Streak Engine, Points and Analytics
- [x] **Phase 6:** Profile, Achievements and Rewards
- [x] **Phase 7:** Settings, Themes and Data Backup
- [x] **Phase 8:** Integration and UI/UX Polish
- [x] **Phase 9:** Accessibility, Performance and Device QA
- [x] **Phase 10:** Data Integrity, Security and Edge-Case QA
- [x] **Phase 11:** Production Readiness and Google Play Preparation

## Production Release Gates (Phase 11)
- [x] `applicationId` verified as `in.wizhy.wizhabit`
- [x] `compileSdk >= 36` and `targetSdk >= 36`
- [x] R8 minification & resource shrinking enabled and built in release (`assembleRelease`, `bundleRelease`)
- [x] Debug logging stripped in release builds (`proguard-rules.pro`)
- [x] Release upload keystore generated & stored securely outside Git (`wizhabit-upload.jks`, `keystore.properties` git-ignored)
- [x] Signed AAB (`app-release.aab`) and Release APK (`app-release.apk`) generated and verified
- [x] Adaptive icon, splash background, and monochrome notification icon implemented
- [ ] External Play Console graphics (512x512 icon, 1024x500 feature graphic, phone screenshots) exported for Play Console upload
- [ ] Public privacy policy URL hosted live from `docs/PRIVACY.md` before Play Console submission
- [x] Data Safety, Content Rating, Ads, and Target Audience declarations drafted in `docs/GOOGLE_PLAY_RELEASE.md`
- [ ] Closed testing track (12 testers / 14 days if personal Play Console account) & Play Console submission
