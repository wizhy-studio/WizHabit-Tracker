package `in`.wizhy.wizhabit.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.wizhabit.data.repository.CalendarScreenData
import `in`.wizhy.wizhabit.data.repository.HabitRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val repository: HabitRepository,
    private val today: LocalDate = LocalDate.now(),
) : ViewModel() {

    private val currentMonth = MutableStateFlow(YearMonth.from(today))
    private val selectedDate = MutableStateFlow(today)

    val uiState: StateFlow<CalendarScreenData> = combine(currentMonth, selectedDate) { ym, date ->
        ym to date
    }.flatMapLatest { (ym, date) ->
        repository.observeCalendarScreenState(
            yearMonth = ym,
            selectedDate = date,
            today = today,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarScreenData(
            yearMonth = YearMonth.from(today),
            selectedDate = today,
            today = today,
            isEditable = true,
            selectedDateXp = 0,
            monthGrid = emptyList(),
            yearlyHeatmap = emptyList(),
            yearTotalCompletions = 0,
            selectedDayHabits = emptyList(),
        ),
    )

    fun previousMonth() {
        val nextMonth = currentMonth.value.minusMonths(1)
        currentMonth.value = nextMonth
        selectedDate.value = nextMonth.atDay(1)
    }

    fun nextMonth() {
        val nextMonth = currentMonth.value.plusMonths(1)
        currentMonth.value = nextMonth
        selectedDate.value = nextMonth.atDay(1)
    }

    fun jumpToToday() {
        currentMonth.value = YearMonth.from(today)
        selectedDate.value = today
    }

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
        if (YearMonth.from(date) != currentMonth.value) {
            currentMonth.value = YearMonth.from(date)
        }
    }

    fun toggleBinaryOnSelectedDate(habitId: String) {
        val date = selectedDate.value
        if (date.isAfter(today)) return
        viewModelScope.launch {
            repository.toggleBinaryCompletion(habitId, date, today)
        }
    }

    fun addMeasurableOnSelectedDate(habitId: String, delta: Double) {
        val date = selectedDate.value
        if (date.isAfter(today)) return
        viewModelScope.launch {
            repository.addMeasurableProgress(habitId, date, delta, today)
        }
    }

    fun undoMeasurableOnSelectedDate(habitId: String) {
        val date = selectedDate.value
        if (date.isAfter(today)) return
        viewModelScope.launch {
            repository.undoLastProgressEntry(habitId, date, today)
        }
    }

    class Factory(private val repository: HabitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalendarViewModel(repository) as T
        }
    }
}
