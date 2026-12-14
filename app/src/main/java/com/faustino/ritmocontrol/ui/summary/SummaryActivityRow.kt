package com.faustino.ritmocontrol.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun SummaryActivityRow(
    item: SummaryActivityUi,
    weekTotalSeconds: Long,
    modifier: Modifier = Modifier
) {
    SummaryRowContent(
        name = item.name,
        color = Color(item.color),
        totalSeconds = item.totalSeconds,
        entryCount = item.entryCount,
        percentage = item.percentage,
        isArchived = item.isArchived,
        weekTotalSeconds = weekTotalSeconds,
        modifier = modifier
    )
}
