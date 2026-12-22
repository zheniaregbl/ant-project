package com.nimain.antproject.tasks.components.detailsheet.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.back_svg
import ant_project.feature.tasks.generated.resources.dots_svg
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.theme.AntTheme
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun DetailTopBar(
    canEdit: Boolean,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        AntIconButton(
            icon = painterResource(Res.drawable.back_svg),
            contentDescription = "Закрыть",
            onClick = onBack,
        )
        TaskActionsMenu(
            canEdit = canEdit,
            onDelete = onDelete,
        )
    }
}

@Composable
private fun TaskActionsMenu(
    canEdit: Boolean,
    onDelete: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        AntIconButton(
            icon = painterResource(Res.drawable.dots_svg),
            contentDescription = "Действия задачи",
            enabled = canEdit,
            onClick = { expanded = true },
        )
        DropdownMenu(
            expanded = expanded && canEdit,
            onDismissRequest = { expanded = false },
            modifier = Modifier.widthIn(min = 132.dp),
            shape = MaterialTheme.shapes.small,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 0.dp,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, AntTheme.colors.controlBorder),
        ) {
            DropdownMenuItem(
                modifier = Modifier.height(44.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                text = {
                    Text(
                        text = "Удалить",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                },
                onClick = {
                    expanded = false
                    onDelete()
                },
            )
        }
    }
}
