package com.faustino.ritmocontrol.ui.summary

import java.time.LocalDate
import java.util.UUID

data class SummaryUiState(
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val totalSeconds: Long = 0L,
    val activities: List<SummaryActivityUi> = emptyList(),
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
