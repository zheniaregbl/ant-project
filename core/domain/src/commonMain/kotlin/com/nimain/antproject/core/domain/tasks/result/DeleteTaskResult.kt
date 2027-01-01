package com.nimain.antproject.core.domain.tasks.result

sealed interface DeleteTaskResult {
    data object Success : DeleteTaskResult

    data object Failure : DeleteTaskResult
}
