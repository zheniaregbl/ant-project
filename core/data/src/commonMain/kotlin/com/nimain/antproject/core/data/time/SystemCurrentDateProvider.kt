package com.nimain.antproject.core.data.time

import com.nimain.antproject.core.domain.time.CurrentDateProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

internal class SystemCurrentDateProvider(
    private val clock: Clock,
) : CurrentDateProvider {
    override fun observeCurrentDate(): Flow<LocalDate> =
        flow {
            while (true) {
                val zone = TimeZone.currentSystemDefault()
                val today = clock.now().toLocalDateTime(zone).date
                emit(today)
                val nextDayStart = today.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone)
                delay(minOf(30.seconds, nextDayStart - clock.now()))
            }
        }.distinctUntilChanged()
}
