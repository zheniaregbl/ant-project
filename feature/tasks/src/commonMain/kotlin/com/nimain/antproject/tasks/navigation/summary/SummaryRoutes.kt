package com.nimain.antproject.tasks.navigation.summary

import kotlinx.serialization.Serializable

@Serializable object SummaryGraph

@Serializable object Summary

@Serializable class ProjectTasks(
    val projectId: String,
)

@Serializable object Tags
