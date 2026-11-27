package `in`.wizhy.wizhabit.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitNumericStatStyle
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme

@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    containerColor: Color = WizHabitTheme.colors.surface,
    borderColor: Color = WizHabitTheme.colors.border,
    shape: Shape = WizHabitRadius.lg,
    contentPadding: PaddingValues = PaddingValues(WizHabitSpacing.md),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardModifier = modifier
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Surface(
        modifier = cardModifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun StatBentoCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    accentColor: Color = WizHabitTheme.colors.primary,
) {
    BentoCard(
        modifier = modifier,
        contentPadding = PaddingValues(WizHabitSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = WizHabitTheme.colors.textSecondary,
            )
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
        Text(
            text = value,
            style = WizHabitNumericStatStyle,
            color = WizHabitTheme.colors.textPrimary,
        )
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(WizHabitSpacing.xxs))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = WizHabitTheme.colors.textMuted,
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    BentoCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = WizHabitTheme.colors.surfaceSubtle,
        contentPadding = PaddingValues(WizHabitSpacing.xl),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = WizHabitTheme.colors.primary,
                modifier = Modifier.size(40.dp),
            )
            Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = WizHabitTheme.colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = WizHabitTheme.colors.textSecondary,
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(WizHabitSpacing.md))
                WizHabitPrimaryButton(
                    text = actionLabel,
                    onClick = onActionClick,
                )
            }
        }
    }
}
