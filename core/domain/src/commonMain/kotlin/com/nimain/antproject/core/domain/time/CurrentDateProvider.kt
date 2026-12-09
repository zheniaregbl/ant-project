package com.nimain.antproject.core.domain.time

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface CurrentDateProvider {
    fun observeCurrentDate(): Flow<LocalDate>
}
