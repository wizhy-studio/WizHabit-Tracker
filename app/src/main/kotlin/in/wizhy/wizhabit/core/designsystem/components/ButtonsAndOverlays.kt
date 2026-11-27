package `in`.wizhy.wizhabit.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme

data class NavBarItem(
    val routeId: String,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun WizHabitPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = WizHabitRadius.md,
        contentPadding = PaddingValues(horizontal = WizHabitSpacing.lg, vertical = WizHabitSpacing.sm),
        colors = ButtonDefaults.buttonColors(
            containerColor = WizHabitTheme.colors.primary,
            contentColor = WizHabitTheme.colors.onPrimary,
        ),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun WizHabitSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = WizHabitRadius.md,
        border = BorderStroke(1.dp, WizHabitTheme.colors.border),
        contentPadding = PaddingValues(horizontal = WizHabitSpacing.lg, vertical = WizHabitSpacing.sm),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = WizHabitTheme.colors.textPrimary,
        )
    }
}

@Composable
fun WizHabitBottomBar(
    items: List<NavBarItem>,
    selectedRouteId: String,
    onSelect: (String) -> Unit,
    onAddHabitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = WizHabitSpacing.md, vertical = WizHabitSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.weight(1f),
            shape = WizHabitRadius.xl,
            color = WizHabitTheme.colors.surfaceElevated,
            border = BorderStroke(1.dp, WizHabitTheme.colors.border),
            shadowElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val isSelected = item.routeId == selectedRouteId
                    val itemColor = if (isSelected) WizHabitTheme.colors.primaryContainer else WizHabitTheme.colors.surfaceElevated
                    val contentColor = if (isSelected) WizHabitTheme.colors.onPrimaryContainer else WizHabitTheme.colors.textSecondary

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(WizHabitRadius.lg)
                            .clickable(role = Role.Tab) { onSelect(item.routeId) }
                            .semantics {
                                selected = isSelected
                                contentDescription = item.label
                            },
                        shape = WizHabitRadius.lg,
                        color = itemColor,
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddHabitClick,
            shape = WizHabitRadius.lg,
            containerColor = WizHabitTheme.colors.accentLime,
            contentColor = WizHabitTheme.colors.onAccentLime,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            modifier = Modifier
                .size(56.dp)
                .semantics { contentDescription = "Add Habit" },
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add Habit",
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
fun WizHabitConfirmationDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "Cancel",
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = confirmLabel, color = WizHabitTheme.colors.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = dismissLabel, color = WizHabitTheme.colors.textSecondary)
            }
        },
        containerColor = WizHabitTheme.colors.surface,
    )
}

@Composable
fun WizHabitSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        Snackbar(
            snackbarData = data,
            shape = WizHabitRadius.md,
            containerColor = WizHabitTheme.colors.textPrimary,
            contentColor = WizHabitTheme.colors.background,
            actionColor = WizHabitTheme.colors.accentLime,
        )
    }
}
