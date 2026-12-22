package com.nimain.antproject.tasks.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nimain.antproject.core.designsystem.components.bottomsheet.AntBottomSheet
import com.nimain.antproject.core.designsystem.components.bottomsheet.AntSheetItem
import com.nimain.antproject.core.designsystem.components.button.AntButton
import com.nimain.antproject.core.designsystem.components.button.AntButtonVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme

/**
 * @param id Стабильный уникальный идентификатор пункта в меню. По нему восстанавливается экран подтверждения.
 */
internal data class SheetAction(
    val id: String,
    val label: String,
    val destructive: Boolean = false,
    val confirmation: SheetActionConfirmation? = null,
    val onClick: () -> Unit,
)

internal data class SheetActionConfirmation(
    val title: String,
    val message: String,
)

internal fun taskDeleteConfirmation(title: String): SheetActionConfirmation =
    SheetActionConfirmation(
        title = "Удалить задачу?",
        message = "«$title» будет удалена без возможности восстановления.",
    )

internal fun taskActions(
    title: String,
    onDeleteConfirm: () -> Unit,
): List<SheetAction> =
    listOf(
        SheetAction(
            id = "delete-task",
            label = "Удалить",
            destructive = true,
            confirmation = taskDeleteConfirmation(title),
            onClick = onDeleteConfirm,
        ),
    )

internal fun projectActions(
    title: String,
    onRename: () -> Unit,
    onDeleteConfirm: () -> Unit,
): List<SheetAction> =
    listOf(
        SheetAction(
            id = "rename-project",
            label = "Переименовать",
            onClick = onRename,
        ),
        SheetAction(
            id = "delete-project",
            label = "Удалить",
            destructive = true,
            confirmation =
                SheetActionConfirmation(
                    title = "Удалить проект?",
                    message = "«$title» будет удален вместе с задачами без возможности восстановления.",
                ),
            onClick = onDeleteConfirm,
        ),
    )

internal fun subtaskActions(
    title: String,
    canEdit: Boolean,
    onRename: () -> Unit,
    onDeleteConfirm: () -> Unit,
): List<SheetAction> {
    val editable =
        listOf(
            SheetAction(
                id = "rename-subtask",
                label = "Переименовать",
                onClick = onRename,
            ),
        )
    val alwaysAvailable =
        listOf(
            SheetAction(
                id = "delete-subtask",
                label = "Удалить",
                destructive = true,
                confirmation =
                    SheetActionConfirmation(
                        title = "Удалить подзадачу?",
                        message = "«$title» будет удалена без возможности восстановления.",
                    ),
                onClick = onDeleteConfirm,
            ),
        )
    return if (canEdit) {
        editable + alwaysAvailable
    } else {
        alwaysAvailable
    }
}

@Composable
internal fun ActionsSheet(
    title: String,
    actions: List<SheetAction>,
    onDismiss: () -> Unit,
) {
    var confirmingActionId by rememberSaveable { mutableStateOf<String?>(null) }

    // Действие может открыть другой sheet. Сначала закрываем текущее меню.
    var actionAfterDismiss by remember { mutableStateOf<(() -> Unit)?>(null) }

    AntBottomSheet(
        onDismissRequest = {
            val action = actionAfterDismiss
            // Сбрасываем callback до вызова, чтобы повторное закрытие не запустило его снова.
            actionAfterDismiss = null
            onDismiss()
            action?.invoke()
        },
    ) { dismiss ->
        fun dismissWithAction(action: SheetAction) {
            if (actionAfterDismiss == null) {
                actionAfterDismiss = action.onClick
                dismiss()
            }
        }

        AnimatedContent(
            modifier = Modifier.padding(bottom = 20.dp),
            targetState = confirmingActionId,
            transitionSpec = {
                (
                    fadeIn(animationSpec = tween(180)) togetherWith
                        fadeOut(animationSpec = tween(120))
                ) using
                    SizeTransform(clip = true) { _, _ ->
                        tween(durationMillis = 280, easing = FastOutSlowInEasing)
                    }
            },
        ) { actionId ->
            val action = actions.firstOrNull { it.id == actionId }
            val confirmation = action?.confirmation
            if (action != null && confirmation != null) {
                ConfirmationContent(
                    confirmation = confirmation,
                    confirmLabel = action.label,
                    destructive = action.destructive,
                    onConfirm = { dismissWithAction(action) },
                    onCancel = dismiss,
                )
            } else {
                Menu(
                    title = title,
                    actions = actions,
                    onActionClick = { selected ->
                        if (selected.confirmation == null) {
                            dismissWithAction(selected)
                        } else if (actionAfterDismiss == null) {
                            confirmingActionId = selected.id
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun Menu(
    title: String,
    actions: List<SheetAction>,
    onActionClick: (SheetAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal, vertical = 12.dp),
        )
        actions.forEach { action ->
            key(action.id) {
                AntSheetItem(
                    text = action.label,
                    destructive = action.destructive,
                    onClick = { onActionClick(action) },
                )
            }
        }
    }
}

@Composable
internal fun ConfirmationContent(
    confirmation: SheetActionConfirmation,
    confirmLabel: String,
    destructive: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = AntTheme.spacing.screenHorizontal)
                .padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = confirmation.title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = confirmation.message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        AntButton(
            text = confirmLabel,
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            variant = if (destructive) AntButtonVariant.Destructive else AntButtonVariant.Primary,
        )
        AntButton(
            text = "Отменить",
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth(),
            variant = AntButtonVariant.Text,
        )
    }
}
