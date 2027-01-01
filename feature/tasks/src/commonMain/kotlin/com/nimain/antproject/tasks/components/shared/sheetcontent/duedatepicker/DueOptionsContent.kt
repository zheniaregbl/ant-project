package com.nimain.antproject.tasks.components.shared.sheetcontent.duedatepicker

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.back_svg
import com.nimain.antproject.core.designsystem.components.AntListItem
import com.nimain.antproject.core.designsystem.components.button.AntButton
import com.nimain.antproject.core.designsystem.components.button.AntButtonVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.tasks.components.shared.DetailDivider
import com.nimain.antproject.tasks.time.LocalCurrentDate
import com.nimain.antproject.tasks.time.formatDueDateLabel
import com.nimain.antproject.tasks.time.formatDueDayMonth
import com.nimain.antproject.tasks.time.formatDueTime
import dev.darkokoa.datetimewheelpicker.WheelTimePicker
import dev.darkokoa.datetimewheelpicker.core.WheelPickerDefaults
import dev.darkokoa.datetimewheelpicker.core.WheelRows
import dev.darkokoa.datetimewheelpicker.core.format.TimeFormat
import dev.darkokoa.datetimewheelpicker.core.format.timeFormatter
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.painterResource

@Suppress("MagicNumber")
private val DefaultTime = LocalTime(12, 0)

@Composable
internal fun DueOptionsContent(
    date: LocalDate?,
    time: LocalTime?,
    onDateChange: (LocalDate?) -> Unit,
    onTimeChange: (LocalTime?) -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = LocalCurrentDate.current
    val defaultDateList =
        listOf(
            today,
            today.plus(1L, DateTimeUnit.DAY),
            today.plus(2L, DateTimeUnit.DAY),
        )
    val customDate = date?.takeUnless { it in defaultDateList }

    Column(modifier = modifier.fillMaxWidth()) {
        defaultDateList.forEach {
            DateRow(
                date = it,
                isSelected = date == it,
                onClick = { onDateChange(it) },
            )
            DetailDivider(modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal))
        }
        CustomDateRow(
            date = customDate,
            onClick = onOpenCalendar,
        )
        DetailDivider(modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal))
        DateRow(
            date = null,
            isSelected = date == null,
            onClick = { onDateChange(null) },
        )
        AnimatedVisibility(
            visible = date != null,
            enter = fadeIn(tween(180)) + expandVertically(tween(280)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(280)),
        ) {
            Column {
                DetailDivider(modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal))
                TimeRow(
                    time = time,
                    onTimeChange = onTimeChange,
                )
            }
        }
    }
}

@Composable
private fun DateRow(
    date: LocalDate?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = LocalCurrentDate.current
    AntListItem(
        modifier = modifier.fillMaxWidth(),
        title = if (date == null) "Без срока" else formatDueDateLabel(date, today),
        onClick = onClick,
        horizontalContentPadding = AntTheme.spacing.screenHorizontal,
        trailingContent = {
            Row(
                modifier = Modifier.fillMaxWidth(0.65f),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (date != null) {
                    Text(
                        text = formatDueDayMonth(date, today),
                        style = AntTheme.typography.meta.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
    )
}

@Composable
private fun CustomDateRow(
    date: LocalDate?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = LocalCurrentDate.current

    AntListItem(
        modifier = modifier.fillMaxWidth(),
        title = "Другая дата",
        onClick = onClick,
        horizontalContentPadding = AntTheme.spacing.screenHorizontal,
        trailingContent = {
            Row(
                modifier = Modifier.fillMaxWidth(0.65f),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (date != null) {
                    Text(
                        text = formatDueDayMonth(date, today),
                        style = AntTheme.typography.meta.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (date != null) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    Icon(
                        modifier =
                            Modifier
                                .rotate(180f)
                                .size(14.dp),
                        painter = painterResource(Res.drawable.back_svg),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    )
}

@Suppress("LongMethod")
@Composable
private fun TimeRow(
    time: LocalTime?,
    onTimeChange: (LocalTime?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showTimeWheel by remember { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AntListItem(
            title = "Время",
            onClick = {
                if (!showTimeWheel && time == null) {
                    onTimeChange(DefaultTime)
                }
                showTimeWheel = !showTimeWheel
            },
            horizontalContentPadding = AntTheme.spacing.screenHorizontal,
            trailingContent = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = time?.let(::formatDueTime) ?: "Не указано",
                        style = MaterialTheme.typography.bodyLarge,
                        color =
                            if (time == null) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                    )
                    Icon(
                        modifier =
                            Modifier
                                .rotate(180f)
                                .size(14.dp),
                        painter = painterResource(Res.drawable.back_svg),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
        AnimatedContent(
            modifier = Modifier.fillMaxWidth(),
            targetState = time.takeIf { showTimeWheel },
            contentKey = { it != null },
            contentAlignment = Alignment.TopCenter,
            transitionSpec = {
                (
                    fadeIn(animationSpec = tween(180)) togetherWith
                        fadeOut(animationSpec = tween(120))
                ) using
                    SizeTransform(clip = true) { _, _ ->
                        tween(durationMillis = 280, easing = FastOutSlowInEasing)
                    }
            },
        ) { wheelTime ->
            if (wheelTime != null) {
                TimeWheelSection(
                    modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal),
                    time = wheelTime,
                    onTimeChange = { if (showTimeWheel) onTimeChange(it) },
                    onClearTime = {
                        showTimeWheel = false
                        onTimeChange(null)
                    },
                )
            } else {
                Spacer(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun TimeWheelSection(
    time: LocalTime,
    onTimeChange: (LocalTime) -> Unit,
    onClearTime: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val rowHeight = 40.dp
        val visibleRows = 3
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Spacer(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
            )
            WheelTimePicker(
                modifier =
                    Modifier
                        .width(108.dp)
                        .height(rowHeight * visibleRows),
                startTime = time,
                timeFormatter = timeFormatter(timeFormat = TimeFormat.HOUR_24),
                rows = WheelRows.Count(visibleRows),
                textStyle =
                    MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Normal,
                    ),
                textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedTextStyle =
                    MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectorProperties = WheelPickerDefaults.selectorProperties(enabled = false),
                barrelProperties = WheelPickerDefaults.barrelProperties(rimAngle = 0f, fadeStrength = 0f),
                onSnappedTime = { onTimeChange(it) },
            )
        }
        AntButton(
            modifier = Modifier.fillMaxWidth(),
            text = "Убрать",
            onClick = onClearTime,
            variant = AntButtonVariant.Text,
        )
    }
}
