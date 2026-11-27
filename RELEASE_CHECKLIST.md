# WizHabit — Google Play Release Checklist

## Phase Gate Progress
- [x] **Phase 0:** Project Audit and Setup
- [x] **Phase 1:** Visual Foundation and Application Shell
- [x] **Phase 2:** Today Dashboard and Habit Management
- [x] **Phase 3:** Flexible Scheduling and Notifications
- [x] **Phase 4:** Calendar and Habit History
- [x] **Phase 5:** Streak Engine, Points and Analytics
- [ ] **Phase 6:** Profile, Achievements and Rewards
- [ ] **Phase 7:** Settings, Themes and Data Backup
- [ ] **Phase 8:** Integration and UI/UX Polish
- [ ] **Phase 9:** Accessibility, Performance and Device QA
- [ ] **Phase 10:** Data Integrity, Security and Edge-Case QA
- [ ] **Phase 11:** Production Readiness and Google Play Preparation

## Production Release Gates (Phase 11)
- [ ] `applicationId` verified as `in.wizhy.wizhabit`
- [ ] `compileSdk >= 36` and `targetSdk >= 36`
- [ ] R8 minification & resource shrinking enabled and tested in release build
- [ ] Debug logging stripped in release builds
- [ ] Release keystore generated & stored securely outside repository
- [ ] Signed AAB (`app-release.aab`) generated and verified
- [ ] App icons, adaptive icon, splash screen, notification icon, screenshots, and feature graphic ready
- [ ] Public privacy policy URL live and matching actual app behavior
- [ ] Data Safety, Content Rating, Ads, and Target Audience declarations completed
- [ ] Closed testing track requirements verified (12 testers / 14 days if personal account)
