package com.nimain.antproject.core.data.di

import com.nimain.antproject.core.data.createTestDatabase
import com.nimain.antproject.core.domain.projects.ProjectRepository
import com.nimain.antproject.core.domain.tags.TagRepository
import com.nimain.antproject.core.domain.tasks.repository.TaskListRepository
import com.nimain.antproject.core.domain.tasks.repository.TaskRepository
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull

class DataModuleTest {
    @Test
    fun dataModuleResolvesAllRepositories() {
        val db = createTestDatabase()
        val application =
            koinApplication {
                modules(
                    dataModule,
                    module { single { db } },
                )
            }

        try {
            val koin = application.koin
            assertNotNull(koin.get<TaskRepository>())
            assertNotNull(koin.get<TaskListRepository>())
            assertNotNull(koin.get<ProjectRepository>())
            assertNotNull(koin.get<TagRepository>())
        } finally {
            application.close()
            db.close()
        }
    }
}
