package com.faustino.ritmocontrol.ui.history

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

sealed interface HistoryEvent {

    data object AddClicked : HistoryEvent

    data class EditClicked(val entryId: UUID) : HistoryEvent

    data object DismissEditor : HistoryEvent

    data class ActivitySelected(val activityId: UUID) : HistoryEvent

    data class StartDateChanged(val date: LocalDate) : HistoryEvent

    data class StartTimeChanged(val time: LocalTime) : HistoryEvent

    data class EndDateChanged(val date: LocalDate) : HistoryEvent

    data class EndTimeChanged(val time: LocalTime) : HistoryEvent

    data object SaveClicked : HistoryEvent

    data class DeleteClicked(val entry: HistoryEntryUi) : HistoryEvent

    data object DismissDelete : HistoryEvent

    data object ConfirmDelete : HistoryEvent
}
