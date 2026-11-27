package `in`.wizhy.wizhabit.domain.calculation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class CalendarHistoryCalculatorTest {

    @Test
    fun buildMonthGrid_handlesLeapYearFebruaryCorrectly() {
        val feb2024 = YearMonth.of(2024, 2)
        val today = LocalDate.of(2024, 2, 29)
        val grid = CalendarHistoryCalculator.buildMonthGrid(
            yearMonth = feb2024,
            selectedDate = today,
            today = today,
            habits = emptyList(),
            schedulesByHabitId = emptyMap(),
            logsByDate = emptyMap(),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        val nonNullDays = grid.flatten().mapNotNull { it.date }
        assertEquals(29, nonNullDays.size)
        assertEquals(LocalDate.of(2024, 2, 1), nonNullDays.first())
        assertEquals(LocalDate.of(2024, 2, 29), nonNullDays.last())
        assertTrue(grid.flatten().first { it.date == today }.isToday)
    }

    @Test
    fun buildMonthGrid_handlesYearBoundaryDecemberToJanuary() {
        val dec2026 = YearMonth.of(2026, 12)
        val jan2027 = dec2026.plusMonths(1)
        assertEquals(2027, jan2027.year)
        assertEquals(1, jan2027.monthValue)

        val grid = CalendarHistoryCalculator.buildMonthGrid(
            yearMonth = jan2027,
            selectedDate = LocalDate.of(2027, 1, 1),
            today = LocalDate.of(2026, 12, 31),
            habits = emptyList(),
            schedulesByHabitId = emptyMap(),
            logsByDate = emptyMap(),
        )
        val jan1Cell = grid.flatten().first { it.date == LocalDate.of(2027, 1, 1) }
        assertTrue(jan1Cell.isFuture)
    }

    @Test
    fun buildYearlyHeatmap_coversFullYearAndIntensityLevels() {
        val d1 = LocalDate.of(2026, 3, 15)
        val d2 = LocalDate.of(2026, 11, 27)
        val weeks = CalendarHistoryCalculator.buildYearlyHeatmap(
            year = 2026,
            today = d2,
            completedCountByDate = mapOf(d1 to 1, d2 to 4),
            maxObservedCount = 4,
        )
        assertTrue(weeks.size in 52..54)
        val cell1 = weeks.flatten().first { it.date == d1 }
        val cell2 = weeks.flatten().first { it.date == d2 }
        assertEquals(1, cell1.intensityLevel)
        assertEquals(4, cell2.intensityLevel)
    }

    @Test
    fun isDateEditable_blocksFutureDatesAllowsPastAndToday() {
        val today = LocalDate.of(2026, 11, 27)
        assertTrue(CalendarHistoryCalculator.isDateEditable(today.minusDays(1), today))
        assertTrue(CalendarHistoryCalculator.isDateEditable(today, today))
        assertFalse(CalendarHistoryCalculator.isDateEditable(today.plusDays(1), today))
    }
}
