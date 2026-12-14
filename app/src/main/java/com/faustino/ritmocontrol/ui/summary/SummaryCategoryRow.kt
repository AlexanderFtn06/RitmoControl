package com.faustino.ritmocontrol.ui.summary

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.faustino.ritmocontrol.R

@Composable
fun SummaryCategoryRow(
    item: SummaryCategoryUi,
    weekTotalSeconds: Long,
    modifier: Modifier = Modifier
) {
    // "Sin categoría": nombre nulo y color neutro del tema.
    val name = item.name ?: stringResource(R.string.category_none)
    val color = item.color?.let { Color(it) } ?: MaterialTheme.colorScheme.outline

    SummaryRowContent(
        name = name,
        color = color,
        totalSeconds = item.totalSeconds,
        entryCount = item.entryCount,
        percentage = item.percentage,
        isArchived = item.isArchived,
        weekTotalSeconds = weekTotalSeconds,
        modifier = modifier
    )
}
