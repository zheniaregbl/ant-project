package com.nimain.antproject.tasks.di

import com.nimain.antproject.tasks.components.quickadd.QuickAddViewModel
import com.nimain.antproject.tasks.inbox.InboxViewModel
import com.nimain.antproject.tasks.today.TodayViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val tasksModule =
    module {
        viewModelOf(::InboxViewModel)
        viewModelOf(::TodayViewModel)
        viewModelOf(::QuickAddViewModel)
    }
