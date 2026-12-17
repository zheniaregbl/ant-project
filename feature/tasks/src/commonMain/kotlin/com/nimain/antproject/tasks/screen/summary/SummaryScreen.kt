package com.nimain.antproject.tasks.screen.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.back_svg
import ant_project.feature.tasks.generated.resources.moon_svg
import ant_project.feature.tasks.generated.resources.sun_svg
import com.nimain.antproject.core.designsystem.components.AntCaption
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.components.layout.LocalBottomBarPadding
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.designsystem.theme.LocalIsDarkTheme
import com.nimain.antproject.core.designsystem.theme.LocalThemeController
import com.nimain.antproject.core.designsystem.theme.ThemeController
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.projects.model.ProjectListItem
import com.nimain.antproject.tasks.components.ActionsSheet
import com.nimain.antproject.tasks.components.projectActions
import com.nimain.antproject.tasks.screen.summary.components.projecteditor.LocalProjectEditorController
import com.nimain.antproject.tasks.screen.summary.components.projecteditor.ProjectEditorMode
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun SummaryScreen(
    navigateToProject: (ProjectId) -> Unit,
    navigateToTags: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<SummaryViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    SummaryContent(
        modifier = modifier,
        state = state,
        navigateToProject = navigateToProject,
        navigateToTags = navigateToTags,
        onDeleteConfirm = { viewModel.onDeleteProjectConfirmed(it) },
    )
}

@Composable
private fun SummaryContent(
    state: SummaryUiState,
    navigateToProject: (ProjectId) -> Unit,
    navigateToTags: () -> Unit,
    onDeleteConfirm: (ProjectId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { padding ->
        val top = padding.calculateTopPadding()

        Column(modifier = Modifier.fillMaxSize()) {
            HeaderSection(
                modifier = Modifier.padding(top = top),
                state = state,
            )
            Text(
                modifier =
                    Modifier
                        .padding(top = 14.dp)
                        .padding(horizontal = AntTheme.spacing.screenHorizontal),
                text = "Обзор",
                style = MaterialTheme.typography.displayMedium,
            )
            SummaryList(
                modifier =
                    Modifier
                        .padding(horizontal = AntTheme.spacing.screenHorizontal)
                        .padding(top = 10.dp),
                state = state,
                navigateToProject = navigateToProject,
                navigateToTags = navigateToTags,
                onDeleteConfirm = onDeleteConfirm,
            )
        }
    }
}

@Composable
private fun HeaderSection(
    state: SummaryUiState,
    modifier: Modifier = Modifier,
) {
    val themeController = LocalThemeController.current
    val isDarkTheme = LocalIsDarkTheme.current

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = AntTheme.spacing.screenHorizontal),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val countText = "${state.projects.size} проектов"
        if (state.projects.isNotEmpty()) AntCaption(text = countText) else Spacer(Modifier)
        AntIconButton(
            icon =
                painterResource(
                    if (isDarkTheme) Res.drawable.sun_svg else Res.drawable.moon_svg,
                ),
            contentDescription = "Переключить тему",
            onClick = themeController::toggleTheme,
        )
    }
}

@Composable
private fun SummaryList(
    state: SummaryUiState,
    navigateToProject: (ProjectId) -> Unit,
    navigateToTags: () -> Unit,
    onDeleteConfirm: (ProjectId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val editorController = LocalProjectEditorController.current
    var menuProjectId by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding =
            PaddingValues(
                top = 14.dp,
                bottom = 30.dp + LocalBottomBarPadding.current,
            ),
    ) {
        item {
            SummaryRow(
                modifier =
                    Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .background(color = MaterialTheme.colorScheme.surfaceContainerHigh),
                title = "Теги",
                count = state.tagCount,
                onClick = navigateToTags,
            )
        }
        item {
            ProjectList(
                modifier =
                    Modifier
                        .padding(top = 18.dp)
                        .fillMaxWidth(),
                projects = state.projects,
                onProjectClick = navigateToProject,
                onLongClickProject = { menuProjectId = it.value },
            )
        }
    }

    val menuProject = state.projects.find { it.id.value == menuProjectId }

    if (menuProject != null) {
        ActionsSheet(
            title = menuProject.title,
            actions =
                projectActions(
                    title = menuProject.title,
                    onRename = { editorController.open(ProjectEditorMode.Rename(menuProject.id, menuProject.title)) },
                    onDeleteConfirm = { onDeleteConfirm(menuProject.id) },
                ),
            onDismiss = { menuProjectId = null },
        )
    }
}

@Composable
private fun SummaryRow(
    title: String,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: () -> Unit = {},
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                ).padding(18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = title,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.width(20.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = count.toString(),
                style = AntTheme.typography.meta,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Icon(
                modifier =
                    Modifier
                        .rotate(180f)
                        .size(14.dp),
                painter = painterResource(Res.drawable.back_svg),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ProjectList(
    projects: List<ProjectListItem>,
    onProjectClick: (ProjectId) -> Unit,
    onLongClickProject: (ProjectId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "ПРОЕКТЫ",
            style = AntTheme.typography.meta,
            color = AntTheme.colors.textMuted,
        )
        if (projects.isNotEmpty()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = MaterialTheme.shapes.medium,
                        ),
            ) {
                projects.forEachIndexed { index, item ->
                    SummaryRow(
                        modifier = Modifier.clip(MaterialTheme.shapes.medium),
                        title = item.title,
                        count = item.activeTaskCount,
                        onClick = { onProjectClick(item.id) },
                        onLongClick = { onLongClickProject(item.id) },
                    )
                    if (index < projects.lastIndex) {
                        Spacer(
                            modifier =
                                Modifier
                                    .padding(start = 18.dp)
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(color = MaterialTheme.colorScheme.outlineVariant),
                        )
                    }
                }
            }
        } else {
            NoProjectMessage()
        }
    }
}

@Composable
private fun NoProjectMessage(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
    ) {
        Text(
            text = "Пока нет проектов",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private object PreviewThemeController : ThemeController {
    override fun toggleTheme() = Unit
}

@Composable
private fun SummaryContentCatalog() {
    CompositionLocalProvider(LocalThemeController provides PreviewThemeController) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background) {
            SummaryContent(
                state =
                    SummaryUiState(
                        projects =
                            listOf(
                                ProjectListItem(
                                    id = ProjectId("project-1"),
                                    title = "Проект 1",
                                    2,
                                ),
                                ProjectListItem(
                                    id = ProjectId("project-1"),
                                    title =
                                        "Очень длинное название проекта, которое занимает " +
                                            "несколько строк и позволяет проверить отображение многоточия",
                                    2,
                                ),
                            ),
                        tagCount = 0,
                    ),
                navigateToProject = {},
                navigateToTags = {},
                onDeleteConfirm = {},
            )
        }
    }
}

@Preview
@Composable
private fun SummaryContentLightPreview() {
    AntTheme(darkTheme = false) { SummaryContentCatalog() }
}

@Preview
@Composable
private fun SummaryContentDarkPreview() {
    AntTheme(darkTheme = true) { SummaryContentCatalog() }
}
