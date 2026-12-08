package com.nimain.antproject.di

import com.nimain.antproject.core.data.di.dataModule
import com.nimain.antproject.tasks.detail.di.detailViewModel
import com.nimain.antproject.tasks.di.tasksModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

private val appModules =
    listOf(
        dataModule,
        tasksModule,
        detailViewModel,
    )

fun startAppKoin(platform: KoinAppDeclaration = {}) {
    startKoin {
        platform()
        modules(appModules)
    }
}
