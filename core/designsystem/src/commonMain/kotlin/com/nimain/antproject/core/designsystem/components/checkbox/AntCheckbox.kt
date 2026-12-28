package com.nimain.antproject.core.designsystem.components.checkbox

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

private val CheckboxBorderWidth = 2.dp

@Composable
fun AntCheckbox(
    isDone: Boolean,
    color: Color,
    size: AntCheckboxSize,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier =
            modifier
                .size(size.size)
                .background(
                    color = if (isDone) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = CircleShape,
                ).then(
                    if (isDone) Modifier else Modifier.border(CheckboxBorderWidth, color, CircleShape),
                ).toggleable(
                    value = isDone,
                    enabled = enabled,
                    role = Role.Checkbox,
                    indication = null,
                    interactionSource = null,
                    onValueChange = { onClick() },
                ),
        contentAlignment = Alignment.Center,
    ) {
        if (isDone) {
            Icon(
                modifier = Modifier.size(10.dp),
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}
