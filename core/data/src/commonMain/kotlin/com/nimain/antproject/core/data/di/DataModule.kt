package com.nimain.antproject.core.data.di

import com.nimain.antproject.core.data.AppCoroutineScope
import com.nimain.antproject.core.data.repository.DefaultProjectRepository
import com.nimain.antproject.core.data.repository.DefaultTagRepository
import com.nimain.antproject.core.data.repository.DefaultTaskListRepository
import com.nimain.antproject.core.data.repository.DefaultTaskRepository
import com.nimain.antproject.core.data.repository.DefaultThemeSettingsRepository
import com.nimain.antproject.core.data.time.SystemCurrentDateProvider
import com.nimain.antproject.core.database.di.databaseModule
import com.nimain.antproject.core.domain.projects.ProjectRepository
import com.nimain.antproject.core.domain.settings.ThemeSettingsRepository
import com.nimain.antproject.core.domain.tags.TagRepository
import com.nimain.antproject.core.domain.tasks.repository.TaskListRepository
import com.nimain.antproject.core.domain.tasks.repository.TaskRepository
import com.nimain.antproject.core.domain.time.CurrentDateProvider
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.time.Clock

val dataModule =
    module {
        includes(
            databaseModule,
            settingsPlatformModule,
        )

        single { AppCoroutineScope() }
        single<Clock> { Clock.System }

        singleOf(::SystemCurrentDateProvider) bind CurrentDateProvider::class

        singleOf(::DefaultThemeSettingsRepository) bind ThemeSettingsRepository::class

        singleOf(::DefaultTaskRepository) bind TaskRepository::class
        singleOf(::DefaultTaskListRepository) bind TaskListRepository::class
        singleOf(::DefaultTagRepository) bind TagRepository::class
        singleOf(::DefaultProjectRepository) bind ProjectRepository::class
    }
