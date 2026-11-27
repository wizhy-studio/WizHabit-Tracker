package `in`.wizhy.wizhabit.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.LocalDate

enum class TrackingType {
    BINARY,
    MEASURABLE,
}

data class Category(
    val id: String,
    val name: String,
    val iconKey: String,
    val colorHex: Long,
    val isDefault: Boolean,
    val sortOrder: Int,
)

data class Habit(
    val id: String,
    val name: String,
    val description: String,
    val categoryId: String,
    val iconKey: String,
    val colorHex: Long,
    val trackingType: TrackingType,
    val targetValue: Double,
    val unit: String,
    val incrementValue: Double,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val isArchived: Boolean,
    val isPaused: Boolean,
    val sortOrder: Int,
    val createdAtEpochMs: Long,
    val archivedAtEpochMs: Long?,
) {
    fun isDueOn(date: LocalDate): Boolean {
        if (isArchived || isPaused) return false
        if (date.isBefore(startDate)) return false
        if (endDate != null && date.isAfter(endDate)) return false
        return true
    }
}

data class HabitLog(
    val id: String,
    val habitId: String,
    val date: LocalDate,
    val isCompleted: Boolean,
    val progressValue: Double,
    val targetSnapshot: Double,
    val trackingTypeSnapshot: TrackingType,
    val completedAtEpochMs: Long?,
    val note: String?,
)

data class HabitProgressEntry(
    val id: String,
    val habitId: String,
    val date: LocalDate,
    val deltaValue: Double,
    val recordedAtEpochMs: Long,
)

data class TodayHabitItem(
    val habit: Habit,
    val category: Category?,
    val log: HabitLog?,
    val schedule: HabitSchedule? = null,
    val periodProgress: PeriodProgress? = null,
) {
    val isCompleted: Boolean
        get() = log?.isCompleted == true

    val currentProgress: Double
        get() = log?.progressValue ?: 0.0

    val progressRatio: Float
        get() = when (habit.trackingType) {
            TrackingType.BINARY -> if (isCompleted) 1f else 0f
            TrackingType.MEASURABLE -> {
                if (habit.targetValue <= 0.0) 0f
                else (currentProgress / habit.targetValue).toFloat().coerceIn(0f, 1f)
            }
        }
}

data class TodayDashboardState(
    val date: LocalDate,
    val dueHabits: List<TodayHabitItem>,
    val totalActiveOrPausedCount: Int,
    val pausedCount: Int,
    val archivedCount: Int,
    val todayXp: Int,
    val totalXp: Int,
    val currentDailyStreak: Int = 0,
    val bestDailyStreak: Int = 0,
    val isDailyGoalMet: Boolean = false,
) {
    val completedCount: Int get() = dueHabits.count { it.isCompleted }
    val scheduledCount: Int get() = dueHabits.size
    val completionPercentage: Int
        get() = if (scheduledCount == 0) 0 else ((completedCount * 100f) / scheduledCount).toInt()
    val progressRatio: Float
        get() = if (scheduledCount == 0) 0f else completedCount.toFloat() / scheduledCount
}

data class HabitDetailData(
    val habit: Habit,
    val category: Category?,
    val schedule: HabitSchedule? = null,
    val reminders: List<HabitReminder> = emptyList(),
    val todayLog: HabitLog?,
    val todayEntries: List<HabitProgressEntry>,
    val recentLogs: List<HabitLog>,
    val totalCompletions: Int,
    val streakResult: HabitStreakResult? = null,
)

object HabitCatalog {
    val iconOptions: List<Pair<String, ImageVector>> = listOf(
        "check" to Icons.Rounded.CheckCircle,
        "water" to Icons.Rounded.WaterDrop,
        "run" to Icons.AutoMirrored.Rounded.DirectionsRun,
        "fitness" to Icons.Rounded.FitnessCenter,
        "book" to Icons.Rounded.AutoStories,
        "mind" to Icons.Rounded.SelfImprovement,
        "work" to Icons.Rounded.Work,
        "sleep" to Icons.Rounded.Bedtime,
        "heart" to Icons.Rounded.Favorite,
        "savings" to Icons.Rounded.Savings,
        "idea" to Icons.Rounded.Lightbulb,
    )

    val colorOptions: List<Long> = listOf(
        0xFF3B6E52L, // Sage Green
        0xFFC96A4BL, // Terracotta
        0xFF3D6B8EL, // Slate Blue
        0xFF7B5EA7L, // Muted Plum
        0xFFB58328L, // Warm Ochre
        0xFF2D7D7DL, // Deep Teal
    )

    fun iconForKey(key: String): ImageVector =
        iconOptions.firstOrNull { it.first == key }?.second ?: Icons.Rounded.CheckCircle

    fun formatQuantity(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(java.util.Locale.getDefault(), "%.1f", value)
        }
    }
}
