package com.nimain.antproject.tasks.components.addsheet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nimain.antproject.core.designsystem.components.bottomsheet.AntBottomSheet
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.TaskDraft
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun TaskAddSheet(
    defaults: TaskAddDefaults,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<TaskAddViewModel>()
    val taskDraft by viewModel.taskDraft.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.onAction(TaskAddAction.StartDraft(defaults))
    }

    AntBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        TaskAddSheetContent(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal)
                    .padding(bottom = 20.dp),
            draft = taskDraft,
        )
    }
}

@Composable
private fun TaskAddSheetContent(
    draft: TaskDraft,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) { Text(text = "${draft.dueDate} : ${draft.projectId}") }
}
