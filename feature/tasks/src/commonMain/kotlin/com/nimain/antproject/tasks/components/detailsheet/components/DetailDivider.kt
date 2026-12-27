package com.nimain.antproject.tasks.components.detailsheet.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nimain.antproject.core.designsystem.theme.AntTheme

@Composable
internal fun DetailDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = AntTheme.spacing.screenHorizontal),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}
