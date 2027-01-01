package com.nimain.antproject

import com.nimain.antproject.tasks.components.addsheet.controller.TaskAddSheetController

internal class DefaultTaskAddSheetController : TaskAddSheetController {
    private var handler: (() -> Unit)? = null

    override fun open() {
        handler?.invoke()
    }

    override fun register(onOpen: () -> Unit): TaskAddSheetController.Registration {
        val registeredHandler: () -> Unit = { onOpen() }
        handler = registeredHandler
        return TaskAddSheetController.Registration {
            if (handler === registeredHandler) {
                handler = null
            }
        }
    }
}
