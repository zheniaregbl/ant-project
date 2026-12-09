package com.nimain.antproject.feature.tasks.fake.time

import com.nimain.antproject.core.domain.time.CurrentDateProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.LocalDate

internal class FakeCurrentDateProvider(
    initialDate: LocalDate,
) : CurrentDateProvider {
    private val date = MutableStateFlow(initialDate)

    fun setDate(value: LocalDate) {
        date.value = value
    }

    override fun observeCurrentDate(): Flow<LocalDate> = date.asStateFlow()
}
