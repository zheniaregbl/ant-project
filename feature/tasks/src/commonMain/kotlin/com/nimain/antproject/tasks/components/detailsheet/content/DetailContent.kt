package com.nimain.antproject.tasks.components.detailsheet.content

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.plus_svg
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyIllustration
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyStateLayout
import com.nimain.antproject.core.designsystem.components.layout.loading.LoadingStateLayout
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.SubtaskId
import com.nimain.antproject.tasks.components.detailsheet.DetailAction
import com.nimain.antproject.tasks.components.detailsheet.DetailSheetContent
import com.nimain.antproject.tasks.components.detailsheet.DetailUiState
import com.nimain.antproject.tasks.components.detailsheet.components.DetailTopBar
import com.nimain.antproject.tasks.components.detailsheet.components.actionsmenu.TaskActionsMenu
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun DetailContent(
    state: DetailUiState,
    listState: LazyListState,
    title: TextFieldState,
    description: TextFieldState,
    titleError: String?,
    canEdit: Boolean,
    onAction: (DetailAction) -> Unit,
    onNavigate: (DetailSheetContent) -> Unit,
    onRequestSubtaskDelete: (SubtaskId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        DetailTopBar(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal),
            leadingContent = {
                AntIconButton(
                    modifier = Modifier.rotate(45f),
                    icon = painterResource(Res.drawable.plus_svg),
                    contentDescription = "Закрыть",
                    onClick = onBack,
                )
            },
            trailingContent = {
                TaskActionsMenu(
                    enabled = canEdit,
                    onRequestDelete = { onNavigate(DetailSheetContent.ConfirmDeletion) },
                )
            },
        )
        Box(modifier = Modifier.weight(1f, fill = false)) {
            when (state) {
                is DetailUiState.Content ->
                    DetailEditor(
                        modifier = Modifier.fillMaxWidth(),
                        state = state,
                        listState = listState,
                        title = title,
                        description = description,
                        titleError = titleError,
                        canEdit = canEdit,
                        onAction = onAction,
                        onNavigate = onNavigate,
                        onRequestSubtaskDelete = onRequestSubtaskDelete,
                    )

                DetailUiState.Error ->
                    EmptyStateLayout(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                        illustration = EmptyIllustration.Inbox,
                        text = "Нет задачи",
                    )

                DetailUiState.Loading ->
                    LoadingStateLayout(modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp))
            }
        }
    }
}
