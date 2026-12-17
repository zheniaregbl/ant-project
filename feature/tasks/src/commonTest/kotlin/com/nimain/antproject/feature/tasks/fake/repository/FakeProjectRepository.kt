package com.nimain.antproject.feature.tasks.fake.repository

import com.nimain.antproject.core.domain.projects.ProjectRepository
import com.nimain.antproject.core.domain.projects.model.Project
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.projects.model.ProjectListItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.collections.emptyList

internal class FakeProjectRepository : ProjectRepository {
    val projects = MutableStateFlow<List<ProjectListItem>>(emptyList())
    val details = MutableStateFlow<Map<ProjectId, Project>>(emptyMap())
    val removedIds = mutableListOf<ProjectId>()
    var beforeRemove: suspend () -> Unit = {}

    override fun observeProjects(): Flow<List<ProjectListItem>> = projects

    override fun observeProject(id: ProjectId): Flow<Project?> = details.map { it[id] }

    override suspend fun removeProject(id: ProjectId) {
        removedIds += id
        beforeRemove()
        projects.update { items -> items.filterNot { it.id == id } }
        details.update { it - id }
    }

    override suspend fun createProject(title: String): ProjectId = error("Unexpected project creation")

    override suspend fun renameProject(
        id: ProjectId,
        title: String,
    ): Unit = error("Unexpected project rename")
}
