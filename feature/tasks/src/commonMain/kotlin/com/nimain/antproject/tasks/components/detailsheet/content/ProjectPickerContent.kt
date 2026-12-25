package com.nimain.antproject.tasks.components.detailsheet.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.back_svg
import com.nimain.antproject.core.designsystem.components.AntListItem
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.projects.model.ProjectListItem
import com.nimain.antproject.tasks.components.detailsheet.components.DetailTopBar
import org.jetbrains.compose.resources.painterResource

@Suppress("LongMethod")
@Composable
internal fun ProjectPickerContent(
    projects: List<ProjectListItem>,
    selectedProjectId: ProjectId?,
    onProjectSelected: (ProjectId?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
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
                    contentDescription = "Назад",
                    onClick = onBack,
                )
            },
            title = "Проект",
        )
        val dividerModifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal)
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 10.dp),
        ) {
            item {
                AntListItem(
                    modifier = Modifier.fillMaxWidth(),
                    title = "Входящие",
                    onClick = { onProjectSelected(null) },
                    horizontalContentPadding = AntTheme.spacing.screenHorizontal,
                    trailingContent = {
                        if (selectedProjectId == null) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                )
                Divider(modifier = dividerModifier)
            }
            itemsIndexed(projects) { index, project ->
                AntListItem(
                    modifier = Modifier.fillMaxWidth(),
                    title = project.title,
                    onClick = { onProjectSelected(project.id) },
                    horizontalContentPadding = AntTheme.spacing.screenHorizontal,
                    trailingContent = {
                        if (selectedProjectId == project.id) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                )
                if (index != projects.lastIndex) {
                    Divider(modifier = dividerModifier)
                }
            }
        }
    }
}

@Composable
private fun Divider(modifier: Modifier = Modifier) {
    Spacer(
        modifier =
            modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(color = MaterialTheme.colorScheme.outlineVariant),
    )
}
