package `in`.wizhy.wizhabit.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import `in`.wizhy.wizhabit.core.database.WizHabitDatabase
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
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class HabitRepositoryTest {
    private lateinit var database: WizHabitDatabase
    private lateinit var repository: HabitRepository
    private val today = LocalDate.of(2026, 11, 27)

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WizHabitDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = HabitRepository(database)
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
        assertEquals(10, dash.todayXp)

        // Uncheck reverses XP cleanly
        repository.toggleBinaryCompletion(id, today)
        dash = repository.observeTodayDashboard(today).first()
        assertEquals(0, dash.completedCount)
        assertEquals(0, dash.todayXp)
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

        // Third entry reaches target 8.0 (capped) and awards 10 XP once
        repository.addMeasurableProgress(id, today, 3.0)
        dash = repository.observeTodayDashboard(today).first()
        assertEquals(8.0, dash.dueHabits.first().currentProgress, 0.01)
        assertTrue(dash.dueHabits.first().isCompleted)
        assertEquals(10, dash.todayXp)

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
}
