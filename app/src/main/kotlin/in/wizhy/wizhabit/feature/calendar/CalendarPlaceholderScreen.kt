package `in`.wizhy.wizhabit.feature.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import `in`.wizhy.wizhabit.core.designsystem.components.BentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.CalendarDayCell
import `in`.wizhy.wizhabit.core.designsystem.components.CategoryPill
import `in`.wizhy.wizhabit.core.designsystem.components.HeatmapCell
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun CalendarPlaceholderScreen(
    modifier: Modifier = Modifier,
) {
    val today = remember { LocalDate.now() }
    val currentMonth = remember(today) { YearMonth.from(today) }
    val monthTitle = remember(currentMonth) {
        currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
    }
    var selectedDay by remember { mutableIntStateOf(today.dayOfMonth) }

    val daysInMonth = currentMonth.lengthOfMonth()
    val leadingBlanks = (currentMonth.atDay(1).dayOfWeek.value - 1) // Monday-start preview
    val totalCells = leadingBlanks + daysInMonth
    val rows = (totalCells + 6) / 7

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = WizHabitSpacing.screenHorizontal,
            end = WizHabitSpacing.screenHorizontal,
            top = WizHabitSpacing.md,
            bottom = WizHabitSpacing.bottomBarClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.md),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "History & Consistency",
                        style = MaterialTheme.typography.labelLarge,
                        color = WizHabitTheme.colors.textSecondary,
                    )
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                }
                CategoryPill(label = "Phase 4 Target")
            }
        }

        item {
            BentoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            color = WizHabitTheme.colors.textMuted,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))

                for (row in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - leadingBlanks + 1
                            if (dayNum in 1..daysInMonth) {
                                CalendarDayCell(
                                    dayNumber = dayNum,
                                    isToday = dayNum == today.dayOfMonth,
                                    isSelected = dayNum == selectedDay,
                                    hasCompletion = dayNum <= today.dayOfMonth && dayNum % 2 == 0,
                                    onClick = { selectedDay = dayNum },
                                )
                            } else {
                                CalendarDayCell(
                                    dayNumber = null,
                                    isToday = false,
                                    isSelected = false,
                                    hasCompletion = false,
                                    onClick = {},
                                )
                            }
                        }
                    }
                    if (row < rows - 1) {
                        Spacer(modifier = Modifier.height(WizHabitSpacing.xxs))
                    }
                }
            }
        }

        item {
            BentoCard {
                Text(
                    text = "Activity Heatmap (Preview)",
                    style = MaterialTheme.typography.titleMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                Text(
                    text = "GitHub-style yearly consistency grid will render real Room completion history in Phase 4.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WizHabitTheme.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                Column(verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.xxs)) {
                    for (week in 0 until 5) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            for (day in 0 until 14) {
                                val level = (week * 3 + day) % 5
                                HeatmapCell(level = level)
                            }
                        }
                    }
                }
            }
        }

        item {
            BentoCard(containerColor = WizHabitTheme.colors.surfaceSubtle) {
                Text(
                    text = "Selected Date: ${currentMonth.atDay(selectedDay)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xxs))
                Text(
                    text = "Historical habit logs, measurable progress, and safe date corrections will appear here in Phase 4.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WizHabitTheme.colors.textSecondary,
                )
            }
        }
    }
}
