package com.nimain.antproject.tasks.components.detailsheet.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.plus_svg
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButtonVariant
import com.nimain.antproject.core.designsystem.components.textfield.AntTextField
import com.nimain.antproject.core.designsystem.components.textfield.AntTextFieldVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun SubtaskTitleEditor(
    onCancel: () -> Unit,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialTitle: String = "",
    enabled: Boolean = true,
) {
    val state = rememberTextFieldState(initialText = initialTitle)
    val focusRequester = remember { FocusRequester() }
    val title = state.text.toString().trim()

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Row(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AntTextField(
            modifier =
                Modifier
                    .weight(1f)
                    .background(AntTheme.colors.fill, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .focusRequester(focusRequester),
            state = state,
            placeholder = "Название подзадачи",
            variant = AntTextFieldVariant.Plain,
            textStyle = MaterialTheme.typography.bodyLarge,
            lineLimits = TextFieldLineLimits.SingleLine,
            enabled = enabled,
        )
        AntIconButton(
            modifier = Modifier.rotate(45f),
            icon = painterResource(Res.drawable.plus_svg),
            contentDescription = "Отменить",
            variant = AntIconButtonVariant.Plain,
            enabled = enabled,
            onClick = onCancel,
        )
        AntIconButton(
            icon = rememberVectorPainter(Icons.Default.Check),
            contentDescription = "Сохранить подзадачу",
            variant = AntIconButtonVariant.Primary,
            enabled = enabled && title.isNotEmpty(),
            onClick = { onConfirm(title) },
        )
    }
}
