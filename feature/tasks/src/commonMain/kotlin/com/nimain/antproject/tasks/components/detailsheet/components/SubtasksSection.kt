package com.nimain.antproject.tasks.components.detailsheet.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.plus_svg
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.Subtask
import com.nimain.antproject.core.domain.tasks.model.SubtaskId
import com.nimain.antproject.tasks.components.detailsheet.DetailAction
import com.nimain.antproject.tasks.components.shared.DetailDivider
import org.jetbrains.compose.resources.painterResource

@Suppress("LongMethod")
@Composable
internal fun SubtasksSection(
    subtasks: List<Subtask>,
    canEdit: Boolean,
    onAction: (DetailAction) -> Unit,
    onRequestDelete: (SubtaskId) -> Unit,
    modifier: Modifier = Modifier,
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal)
                    .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "ПОДЗАДАЧИ",
                style = AntTheme.typography.meta,
                color = AntTheme.colors.textMuted,
            )
            if (subtasks.isNotEmpty()) {
                Text(
                    text = "${subtasks.count { it.isDone }} / ${subtasks.size}",
                    style = AntTheme.typography.meta,
                    color = AntTheme.colors.textMuted,
                )
            }
        }
        subtasks.forEach { subtask ->
            key(subtask.id) {
                if (canEdit && !subtask.isDone && editingId == subtask.id.value) {
                    SubtaskTitleEditor(
                        initialTitle = subtask.title,
                        onCancel = { editingId = null },
                        onConfirm = { title ->
                            if (title != subtask.title) {
                                onAction(DetailAction.SubtaskRenamed(subtask.id, title))
                            }
                            editingId = null
                        },
                        modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal),
                    )
                } else {
                    SubtaskRow(
                        subtask = subtask,
                        canEdit = canEdit,
                        onToggle = { onAction(DetailAction.SubtaskToggled(subtask.id)) },
                        onRename = {
                            adding = false
                            editingId = subtask.id.value
                        },
                        onRequestDelete = { onRequestDelete(subtask.id) },
                    )
                }
                DetailDivider(modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal))
            }
        }
        if (canEdit) {
            AddSubtaskControl(
                adding = adding,
                subtaskCount = subtasks.size,
                onOpen = {
                    editingId = null
                    adding = true
                },
                onCancel = { adding = false },
                onAdd = { title ->
                    adding = false
                    onAction(DetailAction.SubtaskCreated(title))
                },
            )
        }
    }
}

@Composable
private fun AddSubtaskControl(
    adding: Boolean,
    subtaskCount: Int,
    onOpen: () -> Unit,
    onCancel: () -> Unit,
    onAdd: (String) -> Unit,
) {
    val addButtonRequester = remember { BringIntoViewRequester() }
    var countBeforeAdd by remember { mutableStateOf<Int?>(null) }
    val addTransition = updateTransition(targetState = adding)

    addTransition.AnimatedContent(
        modifier = Modifier.fillMaxWidth(),
        transitionSpec = {
            (
                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
            ) using
                SizeTransform(clip = true) { _, _ ->
                    tween(durationMillis = 280, easing = FastOutSlowInEasing)
                }
        },
    ) { showEditor ->
        if (showEditor) {
            SubtaskTitleEditor(
                enabled = adding,
                onCancel = onCancel,
                onConfirm = { title ->
                    if (adding) {
                        countBeforeAdd = subtaskCount
                        onAdd(title)
                    }
                },
                modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal),
            )
        } else {
            val previousCount = countBeforeAdd
            val newSubtaskAppeared = previousCount != null && subtaskCount > previousCount
            val addButtonIsVisible = !adding && !addTransition.currentState && !addTransition.isRunning
            val shouldReveal = newSubtaskAppeared && addButtonIsVisible
            LaunchedEffect(shouldReveal) {
                if (shouldReveal) {
                    addButtonRequester.bringIntoView()
                    countBeforeAdd = null
                }
            }
            AddSubtaskRow(
                modifier = Modifier.bringIntoViewRequester(addButtonRequester),
                canEdit = !adding,
                onClick = onOpen,
            )
        }
    }
}

@Composable
private fun AddSubtaskRow(
    canEdit: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(
                    enabled = canEdit,
                    onClick = onClick,
                ).padding(horizontal = AntTheme.spacing.screenHorizontal, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(18.dp),
            painter = painterResource(Res.drawable.plus_svg),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
            text = "Добавить подзадачу",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
