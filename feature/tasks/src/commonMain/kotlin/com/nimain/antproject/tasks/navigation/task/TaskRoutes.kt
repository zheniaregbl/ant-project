package com.nimain.antproject.tasks.navigation.task

import kotlinx.serialization.Serializable

@Serializable object TasksGraph

@Serializable object Inbox

@Serializable object Today

@Serializable class TaskDetail(
    val taskId: String,
)
