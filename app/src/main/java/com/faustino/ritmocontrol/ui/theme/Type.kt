package com.faustino.ritmocontrol.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Jerarquía tipográfica de RitmoControl.
 *
 * - Títulos en negrita/semibold.
 * - Estilos numéricos con dígitos de ancho fijo (tabular, "tnum") para que
 *   cronómetros, totales y duraciones no bailen al cambiar de cifra.
 */
private const val TABULAR_DIGITS = "tnum"

private fun tabular(size: Int, lineHeight: Int, weight: FontWeight): TextStyle =
    TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        fontFeatureSettings = TABULAR_DIGITS
    )

private fun text(size: Int, lineHeight: Int, weight: FontWeight): TextStyle =
    TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp
    )

val Typography = Typography(
    displayLarge = tabular(57, 64, FontWeight.Bold),
    displayMedium = tabular(45, 52, FontWeight.Bold),
    displaySmall = tabular(36, 44, FontWeight.Bold),
    headlineLarge = tabular(32, 40, FontWeight.SemiBold),
    headlineMedium = tabular(28, 36, FontWeight.SemiBold),
    headlineSmall = tabular(24, 32, FontWeight.SemiBold),
    titleLarge = tabular(22, 28, FontWeight.Bold),
    titleMedium = tabular(16, 24, FontWeight.SemiBold),
    titleSmall = text(14, 20, FontWeight.Medium),
    bodyLarge = text(16, 24, FontWeight.Normal),
    bodyMedium = text(14, 20, FontWeight.Normal),
    bodySmall = text(12, 16, FontWeight.Normal),
    labelLarge = text(14, 20, FontWeight.Medium),
    labelMedium = text(12, 16, FontWeight.Medium),
    labelSmall = text(11, 16, FontWeight.Medium)
)
