package `in`.wizhy.wizhabit.feature.profile

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.components.AchievementBadgeChip
import `in`.wizhy.wizhabit.core.designsystem.components.BentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.StatBentoCard
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitThemeMode
import `in`.wizhy.wizhabit.data.repository.ProfileScreenData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    state: ProfileScreenData,
    currentThemeMode: WizHabitThemeMode,
    onThemeModeChange: (WizHabitThemeMode) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unlockedCount = state.achievements.count { it.isUnlocked }
    val level = state.levelProgress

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
                        text = "Wizhy Studio • Offline-First",
                        style = MaterialTheme.typography.labelLarge,
                        color = WizHabitTheme.colors.textSecondary,
                    )
                    Text(
                        text = "WizHabit Profile",
                        style = MaterialTheme.typography.headlineLarge,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = WizHabitTheme.colors.textPrimary,
                    )
                }
            }
        }

        item {
            BentoCard(containerColor = WizHabitTheme.colors.primaryContainer) {
                Text(
                    text = "Level ${level.level}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WizHabitTheme.colors.onPrimaryContainer,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xxs))
                Text(
                    text = "${level.totalXp} Total XP • ${level.xpRequiredForNextLevel - level.xpIntoCurrentLevel} XP to Level ${level.level + 1}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WizHabitTheme.colors.onPrimaryContainer.copy(alpha = 0.85f),
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                LinearProgressIndicator(
                    progress = { level.progressRatio },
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
                    label = "Daily Streak",
                    value = "${state.currentDailyStreak}d",
                    subtitle = "Best: ${state.bestDailyStreak}d",
                    icon = Icons.Rounded.LocalFireDepartment,
                    accentColor = WizHabitTheme.colors.secondary,
                    modifier = Modifier.weight(1f),
                )
                StatBentoCard(
                    label = "Completed",
                    value = state.totalCompletedHabits.toString(),
                    subtitle = "All-time check-ins",
                    icon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.weight(1f),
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
                    value = "${state.availableShields} / ${state.maxShields}",
                    subtitle = "Earned at 7d streak",
                    icon = Icons.Rounded.Shield,
                    modifier = Modifier.weight(1f),
                )
                StatBentoCard(
                    label = "Achievements",
                    value = "$unlockedCount / ${state.achievements.size}",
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
                    text = "Weekly Consistency Rewards",
                    style = MaterialTheme.typography.titleMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${state.qualifyingDaysThisWeek} of 7 qualifying days this week",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WizHabitTheme.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                ) {
                    state.weeklyTiers.forEach { tier ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = WizHabitRadius.md,
                            color = if (tier.isUnlockedThisWeek) WizHabitTheme.colors.accentLime else WizHabitTheme.colors.surfaceSubtle,
                            border = BorderStroke(1.dp, WizHabitTheme.colors.border),
                        ) {
                            Column(
                                modifier = Modifier.padding(WizHabitSpacing.sm),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "${tier.tierDays}d",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (tier.isUnlockedThisWeek) WizHabitTheme.colors.onAccentLime else WizHabitTheme.colors.textPrimary,
                                )
                                Text(
                                    text = "+${tier.xpReward} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (tier.isUnlockedThisWeek) WizHabitTheme.colors.onAccentLime else WizHabitTheme.colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            BentoCard {
                Text(
                    text = "Appearance",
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
                    text = "Achievements & Milestones",
                    style = MaterialTheme.typography.titleMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                Column(verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs)) {
                    state.achievements.forEach { item ->
                        Surface(
                            shape = WizHabitRadius.md,
                            color = if (item.isUnlocked) WizHabitTheme.colors.primaryContainer else WizHabitTheme.colors.surfaceSubtle,
                            border = BorderStroke(1.dp, WizHabitTheme.colors.border),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(WizHabitSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (item.isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (item.isUnlocked) WizHabitTheme.colors.primary else WizHabitTheme.colors.textMuted,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(WizHabitSpacing.sm))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.definition.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = WizHabitTheme.colors.textPrimary,
                                    )
                                    Text(
                                        text = if (item.isUnlocked) {
                                            "Unlocked ${item.unlockedDate ?: ""} • +${item.definition.xpReward} XP"
                                        } else {
                                            "${item.definition.description} • +${item.definition.xpReward} XP"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WizHabitTheme.colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.shieldHistory.isNotEmpty()) {
            item {
                BentoCard {
                    Text(
                        text = "Streak Shield History",
                        style = MaterialTheme.typography.titleMedium,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    state.shieldHistory.forEach { ev ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${ev.eventType} (${ev.source})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WizHabitTheme.colors.textPrimary,
                            )
                            Text(
                                text = ev.date,
                                style = MaterialTheme.typography.labelMedium,
                                color = WizHabitTheme.colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        if (state.recentXpTransactions.isNotEmpty()) {
            item {
                Text(
                    text = "Recent XP Ledger",
                    style = MaterialTheme.typography.titleLarge,
                    color = WizHabitTheme.colors.textPrimary,
                )
            }
            items(state.recentXpTransactions, key = { it.id }) { tx ->
                BentoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = WizHabitTheme.colors.secondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(WizHabitSpacing.xs))
                            Column {
                                Text(
                                    text = tx.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WizHabitTheme.colors.textPrimary,
                                )
                                Text(
                                    text = tx.date,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WizHabitTheme.colors.textMuted,
                                )
                            }
                        }
                        Text(
                            text = "+${tx.amount} XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = WizHabitTheme.colors.success,
                        )
                    }
                }
            }
        }
    }
}
