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
import androidx.compose.ui.unit.dp
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyIllustration
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyStateLayout
import com.nimain.antproject.core.designsystem.components.layout.loading.LoadingStateLayout
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.tasks.components.detailsheet.DetailAction
import com.nimain.antproject.tasks.components.detailsheet.DetailUiState
import com.nimain.antproject.tasks.components.detailsheet.components.DetailTopBar

@Composable
internal fun DetailContent(
    state: DetailUiState,
    listState: LazyListState,
    title: TextFieldState,
    description: TextFieldState,
    titleError: String?,
    canEdit: Boolean,
    onAction: (DetailAction) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        DetailTopBar(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal),
            canEdit = canEdit,
            onDelete = onDelete,
            onBack = onBack,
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
