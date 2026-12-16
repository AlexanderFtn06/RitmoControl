package com.faustino.ritmocontrol.ui.summary

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing

/**
 * Chips centrados para alternar entre el resumen por actividad y por categoría.
 * El seleccionado se rellena en teal; el resto usa una superficie suave.
 */
@Composable
fun SummaryViewModeChips(
    viewMode: SummaryViewMode,
    onEvent: (SummaryEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.base, vertical = Spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        SummaryViewModeChip(
            selected = viewMode == SummaryViewMode.BY_ACTIVITY,
            label = stringResource(R.string.summary_view_by_activity),
            onClick = {
                onEvent(SummaryEvent.ViewModeChanged(SummaryViewMode.BY_ACTIVITY))
            }
        )
        SummaryViewModeChip(
            selected = viewMode == SummaryViewMode.BY_CATEGORY,
            label = stringResource(R.string.summary_view_by_category),
            onClick = {
                onEvent(SummaryEvent.ViewModeChanged(SummaryViewMode.BY_CATEGORY))
            }
        )
    }
}

@Composable
private fun SummaryViewModeChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
        border = if (selected) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
    )
}

@Preview(name = "Chips · claro", showBackground = true)
@Composable
private fun SummaryViewModeChipsLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryViewModeChips(
                viewMode = SummaryViewMode.BY_ACTIVITY,
                onEvent = {}
            )
        }
    }
}

@Preview(
    name = "Chips · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SummaryViewModeChipsDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryViewModeChips(
                viewMode = SummaryViewMode.BY_ACTIVITY,
                onEvent = {}
            )
        }
    }
}
