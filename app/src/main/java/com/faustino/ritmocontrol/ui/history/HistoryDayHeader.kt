package com.faustino.ritmocontrol.ui.history

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.common.formatDayHeader
import com.faustino.ritmocontrol.ui.common.formatDuration
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
import java.time.LocalDate

/**
 * Cabecera de un día del historial: fecha abreviada a la izquierda y total
 * del día en una píldora teal a la derecha.
 */
@Composable
fun HistoryDayHeader(
    day: HistoryDayUi,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatDayHeader(day.date),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Text(
                text = stringResource(
                    R.string.history_day_total,
                    formatDuration(day.totalSeconds)
                ),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(
                    horizontal = Spacing.sm,
                    vertical = Spacing.xxs
                ),
                maxLines = 1
            )
        }
    }
}

private fun previewDay(): HistoryDayUi = HistoryDayUi(
    date = LocalDate.of(2026, 1, 2),
    totalSeconds = 5_400,
    entries = emptyList()
)

@Preview(name = "Cabecera de día · claro", showBackground = true)
@Composable
private fun HistoryDayHeaderLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HistoryDayHeader(
                day = previewDay(),
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Cabecera de día · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun HistoryDayHeaderDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HistoryDayHeader(
                day = previewDay(),
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}
