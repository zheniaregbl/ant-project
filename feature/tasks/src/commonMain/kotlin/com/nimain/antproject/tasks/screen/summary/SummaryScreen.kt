package com.nimain.antproject.tasks.screen.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nimain.antproject.core.designsystem.theme.AntTheme

@Composable
internal fun SummaryScreen(
//    navigateToProject: (ProjectId) -> Unit = {},
//    navigateToTags: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    SummaryContent(modifier = modifier)
}

@Composable
private fun SummaryContent(
//    state: SummaryUiState,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(space = 10.dp, alignment = Alignment.CenterVertically),
        ) {
            Text("Summary screen")
        }
    }
}

@Composable
private fun SummaryContentCatalog() {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) {
        SummaryContent(
//            state = SummaryUiState(
//                projects = emptyList(),
//                tagCount = 0
//            )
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
