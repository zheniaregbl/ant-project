package com.nimain.antproject.core.data.repository

import com.nimain.antproject.core.data.mapper.toItem
import com.nimain.antproject.core.data.mapper.toModel
import com.nimain.antproject.core.data.mapper.toProjectId
import com.nimain.antproject.core.data.mapper.toUuid
import com.nimain.antproject.core.data.util.normalizedTitle
import com.nimain.antproject.core.database.dao.ProjectDao
import com.nimain.antproject.core.database.entity.ProjectEntity
import com.nimain.antproject.core.domain.common.exception.ProjectNotFoundException
import com.nimain.antproject.core.domain.projects.ProjectRepository
import com.nimain.antproject.core.domain.projects.model.Project
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.projects.model.ProjectListItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class DefaultProjectRepository(
    private val projectDao: ProjectDao,
    private val clock: Clock,
) : ProjectRepository {
    private fun now() = clock.now().toEpochMilliseconds()

    override fun observeProjects(): Flow<List<ProjectListItem>> =
        projectDao.observeProjects().map { list -> list.map { it.toItem() } }

    override fun observeProject(id: ProjectId): Flow<Project?> =
        projectDao.observeProject(id.toUuid()).map { it?.toModel() }

    override suspend fun createProject(title: String): ProjectId {
        val projectId = Uuid.generateV7()
        val timestamp = now()
        projectDao.insert(
            ProjectEntity(
                id = projectId,
                title = title,
                normalizedTitle = title.normalizedTitle(),
                createdAt = timestamp,
                updatedAt = timestamp,
                serverVersion = null,
                isDirty = true,
            ),
        )
        return projectId.toProjectId()
    }

    override suspend fun renameProject(
        id: ProjectId,
        title: String,
    ) {
        val updated =
            projectDao.updateTitle(
                id = id.toUuid(),
                title = title,
                normalizedTitle = title.normalizedTitle(),
                now = now(),
            )
        if (updated == 0) throw ProjectNotFoundException(id)
    }

    override suspend fun removeProject(id: ProjectId) {
        projectDao.deleteById(id = id.toUuid())
    }
}
