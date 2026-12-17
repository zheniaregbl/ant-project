package com.nimain.antproject.tasks.components.quickadd

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tasks.model.TaskDraft
import com.nimain.antproject.core.domain.tasks.repository.TaskRepository
import com.nimain.antproject.core.domain.tasks.result.CreateTaskResult
import com.nimain.antproject.core.domain.time.CurrentDateProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class QuickAddViewModel(
    private val repository: TaskRepository,
    private val currentDateProvider: CurrentDateProvider,
) : ViewModel() {
    val title = TextFieldState()

    var status: SubmitStatus by mutableStateOf(SubmitStatus.Idle)
        private set

    val canSubmit: Boolean
        get() =
            title.text.isNotBlank() &&
                (status == SubmitStatus.Idle || status == SubmitStatus.Failed)

    fun onSubmit(mode: QuickAddMode) {
        if (!canSubmit) return
        val text = title.text.toString().trim()
        status = SubmitStatus.Saving

        viewModelScope.launch {
            status =
                when (
                    val result =
                        repository.createTask(
                            draft =
                                TaskDraft(
                                    title = text,
                                    dueDate =
                                        if (mode ==
                                            QuickAddMode.Today
                                        ) {
                                            currentDateProvider.observeCurrentDate().first()
                                        } else {
                                            null
                                        },
                                ),
                            projectId = if (mode is QuickAddMode.Project) ProjectId(mode.projectId) else null,
                        )
                ) {
                    is CreateTaskResult.Success -> SubmitStatus.Created(result.taskId)
                    CreateTaskResult.Failure -> SubmitStatus.Failed
                }
        }
    }

    fun onCreatedHandled() {
        if (status is SubmitStatus.Created) {
            status = SubmitStatus.Idle
        }
        title.clearText()
    }
}
