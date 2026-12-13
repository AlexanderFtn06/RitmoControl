package com.faustino.ritmocontrol.domain

import java.time.Duration
import java.time.LocalDate

/**
 * Resumen de una semana local, de lunes a domingo.
 *
 * [weekEnd] es el domingo incluido. Internamente la semana se trata como un
 * rango semiabierto que termina al inicio del lunes siguiente.
 */
data class WeeklySummary(
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val total: Duration,
    val activities: List<WeeklyActivityTotal>
)
