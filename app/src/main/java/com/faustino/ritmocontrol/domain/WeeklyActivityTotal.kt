package com.faustino.ritmocontrol.domain

import java.time.Duration

/**
 * Tiempo acumulado de una actividad dentro de una semana local.
 *
 * [percentage] es un entero entre 0 y 100 calculado sobre el total semanal.
 * [entryCount] cuenta los registros que aportan tiempo en esa semana; un
 * registro que cruza el límite semanal cuenta una vez en cada semana.
 */
data class WeeklyActivityTotal(
    val activity: TrackedActivity,
    val total: Duration,
    val entryCount: Int,
    val percentage: Int
)
