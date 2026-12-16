package com.faustino.ritmocontrol.ui.summary

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.common.formatDuration
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Encabezado destacado del Resumen: navegación entre semanas, rango de fechas
 * y total de la semana en tamaño grande (dígitos tabulares).
 */
@Composable
fun SummaryHeroCard(
    weekStart: LocalDate,
    weekEnd: LocalDate,
    isCurrentWeek: Boolean,
    canGoNext: Boolean,
    totalSeconds: Long,
    onEvent: (SummaryEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(Spacing.base)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onEvent(SummaryEvent.PreviousWeek) },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.summary_previous_week)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isCurrentWeek) {
                            stringResource(R.string.summary_current_week)
                        } else {
                            formatWeekRange(weekStart, weekEnd)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isCurrentWeek) {
                        Text(
                            text = formatWeekRange(weekStart, weekEnd),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = { onEvent(SummaryEvent.NextWeek) },
                    enabled = canGoNext,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                            alpha = 0.38f
                        )
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.summary_next_week)
                    )
                }
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
            Text(
                text = stringResource(R.string.summary_total_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(Spacing.xxs))
            Text(
                text = formatDuration(totalSeconds),
                style = MaterialTheme.typography.displaySmall,
                maxLines = 1
            )
            if (!isCurrentWeek) {
                Spacer(modifier = Modifier.height(Spacing.xs))
                TextButton(
                    onClick = { onEvent(SummaryEvent.CurrentWeek) },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text(stringResource(R.string.summary_back_to_current_week))
                }
            }
        }
    }
}

@Composable
private fun formatWeekRange(weekStart: LocalDate, weekEnd: LocalDate): String {
    val locale = Locale.getDefault()
    val (startText, endText) = when {
        weekStart.year == weekEnd.year && weekStart.month == weekEnd.month -> {
            weekStart.dayOfMonth.toString() to weekEnd.format(
                DateTimeFormatter.ofPattern("d MMM yyyy", locale)
            )
        }

        weekStart.year == weekEnd.year -> {
            weekStart.format(DateTimeFormatter.ofPattern("d MMM", locale)) to
                weekEnd.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
        }

        else -> {
            weekStart.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) to
                weekEnd.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
        }
    }

    return stringResource(R.string.summary_week_range, startText, endText)
}

@Preview(name = "Hero · semana actual · claro", showBackground = true)
@Composable
private fun SummaryHeroCurrentLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryHeroCard(
                weekStart = LocalDate.of(2026, 1, 5),
                weekEnd = LocalDate.of(2026, 1, 11),
                isCurrentWeek = true,
                canGoNext = false,
                totalSeconds = 12_600,
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Hero · semana actual · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SummaryHeroCurrentDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryHeroCard(
                weekStart = LocalDate.of(2026, 1, 5),
                weekEnd = LocalDate.of(2026, 1, 11),
                isCurrentWeek = true,
                canGoNext = false,
                totalSeconds = 12_600,
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(name = "Hero · semana pasada · claro", showBackground = true)
@Composable
private fun SummaryHeroPastLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryHeroCard(
                weekStart = LocalDate.of(2025, 12, 29),
                weekEnd = LocalDate.of(2026, 1, 4),
                isCurrentWeek = false,
                canGoNext = true,
                totalSeconds = 45_000,
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Hero · semana pasada · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SummaryHeroPastDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryHeroCard(
                weekStart = LocalDate.of(2025, 12, 29),
                weekEnd = LocalDate.of(2026, 1, 4),
                isCurrentWeek = false,
                canGoNext = true,
                totalSeconds = 45_000,
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}
