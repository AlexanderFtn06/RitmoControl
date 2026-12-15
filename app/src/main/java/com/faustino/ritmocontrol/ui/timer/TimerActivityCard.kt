package com.faustino.ritmocontrol.ui.timer

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.common.PlayArrowIcon
import com.faustino.ritmocontrol.ui.common.formatDuration
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
import java.util.UUID

/**
 * Tarjeta de una actividad que no está en curso: color, nombre, total de hoy
 * y botón Iniciar con ícono de play.
 */
@Composable
fun TimerActivityCard(
    item: TimerActivityItem,
    onEvent: (TimerEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.base),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(Spacing.base)
                    .clip(CircleShape)
                    .background(Color(item.color))
            )
            Spacer(modifier = Modifier.width(Spacing.base))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(Spacing.xxs))
                Text(
                    text = stringResource(
                        R.string.timer_today_total,
                        formatDuration(item.todaySeconds)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(Spacing.xs))
            FilledTonalButton(
                onClick = { onEvent(TimerEvent.StartClicked(item.id)) }
            ) {
                Icon(
                    imageVector = PlayArrowIcon,
                    contentDescription = null // El botón ya tiene texto "Iniciar".
                )
                Spacer(modifier = Modifier.width(Spacing.xs))
                Text(stringResource(R.string.timer_start))
            }
        }
    }
}

private fun activityPreviewItem(): TimerActivityItem = TimerActivityItem(
    id = UUID.fromString("00000000-0000-0000-0000-000000000002"),
    name = "Leer",
    color = 0xFF3B82F6,
    isActive = false,
    elapsedSeconds = 0,
    todaySeconds = 1_800
)

@Preview(name = "Actividad · claro", showBackground = true)
@Composable
private fun TimerActivityCardLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            TimerActivityCard(
                item = activityPreviewItem(),
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Actividad · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun TimerActivityCardDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            TimerActivityCard(
                item = activityPreviewItem(),
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}
