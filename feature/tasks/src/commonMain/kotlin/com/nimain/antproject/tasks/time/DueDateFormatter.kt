package com.nimain.antproject.tasks.time

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.number
import kotlinx.datetime.todayIn
import kotlin.time.Clock

internal fun formatRelativeDueDate(
    date: LocalDate?,
    today: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
): String {
    if (date == null) return ""
    return when (date.toEpochDays() - today.toEpochDays()) {
        0L -> "Сегодня"
        1L -> "Завтра"
        2L -> "Послезавтра"
        else -> ""
    }
}

internal fun formatDueDayMonth(
    date: LocalDate?,
    today: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
): String {
    if (date == null) return ""

    val dayMonth = "${date.day} ${monthNames[date.month.number - 1]}"
    return if (date.year == today.year) dayMonth else "$dayMonth ${date.year}"
}

internal fun formatDueDateLabel(
    date: LocalDate?,
    today: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
): String =
    when {
        date == null -> "Нет срока"
        else -> formatRelativeDueDate(date, today).ifEmpty { formatDueDayMonth(date, today) }
    }

internal fun formatDueTime(time: LocalTime): String = time.format(dueTimeFormat)

private val dueTimeFormat =
    LocalTime.Format {
        hour()
        chars(":")
        minute()
    }

private val monthNames =
    listOf("янв", "фев", "мар", "апр", "май", "июн", "июл", "авг", "сен", "окт", "ноя", "дек")
