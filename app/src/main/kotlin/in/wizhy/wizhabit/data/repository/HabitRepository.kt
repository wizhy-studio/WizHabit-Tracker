package `in`.wizhy.wizhabit.data.repository

import androidx.room.withTransaction
import `in`.wizhy.wizhabit.core.database.WizHabitDatabase
import `in`.wizhy.wizhabit.core.database.entity.CategoryEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitLogEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitProgressEntryEntity
import `in`.wizhy.wizhabit.core.database.entity.XPTransactionEntity
import `in`.wizhy.wizhabit.domain.model.Category
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.HabitDetailData
import `in`.wizhy.wizhabit.domain.model.HabitLog
import `in`.wizhy.wizhabit.domain.model.HabitProgressEntry
import `in`.wizhy.wizhabit.domain.model.TodayDashboardState
import `in`.wizhy.wizhabit.domain.model.TodayHabitItem
import `in`.wizhy.wizhabit.domain.model.TrackingType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID

object XpConfig {
    const val HABIT_COMPLETION_XP = 10
}

class HabitRepository(
    private val database: WizHabitDatabase,
) {
    private val categoryDao = database.categoryDao()
    private val habitDao = database.habitDao()
    private val logDao = database.habitLogDao()
    private val xpDao = database.xpTransactionDao()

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
        val dateStr = date.toString()
        return combine(
            habitDao.observeActiveHabits(),
            habitDao.observeArchivedHabits(),
            categoryDao.observeAll(),
            logDao.observeLogsForDate(dateStr),
            xpDao.observeXpForDate(dateStr),
            xpDao.observeTotalXp(),
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            val activeEntities = values[0] as List<HabitEntity>
            @Suppress("UNCHECKED_CAST")
            val archivedEntities = values[1] as List<HabitEntity>
            @Suppress("UNCHECKED_CAST")
            val categoryEntities = values[2] as List<CategoryEntity>
            @Suppress("UNCHECKED_CAST")
            val logEntities = values[3] as List<HabitLogEntity>
            val todayXp = values[4] as Int
            val totalXp = values[5] as Int

            val categoriesById = categoryEntities.associate { it.id to it.toDomain() }
            val logsByHabitId = logEntities.associate { it.habitId to it.toDomain() }
            val activeHabits = activeEntities.map { it.toDomain() }

            val dueHabits = activeHabits
                .filter { it.isDueOn(date) }
                .map { habit ->
                    TodayHabitItem(
                        habit = habit,
                        category = categoriesById[habit.categoryId],
                        log = logsByHabitId[habit.id],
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
            logDao.observeLogsForHabit(habitId),
            logDao.observeProgressEntries(habitId, dateStr),
        ) { habitEntity, categories, logs, entries ->
            val habit = habitEntity?.toDomain() ?: return@combine null
            val category = categories.firstOrNull { it.id == habit.categoryId }?.toDomain()
            val domainLogs = logs.map { it.toDomain() }
            val todayLog = domainLogs.firstOrNull { it.date == date }
            HabitDetailData(
                habit = habit,
                category = category,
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
    ): String {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Habit name cannot be blank" }
        val safeTarget = if (trackingType == TrackingType.BINARY) 1.0 else targetValue.coerceAtLeast(0.1)
        val safeIncrement = if (trackingType == TrackingType.BINARY) 1.0 else incrementValue.coerceAtLeast(0.1)
        val safeUnit = if (trackingType == TrackingType.BINARY) "" else unit.trim().ifEmpty { "times" }

        val existing = existingHabitId?.let { habitDao.getHabitById(it) }
        if (existing == null) {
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
            return id
        } else {
            // Historical logs in habit_logs remain untouched when habit settings change.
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
            return existing.id
        }
    }

    suspend fun toggleBinaryCompletion(habitId: String, date: LocalDate) {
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

    suspend fun addMeasurableProgress(habitId: String, date: LocalDate, delta: Double) {
        if (delta <= 0.0) return
        database.withTransaction {
            val habit = habitDao.getHabitById(habitId) ?: return@withTransaction
            val dateStr = date.toString()
            val existingLog = logDao.getLog(habitId, dateStr)
            val currentProgress = existingLog?.progressValue ?: 0.0
            val target = habit.targetValue.coerceAtLeast(0.1)

            // Do not allow exceeding target from standard progress taps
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

    suspend fun undoLastProgressEntry(habitId: String, date: LocalDate) {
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
        habitDao.update(existing.copy(isArchived = true, archivedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun restoreHabit(habitId: String) {
        val existing = habitDao.getHabitById(habitId) ?: return
        val nextOrder = habitDao.getMaxActiveSortOrder() + 1
        habitDao.update(existing.copy(isArchived = false, archivedAtEpochMs = null, sortOrder = nextOrder))
    }

    suspend fun togglePauseHabit(habitId: String) {
        val existing = habitDao.getHabitById(habitId) ?: return
        habitDao.update(existing.copy(isPaused = !existing.isPaused))
    }

    suspend fun deleteHabit(habitId: String, deleteHistory: Boolean) {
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
