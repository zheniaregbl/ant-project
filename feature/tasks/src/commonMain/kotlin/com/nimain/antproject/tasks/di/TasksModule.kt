package com.nimain.antproject.tasks.di

import com.nimain.antproject.tasks.components.addsheet.TaskAddViewModel
import com.nimain.antproject.tasks.components.detailsheet.DetailViewModel
import com.nimain.antproject.tasks.components.quickadd.QuickAddViewModel
import com.nimain.antproject.tasks.screen.inbox.InboxViewModel
import com.nimain.antproject.tasks.screen.projecttasks.ProjectTasksViewModel
import com.nimain.antproject.tasks.screen.summary.SummaryViewModel
import com.nimain.antproject.tasks.screen.summary.components.projecteditor.ProjectEditorViewModel
import com.nimain.antproject.tasks.screen.today.TodayViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val tasksModule =
    module {
        viewModelOf(::InboxViewModel)
        viewModelOf(::TodayViewModel)
        viewModelOf(::SummaryViewModel)
        viewModelOf(::DetailViewModel)
        viewModelOf(::ProjectTasksViewModel)
        viewModelOf(::QuickAddViewModel)
        viewModelOf(::TaskAddViewModel)
        viewModelOf(::ProjectEditorViewModel)
    }
