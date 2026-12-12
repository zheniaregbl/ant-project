package com.nimain.antproject.tasks.screen.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nimain.antproject.core.designsystem.components.bottomsheet.AntBottomSheet
import com.nimain.antproject.core.designsystem.components.button.AntButton
import com.nimain.antproject.core.designsystem.components.button.AntButtonSize
import com.nimain.antproject.core.designsystem.components.textfield.AntTextField
import com.nimain.antproject.core.designsystem.components.textfield.AntTextFieldVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.SubtaskId
import kotlinx.coroutines.flow.first

@Composable
internal fun SubtaskTitleSheet(
    header: String,
    initialTitle: String,
    submitLabel: String,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = rememberTextFieldState(initialText = initialTitle)

    val currentOnSubmit by rememberUpdatedState(onSubmit)
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    AntBottomSheet(
        onDismissRequest = currentOnDismiss,
        modifier = modifier,
    ) { dismiss ->
        val focusRequester = remember { FocusRequester() }
        val windowInfo = LocalWindowInfo.current
        val keyboardController = LocalSoftwareKeyboardController.current

        LaunchedEffect(focusRequester, windowInfo) {
            // Ждём фокуса окна sheet, чтобы клавиатура открылась для его поля.
            snapshotFlow { windowInfo.isWindowFocused }.first { it }
            focusRequester.requestFocus()
            keyboardController?.show()
        }

        SubtaskTitleSheetContent(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal)
                    .padding(bottom = 20.dp),
            header = header,
            title = title,
            submitLabel = submitLabel,
            titleModifier = Modifier.focusRequester(focusRequester),
            onSubmit = {
                val name = title.text.toString().trim()
                if (name.isNotEmpty()) {
                    currentOnSubmit(name)
                    dismiss()
                }
            },
        )
    }
}

internal sealed interface SubtaskTitleMode {
    data object Closed : SubtaskTitleMode

    data object Add : SubtaskTitleMode

    data class Rename(
        val id: SubtaskId,
    ) : SubtaskTitleMode
}

@Composable
private fun SubtaskTitleSheetContent(
    header: String,
    title: TextFieldState,
    submitLabel: String,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = header,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        AntTextField(
            modifier = titleModifier.padding(vertical = 10.dp),
            state = title,
            placeholder = "Название подзадачи",
            variant = AntTextFieldVariant.Plain,
            textStyle =
                MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                ),
        )
        AntButton(
            text = submitLabel,
            onClick = onSubmit,
            size = AntButtonSize.Large,
            enabled = title.text.isNotBlank(),
        )
    }
}

@Composable
private fun SubtaskTitleSheetContentCatalog() {
    Surface(color = AntTheme.colors.bottomSheet) {
        SubtaskTitleSheetContent(
            header = "Добавление подзадачи",
            title = rememberTextFieldState(),
            submitLabel = "Добавить",
            onSubmit = {},
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal),
        )
    }
}

@Preview
@Composable
private fun SubtaskTitleSheetContentLightPreview() {
    AntTheme(darkTheme = false) { SubtaskTitleSheetContentCatalog() }
}

@Preview
@Composable
private fun SubtaskTitleSheetContentDarkPreview() {
    AntTheme(darkTheme = true) { SubtaskTitleSheetContentCatalog() }
}
