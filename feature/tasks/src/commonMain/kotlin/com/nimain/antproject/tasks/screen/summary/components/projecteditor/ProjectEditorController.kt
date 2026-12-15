package com.nimain.antproject.tasks.screen.summary.components.projecteditor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

class ProjectEditorController {
    var mode: ProjectEditorMode? by mutableStateOf(null)
        private set

    fun open(mode: ProjectEditorMode) {
        if (this.mode == null) this.mode = mode
    }

    fun close() {
        mode = null
    }
}

val LocalProjectEditorController =
    staticCompositionLocalOf<ProjectEditorController> {
        error("ProjectEditorController is missing")
    }
