package com.nimain.antproject.tasks.components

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
import kotlinx.coroutines.flow.first

@Composable
internal fun TitleInputSheet(
    header: String,
    initialTitle: String,
    submitLabel: String,
    placeholder: String,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissOnSubmit: Boolean = true,
    isSaving: Boolean = false,
    isSaved: Boolean = false,
    errorText: String? = null,
) {
    val title = rememberTextFieldState(initialText = initialTitle)

    val currentOnSubmit by rememberUpdatedState(onSubmit)
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    AntBottomSheet(
        onDismissRequest = currentOnDismiss,
        modifier = modifier,
        canDismiss = !isSaving,
    ) { dismiss ->
        val focusRequester = remember { FocusRequester() }
        val windowInfo = LocalWindowInfo.current
        val keyboardController = LocalSoftwareKeyboardController.current

        LaunchedEffect(isSaved) {
            if (isSaved) dismiss()
        }

        LaunchedEffect(focusRequester, windowInfo) {
            // Ждём фокуса окна sheet, чтобы клавиатура открылась для его поля.
            snapshotFlow { windowInfo.isWindowFocused }.first { it }
            focusRequester.requestFocus()
            keyboardController?.show()
        }

        TitleInputSheetContent(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal)
                    .padding(bottom = 20.dp),
            header = header,
            title = title,
            submitLabel = submitLabel,
            placeholder = placeholder,
            titleModifier = Modifier.focusRequester(focusRequester),
            enabled = !isSaving && !isSaved,
            errorText = errorText,
            onSubmit = {
                val name = title.text.toString().trim()
                if (name.isNotEmpty()) {
                    currentOnSubmit(name)
                    if (dismissOnSubmit) dismiss()
                }
            },
        )
    }
}

@Composable
private fun TitleInputSheetContent(
    header: String,
    title: TextFieldState,
    submitLabel: String,
    placeholder: String,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    enabled: Boolean = true,
    errorText: String? = null,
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
            placeholder = placeholder,
            variant = AntTextFieldVariant.Plain,
            enabled = enabled,
            errorText = errorText,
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
            enabled = enabled && title.text.isNotBlank(),
        )
    }
}

@Composable
private fun TitleInputSheetContentCatalog() {
    Surface(color = AntTheme.colors.bottomSheet) {
        TitleInputSheetContent(
            header = "Добавление проекта",
            title = rememberTextFieldState(),
            submitLabel = "Добавить",
            placeholder = "Название проекта",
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
private fun TitleInputSheetContentLightPreview() {
    AntTheme(darkTheme = false) { TitleInputSheetContentCatalog() }
}

@Preview
@Composable
private fun TitleInputSheetContentDarkPreview() {
    AntTheme(darkTheme = true) { TitleInputSheetContentCatalog() }
}
