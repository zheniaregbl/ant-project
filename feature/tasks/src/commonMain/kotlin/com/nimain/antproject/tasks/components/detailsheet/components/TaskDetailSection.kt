package com.nimain.antproject.tasks.components.detailsheet.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nimain.antproject.core.designsystem.components.textfield.AntTextField
import com.nimain.antproject.core.designsystem.components.textfield.AntTextFieldVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

@Composable
internal fun TaskDetailSection(
    dueDate: LocalDate?,
    dueTime: LocalTime?,
    canEdit: Boolean,
    description: TextFieldState,
    onDueClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = AntTheme.spacing.screenHorizontal),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                    ),
        ) {
            DueRow(
                modifier =
                    Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .fillMaxWidth(),
                dueDate = dueDate,
                dueTime = dueTime,
                canEdit = canEdit,
                onClick = onDueClick,
            )
        }
        AntTextField(
            modifier =
                Modifier
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                    ).padding(horizontal = 18.dp, vertical = 16.dp),
            state = description,
            placeholder = "Описание задачи...",
            variant = AntTextFieldVariant.Plain,
            textStyle = MaterialTheme.typography.bodyMedium,
            enabled = canEdit,
        )
    }
}
