package com.faustino.ritmocontrol.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SummaryWeekHeader(
    weekStart: LocalDate,
    weekEnd: LocalDate,
    isCurrentWeek: Boolean,
    canGoNext: Boolean,
    onEvent: (SummaryEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onEvent(SummaryEvent.PreviousWeek) }) {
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = { onEvent(SummaryEvent.NextWeek) },
                enabled = canGoNext
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.summary_next_week)
                )
            }
        }
        if (!isCurrentWeek) {
            TextButton(
                onClick = { onEvent(SummaryEvent.CurrentWeek) },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(stringResource(R.string.summary_back_to_current_week))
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
