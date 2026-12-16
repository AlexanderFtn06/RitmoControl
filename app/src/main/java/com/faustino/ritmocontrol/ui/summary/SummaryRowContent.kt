package com.faustino.ritmocontrol.ui.summary

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.common.formatDuration
import com.faustino.ritmocontrol.ui.common.rememberReducedMotionEnabled
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing

/**
 * Fila compartida por el resumen "Por actividad" y "Por categoría":
 * tarjeta con punto de color, nombre, registros, etiqueta de archivada,
 * duración, porcentaje y barra gruesa redondeada.
 */
@Composable
internal fun SummaryRowContent(
    name: String,
    color: Color,
    totalSeconds: Long,
    entryCount: Int,
    percentage: Int,
    isArchived: Boolean,
    weekTotalSeconds: Long,
    modifier: Modifier = Modifier
) {
    val fraction = if (weekTotalSeconds > 0) {
        (percentage / 100f).coerceIn(0f, 1f)
    } else {
        0f
    }
    val reducedMotion = rememberReducedMotionEnabled()
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 400),
        label = "summaryBar"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(modifier = Modifier.padding(Spacing.base)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(Spacing.base)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(modifier = Modifier.width(Spacing.sm))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = pluralStringResource(
                                R.plurals.summary_entry_count,
                                entryCount,
                                entryCount
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isArchived) {
                            Spacer(modifier = Modifier.width(Spacing.xs))
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ) {
                                Text(
                                    text = stringResource(R.string.activities_archived_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(
                                        horizontal = Spacing.xs,
                                        vertical = 2.dp
                                    )
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.width(Spacing.xs))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatDuration(totalSeconds),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.summary_percentage, percentage),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

@Preview(name = "Fila actividad · claro", showBackground = true)
@Composable
private fun SummaryActivityRowLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryRowContent(
                name = "Correr",
                color = Color(0xFF0D9488),
                totalSeconds = 7_200,
                entryCount = 2,
                percentage = 57,
                isArchived = false,
                weekTotalSeconds = 12_600,
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Fila actividad · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SummaryActivityRowDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryRowContent(
                name = "Correr",
                color = Color(0xFF0D9488),
                totalSeconds = 7_200,
                entryCount = 2,
                percentage = 57,
                isArchived = false,
                weekTotalSeconds = 12_600,
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(name = "Fila categoría · claro", showBackground = true)
@Composable
private fun SummaryCategoryRowLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryRowContent(
                name = "Deporte",
                color = Color(0xFF3B82F6),
                totalSeconds = 5_400,
                entryCount = 3,
                percentage = 43,
                isArchived = true,
                weekTotalSeconds = 12_600,
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Fila categoría · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SummaryCategoryRowDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryRowContent(
                name = "Deporte",
                color = Color(0xFF3B82F6),
                totalSeconds = 5_400,
                entryCount = 3,
                percentage = 43,
                isArchived = true,
                weekTotalSeconds = 12_600,
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(name = "Fila sin categoría · claro", showBackground = true)
@Composable
private fun SummaryNoCategoryRowLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryRowContent(
                name = stringResource(R.string.category_none),
                color = MaterialTheme.colorScheme.outline,
                totalSeconds = 1_800,
                entryCount = 1,
                percentage = 14,
                isArchived = false,
                weekTotalSeconds = 12_600,
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Fila sin categoría · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SummaryNoCategoryRowDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryRowContent(
                name = stringResource(R.string.category_none),
                color = MaterialTheme.colorScheme.outline,
                totalSeconds = 1_800,
                entryCount = 1,
                percentage = 14,
                isArchived = false,
                weekTotalSeconds = 12_600,
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}
