package com.faustino.ritmocontrol.ui.summary

import java.time.LocalDate
import java.util.UUID

data class SummaryUiState(
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val totalSeconds: Long = 0L,
    val activities: List<SummaryActivityUi> = emptyList(),
    val categoryRows: List<SummaryCategoryUi> = emptyList(),
    val viewMode: SummaryViewMode = SummaryViewMode.BY_ACTIVITY,
    val canGoNext: Boolean = false,
    val isCurrentWeek: Boolean = true,
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean get() = !isLoading && activities.isEmpty()
}

data class SummaryActivityUi(
    val activityId: UUID,
    val name: String,
    val color: Long,
    val totalSeconds: Long,
    val entryCount: Int,
    val percentage: Int,
    val isArchived: Boolean
)

/**
 * Fila del resumen agrupada por categoría.
 *
 * [categoryId] y [name] son null para "Sin categoría"; [color] null indica que
 * la UI debe usar un color neutro del tema. [isArchived] refleja el estado de
 * la categoría (siempre false para "Sin categoría").
 */
data class SummaryCategoryUi(
    val categoryId: UUID?,
    val name: String?,
    val color: Long?,
    val totalSeconds: Long,
    val entryCount: Int,
    val percentage: Int,
    val isArchived: Boolean
)
