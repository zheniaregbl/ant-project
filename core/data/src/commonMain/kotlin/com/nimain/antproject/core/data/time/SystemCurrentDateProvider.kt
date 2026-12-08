package com.nimain.antproject.core.data.time

import com.nimain.antproject.core.domain.time.CurrentDateProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

internal class SystemCurrentDateProvider(
    private val clock: Clock,
) : CurrentDateProvider {
    override fun observeCurrentDate(): Flow<LocalDate> =
        flow {
            while (true) {
                emit(clock.todayIn(TimeZone.currentSystemDefault()))
                delay(30.seconds)
            }
        }.distinctUntilChanged()
}
