# WizHabit — Technical Architecture

## Architectural Pattern
**MVVM + Clean Unidirectional Data Flow (UDF) + Repository Pattern**
- **UI Layer (Jetpack Compose + Material 3):** Stateless/state-hoisted screens observing `StateFlow` via `collectAsStateWithLifecycle()`.
- **ViewModel Layer:** Holds `UiState` `StateFlow`, dispatches user intents to use cases/repositories, manages coroutine scopes.
- **Domain Layer:** Pure Kotlin business logic (`streak`, `xp`, `schedule`, `analytics`) with `java.time.LocalDate` and zero Android framework dependencies for 100% JVM unit testability.
- **Data Layer:** Room Database (`WizHabitDatabase`), DAOs, DataStore (`UserPreferencesDataStore`), and Repositories as single source of truth.

## Package Structure (`in.wizhy.wizhabit`)
```text
in.wizhy.wizhabit/
├── core/
│   ├── common/          # Result wrappers, DateProvider, Dispatchers
│   ├── database/        # WizHabitDatabase, Entities, DAOs, TypeConverters, Migrations
│   ├── datastore/       # Preferences DataStore & theme/goal/settings models
│   ├── designsystem/    # Color tokens, Typography, Shapes, Spacing, Reusable Bento components
│   ├── notifications/   # NotificationChannels, WorkManager/Alarm scheduling, BootReceiver
│   └── navigation/      # Navigation 3 routes, Top-level destinations, Deep links
├── domain/
│   ├── model/           # Domain models (Habit, Schedule, Log, StreakSummary, XpLedger)
│   ├── calculation/     # ScheduleEvaluator, StreakEngine, XpCalculator, AnalyticsCalculator
│   └── usecase/         # CompleteHabitUseCase, LogProgressUseCase, BackupUseCase, RestoreUseCase
├── data/
│   ├── repository/      # HabitRepository, LogRepository, GamificationRepository, BackupRepository
│   └── mapper/          # Entity <-> Domain mappers
└── feature/
    ├── today/           # Today Dashboard & Quick Completion
    ├── habits/          # Create/Edit Habit, Habit Detail
    ├── calendar/        # Monthly Calendar, Daily History, Yearly Heatmap
    ├── statistics/      # Overall, Time-based, Habit & Category Analytics
    ├── profile/         # Profile, Levels, Achievements, Streak Shields
    ├── settings/        # Appearance, Daily Goal, Notifications, About, Privacy
    └── backup/          # SAF Export/Import & Restore Preview
```

## Dependency Injection
Lightweight manual/constructor AppContainer (`WizHabitAppContainer` attached to `Application` subclass) to avoid unnecessary Hilt/KSP complexity while keeping all dependencies cleanly testable and swappable.
