package com.faustino.ritmocontrol.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Íconos propios de la app, definidos como ImageVector para no añadir
 * dependencias de íconos. El relleno es negro; el composable
 * [androidx.compose.material3.Icon] lo tiñe con el color de contenido actual.
 */

private fun icon(name: String, pathData: String): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = addPathNodes(pathData),
            fill = SolidColor(Color.Black)
        )
    }.build()

/** Triángulo relleno (reproducir / iniciar). */
val PlayArrowIcon: ImageVector = icon(
    name = "PlayArrow",
    pathData = "M8,5 L19,12 L8,19 Z"
)

/** Cuadrado redondeado relleno (detener). */
val StopIcon: ImageVector = icon(
    name = "Stop",
    pathData = "M9,6 H15 A3,3 0 0 1 18,9 V15 A3,3 0 0 1 15,18 H9 A3,3 0 0 1 6,15 V9 A3,3 0 0 1 9,6 Z"
)

/** Tres barras verticales (resumen). */
val BarChartIcon: ImageVector = icon(
    name = "BarChart",
    pathData = "M5,9.2 H8 V19 H5 Z M10.6,5 H13.4 V19 H10.6 Z M16.2,13 H19 V19 H16.2 Z"
)
