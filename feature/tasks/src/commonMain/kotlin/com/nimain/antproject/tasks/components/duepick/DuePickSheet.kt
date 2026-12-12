package com.nimain.antproject.tasks.components.duepick

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.back_svg
import com.nimain.antproject.core.designsystem.components.bottomsheet.AntBottomSheet
import com.nimain.antproject.core.designsystem.components.button.AntButton
import com.nimain.antproject.core.designsystem.components.button.AntButtonVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.tasks.screen.detail.util.formatDueDayMonth
import com.nimain.antproject.tasks.screen.detail.util.formatRelativeDueDate
import dev.darkokoa.datetimewheelpicker.WheelTimePicker
import dev.darkokoa.datetimewheelpicker.core.WheelPickerDefaults
import dev.darkokoa.datetimewheelpicker.core.WheelRows
import dev.darkokoa.datetimewheelpicker.core.format.TimeFormat
import dev.darkokoa.datetimewheelpicker.core.format.timeFormatter
import kotlinx.coroutines.delay
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.painterResource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds

private const val CALENDAR_SELECTION_FEEDBACK_MILLIS = 140L

@Composable
fun DuePickSheet(
    dueDate: LocalDate?,
    dueTime: LocalTime?,
    onDismiss: () -> Unit,
    onChangeDate: (LocalDate?) -> Unit,
    onChangeTime: (LocalTime?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    var pickedDate by remember { mutableStateOf<LocalDate?>(null) }

    LaunchedEffect(showCalendar, pickedDate) {
        if (showCalendar && pickedDate != null) {
            delay(CALENDAR_SELECTION_FEEDBACK_MILLIS.milliseconds)
            showCalendar = false
        }
    }

    AntBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AnimatedContent(
            targetState = showCalendar,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal)
                    .padding(bottom = 20.dp),
            transitionSpec = {
                (
                    fadeIn(animationSpec = tween(180)) togetherWith
                        fadeOut(animationSpec = tween(120))
                ) using
                    SizeTransform(clip = true) { _, _ ->
                        tween(durationMillis = 280, easing = FastOutSlowInEasing)
                    }
            },
        ) { calendarVisible ->
            if (calendarVisible) {
                DueDateCalendar(
                    modifier = Modifier.fillMaxWidth(),
                    dueDate = pickedDate ?: dueDate,
                    onBack = { showCalendar = false },
                    onDatePicked = { date ->
                        if (showCalendar && pickedDate == null) {
                            pickedDate = date
                            onChangeDate(date)
                        }
                    },
                )
            } else {
                DuePickSheetContent(
                    modifier = Modifier.fillMaxWidth(),
                    dueDate = dueDate,
                    dueTime = dueTime,
                    onChangeDate = onChangeDate,
                    onTimeChange = onChangeTime,
                    onShowDatePicker = {
                        pickedDate = null
                        showCalendar = true
                    },
                )
            }
        }
    }
}

@Suppress("LongMethod")
@Composable
private fun DuePickSheetContent(
    dueDate: LocalDate?,
    dueTime: LocalTime?,
    onChangeDate: (LocalDate?) -> Unit,
    onTimeChange: (LocalTime?) -> Unit,
    onShowDatePicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val defaultDateList =
        listOf(
            today,
            today.plus(1L, DateTimeUnit.DAY),
            today.plus(2L, DateTimeUnit.DAY),
        )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Срок",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            defaultDateList.forEach {
                DateRow(
                    date = it,
                    today = today,
                    isSelected = dueDate == it,
                    onClick = { onChangeDate(it) },
                )
            }
            ShowDatePickerRow(
                isSelected = !defaultDateList.contains(dueDate) && dueDate != null,
                onClick = onShowDatePicker,
            )
            DueOptionRow(
                title = "Без срока",
                isSelected = dueDate == null,
                onClick = { onChangeDate(null) },
            )
        }
        AnimatedContent(
            targetState = dueDate,
            contentKey = { it != null },
            transitionSpec = {
                (fadeIn() togetherWith fadeOut()).using(SizeTransform(clip = false))
            },
        ) { date ->
            if (date != null) {
                DueTimeSection(
                    dueTime = dueTime,
                    enabled = dueDate != null && dueTime == null,
                    onClick = { onTimeChange(LocalTime(12, 0)) },
                )
            }
        }
        AnimatedContent(
            targetState = dueTime,
            contentKey = { it != null },
            transitionSpec = {
                (fadeIn() togetherWith fadeOut()).using(SizeTransform(clip = false))
            },
        ) { time ->
            if (time != null) {
                TimeWheelSection(
                    dueTime = time,
                    onTimeChange = onTimeChange,
                )
            }
        }
    }
}

@Composable
private fun DueOptionRow(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: @Composable () -> Unit = {},
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .background(
                    color =
                        if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        },
                ).padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style =
                MaterialTheme.typography.bodyLarge.copy(
                    fontWeight =
                        if (isSelected) {
                            FontWeight.Medium
                        } else {
                            FontWeight.Normal
                        },
                ),
            color =
                if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
        )
        trailingContent()
    }
}

@Composable
private fun DateRow(
    date: LocalDate,
    today: LocalDate,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        DueOptionRow(
            title =
                formatRelativeDueDate(
                    date,
                    today,
                ),
            isSelected = isSelected,
            onClick = onClick,
            trailingContent = {
                Text(
                    text =
                        formatDueDayMonth(
                            date,
                            today,
                        ),
                    style = AntTheme.typography.meta.copy(fontSize = 12.sp),
                    color =
                        if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            },
        )
        Spacer(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(color = MaterialTheme.colorScheme.outlineVariant),
        )
    }
}

@Composable
private fun ShowDatePickerRow(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        DueOptionRow(
            title = "Другая дата...",
            isSelected = isSelected,
            onClick = onClick,
            trailingContent = {
                Icon(
                    modifier =
                        Modifier
                            .rotate(180f)
                            .size(14.dp),
                    painter = painterResource(Res.drawable.back_svg),
                    contentDescription = null,
                    tint =
                        if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            },
        )
        Spacer(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(color = MaterialTheme.colorScheme.outlineVariant),
        )
    }
}

@Composable
private fun DueTimeSection(
    dueTime: LocalTime?,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val dueTimeFormat =
        LocalTime.Format {
            hour()
            chars(":")
            minute()
        }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable(
                    enabled = enabled,
                    onClick = onClick,
                ).background(color = MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Время",
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = dueTime?.format(dueTimeFormat) ?: "Указать",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            if (dueTime == null) {
                Icon(
                    modifier =
                        Modifier
                            .rotate(180f)
                            .size(14.dp),
                    painter = painterResource(Res.drawable.back_svg),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun TimeWheelSection(
    dueTime: LocalTime,
    onTimeChange: (LocalTime?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.medium,
                ).padding(horizontal = 14.dp, vertical = 8.dp),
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
                startTime = dueTime,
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
            onClick = { onTimeChange(null) },
            variant = AntButtonVariant.Text,
        )
    }
}

@Composable
private fun DuePickSheetContentCatalog() {
    var dueDate by remember { mutableStateOf<LocalDate?>(Clock.System.todayIn(TimeZone.currentSystemDefault())) }
    var dueTime by remember { mutableStateOf<LocalTime?>(LocalTime(18, 0)) }

    Surface(color = AntTheme.colors.bottomSheet) {
        DuePickSheetContent(
            dueDate = dueDate,
            dueTime = dueTime,
            onChangeDate = { dueDate = it },
            onTimeChange = { dueTime = it },
            onShowDatePicker = {},
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal)
                    .padding(bottom = 20.dp),
        )
    }
}

@Preview
@Composable
private fun DuePickSheetContentLightPreview() {
    AntTheme(darkTheme = false) { DuePickSheetContentCatalog() }
}

@Preview
@Composable
private fun DuePickSheetContentDarkPreview() {
    AntTheme(darkTheme = true) { DuePickSheetContentCatalog() }
}
