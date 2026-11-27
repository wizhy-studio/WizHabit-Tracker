package `in`.wizhy.wizhabit.core.designsystem

import `in`.wizhy.wizhabit.core.designsystem.theme.DarkWizHabitColors
import `in`.wizhy.wizhabit.core.designsystem.theme.LightWizHabitColors
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitThemeMode
import `in`.wizhy.wizhabit.core.navigation.TopLevelDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase1DesignAndNavigationTest {

    @Test
    fun topLevelDestinations_hasExactFourTabsInOrder() {
        val labels = TopLevelDestination.entries.map { it.label }
        assertEquals(listOf("Today", "Calendar", "Stats", "Profile"), labels)
    }

    @Test
    fun topLevelDestination_fromRouteId_defaultsToTodayOnUnknown() {
        assertEquals(TopLevelDestination.CALENDAR, TopLevelDestination.fromRouteId("calendar"))
        assertEquals(TopLevelDestination.STATS, TopLevelDestination.fromRouteId("stats"))
        assertEquals(TopLevelDestination.PROFILE, TopLevelDestination.fromRouteId("profile"))
        assertEquals(TopLevelDestination.TODAY, TopLevelDestination.fromRouteId("unknown"))
    }

    @Test
    fun colorTokens_lightAndDarkAreDistinctAndFlaggedCorrectly() {
        assertFalse(LightWizHabitColors.isDark)
        assertTrue(DarkWizHabitColors.isDark)
        assertNotEquals(LightWizHabitColors.background, DarkWizHabitColors.background)
        assertNotEquals(LightWizHabitColors.surface, DarkWizHabitColors.surface)
        assertNotEquals(LightWizHabitColors.primary, DarkWizHabitColors.primary)
    }

    @Test
    fun themeMode_containsLightDarkAndSystem() {
        assertEquals(
            setOf(WizHabitThemeMode.SYSTEM, WizHabitThemeMode.LIGHT, WizHabitThemeMode.DARK),
            WizHabitThemeMode.entries.toSet(),
        )
    }
}
