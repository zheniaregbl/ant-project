package com.nimain.antproject.tasks.components.quickadd

sealed interface QuickAddMode {
    data object Inbox : QuickAddMode

    data object Today : QuickAddMode

    data class Project(
        val projectId: String,
    ) : QuickAddMode
}
