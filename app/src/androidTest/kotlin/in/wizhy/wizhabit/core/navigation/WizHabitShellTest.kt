package `in`.wizhy.wizhabit.core.navigation

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import `in`.wizhy.wizhabit.core.database.WizHabitDatabase
import `in`.wizhy.wizhabit.core.datastore.UserPreferences
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitThemeMode
import `in`.wizhy.wizhabit.data.repository.HabitRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class WizHabitShellTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: WizHabitDatabase
    private lateinit var repository: HabitRepository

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
    fun bottomNavigation_switchesBetweenAllFourTabsAndOpensAddSheet() {
        composeRule.setContent {
            WizHabitTheme(themeMode = WizHabitThemeMode.LIGHT) {
                WizHabitAppShell(
                    repository = repository,
                    preferences = UserPreferences(themeMode = WizHabitThemeMode.LIGHT.name),
                    onThemeModeChange = {},
                )
            }
        }

        composeRule.onNodeWithText("Start Your First Habit").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Calendar").performClick()
        composeRule.onNodeWithText("Calendar & History").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Stats").performClick()
        composeRule.onNodeWithText("No Analytics Yet").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Profile").performClick()
        composeRule.onNodeWithText("WizHabit Profile").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Add Habit").performClick()
        composeRule.onNodeWithText("New Habit").assertIsDisplayed()
    }
}
