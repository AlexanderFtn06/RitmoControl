package com.faustino.ritmocontrol.ui.history

import com.faustino.ritmocontrol.domain.TrackedActivity
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

data class HistoryUiState(
    val days: List<HistoryDayUi> = emptyList(),
    val isLoading: Boolean = true,
    val canAdd: Boolean = false,
    val editor: HistoryEditorState? = null,
    val pendingDelete: HistoryEntryUi? = null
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

enum class HistoryEditorError {
    INVALID_RANGE,
    OVERLAP,
    ACTIVITY_REQUIRED
}

data class HistoryEditorState(
    val entryId: UUID? = null,
    val activities: List<TrackedActivity> = emptyList(),
    val selectedActivityId: UUID? = null,
    val startDate: LocalDate,
    val startTime: LocalTime,
    val endDate: LocalDate,
    val endTime: LocalTime,
    val error: HistoryEditorError? = null,
    val isSaving: Boolean = false
) {
    val isEditing: Boolean get() = entryId != null

    val selectedActivity: TrackedActivity?
        get() = activities.firstOrNull { it.id == selectedActivityId }
}
