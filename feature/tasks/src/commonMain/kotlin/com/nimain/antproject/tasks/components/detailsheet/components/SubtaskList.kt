package com.nimain.antproject.tasks.components.detailsheet.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.plus_svg
import com.nimain.antproject.core.designsystem.components.taskrow.TaskRow
import com.nimain.antproject.core.designsystem.components.taskrow.TaskRowModel
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.Subtask
import com.nimain.antproject.core.domain.tasks.model.SubtaskId
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun SubtaskList(
    subtasks: List<Subtask>,
    canEdit: Boolean,
    onAddSubtask: () -> Unit,
    onLongClickSubtask: (SubtaskId) -> Unit,
    onSubtaskCheckedChanged: (SubtaskId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "ПОДЗАДАЧИ",
                style = AntTheme.typography.meta,
                color = AntTheme.colors.textMuted,
            )
            if (subtasks.isNotEmpty()) {
                val doneCount = subtasks.count { it.isDone }
                Text(
                    text = "$doneCount / ${subtasks.size}",
                    style = AntTheme.typography.meta,
                    color = AntTheme.colors.textMuted,
                )
            }
        }
        subtasks.forEach {
            TaskRow(
                model =
                    TaskRowModel(
                        title = it.title,
                        isDone = it.isDone,
                    ),
                enabled = canEdit,
                onClick = {},
                onLongClick = { onLongClickSubtask(it.id) },
                onCheckedChange = { onSubtaskCheckedChanged(it.id) },
            )
        }
        AddSubtaskRow(
            canEdit = canEdit,
            onClick = onAddSubtask,
        )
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
                ).padding(horizontal = 7.dp, vertical = 14.dp),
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
