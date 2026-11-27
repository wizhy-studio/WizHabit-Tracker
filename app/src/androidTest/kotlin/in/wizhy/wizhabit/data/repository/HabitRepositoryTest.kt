package `in`.wizhy.wizhabit.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import `in`.wizhy.wizhabit.core.database.WizHabitDatabase
import `in`.wizhy.wizhabit.core.notifications.ReminderController
import `in`.wizhy.wizhabit.domain.model.HabitReminder
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.domain.model.ScheduleType
import `in`.wizhy.wizhabit.domain.model.TrackingType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class HabitRepositoryTest {
    private lateinit var database: WizHabitDatabase
    private lateinit var repository: HabitRepository
    private val scheduledIds = mutableListOf<String>()
    private val cancelledIds = mutableListOf<String>()
    private val today = LocalDate.of(2026, 11, 27) // Friday

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WizHabitDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        scheduledIds.clear()
        cancelledIds.clear()
        val fakeController = object : ReminderController {
            override fun schedule(reminder: HabitReminder) {
                scheduledIds.add(reminder.id)
            }
            override fun cancel(reminderId: String) {
                cancelledIds.add(reminderId)
            }
            override fun cancelAll(reminderIds: List<String>) {
                cancelledIds.addAll(reminderIds)
            }
        }
        repository = HabitRepository(database, fakeController)
        runBlocking { repository.ensureDefaultCategoriesSeeded() }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun binaryHabit_togglePreventsDuplicateXpAndReversesSafely() = runBlocking {
        val id = repository.saveHabit(
            existingHabitId = null,
            name = "Meditate",
            description = "",
            categoryId = "cat_mindfulness",
            iconKey = "mind",
            colorHex = 0xFF3B6E52L,
            trackingType = TrackingType.BINARY,
            targetValue = 1.0,
            unit = "",
            incrementValue = 1.0,
            startDate = today,
            endDate = null,
        )

        repository.toggleBinaryCompletion(id, today)
        var dash = repository.observeTodayDashboard(today).first()
        assertEquals(1, dash.completedCount)
        // 10 XP habit + 20 XP daily goal + 10 XP all scheduled = 40 XP
        assertEquals(40, dash.todayXp)
        assertEquals(1, dash.currentDailyStreak)

        // Uncheck reverses all XP bonuses cleanly
        repository.toggleBinaryCompletion(id, today)
        dash = repository.observeTodayDashboard(today).first()
        assertEquals(0, dash.completedCount)
        assertEquals(0, dash.todayXp)
        assertEquals(0, dash.currentDailyStreak)
    }

    @Test
    fun measurableHabit_incrementalProgressAndUndoWorkCorrectly() = runBlocking {
        val id = repository.saveHabit(
            existingHabitId = null,
            name = "Drink Water",
            description = "",
            categoryId = "cat_health",
            iconKey = "water",
            colorHex = 0xFF3D6B8EL,
            trackingType = TrackingType.MEASURABLE,
            targetValue = 8.0,
            unit = "glasses",
            incrementValue = 3.0,
            startDate = today,
            endDate = null,
        )

        repository.addMeasurableProgress(id, today, 3.0)
        repository.addMeasurableProgress(id, today, 3.0)
        var dash = repository.observeTodayDashboard(today).first()
        assertEquals(6.0, dash.dueHabits.first().currentProgress, 0.01)
        assertFalse(dash.dueHabits.first().isCompleted)
        assertEquals(0, dash.todayXp)

        // Third entry reaches target 8.0 (capped) and awards 10 XP + bonuses (40 XP)
        repository.addMeasurableProgress(id, today, 3.0)
        dash = repository.observeTodayDashboard(today).first()
        assertEquals(8.0, dash.dueHabits.first().currentProgress, 0.01)
        assertTrue(dash.dueHabits.first().isCompleted)
        assertEquals(40, dash.todayXp)

        // Undo drops below target and reverses XP
        repository.undoLastProgressEntry(id, today)
        dash = repository.observeTodayDashboard(today).first()
        assertEquals(6.0, dash.dueHabits.first().currentProgress, 0.01)
        assertFalse(dash.dueHabits.first().isCompleted)
        assertEquals(0, dash.todayXp)
    }

    @Test
    fun archiveRestoreAndDeletePreserveHistoryWhenRequested() = runBlocking {
        val id = repository.saveHabit(
            existingHabitId = null,
            name = "Read",
            description = "",
            categoryId = "cat_learning",
            iconKey = "book",
            colorHex = 0xFF7B5EA7L,
            trackingType = TrackingType.BINARY,
            targetValue = 1.0,
            unit = "",
            incrementValue = 1.0,
            startDate = today,
            endDate = null,
        )
        repository.toggleBinaryCompletion(id, today)

        repository.archiveHabit(id)
        assertTrue(repository.observeTodayDashboard(today).first().dueHabits.isEmpty())
        assertEquals(1, repository.observeArchivedHabits().first().size)

        repository.restoreHabit(id)
        assertEquals(1, repository.observeTodayDashboard(today).first().dueHabits.size)

        repository.deleteHabit(id, deleteHistory = false)
        assertNull(repository.getHabitById(id))
        assertNotNull(database.habitLogDao().getLog(id, today.toString()))
    }

    @Test
    fun reminders_scheduleAndCancelOnToggleArchiveAndDelete() = runBlocking {
        val habitId = repository.saveHabit(
            existingHabitId = null,
            name = "Stretch",
            description = "",
            categoryId = "cat_fitness",
            iconKey = "fitness",
            colorHex = 0xFFC96A4BL,
            trackingType = TrackingType.BINARY,
            targetValue = 1.0,
            unit = "",
            incrementValue = 1.0,
            startDate = today,
            endDate = null,
            scheduleType = ScheduleType.WEEKDAYS,
            daysOfWeekMask = HabitSchedule.maskForDays(setOf(DayOfWeek.FRIDAY)),
        )

        val reminder = repository.saveReminder(
            habitId = habitId,
            hour = 7,
            minute = 0,
            daysOfWeekMask = HabitSchedule.ALL_DAYS_MASK,
            message = "Morning stretch",
        )
        assertTrue(scheduledIds.contains(reminder.id))

        repository.toggleReminderEnabled(reminder.id)
        assertTrue(cancelledIds.contains(reminder.id))

        repository.toggleReminderEnabled(reminder.id)
        assertEquals(2, scheduledIds.count { it == reminder.id })

        repository.archiveHabit(habitId)
        assertTrue(cancelledIds.count { it == reminder.id } >= 2)
    }

    @Test
    fun calendarHistory_allowsPastCorrectionAndBlocksFutureEdits() = runBlocking {
        val yesterday = today.minusDays(1)
        val tomorrow = today.plusDays(1)
        val habitId = repository.saveHabit(
            existingHabitId = null,
            name = "Journal",
            description = "",
            categoryId = "cat_mindfulness",
            iconKey = "mind",
            colorHex = 0xFF3B6E52L,
            trackingType = TrackingType.BINARY,
            targetValue = 1.0,
            unit = "",
            incrementValue = 1.0,
            startDate = yesterday,
            endDate = null,
        )

        // Past correction works
        repository.toggleBinaryCompletion(habitId, yesterday, today)
        assertNotNull(database.habitLogDao().getLog(habitId, yesterday.toString()))

        // Future date edit is blocked
        repository.toggleBinaryCompletion(habitId, tomorrow, today)
        assertNull(database.habitLogDao().getLog(habitId, tomorrow.toString()))
    }

    @Test
    fun profileData_awardsMilestoneAndWeeklyRewardOnceWithoutDuplication() = runBlocking {
        val d1 = today.minusDays(2) // Wed
        val d2 = today.minusDays(1) // Thu
        val d3 = today // Fri
        val habitId = repository.saveHabit(
            existingHabitId = null,
            name = "Stretch",
            description = "",
            categoryId = "cat_fitness",
            iconKey = "fitness",
            colorHex = 0xFFC96A4BL,
            trackingType = TrackingType.BINARY,
            targetValue = 1.0,
            unit = "",
            incrementValue = 1.0,
            startDate = d1,
            endDate = null,
        )

        repository.toggleBinaryCompletion(habitId, d1, today)
        repository.toggleBinaryCompletion(habitId, d2, today)
        repository.toggleBinaryCompletion(habitId, d3, today)

        val profile = repository.observeProfileData(today).first()
        assertEquals(3, profile.currentDailyStreak)
        assertEquals(3, profile.qualifyingDaysThisWeek)
        assertTrue(profile.achievements.first { it.definition.code == "MILESTONE_3" }.isUnlocked)
        assertTrue(profile.weeklyTiers.first { it.tierDays == 3 }.isUnlockedThisWeek)

        // Verify no duplicate milestone or weekly reward rows
        assertEquals(1, database.gamificationDao().getAllAchievementsOnce().count { it.achievementCode == "MILESTONE_3" })
        assertEquals(1, database.gamificationDao().getAllWeeklyRewardsOnce().count { it.tier == 3 })
    }
}
