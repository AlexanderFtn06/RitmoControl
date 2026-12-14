package com.faustino.ritmocontrol.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R

@Composable
fun SummaryViewModeChips(
    viewMode: SummaryViewMode,
    onEvent: (SummaryEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = viewMode == SummaryViewMode.BY_ACTIVITY,
            onClick = {
                onEvent(SummaryEvent.ViewModeChanged(SummaryViewMode.BY_ACTIVITY))
            },
            label = { Text(stringResource(R.string.summary_view_by_activity)) }
        )
        FilterChip(
            selected = viewMode == SummaryViewMode.BY_CATEGORY,
            onClick = {
                onEvent(SummaryEvent.ViewModeChanged(SummaryViewMode.BY_CATEGORY))
            },
            label = { Text(stringResource(R.string.summary_view_by_category)) }
        )
    }
}
