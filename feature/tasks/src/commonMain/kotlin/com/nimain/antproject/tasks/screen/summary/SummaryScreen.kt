package com.nimain.antproject.tasks.screen.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nimain.antproject.core.designsystem.theme.AntTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun SummaryScreen(
//    navigateToProject: (ProjectId) -> Unit = {},
//    navigateToTags: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<SummaryViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SummaryContent(
        modifier = modifier,
        state = state,
    )
}

@Composable
private fun SummaryContent(
    state: SummaryUiState,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(space = 10.dp, alignment = Alignment.CenterVertically),
        ) {
            Text("Summary screen\nProject count: ${state.projects.size}\nTags count: ${state.tagCount}")
        }
    }
}

@Composable
private fun SummaryContentCatalog() {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) {
        SummaryContent(
            state =
                SummaryUiState(
                    projects = emptyList(),
                    tagCount = 0,
                ),
        )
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
