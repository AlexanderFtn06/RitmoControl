package com.faustino.ritmocontrol.ui.timer

import android.content.res.Configuration
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.common.StopIcon
import com.faustino.ritmocontrol.ui.common.formatDuration
import com.faustino.ritmocontrol.ui.common.rememberReducedMotionEnabled
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
import java.util.Locale
import java.util.UUID

/**
 * Tarjeta destacada con la sesión en curso: nombre y color de la actividad,
 * tiempo transcurrido grande (tabular), total de hoy y botón Detener.
 */
@Composable
fun TimerActiveSessionCard(
    item: TimerActivityItem,
    onEvent: (TimerEvent) -> Unit,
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
                Box(
                    modifier = Modifier
                        .size(Spacing.base)
                        .clip(CircleShape)
                        .background(Color(item.color))
                )
                Spacer(modifier = Modifier.width(Spacing.xs))
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                PulsingDot()
                Spacer(modifier = Modifier.width(Spacing.xs))
                Text(
                    text = stringResource(R.string.timer_active_label),
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
            Text(
                text = formatElapsedSeconds(item.elapsedSeconds),
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = stringResource(
                    R.string.timer_today_total,
                    formatDuration(item.todaySeconds)
                ),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(Spacing.base))
            Button(
                onClick = { onEvent(TimerEvent.StopClicked) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = StopIcon,
                    contentDescription = null // El botón ya tiene texto "Detener".
                )
                Spacer(modifier = Modifier.width(Spacing.xs))
                Text(stringResource(R.string.timer_stop))
            }
        }
    }
}

@Composable
private fun PulsingDot(modifier: Modifier = Modifier) {
    val reducedMotion = rememberReducedMotionEnabled()
    val alpha: Float
    val scale: Float
    if (reducedMotion) {
        alpha = 1f
        scale = 1f
    } else {
        val transition = rememberInfiniteTransition(label = "sessionPulse")
        val animatedAlpha by transition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1_200),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sessionPulseAlpha"
        )
        val animatedScale by transition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1_200),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sessionPulseScale"
        )
        alpha = animatedAlpha
        scale = animatedScale
    }
    Box(
        modifier = modifier
            .size(Spacing.xs)
            .graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
    )
}

private fun formatElapsedSeconds(totalSeconds: Long): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val hours = safeSeconds / 3_600
    val minutes = (safeSeconds % 3_600) / 60
    val seconds = safeSeconds % 60
    return if (hours > 0) {
        String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.ROOT, "%02d:%02d", minutes, seconds)
    }
}

private fun activePreviewItem(): TimerActivityItem = TimerActivityItem(
    id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
    name = "Correr",
    color = 0xFF0D9488,
    isActive = true,
    elapsedSeconds = 3_725,
    todaySeconds = 7_200
)

@Preview(name = "Sesión activa · claro", showBackground = true)
@Composable
private fun TimerActiveSessionLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            TimerActiveSessionCard(
                item = activePreviewItem(),
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Sesión activa · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun TimerActiveSessionDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            TimerActiveSessionCard(
                item = activePreviewItem(),
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}
