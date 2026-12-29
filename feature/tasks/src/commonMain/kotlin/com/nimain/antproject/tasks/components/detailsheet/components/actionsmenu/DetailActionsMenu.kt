package com.nimain.antproject.tasks.components.detailsheet.components.actionsmenu

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.dots_svg
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButtonVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun DetailActionsMenu(
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    buttonVariant: AntIconButtonVariant = AntIconButtonVariant.Neutral,
    content: @Composable (dismiss: () -> Unit) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val dismiss = { expanded = false }

    Box(modifier = modifier) {
        AntIconButton(
            icon = painterResource(Res.drawable.dots_svg),
            contentDescription = contentDescription,
            enabled = enabled,
            variant = buttonVariant,
            onClick = { expanded = true },
        )
        DropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = dismiss,
            modifier = Modifier.widthIn(min = 132.dp),
            shape = MaterialTheme.shapes.small,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 0.dp,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, AntTheme.colors.controlBorder),
        ) {
            content(dismiss)
        }
    }
}
