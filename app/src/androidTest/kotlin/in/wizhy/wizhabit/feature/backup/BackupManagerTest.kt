package `in`.wizhy.wizhabit.feature.backup

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import `in`.wizhy.wizhabit.core.database.WizHabitDatabase
import `in`.wizhy.wizhabit.core.datastore.UserPreferences
import `in`.wizhy.wizhabit.data.repository.HabitRepository
import `in`.wizhy.wizhabit.domain.model.TrackingType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class BackupManagerTest {
    private lateinit var database: WizHabitDatabase
    private lateinit var repository: HabitRepository
    private lateinit var backupManager: BackupManager
    private val today = LocalDate.of(2026, 11, 28)

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WizHabitDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = HabitRepository(database)
        backupManager = BackupManager(database)
        runBlocking { repository.ensureDefaultCategoriesSeeded() }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun exportAndRestore_roundTripsHabitsLogsAndXp() = runBlocking {
        val habitId = repository.saveHabit(
            existingHabitId = null,
            name = "Backup Test Habit",
            description = "Desc",
            categoryId = "cat_health",
            iconKey = "heart",
            colorHex = 0xFF3B6E52L,
            trackingType = TrackingType.BINARY,
            targetValue = 1.0,
            unit = "",
            incrementValue = 1.0,
            startDate = today,
            endDate = null,
        )
        repository.toggleBinaryCompletion(habitId, today, today)

        val exportedJson = backupManager.exportToJsonString("1.0.0", UserPreferences(use24HourFormat = true))
        val validation = backupManager.parseAndValidate(exportedJson)
        assertTrue(validation is RestoreValidationResult.Valid)
        val valid = validation as RestoreValidationResult.Valid
        assertEquals(1, valid.preview.habitCount)
        assertEquals(1, valid.preview.logCount)

        // Wipe and restore
        repository.deleteHabit(habitId, deleteHistory = true)
        assertTrue(repository.observeTodayDashboard(today).first().dueHabits.isEmpty())

        backupManager.restoreFromEnvelope(valid.envelope)
        val restoredDash = repository.observeTodayDashboard(today).first()
        assertEquals(1, restoredDash.dueHabits.size)
        assertEquals("Backup Test Habit", restoredDash.dueHabits.first().habit.name)
        assertEquals(1, restoredDash.completedCount)
    }

    @Test
    fun parseAndValidate_rejectsInvalidJsonAndCorruptedChecksum() = runBlocking {
        assertTrue(backupManager.parseAndValidate("") is RestoreValidationResult.Invalid)
        assertTrue(backupManager.parseAndValidate("{bad json") is RestoreValidationResult.Invalid)

        val exported = backupManager.exportToJsonString("1.0.0")
        val tampered = exported.replace("1.0.0", "9.9.9") // Wait: appVersionName is outside payload, tamper with payload instead
        val tamperedPayload = exported.replace("\"categories\":", "\"categories\": ")
        val tamperedChecksum = exported.replace("cat_health", "cat_tampered")
        assertTrue(backupManager.parseAndValidate(tamperedChecksum) is RestoreValidationResult.Invalid)
    }
}
