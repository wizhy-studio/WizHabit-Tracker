package `in`.wizhy.wizhabit.data.repository

import androidx.room.withTransaction
import `in`.wizhy.wizhabit.core.database.WizHabitDatabase
import `in`.wizhy.wizhabit.core.database.entity.CategoryEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitLogEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitProgressEntryEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitScheduleEntity
import `in`.wizhy.wizhabit.core.database.entity.ReminderEntity
import `in`.wizhy.wizhabit.core.database.entity.XPTransactionEntity
import `in`.wizhy.wizhabit.core.notifications.NoOpReminderController
import `in`.wizhy.wizhabit.core.notifications.ReminderController
import `in`.wizhy.wizhabit.domain.calculation.CalendarHistoryCalculator
import `in`.wizhy.wizhabit.domain.calculation.CalendarMonthCell
import `in`.wizhy.wizhabit.domain.calculation.HeatmapDayCell
import `in`.wizhy.wizhabit.domain.calculation.ScheduleEvaluator
import `in`.wizhy.wizhabit.domain.model.Category
import `in`.wizhy.wizhabit.domain.model.DayStatus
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
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

object XpConfig {
    const val HABIT_COMPLETION_XP = 10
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

    fun observeTodayDashboard(date: LocalDate): Flow<TodayDashboardState> {
        val monthStart = YearMonth.from(date).atDay(1).minusDays(7)
        return combine(
            habitDao.observeActiveHabits(),
            habitDao.observeArchivedHabits(),
            categoryDao.observeAll(),
            scheduleDao.observeAll(),
            logDao.observeLogsInRange(monthStart.toString(), date.toString()),
            xpDao.observeXpForDate(date.toString()),
            xpDao.observeTotalXp(),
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
            val rangeLogEntities = values[4] as List<HabitLogEntity>
            val todayXp = values[5] as Int
            val totalXp = values[6] as Int

            val categoriesById = categoryEntities.associate { it.id to it.toDomain() }
            val schedulesByHabitId = scheduleEntities.associate { it.habitId to it.toDomain() }
            val rangeLogs = rangeLogEntities.map { it.toDomain() }
            val todayLogsByHabitId = rangeLogs.filter { it.date == date }.associateBy { it.habitId }
            val completedDatesByHabit = rangeLogs
                .filter { it.isCompleted }
                .groupBy { it.habitId }
                .mapValues { (_, logs) -> logs.map { it.date }.toSet() }

            val activeHabits = activeEntities.map { it.toDomain() }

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
            val domainLogs = logs.map { it.toDomain() }
            val todayLog = domainLogs.firstOrNull { it.date == date }
            HabitDetailData(
                habit = habit,
                category = category,
                schedule = scheduleEntity?.toDomain() ?: defaultScheduleFor(habit),
                reminders = reminderEntities.map { it.toDomain() },
                todayLog = todayLog,
                todayEntries = entries.map { it.toDomain() },
                recentLogs = domainLogs.take(14),
                totalCompletions = domainLogs.count { it.isCompleted },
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

    suspend fun toggleBinaryCompletion(habitId: String, date: LocalDate, today: LocalDate = LocalDate.now()) {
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
        }
    }

    suspend fun addMeasurableProgress(habitId: String, date: LocalDate, delta: Double, today: LocalDate = LocalDate.now()) {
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
        }
    }

    suspend fun undoLastProgressEntry(habitId: String, date: LocalDate, today: LocalDate = LocalDate.now()) {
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
