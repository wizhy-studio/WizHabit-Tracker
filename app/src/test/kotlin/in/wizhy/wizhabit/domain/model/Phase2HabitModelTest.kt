package `in`.wizhy.wizhabit.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class Phase2HabitModelTest {

    private fun sampleHabit(
        startDate: LocalDate = LocalDate.of(2026, 11, 20),
        endDate: LocalDate? = null,
        isArchived: Boolean = false,
        isPaused: Boolean = false,
        trackingType: TrackingType = TrackingType.BINARY,
        targetValue: Double = 1.0,
    ) = Habit(
        id = "hab_1",
        name = "Test Habit",
        description = "",
        categoryId = "cat_health",
        iconKey = "check",
        colorHex = 0xFF3B6E52L,
        trackingType = trackingType,
        targetValue = targetValue,
        unit = if (trackingType == TrackingType.MEASURABLE) "glasses" else "",
        incrementValue = 1.0,
        startDate = startDate,
        endDate = endDate,
        isArchived = isArchived,
        isPaused = isPaused,
        sortOrder = 0,
        createdAtEpochMs = 0L,
        archivedAtEpochMs = null,
    )

    @Test
    fun habitIsDueOn_respectsStartEndArchiveAndPause() {
        val start = LocalDate.of(2026, 11, 20)
        val end = LocalDate.of(2026, 11, 25)
        val active = sampleHabit(startDate = start, endDate = end)

        assertFalse(active.isDueOn(LocalDate.of(2026, 11, 19)))
        assertTrue(active.isDueOn(LocalDate.of(2026, 11, 20)))
        assertTrue(active.isDueOn(LocalDate.of(2026, 11, 25)))
        assertFalse(active.isDueOn(LocalDate.of(2026, 11, 26)))

        assertFalse(sampleHabit(isPaused = true).isDueOn(start))
        assertFalse(sampleHabit(isArchived = true).isDueOn(start))
    }

    @Test
    fun todayHabitItem_progressRatioClampsMeasurable() {
        val habit = sampleHabit(trackingType = TrackingType.MEASURABLE, targetValue = 8.0)
        val log = HabitLog(
            id = "log_1",
            habitId = habit.id,
            date = LocalDate.of(2026, 11, 27),
            isCompleted = false,
            progressValue = 4.0,
            targetSnapshot = 8.0,
            trackingTypeSnapshot = TrackingType.MEASURABLE,
            completedAtEpochMs = null,
            note = null,
        )
        val item = TodayHabitItem(habit = habit, category = null, log = log)
        assertEquals(0.5f, item.progressRatio, 0.001f)
    }

    @Test
    fun formatQuantity_stripsTrailingZeroForWholeNumbers() {
        assertEquals("8", HabitCatalog.formatQuantity(8.0))
        assertEquals("2.5", HabitCatalog.formatQuantity(2.5))
    }
}
