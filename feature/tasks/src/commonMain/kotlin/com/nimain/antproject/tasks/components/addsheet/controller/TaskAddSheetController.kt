package com.nimain.antproject.tasks.components.addsheet.controller

interface TaskAddSheetController {
    fun open()

    fun register(onOpen: () -> Unit): Registration

    fun interface Registration {
        fun dispose()
    }
}
