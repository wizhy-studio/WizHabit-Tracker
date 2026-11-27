package `in`.wizhy.wizhabit.data.repository

import androidx.room.withTransaction
import `in`.wizhy.wizhabit.core.database.WizHabitDatabase
import `in`.wizhy.wizhabit.core.database.entity.CategoryEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitLogEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitProgressEntryEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitScheduleEntity
import `in`.wizhy.wizhabit.core.database.entity.ReminderEntity
import `in`.wizhy.wizhabit.core.database.entity.StreakShieldEntity
import `in`.wizhy.wizhabit.core.database.entity.UserAchievementEntity
import `in`.wizhy.wizhabit.core.database.entity.WeeklyRewardEntity
import `in`.wizhy.wizhabit.core.database.entity.XPTransactionEntity
import `in`.wizhy.wizhabit.core.notifications.NoOpReminderController
import `in`.wizhy.wizhabit.core.notifications.ReminderController
import `in`.wizhy.wizhabit.domain.calculation.AnalyticsCalculator
import `in`.wizhy.wizhabit.domain.calculation.CalendarHistoryCalculator
import `in`.wizhy.wizhabit.domain.calculation.ScheduleEvaluator
import `in`.wizhy.wizhabit.domain.calculation.StatsDashboardData
import `in`.wizhy.wizhabit.domain.calculation.StreakEngine
import `in`.wizhy.wizhabit.domain.model.Category
import `in`.wizhy.wizhabit.domain.model.DailyGoalType
import `in`.wizhy.wizhabit.domain.model.GamificationConfig
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.HabitDetailData
import `in`.wizhy.wizhabit.domain.model.HabitLog
import `in`.wizhy.wizhabit.domain.model.HabitProgressEntry
import `in`.wizhy.wizhabit.domain.model.HabitReminder
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.domain.model.ScheduleType
import `in`.wizhy.wizhabit.domain.model.TodayDashboardState
import `in`.wizhy.wizhabit.domain.model.TodayHabitItem
import `in`.wizhy.wizhabit.domain.model.TrackingType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import java.util.UUID

object XpConfig {
    const val HABIT_COMPLETION_XP = GamificationConfig.HABIT_COMPLETION_XP
}

class HabitRepository(
    private val database: WizHabitDatabase,
    private val reminderController: ReminderController = NoOpReminderController,
) {
    private val categoryDao = database.categoryDao()
    private val habitDao = database.habitDao()
    private val logDao = database.habitLogDao()
    private val xpDao = database.xpTransactionDao()
    private val scheduleDao = database.scheduleDao()
    private val reminderDao = database.reminderDao()
    private val gamificationDao = database.gamificationDao()

    suspend fun ensureDefaultCategoriesSeeded() {
        if (categoryDao.count() > 0) return
        val defaults = listOf(
            CategoryEntity("cat_health", "Health", "heart", 0xFF3B6E52L, true, 0),
            CategoryEntity("cat_fitness", "Fitness", "fitness", 0xFFC96A4BL, true, 1),
            CategoryEntity("cat_productivity", "Productivity", "work", 0xFF3D6B8EL, true, 2),
            CategoryEntity("cat_learning", "Learning", "book", 0xFF7B5EA7L, true, 3),
            CategoryEntity("cat_growth", "Personal Growth", "idea", 0xFFB58328L, true, 4),
            CategoryEntity("cat_mindfulness", "Mindfulness", "mind", 0xFF2D7D7DL, true, 5),
            CategoryEntity("cat_lifestyle", "Lifestyle", "sleep", 0xFF3B6E52L, true, 6),
            CategoryEntity("cat_finance", "Finance", "savings", 0xFF3D6B8EL, true, 7),
        )
        categoryDao.insertAll(defaults)
    }

    fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeArchivedHabits(): Flow<List<Habit>> =
        habitDao.observeArchivedHabits().map { list -> list.map { it.toDomain() } }

    fun observeTodayDashboard(
        date: LocalDate,
        dailyGoalType: DailyGoalType = DailyGoalType.AT_LEAST_ONE,
    ): Flow<TodayDashboardState> {
        return combine(
            habitDao.observeActiveHabits(),
            habitDao.observeArchivedHabits(),
            categoryDao.observeAll(),
            scheduleDao.observeAll(),
            logDao.observeAllLogs(),
            xpDao.observeXpForDate(date.toString()),
            xpDao.observeTotalXp(),
            gamificationDao.observeShieldEvents(),
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            val activeEntities = values[0] as List<HabitEntity>
            @Suppress("UNCHECKED_CAST")
            val archivedEntities = values[1] as List<HabitEntity>
            @Suppress("UNCHECKED_CAST")
            val categoryEntities = values[2] as List<CategoryEntity>
            @Suppress("UNCHECKED_CAST")
            val scheduleEntities = values[3] as List<HabitScheduleEntity>
            @Suppress("UNCHECKED_CAST")
            val allLogEntities = values[4] as List<HabitLogEntity>
            val todayXp = values[5] as Int
            val totalXp = values[6] as Int
            @Suppress("UNCHECKED_CAST")
            val shieldEvents = values[7] as List<StreakShieldEntity>

            val categoriesById = categoryEntities.associate { it.id to it.toDomain() }
            val schedulesByHabitId = scheduleEntities.associate { it.habitId to it.toDomain() }
            val allLogs = allLogEntities.map { it.toDomain() }
            val todayLogsByHabitId = allLogs.filter { it.date == date }.associateBy { it.habitId }
            val completedDatesByHabit = allLogs
                .filter { it.isCompleted }
                .groupBy { it.habitId }
                .mapValues { (_, logs) -> logs.map { it.date }.toSet() }

            val activeHabits = activeEntities.map { it.toDomain() }
            val allHabitsForStreak = activeHabits + archivedEntities.map { it.toDomain() }
            val protectedDates = shieldEvents
                .filter { it.eventType == "CONSUMED" }
                .map { LocalDate.parse(it.date) }
                .toSet()

            val dailyStreak = StreakEngine.calculateDailyStreak(
                today = date,
                habits = allHabitsForStreak,
                schedulesByHabitId = schedulesByHabitId,
                logs = allLogs,
                goalType = dailyGoalType,
                shieldProtectedDates = protectedDates,
            )

            val dueHabits = activeHabits
                .mapNotNull { habit ->
                    if (habit.isArchived || habit.isPaused) return@mapNotNull null
                    val schedule = schedulesByHabitId[habit.id] ?: defaultScheduleFor(habit)
                    if (!ScheduleEvaluator.isScheduledOn(schedule, date)) return@mapNotNull null
                    val periodProgress = ScheduleEvaluator.evaluatePeriodProgress(
                        schedule = schedule,
                        referenceDate = date,
                        completedDates = completedDatesByHabit[habit.id].orEmpty(),
                    )
                    TodayHabitItem(
                        habit = habit,
                        category = categoriesById[habit.categoryId],
                        log = todayLogsByHabitId[habit.id],
                        schedule = schedule,
                        periodProgress = periodProgress,
                    )
                }

            TodayDashboardState(
                date = date,
                dueHabits = dueHabits,
                totalActiveOrPausedCount = activeHabits.size,
                pausedCount = activeHabits.count { it.isPaused },
                archivedCount = archivedEntities.size,
                todayXp = todayXp,
                totalXp = totalXp,
                currentDailyStreak = dailyStreak.currentStreak,
                bestDailyStreak = dailyStreak.bestStreak,
                isDailyGoalMet = dailyStreak.isTodayQualified,
            )
        }
    }

    fun observeHabitDetail(habitId: String, date: LocalDate): Flow<HabitDetailData?> {
        val dateStr = date.toString()
        return combine(
            habitDao.observeHabitById(habitId),
            categoryDao.observeAll(),
            scheduleDao.observeForHabit(habitId),
            reminderDao.observeForHabit(habitId),
            logDao.observeLogsForHabit(habitId),
            logDao.observeProgressEntries(habitId, dateStr),
        ) { values ->
            val habitEntity = values[0] as HabitEntity? ?: return@combine null
            @Suppress("UNCHECKED_CAST")
            val categories = values[1] as List<CategoryEntity>
            val scheduleEntity = values[2] as HabitScheduleEntity?
            @Suppress("UNCHECKED_CAST")
            val reminderEntities = values[3] as List<ReminderEntity>
            @Suppress("UNCHECKED_CAST")
            val logs = values[4] as List<HabitLogEntity>
            @Suppress("UNCHECKED_CAST")
            val entries = values[5] as List<HabitProgressEntryEntity>

            val habit = habitEntity.toDomain()
            val category = categories.firstOrNull { it.id == habit.categoryId }?.toDomain()
            val schedule = scheduleEntity?.toDomain() ?: defaultScheduleFor(habit)
            val domainLogs = logs.map { it.toDomain() }
            val todayLog = domainLogs.firstOrNull { it.date == date }
            val streakResult = StreakEngine.calculateHabitStreak(
                habit = habit,
                schedule = schedule,
                logs = domainLogs,
                today = date,
            )
            HabitDetailData(
                habit = habit,
                category = category,
                schedule = schedule,
                reminders = reminderEntities.map { it.toDomain() },
                todayLog = todayLog,
                todayEntries = entries.map { it.toDomain() },
                recentLogs = domainLogs.take(14),
                totalCompletions = domainLogs.count { it.isCompleted },
                streakResult = streakResult,
            )
        }
    }

    suspend fun getHabitById(habitId: String): Habit? =
        habitDao.getHabitById(habitId)?.toDomain()

    suspend fun createCustomCategory(
        name: String,
        iconKey: String = "idea",
        colorHex: Long = 0xFF3B6E52L,
    ): Category {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Category name cannot be blank" }
        val existing = categoryDao.getAllOnce().firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
        if (existing != null) return existing.toDomain()

        val sortOrder = categoryDao.count()
        val entity = CategoryEntity(
            id = "cat_${UUID.randomUUID()}",
            name = trimmed,
            iconKey = iconKey,
            colorHex = colorHex,
            isDefault = false,
            sortOrder = sortOrder,
        )
        categoryDao.insert(entity)
        return entity.toDomain()
    }

    suspend fun saveHabit(
        existingHabitId: String?,
        name: String,
        description: String,
        categoryId: String,
        iconKey: String,
        colorHex: Long,
        trackingType: TrackingType,
        targetValue: Double,
        unit: String,
        incrementValue: Double,
        startDate: LocalDate,
        endDate: LocalDate?,
        scheduleType: ScheduleType = ScheduleType.DAILY,
        daysOfWeekMask: Int = HabitSchedule.ALL_DAYS_MASK,
        scheduleTargetCount: Int = 3,
        intervalDays: Int = 2,
    ): String {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Habit name cannot be blank" }
        val safeTarget = if (trackingType == TrackingType.BINARY) 1.0 else targetValue.coerceAtLeast(0.1)
        val safeIncrement = if (trackingType == TrackingType.BINARY) 1.0 else incrementValue.coerceAtLeast(0.1)
        val safeUnit = if (trackingType == TrackingType.BINARY) "" else unit.trim().ifEmpty { "times" }

        return database.withTransaction {
            val existing = existingHabitId?.let { habitDao.getHabitById(it) }
            val habitId = if (existing == null) {
                val id = "hab_${UUID.randomUUID()}"
                val sortOrder = habitDao.getMaxActiveSortOrder() + 1
                habitDao.insert(
                    HabitEntity(
                        id = id,
                        name = cleanName,
                        description = description.trim(),
                        categoryId = categoryId,
                        iconKey = iconKey,
                        colorHex = colorHex,
                        trackingType = trackingType.name,
                        targetValue = safeTarget,
                        unit = safeUnit,
                        incrementValue = safeIncrement,
                        startDate = startDate.toString(),
                        endDate = endDate?.toString(),
                        isArchived = false,
                        isPaused = false,
                        sortOrder = sortOrder,
                        createdAtEpochMs = System.currentTimeMillis(),
                        archivedAtEpochMs = null,
                    ),
                )
                id
            } else {
                habitDao.update(
                    existing.copy(
                        name = cleanName,
                        description = description.trim(),
                        categoryId = categoryId,
                        iconKey = iconKey,
                        colorHex = colorHex,
                        trackingType = trackingType.name,
                        targetValue = safeTarget,
                        unit = safeUnit,
                        incrementValue = safeIncrement,
                        startDate = startDate.toString(),
                        endDate = endDate?.toString(),
                    ),
                )
                existing.id
            }

            val existingSchedule = scheduleDao.getForHabit(habitId)
            scheduleDao.upsert(
                HabitScheduleEntity(
                    id = existingSchedule?.id ?: "sch_${UUID.randomUUID()}",
                    habitId = habitId,
                    scheduleType = scheduleType.name,
                    daysOfWeekMask = if (daysOfWeekMask == 0) HabitSchedule.ALL_DAYS_MASK else daysOfWeekMask,
                    targetCount = scheduleTargetCount.coerceAtLeast(1),
                    intervalDays = intervalDays.coerceAtLeast(1),
                    startDate = startDate.toString(),
                    endDate = endDate?.toString(),
                ),
            )

            habitId
        }
    }

    suspend fun saveReminder(
        habitId: String,
        hour: Int,
        minute: Int,
        daysOfWeekMask: Int,
        message: String,
        existingReminderId: String? = null,
        isEnabled: Boolean = true,
    ): HabitReminder {
        val entity = ReminderEntity(
            id = existingReminderId ?: "rem_${UUID.randomUUID()}",
            habitId = habitId,
            isEnabled = isEnabled,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            daysOfWeekMask = if (daysOfWeekMask == 0) HabitSchedule.ALL_DAYS_MASK else daysOfWeekMask,
            message = message.trim(),
        )
        reminderDao.upsert(entity)
        val domain = entity.toDomain()
        if (domain.isEnabled) {
            reminderController.schedule(domain)
        } else {
            reminderController.cancel(domain.id)
        }
        return domain
    }

    suspend fun toggleReminderEnabled(reminderId: String) {
        val existing = reminderDao.getById(reminderId) ?: return
        val updated = existing.copy(isEnabled = !existing.isEnabled)
        reminderDao.upsert(updated)
        val domain = updated.toDomain()
        if (domain.isEnabled) {
            reminderController.schedule(domain)
        } else {
            reminderController.cancel(domain.id)
        }
    }

    suspend fun deleteReminder(reminderId: String) {
        reminderDao.deleteById(reminderId)
        reminderController.cancel(reminderId)
    }

    suspend fun toggleBinaryCompletion(
        habitId: String,
        date: LocalDate,
        today: LocalDate = LocalDate.now(),
        dailyGoalType: DailyGoalType = DailyGoalType.AT_LEAST_ONE,
    ) {
        if (date.isAfter(today)) return
        database.withTransaction {
            val habit = habitDao.getHabitById(habitId) ?: return@withTransaction
            val dateStr = date.toString()
            val existingLog = logDao.getLog(habitId, dateStr)
            val nowCompleted = !(existingLog?.isCompleted ?: false)
            val refKey = xpReferenceKey(habitId, dateStr)

            logDao.upsertLog(
                HabitLogEntity(
                    id = existingLog?.id ?: "log_${UUID.randomUUID()}",
                    habitId = habitId,
                    date = dateStr,
                    isCompleted = nowCompleted,
                    progressValue = if (nowCompleted) 1.0 else 0.0,
                    targetSnapshot = 1.0,
                    trackingTypeSnapshot = TrackingType.BINARY.name,
                    completedAtEpochMs = if (nowCompleted) System.currentTimeMillis() else null,
                    note = existingLog?.note,
                ),
            )

            if (nowCompleted) {
                xpDao.insertIgnore(
                    XPTransactionEntity(
                        id = "xp_${UUID.randomUUID()}",
                        referenceKey = refKey,
                        sourceType = "HABIT_COMPLETION",
                        amount = XpConfig.HABIT_COMPLETION_XP,
                        date = dateStr,
                        description = "Completed ${habit.name}",
                        createdAtEpochMs = System.currentTimeMillis(),
                    ),
                )
            } else {
                xpDao.deleteByReferenceKey(refKey)
            }
            syncGamificationForDate(date, today, dailyGoalType)
        }
    }

    suspend fun addMeasurableProgress(
        habitId: String,
        date: LocalDate,
        delta: Double,
        today: LocalDate = LocalDate.now(),
        dailyGoalType: DailyGoalType = DailyGoalType.AT_LEAST_ONE,
    ) {
        if (delta <= 0.0 || date.isAfter(today)) return
        database.withTransaction {
            val habit = habitDao.getHabitById(habitId) ?: return@withTransaction
            val dateStr = date.toString()
            val existingLog = logDao.getLog(habitId, dateStr)
            val currentProgress = existingLog?.progressValue ?: 0.0
            val target = habit.targetValue.coerceAtLeast(0.1)

            if (currentProgress >= target) return@withTransaction

            val appliedDelta = (target - currentProgress).coerceAtMost(delta)
            val newProgress = (currentProgress + appliedDelta).coerceIn(0.0, target)
            val nowCompleted = newProgress >= target
            val refKey = xpReferenceKey(habitId, dateStr)

            logDao.insertProgressEntry(
                HabitProgressEntryEntity(
                    id = "ent_${UUID.randomUUID()}",
                    habitId = habitId,
                    date = dateStr,
                    deltaValue = appliedDelta,
                    recordedAtEpochMs = System.currentTimeMillis(),
                ),
            )

            logDao.upsertLog(
                HabitLogEntity(
                    id = existingLog?.id ?: "log_${UUID.randomUUID()}",
                    habitId = habitId,
                    date = dateStr,
                    isCompleted = nowCompleted,
                    progressValue = newProgress,
                    targetSnapshot = target,
                    trackingTypeSnapshot = TrackingType.MEASURABLE.name,
                    completedAtEpochMs = if (nowCompleted) System.currentTimeMillis() else null,
                    note = existingLog?.note,
                ),
            )

            if (nowCompleted) {
                xpDao.insertIgnore(
                    XPTransactionEntity(
                        id = "xp_${UUID.randomUUID()}",
                        referenceKey = refKey,
                        sourceType = "HABIT_COMPLETION",
                        amount = XpConfig.HABIT_COMPLETION_XP,
                        date = dateStr,
                        description = "Reached target for ${habit.name}",
                        createdAtEpochMs = System.currentTimeMillis(),
                    ),
                )
            }
            syncGamificationForDate(date, today, dailyGoalType)
        }
    }

    suspend fun undoLastProgressEntry(
        habitId: String,
        date: LocalDate,
        today: LocalDate = LocalDate.now(),
        dailyGoalType: DailyGoalType = DailyGoalType.AT_LEAST_ONE,
    ) {
        if (date.isAfter(today)) return
        database.withTransaction {
            val habit = habitDao.getHabitById(habitId) ?: return@withTransaction
            val dateStr = date.toString()
            val existingLog = logDao.getLog(habitId, dateStr) ?: return@withTransaction
            val latestEntry = logDao.getLatestProgressEntry(habitId, dateStr) ?: return@withTransaction

            logDao.deleteProgressEntryById(latestEntry.id)
            val newProgress = (existingLog.progressValue - latestEntry.deltaValue).coerceAtLeast(0.0)
            val target = habit.targetValue.coerceAtLeast(0.1)
            val stillCompleted = newProgress >= target

            logDao.upsertLog(
                existingLog.copy(
                    progressValue = newProgress,
                    isCompleted = stillCompleted,
                    completedAtEpochMs = if (stillCompleted) existingLog.completedAtEpochMs else null,
                ),
            )

            if (!stillCompleted) {
                xpDao.deleteByReferenceKey(xpReferenceKey(habitId, dateStr))
            }
            syncGamificationForDate(date, today, dailyGoalType)
        }
    }

    suspend fun archiveHabit(habitId: String) {
        val existing = habitDao.getHabitById(habitId) ?: return
        val reminders = reminderDao.getForHabit(habitId)
        habitDao.update(existing.copy(isArchived = true, archivedAtEpochMs = System.currentTimeMillis()))
        reminderController.cancelAll(reminders.map { it.id })
    }

    suspend fun restoreHabit(habitId: String) {
        val existing = habitDao.getHabitById(habitId) ?: return
        val nextOrder = habitDao.getMaxActiveSortOrder() + 1
        habitDao.update(existing.copy(isArchived = false, archivedAtEpochMs = null, sortOrder = nextOrder))
        if (!existing.isPaused) {
            reminderDao.getForHabit(habitId)
                .filter { it.isEnabled }
                .forEach { reminderController.schedule(it.toDomain()) }
        }
    }

    suspend fun togglePauseHabit(habitId: String) {
        val existing = habitDao.getHabitById(habitId) ?: return
        val nowPaused = !existing.isPaused
        habitDao.update(existing.copy(isPaused = nowPaused))
        val reminders = reminderDao.getForHabit(habitId)
        if (nowPaused) {
            reminderController.cancelAll(reminders.map { it.id })
        } else if (!existing.isArchived) {
            reminders.filter { it.isEnabled }.forEach { reminderController.schedule(it.toDomain()) }
        }
    }

    suspend fun deleteHabit(habitId: String, deleteHistory: Boolean) {
        val reminders = reminderDao.getForHabit(habitId)
        reminderController.cancelAll(reminders.map { it.id })
        database.withTransaction {
            habitDao.deleteById(habitId)
            if (deleteHistory) {
                logDao.deleteLogsForHabit(habitId)
                logDao.deleteAllProgressEntriesForHabit(habitId)
            }
        }
    }

    suspend fun moveHabitOrder(habitId: String, moveUp: Boolean, activeHabits: List<Habit>) {
        val index = activeHabits.indexOfFirst { it.id == habitId }
        if (index < 0) return
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in activeHabits.indices) return

        val reordered = activeHabits.toMutableList()
        val moved = reordered.removeAt(index)
        reordered.add(targetIndex, moved)

        database.withTransaction {
            reordered.forEachIndexed { idx, habit ->
                val entity = habitDao.getHabitById(habit.id)
                if (entity != null && entity.sortOrder != idx) {
                    habitDao.update(entity.copy(sortOrder = idx))
                }
            }
        }
    }

    fun observeCalendarScreenState(
        yearMonth: YearMonth,
        selectedDate: LocalDate,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    ): Flow<CalendarScreenData> {
        val yearStart = LocalDate.of(yearMonth.year, 1, 1)
        val yearEnd = LocalDate.of(yearMonth.year, 12, 31)
        val rangeStart = minOf(yearStart, yearMonth.atDay(1)).toString()
        val rangeEnd = maxOf(yearEnd, yearMonth.atEndOfMonth()).toString()

        return combine(
            habitDao.observeAllHabits(),
            categoryDao.observeAll(),
            scheduleDao.observeAll(),
            logDao.observeLogsInRange(rangeStart, rangeEnd),
            xpDao.observeXpForDate(selectedDate.toString()),
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            val allHabitEntities = values[0] as List<HabitEntity>
            @Suppress("UNCHECKED_CAST")
            val categoryEntities = values[1] as List<CategoryEntity>
            @Suppress("UNCHECKED_CAST")
            val scheduleEntities = values[2] as List<HabitScheduleEntity>
            @Suppress("UNCHECKED_CAST")
            val rangeLogEntities = values[3] as List<HabitLogEntity>
            val selectedDateXp = values[4] as Int

            val habits = allHabitEntities.map { it.toDomain() }
            val categoriesById = categoryEntities.associate { it.id to it.toDomain() }
            val schedulesByHabitId = scheduleEntities.associate { it.habitId to it.toDomain() }
            val rangeLogs = rangeLogEntities.map { it.toDomain() }
            val logsByDate = rangeLogs.groupBy { it.date }

            val monthGrid = CalendarHistoryCalculator.buildMonthGrid(
                yearMonth = yearMonth,
                selectedDate = selectedDate,
                today = today,
                habits = habits,
                schedulesByHabitId = schedulesByHabitId,
                logsByDate = logsByDate,
                firstDayOfWeek = firstDayOfWeek,
            )

            val completedCountByDate = rangeLogs
                .filter { it.isCompleted }
                .groupBy { it.date }
                .mapValues { (_, list) -> list.size }
            val maxObserved = completedCountByDate.values.maxOrNull() ?: 4
            val yearlyHeatmap = CalendarHistoryCalculator.buildYearlyHeatmap(
                year = yearMonth.year,
                today = today,
                completedCountByDate = completedCountByDate,
                maxObservedCount = maxObserved,
            )

            val selectedDayLogs = logsByDate[selectedDate].orEmpty().associateBy { it.habitId }
            val selectedDayItems = habits.mapNotNull { habit ->
                val log = selectedDayLogs[habit.id]
                val schedule = schedulesByHabitId[habit.id] ?: defaultScheduleFor(habit)
                val isScheduled = !habit.isArchived && !habit.isPaused &&
                    ScheduleEvaluator.isScheduledOn(schedule, selectedDate)
                if (!isScheduled && log == null) return@mapNotNull null

                val status = CalendarHistoryCalculator.evaluateStatusForDate(
                    habit = habit,
                    schedule = schedule,
                    date = selectedDate,
                    today = today,
                    isCompleted = log?.isCompleted == true,
                )
                CalendarDayHabitItem(
                    habit = habit,
                    category = categoriesById[habit.categoryId],
                    log = log,
                    status = status,
                )
            }

            CalendarScreenData(
                yearMonth = yearMonth,
                selectedDate = selectedDate,
                today = today,
                isEditable = CalendarHistoryCalculator.isDateEditable(selectedDate, today),
                selectedDateXp = selectedDateXp,
                monthGrid = monthGrid,
                yearlyHeatmap = yearlyHeatmap,
                yearTotalCompletions = completedCountByDate.filterKeys { it.year == yearMonth.year }.values.sum(),
                selectedDayHabits = selectedDayItems,
            )
        }
    }

    fun observeStatsDashboard(
        today: LocalDate,
        dailyGoalType: DailyGoalType = DailyGoalType.AT_LEAST_ONE,
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    ): Flow<StatsDashboardData> {
        return combine(
            habitDao.observeAllHabits(),
            categoryDao.observeAll(),
            scheduleDao.observeAll(),
            logDao.observeAllLogs(),
            xpDao.observeTotalXp(),
            gamificationDao.observeShieldEvents(),
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            val allHabits = (values[0] as List<HabitEntity>).map { it.toDomain() }
            @Suppress("UNCHECKED_CAST")
            val categories = (values[1] as List<CategoryEntity>).map { it.toDomain() }
            @Suppress("UNCHECKED_CAST")
            val schedulesByHabitId = (values[2] as List<HabitScheduleEntity>).associate { it.habitId to it.toDomain() }
            @Suppress("UNCHECKED_CAST")
            val logs = (values[3] as List<HabitLogEntity>).map { it.toDomain() }
            val totalXp = values[4] as Int
            @Suppress("UNCHECKED_CAST")
            val shieldEvents = values[5] as List<StreakShieldEntity>

            val protectedDates = shieldEvents
                .filter { it.eventType == "CONSUMED" }
                .map { LocalDate.parse(it.date) }
                .toSet()

            AnalyticsCalculator.computeStats(
                today = today,
                habits = allHabits,
                categories = categories,
                schedulesByHabitId = schedulesByHabitId,
                logs = logs,
                totalXp = totalXp,
                goalType = dailyGoalType,
                shieldProtectedDates = protectedDates,
                firstDayOfWeek = firstDayOfWeek,
            )
        }
    }

    fun observeProfileData(
        today: LocalDate,
        dailyGoalType: DailyGoalType = DailyGoalType.AT_LEAST_ONE,
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    ): Flow<ProfileScreenData> {
        val weekStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val weekEnd = weekStart.plusDays(6)

        return combine(
            habitDao.observeAllHabits(),
            scheduleDao.observeAll(),
            logDao.observeAllLogs(),
            xpDao.observeTotalXp(),
            xpDao.observeRecentTransactions(25),
            gamificationDao.observeAchievements(),
            gamificationDao.observeShieldEvents(),
            gamificationDao.observeWeeklyRewards(),
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            val allHabits = (values[0] as List<HabitEntity>).map { it.toDomain() }
            @Suppress("UNCHECKED_CAST")
            val schedulesByHabitId = (values[1] as List<HabitScheduleEntity>).associate { it.habitId to it.toDomain() }
            @Suppress("UNCHECKED_CAST")
            val logs = (values[2] as List<HabitLogEntity>).map { it.toDomain() }
            val totalXp = values[3] as Int
            @Suppress("UNCHECKED_CAST")
            val xpEntities = values[4] as List<XPTransactionEntity>
            @Suppress("UNCHECKED_CAST")
            val unlockedEntities = values[5] as List<UserAchievementEntity>
            @Suppress("UNCHECKED_CAST")
            val shieldEntities = values[6] as List<StreakShieldEntity>
            @Suppress("UNCHECKED_CAST")
            val weeklyEntities = values[7] as List<WeeklyRewardEntity>

            val protectedDates = shieldEntities
                .filter { it.eventType == "CONSUMED" }
                .map { LocalDate.parse(it.date) }
                .toSet()

            val dailyStreak = StreakEngine.calculateDailyStreak(
                today = today,
                habits = allHabits,
                schedulesByHabitId = schedulesByHabitId,
                logs = logs,
                goalType = dailyGoalType,
                shieldProtectedDates = protectedDates,
            )

            val earnedShields = shieldEntities.count { it.eventType == "EARNED" }
            val consumedShields = shieldEntities.count { it.eventType == "CONSUMED" }
            val availableShields = (earnedShields - consumedShields)
                .coerceIn(0, GamificationConfig.MAX_STREAK_SHIELDS)

            val unlockedByCode = unlockedEntities.associateBy { it.achievementCode }
            val achievements = GamificationConfig.milestones.map { def ->
                val unlocked = unlockedByCode[def.code]
                AchievementDisplayItem(
                    definition = def,
                    isUnlocked = unlocked != null,
                    unlockedDate = unlocked?.contextDate,
                )
            }

            val weekStartStr = weekStart.toString()
            val unlockedTiersThisWeek = weeklyEntities
                .filter { it.weekStartDate == weekStartStr }
                .map { it.tier }
                .toSet()

            val qualifyingDaysThisWeek = dailyStreak.qualifiedDates.count {
                !it.isBefore(weekStart) && !it.isAfter(weekEnd)
            }

            val weeklyTiers = GamificationConfig.weeklyRewardTiers.entries
                .sortedBy { it.key }
                .map { (tier, xp) ->
                    WeeklyTierDisplay(
                        tierDays = tier,
                        xpReward = xp,
                        isUnlockedThisWeek = tier in unlockedTiersThisWeek,
                    )
                }

            ProfileScreenData(
                totalXp = totalXp,
                levelProgress = GamificationConfig.calculateLevel(totalXp),
                currentDailyStreak = dailyStreak.currentStreak,
                bestDailyStreak = dailyStreak.bestStreak,
                totalCompletedHabits = logs.count { it.isCompleted },
                availableShields = availableShields,
                maxShields = GamificationConfig.MAX_STREAK_SHIELDS,
                shieldHistory = shieldEntities.map {
                    ShieldEventItem(it.id, it.eventType, it.date, it.source)
                },
                qualifyingDaysThisWeek = qualifyingDaysThisWeek,
                weeklyTiers = weeklyTiers,
                achievements = achievements,
                recentXpTransactions = xpEntities.map {
                    XpLedgerItem(it.id, it.sourceType, it.amount, it.date, it.description)
                },
                today = today,
            )
        }
    }

    private suspend fun syncGamificationForDate(
        targetDate: LocalDate,
        today: LocalDate,
        dailyGoalType: DailyGoalType = DailyGoalType.AT_LEAST_ONE,
    ) {
        val allHabits = habitDao.getAllOnce().map { it.toDomain() }
        val schedulesByHabitId = scheduleDao.getAllOnce().associate { it.habitId to it.toDomain() }
        val allLogs = logDao.getAllLogsOnce().map { it.toDomain() }
        val dateStr = targetDate.toString()

        val dayLogs = allLogs.filter { it.date == targetDate }
        val completedCount = dayLogs.count { it.isCompleted }
        val scheduledCount = CalendarHistoryCalculator.countScheduledHabitsOnDate(
            date = targetDate,
            habits = allHabits,
            schedulesByHabitId = schedulesByHabitId,
            loggedHabitIds = dayLogs.map { it.habitId }.toSet(),
        )

        val dailyGoalRef = "DAILY_GOAL:$dateStr"
        if (StreakEngine.isDayGoalMet(completedCount, scheduledCount, dailyGoalType)) {
            xpDao.insertIgnore(
                XPTransactionEntity(
                    id = "xp_${UUID.randomUUID()}",
                    referenceKey = dailyGoalRef,
                    sourceType = "DAILY_GOAL_BONUS",
                    amount = GamificationConfig.DAILY_GOAL_BONUS_XP,
                    date = dateStr,
                    description = "Daily goal bonus",
                    createdAtEpochMs = System.currentTimeMillis(),
                ),
            )
        } else {
            xpDao.deleteByReferenceKey(dailyGoalRef)
        }

        val allHabitsRef = "ALL_HABITS:$dateStr"
        if (scheduledCount > 0 && completedCount >= scheduledCount) {
            xpDao.insertIgnore(
                XPTransactionEntity(
                    id = "xp_${UUID.randomUUID()}",
                    referenceKey = allHabitsRef,
                    sourceType = "ALL_HABITS_BONUS",
                    amount = GamificationConfig.ALL_HABITS_BONUS_XP,
                    date = dateStr,
                    description = "All scheduled habits bonus",
                    createdAtEpochMs = System.currentTimeMillis(),
                ),
            )
        } else {
            xpDao.deleteByReferenceKey(allHabitsRef)
        }

        val shieldEvents = gamificationDao.getAllShieldEventsOnce()
        val earnedShields = shieldEvents.count { it.eventType == "EARNED" }
        val consumedShields = shieldEvents.count { it.eventType == "CONSUMED" }
        var availableShields = (earnedShields - consumedShields).coerceAtLeast(0)
        val protectedDates = shieldEvents
            .filter { it.eventType == "CONSUMED" }
            .map { LocalDate.parse(it.date) }
            .toMutableSet()

        // Auto-apply an available shield if yesterday was a missed eligible day
        if (availableShields > 0) {
            val missedYesterday = StreakEngine.findLatestMissedEligibleDate(
                today = today,
                habits = allHabits,
                schedulesByHabitId = schedulesByHabitId,
                logs = allLogs,
                goalType = dailyGoalType,
                alreadyProtectedDates = protectedDates,
            )
            if (missedYesterday != null) {
                val inserted = gamificationDao.insertShieldEventIgnore(
                    StreakShieldEntity(
                        id = "sh_${UUID.randomUUID()}",
                        eventType = "CONSUMED",
                        date = missedYesterday.toString(),
                        source = "AUTO_SHIELD",
                        createdAtEpochMs = System.currentTimeMillis(),
                    ),
                )
                if (inserted > 0) {
                    protectedDates.add(missedYesterday)
                    availableShields -= 1
                }
            }
        }

        val dailyStreak = StreakEngine.calculateDailyStreak(
            today = today,
            habits = allHabits,
            schedulesByHabitId = schedulesByHabitId,
            logs = allLogs,
            goalType = dailyGoalType,
            shieldProtectedDates = protectedDates,
        )

        // Milestones (awarded at most once)
        GamificationConfig.milestones
            .filter { dailyStreak.bestStreak >= it.days }
            .forEach { milestone ->
                val inserted = gamificationDao.insertAchievementIgnore(
                    UserAchievementEntity(
                        id = "ach_${UUID.randomUUID()}",
                        achievementCode = milestone.code,
                        title = milestone.title,
                        description = milestone.description,
                        xpReward = milestone.xpReward,
                        unlockedAtEpochMs = System.currentTimeMillis(),
                        contextDate = today.toString(),
                    ),
                )
                if (inserted > 0) {
                    xpDao.insertIgnore(
                        XPTransactionEntity(
                            id = "xp_${UUID.randomUUID()}",
                            referenceKey = "MILESTONE:${milestone.code}",
                            sourceType = "MILESTONE",
                            amount = milestone.xpReward,
                            date = today.toString(),
                            description = "Milestone: ${milestone.title}",
                            createdAtEpochMs = System.currentTimeMillis(),
                        ),
                    )
                }
            }

        // Earnable Streak Shield at 7-day milestone (max inventory = 1)
        if (dailyStreak.bestStreak >= GamificationConfig.SHIELD_UNLOCK_STREAK_DAYS &&
            availableShields < GamificationConfig.MAX_STREAK_SHIELDS
        ) {
            gamificationDao.insertShieldEventIgnore(
                StreakShieldEntity(
                    id = "sh_${UUID.randomUUID()}",
                    eventType = "EARNED",
                    date = today.toString(),
                    source = "STREAK_${GamificationConfig.SHIELD_UNLOCK_STREAK_DAYS}",
                    createdAtEpochMs = System.currentTimeMillis(),
                ),
            )
        }

        // Weekly consistency rewards (calendar week Mon..Sun)
        val weekStart = targetDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)
        val qualifyingDaysInWeek = dailyStreak.qualifiedDates.count {
            !it.isBefore(weekStart) && !it.isAfter(weekEnd)
        }
        GamificationConfig.weeklyRewardTiers.forEach { (tier, xpReward) ->
            if (qualifyingDaysInWeek >= tier) {
                val weekStr = weekStart.toString()
                val inserted = gamificationDao.insertWeeklyRewardIgnore(
                    WeeklyRewardEntity(
                        id = "wk_${UUID.randomUUID()}",
                        weekStartDate = weekStr,
                        tier = tier,
                        xpAwarded = xpReward,
                        awardedAtEpochMs = System.currentTimeMillis(),
                    ),
                )
                if (inserted > 0) {
                    xpDao.insertIgnore(
                        XPTransactionEntity(
                            id = "xp_${UUID.randomUUID()}",
                            referenceKey = "WEEKLY:$weekStr:$tier",
                            sourceType = "WEEKLY_REWARD",
                            amount = xpReward,
                            date = today.toString(),
                            description = "Weekly consistency ($tier days)",
                            createdAtEpochMs = System.currentTimeMillis(),
                        ),
                    )
                }
            }
        }
    }

    private fun defaultScheduleFor(habit: Habit) = HabitSchedule(
        id = "default_${habit.id}",
        habitId = habit.id,
        scheduleType = ScheduleType.DAILY,
        daysOfWeekMask = HabitSchedule.ALL_DAYS_MASK,
        startDate = habit.startDate,
        endDate = habit.endDate,
    )

    private fun xpReferenceKey(habitId: String, dateStr: String): String =
        "HABIT_COMPLETE:$habitId:$dateStr"
}

private fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name,
    iconKey = iconKey,
    colorHex = colorHex,
    isDefault = isDefault,
    sortOrder = sortOrder,
)

private fun HabitEntity.toDomain() = Habit(
    id = id,
    name = name,
    description = description,
    categoryId = categoryId,
    iconKey = iconKey,
    colorHex = colorHex,
    trackingType = runCatching { TrackingType.valueOf(trackingType) }.getOrDefault(TrackingType.BINARY),
    targetValue = targetValue,
    unit = unit,
    incrementValue = incrementValue,
    startDate = LocalDate.parse(startDate),
    endDate = endDate?.let { LocalDate.parse(it) },
    isArchived = isArchived,
    isPaused = isPaused,
    sortOrder = sortOrder,
    createdAtEpochMs = createdAtEpochMs,
    archivedAtEpochMs = archivedAtEpochMs,
)

private fun HabitLogEntity.toDomain() = HabitLog(
    id = id,
    habitId = habitId,
    date = LocalDate.parse(date),
    isCompleted = isCompleted,
    progressValue = progressValue,
    targetSnapshot = targetSnapshot,
    trackingTypeSnapshot = runCatching { TrackingType.valueOf(trackingTypeSnapshot) }.getOrDefault(TrackingType.BINARY),
    completedAtEpochMs = completedAtEpochMs,
    note = note,
)

private fun HabitProgressEntryEntity.toDomain() = HabitProgressEntry(
    id = id,
    habitId = habitId,
    date = LocalDate.parse(date),
    deltaValue = deltaValue,
    recordedAtEpochMs = recordedAtEpochMs,
)

private fun HabitScheduleEntity.toDomain() = HabitSchedule(
    id = id,
    habitId = habitId,
    scheduleType = runCatching { ScheduleType.valueOf(scheduleType) }.getOrDefault(ScheduleType.DAILY),
    daysOfWeekMask = daysOfWeekMask,
    targetCount = targetCount,
    intervalDays = intervalDays,
    startDate = LocalDate.parse(startDate),
    endDate = endDate?.let { LocalDate.parse(it) },
)

private fun ReminderEntity.toDomain() = HabitReminder(
    id = id,
    habitId = habitId,
    isEnabled = isEnabled,
    hour = hour,
    minute = minute,
    daysOfWeekMask = daysOfWeekMask,
    message = message,
)
