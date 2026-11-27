package `in`.wizhy.wizhabit.core.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitBottomBar
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitPrimaryButton
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitSnackbarHost
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitThemeMode
import `in`.wizhy.wizhabit.feature.calendar.CalendarPlaceholderScreen
import `in`.wizhy.wizhabit.feature.profile.ProfilePlaceholderScreen
import `in`.wizhy.wizhabit.feature.statistics.StatsPlaceholderScreen
import `in`.wizhy.wizhabit.feature.today.TodayPlaceholderScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WizHabitAppShell(
    themeMode: WizHabitThemeMode,
    onThemeModeChange: (WizHabitThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedRouteId by rememberSaveable { mutableStateOf(TopLevelDestination.TODAY.routeId) }
    var showAddHabitSheet by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val currentDestination = TopLevelDestination.fromRouteId(selectedRouteId)

    // Return to Today tab on system back when viewing another top-level tab
    BackHandler(enabled = currentDestination != TopLevelDestination.TODAY) {
        selectedRouteId = TopLevelDestination.TODAY.routeId
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WizHabitTheme.colors.background,
        snackbarHost = { WizHabitSnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            WizHabitBottomBar(
                items = TopLevelDestination.entries.map { it.toNavBarItem() },
                selectedRouteId = currentDestination.routeId,
                onSelect = { routeId ->
                    if (routeId != selectedRouteId) {
                        selectedRouteId = routeId
                    }
                },
                onAddHabitClick = { showAddHabitSheet = true },
            )
        },
    ) { innerPadding ->
        Crossfade(
            targetState = currentDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            label = "main_tab_crossfade",
        ) { destination ->
            when (destination) {
                TopLevelDestination.TODAY -> TodayPlaceholderScreen(
                    onHabitPreviewClick = { habitName ->
                        scope.launch {
                            snackbarHostState.showSnackbar("Habit detail for \"$habitName\" will open in Phase 2")
                        }
                    },
                )
                TopLevelDestination.CALENDAR -> CalendarPlaceholderScreen()
                TopLevelDestination.STATS -> StatsPlaceholderScreen()
                TopLevelDestination.PROFILE -> ProfilePlaceholderScreen(
                    currentThemeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                )
            }
        }
    }

    if (showAddHabitSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAddHabitSheet = false },
            sheetState = sheetState,
            containerColor = WizHabitTheme.colors.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WizHabitSpacing.lg, vertical = WizHabitSpacing.md),
            ) {
                Text(
                    text = "Add Habit",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                Text(
                    text = "Habit creation (binary & measurable targets, categories, icons, and Room persistence) will be implemented in Phase 2.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WizHabitTheme.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.lg))
                WizHabitPrimaryButton(
                    text = "Got it",
                    onClick = { showAddHabitSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.md))
            }
        }
    }
}
