# WizHabit — Navigation & UX Flow Plan

## Top-Level Destinations (Bottom Navigation)
1. **Today** (`TodayRoute`) — Greeting, Streak Hero Card, Daily Progress, Bento Habit List, Daily Reward Summary.
2. **Calendar** (`CalendarRoute`) — Monthly Calendar, Daily History & Corrections, Yearly Activity Heatmap.
3. **Stats** (`StatsRoute`) — Overall Metrics, Weekly/Monthly/Yearly Charts, Category & Habit Breakdowns.
4. **Profile** (`ProfileRoute`) — WizHabit Identity, Level/XP Progress, Earned & Locked Achievements, Streak Shields, Settings shortcut.

## Secondary & Modal Destinations
- **Add / Edit Habit** (`HabitEditorRoute(habitId: String?)`) — Accessible from prominent Add Habit FAB and Habit Detail.
- **Habit Detail** (`HabitDetailRoute(habitId: String)`) — Full habit stats, heatmap, history, reminder config, archive/delete actions.
- **Settings** (`SettingsRoute`) — Theme, Daily Goal, Notifications, Haptics/Sound, Backup/Restore, Privacy Policy, About.
- **Backup & Restore** (`BackupRestoreRoute`) — SAF export, file validation, restore preview & confirmation.

## Navigation Rules
- Single-top navigation on bottom tabs to prevent duplicate back-stack entries.
- State preservation across top-level tabs.
- Deep link support from notification taps directly to `HabitDetailRoute(habitId)`.
