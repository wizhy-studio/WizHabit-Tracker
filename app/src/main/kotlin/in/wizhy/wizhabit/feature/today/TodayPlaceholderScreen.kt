package `in`.wizhy.wizhabit.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.components.BentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.CategoryPill
import `in`.wizhy.wizhabit.core.designsystem.components.CompletionSquircle
import `in`.wizhy.wizhabit.core.designsystem.components.ProgressRing
import `in`.wizhy.wizhabit.core.designsystem.components.StatBentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.StreakCounterBadge
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitNumericDisplayStyle
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private data class SampleHabitPreview(
    val id: String,
    val name: String,
    val category: String,
    val detail: String,
    val streakDays: Int,
    val isCompleted: Boolean,
)

@Composable
fun TodayPlaceholderScreen(
    onHabitPreviewClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { LocalDate.now() }
    val dateLabel = remember(today) { today.format(DateTimeFormatter.ofPattern("EEEE, MMM d")) }

    val previewHabits = remember {
        mutableStateListOf(
            SampleHabitPreview("1", "Morning Meditation", "Mindfulness", "10 min • Binary", 12, true),
            SampleHabitPreview("2", "Drink Water", "Health", "6 / 8 glasses", 9, false),
            SampleHabitPreview("3", "Read 30 Pages", "Learning", "18 / 30 pages", 5, false),
            SampleHabitPreview("4", "Evening Walk", "Fitness", "Daily • Binary", 14, true),
        )
    }

    val completedCount = previewHabits.count { it.isCompleted }
    val totalCount = previewHabits.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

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
                        text = dateLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = WizHabitTheme.colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Today's Momentum",
                        style = MaterialTheme.typography.headlineLarge,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                }
                CategoryPill(label = "UI Preview")
            }
        }

        item {
            BentoCard(
                containerColor = WizHabitTheme.colors.primaryContainer,
                borderColor = WizHabitTheme.colors.primary.copy(alpha = 0.2f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Streak",
                            style = MaterialTheme.typography.labelLarge,
                            color = WizHabitTheme.colors.onPrimaryContainer,
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "14",
                                style = WizHabitNumericDisplayStyle,
                                color = WizHabitTheme.colors.onPrimaryContainer,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "days",
                                style = MaterialTheme.typography.titleMedium,
                                color = WizHabitTheme.colors.onPrimaryContainer,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        }
                        Text(
                            text = "Best: 21d • +40 XP today",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WizHabitTheme.colors.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                    }
                    ProgressRing(
                        progress = progress,
                        size = 76.dp,
                        strokeWidth = 8.dp,
                        trackColor = WizHabitTheme.colors.surface.copy(alpha = 0.5f),
                        progressColor = WizHabitTheme.colors.accentLime,
                    ) {
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = WizHabitTheme.colors.onPrimaryContainer,
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm),
            ) {
                StatBentoCard(
                    label = "Completed",
                    value = "$completedCount / $totalCount",
                    subtitle = "Sample preview",
                    icon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.weight(1f),
                )
                StatBentoCard(
                    label = "Today's XP",
                    value = "+${completedCount * 10} XP",
                    subtitle = "Goal bonus ready",
                    icon = Icons.Rounded.Bolt,
                    accentColor = WizHabitTheme.colors.secondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            BentoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Daily Goal Progress",
                        style = MaterialTheme.typography.titleMedium,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                    Text(
                        text = "$completedCount of $totalCount",
                        style = MaterialTheme.typography.labelLarge,
                        color = WizHabitTheme.colors.primary,
                    )
                }
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(WizHabitRadius.pill),
                    color = WizHabitTheme.colors.accentLime,
                    trackColor = WizHabitTheme.colors.surfaceSubtle,
                )
            }
        }

        item {
            Text(
                text = "Today's Habits (Preview)",
                style = MaterialTheme.typography.titleLarge,
                color = WizHabitTheme.colors.textPrimary,
            )
        }

        items(previewHabits, key = { it.id }) { habit ->
            BentoCard(
                onClick = { onHabitPreviewClick(habit.name) },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompletionSquircle(
                        completed = habit.isCompleted,
                        habitName = habit.name,
                        onToggle = {
                            val idx = previewHabits.indexOfFirst { it.id == habit.id }
                            if (idx >= 0) {
                                previewHabits[idx] = habit.copy(isCompleted = !habit.isCompleted)
                            }
                        },
                    )
                    Spacer(modifier = Modifier.width(WizHabitSpacing.sm))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = habit.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = WizHabitTheme.colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                        ) {
                            CategoryPill(label = habit.category)
                            Text(
                                text = habit.detail,
                                style = MaterialTheme.typography.labelMedium,
                                color = WizHabitTheme.colors.textSecondary,
                            )
                        }
                    }
                    StreakCounterBadge(streakDays = habit.streakDays)
                }
            }
        }
    }
}
