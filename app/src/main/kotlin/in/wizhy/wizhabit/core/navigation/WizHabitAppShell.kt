package `in`.wizhy.wizhabit.core.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import `in`.wizhy.wizhabit.core.datastore.UserPreferences
import `in`.wizhy.wizhabit.core.datastore.UserPreferencesRepository
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitBottomBar
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitSnackbarHost
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitThemeMode
import `in`.wizhy.wizhabit.data.repository.HabitRepository
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.feature.backup.BackupManager
import `in`.wizhy.wizhabit.feature.calendar.CalendarScreen
import `in`.wizhy.wizhabit.feature.calendar.CalendarViewModel
import `in`.wizhy.wizhabit.feature.habits.HabitDetailScreen
import `in`.wizhy.wizhabit.feature.habits.HabitEditorSheet
import `in`.wizhy.wizhabit.feature.profile.ProfileScreen
import `in`.wizhy.wizhabit.feature.profile.ProfileViewModel
import `in`.wizhy.wizhabit.feature.settings.SettingsScreen
import `in`.wizhy.wizhabit.feature.statistics.StatsScreen
import `in`.wizhy.wizhabit.feature.statistics.StatsViewModel
import `in`.wizhy.wizhabit.feature.today.TodayScreen
import `in`.wizhy.wizhabit.feature.today.TodayViewModel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun WizHabitAppShell(
    repository: HabitRepository,
    preferences: UserPreferences = UserPreferences(),
    preferencesRepository: UserPreferencesRepository? = null,
    backupManager: BackupManager? = null,
    onThemeModeChange: (WizHabitThemeMode) -> Unit,
    deepLinkHabitId: String? = null,
    onConsumeDeepLink: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val prefsFlow = remember(preferencesRepository) {
        preferencesRepository?.preferencesFlow ?: flowOf(preferences)
    }
    val todayViewModel: TodayViewModel = viewModel(
        factory = TodayViewModel.Factory(repository, prefsFlow),
    )
    val calendarViewModel: CalendarViewModel = viewModel(
        factory = CalendarViewModel.Factory(repository, prefsFlow),
    )
    val statsViewModel: StatsViewModel = viewModel(
        factory = StatsViewModel.Factory(repository, prefsFlow),
    )
    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.Factory(repository, prefsFlow),
    )
    val dashboardState by todayViewModel.dashboardState.collectAsStateWithLifecycle()
    val calendarState by calendarViewModel.uiState.collectAsStateWithLifecycle()
    val statsState by statsViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val categories by todayViewModel.categories.collectAsStateWithLifecycle()
    val archivedHabits by todayViewModel.archivedHabits.collectAsStateWithLifecycle()

    var selectedRouteId by rememberSaveable { mutableStateOf(TopLevelDestination.TODAY.routeId) }
    var selectedHabitId by rememberSaveable { mutableStateOf<String?>(null) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showHabitEditor by rememberSaveable { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var editingSchedule by remember { mutableStateOf<HabitSchedule?>(null) }

    LaunchedEffect(deepLinkHabitId) {
        if (!deepLinkHabitId.isNullOrBlank()) {
            showSettings = false
            selectedHabitId = deepLinkHabitId
            onConsumeDeepLink()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val currentDestination = TopLevelDestination.fromRouteId(selectedRouteId)

    when {
        showSettings && backupManager != null && preferencesRepository != null -> {
            BackHandler { showSettings = false }
            SettingsScreen(
                preferences = preferences,
                backupManager = backupManager,
                onBack = { showSettings = false },
                onThemeModeChange = onThemeModeChange,
                onUse24HourChange = { v -> scope.launch { preferencesRepository.setUse24HourFormat(v) } },
                onFirstDayOfWeekChange = { d -> scope.launch { preferencesRepository.setFirstDayOfWeek(d) } },
                onDailyGoalChange = { g -> scope.launch { preferencesRepository.setDailyGoalType(g) } },
                onRemindersEnabledChange = { e -> scope.launch { preferencesRepository.setRemindersEnabled(e) } },
                onDefaultReminderTimeChange = { h, m ->
                    scope.launch { preferencesRepository.setDefaultReminderTime(h, m) }
                },
                onHapticChange = { h -> scope.launch { preferencesRepository.setHapticFeedbackEnabled(h) } },
                onSoundChange = { s -> scope.launch { preferencesRepository.setSoundEnabled(s) } },
                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            )
        }

        selectedHabitId != null -> {
            val detailFlow = remember(selectedHabitId) {
                repository.observeHabitDetail(selectedHabitId!!, LocalDate.now())
            }
            val detail by detailFlow.collectAsStateWithLifecycle(initialValue = null)

            BackHandler { selectedHabitId = null }

            HabitDetailScreen(
                detail = detail,
                use24HourFormat = preferences.use24HourFormat,
                defaultReminderHour = preferences.defaultReminderHour,
                defaultReminderMinute = preferences.defaultReminderMinute,
                onBack = { selectedHabitId = null },
                onEdit = {
                    editingHabit = detail?.habit
                    editingSchedule = detail?.schedule
                    showHabitEditor = true
                },
                onToggleBinary = { selectedHabitId?.let { todayViewModel.toggleBinary(it) } },
                onAddMeasurableIncrement = { delta ->
                    selectedHabitId?.let { todayViewModel.addMeasurableIncrement(it, delta) }
                },
                onUndoLastEntry = {
                    selectedHabitId?.let { todayViewModel.undoLastMeasurableEntry(it) }
                },
                onTogglePause = {
                    selectedHabitId?.let { id -> scope.launch { repository.togglePauseHabit(id) } }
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
                onAddReminder = { hour, minute, daysMask, message ->
                    val id = selectedHabitId ?: return@HabitDetailScreen
                    scope.launch {
                        repository.saveReminder(
                            habitId = id,
                            hour = hour,
                            minute = minute,
                            daysOfWeekMask = daysMask,
                            message = message,
                        )
                        snackbarHostState.showSnackbar("Reminder scheduled")
                    }
                },
                onToggleReminder = { reminderId ->
                    scope.launch { repository.toggleReminderEnabled(reminderId) }
                },
                onDeleteReminder = { reminderId ->
                    scope.launch { repository.deleteReminder(reminderId) }
                },
            )
        }

        else -> {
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
                            editingSchedule = null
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
                            hapticFeedbackEnabled = preferences.hapticFeedbackEnabled,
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
                                editingSchedule = null
                                showHabitEditor = true
                            },
                        )
                        TopLevelDestination.CALENDAR -> CalendarScreen(
                            state = calendarState,
                            firstDayOfWeek = preferences.resolvedFirstDayOfWeek(),
                            onPreviousMonth = calendarViewModel::previousMonth,
                            onNextMonth = calendarViewModel::nextMonth,
                            onJumpToToday = calendarViewModel::jumpToToday,
                            onSelectDate = calendarViewModel::selectDate,
                            onToggleBinary = calendarViewModel::toggleBinaryOnSelectedDate,
                            onAddMeasurableIncrement = calendarViewModel::addMeasurableOnSelectedDate,
                            onUndoMeasurableEntry = calendarViewModel::undoMeasurableOnSelectedDate,
                            onHabitClick = { id -> selectedHabitId = id },
                        )
                        TopLevelDestination.STATS -> StatsScreen(
                            state = statsState,
                            onHabitClick = { id -> selectedHabitId = id },
                        )
                        TopLevelDestination.PROFILE -> ProfileScreen(
                            state = profileState,
                            currentThemeMode = preferences.resolvedThemeMode(),
                            onThemeModeChange = onThemeModeChange,
                            onOpenSettings = { showSettings = true },
                        )
                    }
                }
            }
        }
    }

    if (showHabitEditor) {
        HabitEditorSheet(
            existingHabit = editingHabit,
            existingSchedule = editingSchedule,
            categories = categories,
            onCreateCustomCategory = { name, onCreated ->
                scope.launch {
                    val created = repository.createCustomCategory(name)
                    onCreated(created)
                }
            },
            onSave = { existingId, name, desc, catId, iconKey, colorHex, type, target, unit, inc, start, end, schType, daysMask, schTarget, intervalDays ->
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
                        scheduleType = schType,
                        daysOfWeekMask = daysMask,
                        scheduleTargetCount = schTarget,
                        intervalDays = intervalDays,
                    )
                    showHabitEditor = false
                    editingHabit = null
                    editingSchedule = null
                    snackbarHostState.showSnackbar(
                        if (existingId == null) "Habit \"$name\" created" else "Habit updated",
                    )
                }
            },
            onDismiss = {
                showHabitEditor = false
                editingHabit = null
                editingSchedule = null
            },
        )
    }
}
