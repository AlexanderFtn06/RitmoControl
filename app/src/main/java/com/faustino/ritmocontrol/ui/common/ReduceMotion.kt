package com.faustino.ritmocontrol.ui.common

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Indica si el usuario ha reducido/desactivado las animaciones del sistema
 * ("Quitar animaciones": escala de animación a 0). En ese caso la UI evita
 * animaciones decorativas como el punto que late del cronómetro.
 */
@Composable
fun rememberReducedMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }
}
