# WizHabit — Initial Database Design (Room)

## Design Principles
1. **Stable Primary Keys:** `UUID` strings or `Long` auto-generated IDs with explicit foreign keys and indexes.
2. **Historical Integrity:** `HabitLogEntity` and `HabitProgressEntryEntity` store snapshot metadata (`targetSnapshot`, `trackingTypeSnapshot`) or date-keyed records (`LocalDate` ISO-8601 `yyyy-MM-dd` string) so editing a habit's target or schedule never rewrites past history.
3. **No Duplicate Completions:** Unique composite index on `(habitId, date)` for daily completion records.
4. **Auditable Gamification:** `XPTransactionEntity` acts as an append-only/reversible ledger keyed by `referenceKey` (e.g., `HABIT_COMPLETE:<habitId>:<date>`) to prevent duplicate XP awards.
5. **Safe Migrations:** `fallbackToDestructiveMigration()` is strictly forbidden in production; every schema bump after v1 requires an explicit `Migration`.

## Planned Entities
1. `CategoryEntity` (`id`, `name`, `iconKey`, `colorHex`, `isDefault`, `sortOrder`)
2. `HabitEntity` (`id`, `name`, `description`, `categoryId`, `iconKey`, `colorHex`, `trackingType`, `targetValue`, `unit`, `incrementValue`, `isArchived`, `isPaused`, `sortOrder`, `createdAtEpochMs`, `archivedAtEpochMs`)
3. `HabitScheduleEntity` (`id`, `habitId`, `scheduleType`, `daysOfWeekMask`, `targetCount`, `intervalDays`, `startDate`, `endDate`, `effectiveFromDate`)
4. `HabitLogEntity` (`id`, `habitId`, `date`, `isCompleted`, `progressValue`, `targetSnapshot`, `completedAtEpochMs`, `note`)
5. `HabitProgressEntryEntity` (`id`, `habitId`, `date`, `deltaValue`, `recordedAtEpochMs`)
6. `ReminderEntity` (`id`, `habitId`, `isEnabled`, `hour`, `minute`, `daysOfWeekMask`, `message`)
7. `XPTransactionEntity` (`id`, `referenceKey` [UNIQUE], `sourceType`, `amount`, `date`, `description`, `createdAtEpochMs`)
8. `AchievementEntity` (`id`, `code` [UNIQUE], `title`, `description`, `category`, `threshold`, `xpReward`, `iconKey`)
9. `UserAchievementEntity` (`id`, `achievementCode` [UNIQUE], `unlockedAtEpochMs`, `contextDate`)
10. `StreakShieldEntity` (`id`, `eventType` [EARNED/CONSUMED], `date`, `source`, `createdAtEpochMs`)
11. `WeeklyRewardEntity` (`id`, `weekStartDate`, `tier` [3/5/7], `xpAwarded`, `awardedAtEpochMs`, UNIQUE(`weekStartDate`, `tier`))

## Timezone & Date Policy
- All user-facing habit dates use `java.time.LocalDate` in the device's current `ZoneId.systemDefault()`.
- Dates are persisted as ISO-8601 strings (`YYYY-MM-DD`) for unambiguous indexing and sorting.
- No manual UTC offsets are ever hardcoded.
