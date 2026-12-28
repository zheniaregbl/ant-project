package com.nimain.antproject.tasks.components.detailsheet.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.flag_svg
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.Priority
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun PriorityChip(
    priority: Priority,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val contentColor =
        when {
            !enabled || priority == Priority.None -> MaterialTheme.colorScheme.onSurfaceVariant
            else -> priority.color()
        }
    Surface(
        modifier = modifier.heightIn(min = 36.dp),
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        border = BorderStroke(1.dp, AntTheme.colors.controlBorder),
        color = Color.Transparent,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(Res.drawable.flag_svg),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = if (priority == Priority.None) "Приоритет" else priority.text(),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        }
    }
}
