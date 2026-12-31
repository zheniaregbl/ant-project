package com.nimain.antproject.tasks.components.detailsheet.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.back_svg
import com.nimain.antproject.core.designsystem.components.AntListItem
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.Priority
import com.nimain.antproject.tasks.components.detailsheet.components.color
import com.nimain.antproject.tasks.components.detailsheet.components.text
import com.nimain.antproject.tasks.components.shared.DetailDivider
import com.nimain.antproject.tasks.components.shared.TaskSheetTopBar
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun PriorityPickerContent(
    selectedPriority: Priority,
    onPriorityChange: (Priority) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TaskSheetTopBar(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal),
            leadingContent = {
                AntIconButton(
                    icon = painterResource(Res.drawable.back_svg),
                    contentDescription = "Назад к задаче",
                    onClick = onBack,
                )
            },
            title = "Приоритет",
        )
        PriorityList(
            selectedPriority = selectedPriority,
            onPriorityChange = onPriorityChange,
        )
    }
}

@Composable
private fun PriorityList(
    selectedPriority: Priority,
    onPriorityChange: (Priority) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Priority.entries.forEachIndexed { index, priority ->
            val isSelected = selectedPriority == priority
            AntListItem(
                modifier = Modifier.semantics { selected = isSelected },
                title = priority.text(),
                onClick = { onPriorityChange(priority) },
                horizontalContentPadding = AntTheme.spacing.screenHorizontal,
                leadingContent = {
                    Box(
                        modifier =
                            Modifier
                                .size(10.dp)
                                .background(
                                    color = priority.color(),
                                    shape = CircleShape,
                                ),
                    )
                },
                trailingContent = {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
            if (index != Priority.entries.lastIndex) {
                DetailDivider(modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal))
            }
        }
    }
}
