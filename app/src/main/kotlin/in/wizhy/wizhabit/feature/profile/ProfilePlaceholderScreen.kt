package `in`.wizhy.wizhabit.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.components.AchievementBadgeChip
import `in`.wizhy.wizhabit.core.designsystem.components.BentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.CategoryPill
import `in`.wizhy.wizhabit.core.designsystem.components.StatBentoCard
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitThemeMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfilePlaceholderScreen(
    currentThemeMode: WizHabitThemeMode,
    onThemeModeChange: (WizHabitThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                        text = "Wizhy Studio",
                        style = MaterialTheme.typography.labelLarge,
                        color = WizHabitTheme.colors.textSecondary,
                    )
                    Text(
                        text = "WizHabit Profile",
                        style = MaterialTheme.typography.headlineLarge,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                }
                CategoryPill(label = "Phase 6 Target")
            }
        }

        item {
            BentoCard(containerColor = WizHabitTheme.colors.primaryContainer) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Level 4 • Momentum Builder",
                            style = MaterialTheme.typography.titleLarge,
                            color = WizHabitTheme.colors.onPrimaryContainer,
                        )
                        Spacer(modifier = Modifier.height(WizHabitSpacing.xxs))
                        Text(
                            text = "1,420 XP • 180 XP to Level 5 (Preview)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WizHabitTheme.colors.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                LinearProgressIndicator(
                    progress = { 0.78f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(WizHabitRadius.pill),
                    color = WizHabitTheme.colors.accentLime,
                    trackColor = WizHabitTheme.colors.surface.copy(alpha = 0.5f),
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm),
            ) {
                StatBentoCard(
                    label = "Streak Shields",
                    value = "1 / 1",
                    subtitle = "Earnable protection",
                    icon = Icons.Rounded.Shield,
                    modifier = Modifier.weight(1f),
                )
                StatBentoCard(
                    label = "Badges",
                    value = "3 / 12",
                    subtitle = "Milestones unlocked",
                    icon = Icons.Rounded.EmojiEvents,
                    accentColor = WizHabitTheme.colors.secondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            BentoCard {
                Text(
                    text = "Theme Preview (Light / Dark / System)",
                    style = MaterialTheme.typography.titleMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                ) {
                    WizHabitThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = currentThemeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            label = { Text(mode.label) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        item {
            BentoCard {
                Text(
                    text = "Achievements (Preview)",
                    style = MaterialTheme.typography.titleMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                ) {
                    AchievementBadgeChip("3-Day Starter", Icons.Rounded.Star, unlocked = true)
                    AchievementBadgeChip("Week Warrior", Icons.Rounded.EmojiEvents, unlocked = true)
                    AchievementBadgeChip("30-Day Champion", Icons.Rounded.Lock, unlocked = false)
                    AchievementBadgeChip("Century Club", Icons.Rounded.Lock, unlocked = false)
                }
            }
        }
    }
}
