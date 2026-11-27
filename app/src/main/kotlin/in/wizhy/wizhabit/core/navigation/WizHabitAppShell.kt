package `in`.wizhy.wizhabit.core.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitBottomBar
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitSnackbarHost
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitThemeMode
import `in`.wizhy.wizhabit.data.repository.HabitRepository
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.feature.calendar.CalendarPlaceholderScreen
import `in`.wizhy.wizhabit.feature.habits.HabitDetailScreen
import `in`.wizhy.wizhabit.feature.habits.HabitEditorSheet
import `in`.wizhy.wizhabit.feature.profile.ProfilePlaceholderScreen
import `in`.wizhy.wizhabit.feature.statistics.StatsPlaceholderScreen
import `in`.wizhy.wizhabit.feature.today.TodayScreen
import `in`.wizhy.wizhabit.feature.today.TodayViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun WizHabitAppShell(
    repository: HabitRepository,
    themeMode: WizHabitThemeMode,
    onThemeModeChange: (WizHabitThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val todayViewModel: TodayViewModel = viewModel(
        factory = TodayViewModel.Factory(repository),
    )
    val dashboardState by todayViewModel.dashboardState.collectAsStateWithLifecycle()
    val categories by todayViewModel.categories.collectAsStateWithLifecycle()
    val archivedHabits by todayViewModel.archivedHabits.collectAsStateWithLifecycle()

    var selectedRouteId by rememberSaveable { mutableStateOf(TopLevelDestination.TODAY.routeId) }
    var selectedHabitId by rememberSaveable { mutableStateOf<String?>(null) }
    var showHabitEditor by rememberSaveable { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val currentDestination = TopLevelDestination.fromRouteId(selectedRouteId)

    if (selectedHabitId != null) {
        val detailFlow = remember(selectedHabitId) {
            repository.observeHabitDetail(selectedHabitId!!, LocalDate.now())
        }
        val detail by detailFlow.collectAsStateWithLifecycle(initialValue = null)

        BackHandler {
            selectedHabitId = null
        }

        HabitDetailScreen(
            detail = detail,
            onBack = { selectedHabitId = null },
            onEdit = {
                editingHabit = detail?.habit
                showHabitEditor = true
            },
            onToggleBinary = {
                selectedHabitId?.let { todayViewModel.toggleBinary(it) }
            },
            onAddMeasurableIncrement = { delta ->
                selectedHabitId?.let { todayViewModel.addMeasurableIncrement(it, delta) }
            },
            onUndoLastEntry = {
                selectedHabitId?.let { todayViewModel.undoLastMeasurableEntry(it) }
            },
            onTogglePause = {
                selectedHabitId?.let { id ->
                    scope.launch { repository.togglePauseHabit(id) }
                }
            },
            onToggleArchive = {
                val habit = detail?.habit
                if (habit != null) {
                    scope.launch {
                        if (habit.isArchived) {
                            repository.restoreHabit(habit.id)
                            snackbarHostState.showSnackbar("Restored \"${habit.name}\"")
                        } else {
                            repository.archiveHabit(habit.id)
                            selectedHabitId = null
                            snackbarHostState.showSnackbar("Archived \"${habit.name}\"")
                        }
                    }
                }
            },
            onDelete = { deleteHistory ->
                val id = selectedHabitId
                if (id != null) {
                    scope.launch {
                        repository.deleteHabit(id, deleteHistory)
                        selectedHabitId = null
                        snackbarHostState.showSnackbar("Habit deleted")
                    }
                }
            },
        )
    } else {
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
                    onAddHabitClick = {
                        editingHabit = null
                        showHabitEditor = true
                    },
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
                    TopLevelDestination.TODAY -> TodayScreen(
                        state = dashboardState,
                        archivedHabits = archivedHabits,
                        onToggleBinary = todayViewModel::toggleBinary,
                        onAddMeasurableIncrement = todayViewModel::addMeasurableIncrement,
                        onUndoMeasurableEntry = todayViewModel::undoLastMeasurableEntry,
                        onMoveHabit = todayViewModel::moveHabit,
                        onRestoreArchived = { id ->
                            todayViewModel.restoreHabit(id)
                            scope.launch { snackbarHostState.showSnackbar("Habit restored") }
                        },
                        onHabitClick = { id -> selectedHabitId = id },
                        onAddHabitClick = {
                            editingHabit = null
                            showHabitEditor = true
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
    }

    if (showHabitEditor) {
        HabitEditorSheet(
            existingHabit = editingHabit,
            categories = categories,
            onCreateCustomCategory = { name, onCreated ->
                scope.launch {
                    val created = repository.createCustomCategory(name)
                    onCreated(created)
                }
            },
            onSave = { existingId, name, desc, catId, iconKey, colorHex, type, target, unit, inc, start, end ->
                scope.launch {
                    repository.saveHabit(
                        existingHabitId = existingId,
                        name = name,
                        description = desc,
                        categoryId = catId,
                        iconKey = iconKey,
                        colorHex = colorHex,
                        trackingType = type,
                        targetValue = target,
                        unit = unit,
                        incrementValue = inc,
                        startDate = start,
                        endDate = end,
                    )
                    showHabitEditor = false
                    editingHabit = null
                    snackbarHostState.showSnackbar(
                        if (existingId == null) "Habit \"$name\" created" else "Habit updated",
                    )
                }
            },
            onDismiss = {
                showHabitEditor = false
                editingHabit = null
            },
        )
    }
}
