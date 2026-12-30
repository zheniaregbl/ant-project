package com.nimain.antproject.feature.tasks.time

import com.nimain.antproject.tasks.time.formatDueDateLabel
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DueDateFormatterTest {
    @Test
    fun formatsRelativeDatesAcrossNewYear() {
        val today = LocalDate(2026, 12, 31)

        assertEquals("Сегодня", formatDueDateLabel(today, today))
        assertEquals("Завтра", formatDueDateLabel(LocalDate(2027, 1, 1), today))
        assertEquals("Послезавтра", formatDueDateLabel(LocalDate(2027, 1, 2), today))
        assertEquals("3 янв 2027", formatDueDateLabel(LocalDate(2027, 1, 3), today))
    }
}
