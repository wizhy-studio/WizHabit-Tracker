package `in`.wizhy.wizhabit.core.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitThemeMode
import org.junit.Rule
import org.junit.Test

class WizHabitShellTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bottomNavigation_switchesBetweenAllFourTabsAndOpensAddSheet() {
        composeRule.setContent {
            WizHabitTheme(themeMode = WizHabitThemeMode.LIGHT) {
                WizHabitAppShell(
                    themeMode = WizHabitThemeMode.LIGHT,
                    onThemeModeChange = {},
                )
            }
        }

        composeRule.onNodeWithText("Today's Momentum").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Calendar").performClick()
        composeRule.onNodeWithText("History & Consistency").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Stats").performClick()
        composeRule.onNodeWithText("Your Progress").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Profile").performClick()
        composeRule.onNodeWithText("WizHabit Profile").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Add Habit").performClick()
        composeRule.onNodeWithText("Add Habit").assertIsDisplayed()
    }
}
