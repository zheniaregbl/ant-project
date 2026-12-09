package com.nimain.antproject.tasks.time

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nimain.antproject.core.domain.time.CurrentDateProvider
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.koin.compose.koinInject
import kotlin.time.Clock

internal val LocalCurrentDate =
    compositionLocalOf<LocalDate> { error("LocalDate не передана") }

@Composable
internal fun ProvideCurrentDate(content: @Composable () -> Unit) {
    val dateProvider = koinInject<CurrentDateProvider>()
    val dateFlow = remember(dateProvider) { dateProvider.observeCurrentDate() }
    val today by dateFlow.collectAsStateWithLifecycle(
        initialValue = Clock.System.todayIn(TimeZone.currentSystemDefault()),
    )

    CompositionLocalProvider(
        LocalCurrentDate provides today,
        content = content,
    )
}
