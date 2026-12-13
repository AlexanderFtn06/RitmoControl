package com.faustino.ritmocontrol.ui.history

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

data class HistoryUiState(
    val days: List<HistoryDayUi> = emptyList(),
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean get() = !isLoading && days.isEmpty()
}

data class HistoryDayUi(
    val date: LocalDate,
    val totalSeconds: Long,
    val entries: List<HistoryEntryUi>
)

data class HistoryEntryUi(
    val id: UUID,
    val activityName: String,
    val activityColor: Long,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val durationSeconds: Long
)
