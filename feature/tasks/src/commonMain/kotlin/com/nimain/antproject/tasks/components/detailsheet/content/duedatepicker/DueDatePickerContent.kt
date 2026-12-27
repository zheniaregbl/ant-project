package com.nimain.antproject.tasks.components.detailsheet.content.duedatepicker

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.back_svg
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.tasks.components.detailsheet.components.DetailTopBar
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun DueDatePickerContent(
    dueDate: LocalDate?,
    dueTime: LocalTime?,
    onDueDateChange: (LocalDate?) -> Unit,
    onDueTimeChange: (LocalTime?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCalendar by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth().padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DetailTopBar(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal),
            leadingContent = {
                AntIconButton(
                    icon = painterResource(Res.drawable.back_svg),
                    contentDescription = if (showCalendar) "Назад к выбору срока" else "Назад к задаче",
                    onClick = { if (showCalendar) showCalendar = false else onBack() },
                )
            },
            title = if (showCalendar) "Другая дата" else "Срок",
        )
        AnimatedContent(
            targetState = showCalendar,
            modifier = Modifier.fillMaxWidth(),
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
                DueCalendarContent(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AntTheme.spacing.screenHorizontal),
                    dueDate = dueDate,
                    onDatePicked = { date ->
                        if (showCalendar) {
                            showCalendar = false
                            onDueDateChange(date)
                        }
                    },
                )
            } else {
                DueOptionsContent(
                    date = dueDate,
                    time = dueTime,
                    onDateChange = onDueDateChange,
                    onTimeChange = onDueTimeChange,
                    onOpenCalendar = { showCalendar = true },
                )
            }
        }
    }
}
