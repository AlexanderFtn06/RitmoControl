package com.faustino.ritmocontrol.domain

import java.time.Duration

/**
 * Total de tiempo y conteo de registros agruporpor categoría.
 * category == null significa "Sin categoría".
 */
data class WeeklyCategoryTotal(
    val category: Category?, // null = "Sin categoría"
    val totalSeconds: Long,
    val entryCount: Int,
    val percentage: Int
)
