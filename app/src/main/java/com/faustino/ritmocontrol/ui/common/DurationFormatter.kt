package com.faustino.ritmocontrol.ui.common

import java.util.Locale

fun formatDuration(totalSeconds: Long): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val hours = safeSeconds / 3_600
    val minutes = (safeSeconds % 3_600) / 60
    val seconds = safeSeconds % 60

    return when {
        hours > 0 && minutes > 0 ->
            String.format(Locale.ROOT, "%d h %02d min", hours, minutes)
        hours > 0 -> String.format(Locale.ROOT, "%d h", hours)
        minutes > 0 && seconds > 0 ->
            String.format(Locale.ROOT, "%d min %02d s", minutes, seconds)
        minutes > 0 -> String.format(Locale.ROOT, "%d min", minutes)
        else -> String.format(Locale.ROOT, "%d s", seconds)
    }
}
