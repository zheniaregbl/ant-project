package com.nimain.antproject.tasks.components.addsheet.controller

import androidx.compose.runtime.staticCompositionLocalOf

val LocalTaskAddSheetController =
    staticCompositionLocalOf<TaskAddSheetController> {
        error("TaskAddSheetController is not provided")
    }
