package com.nimain.antproject.tasks.components.detailsheet

internal enum class TaskDeletionState {
    Idle,
    Deleting,
    Deleted,
    Failed,
    ;

    val keepsConfirmationVisible: Boolean
        get() = this == Deleting || this == Deleted
}
