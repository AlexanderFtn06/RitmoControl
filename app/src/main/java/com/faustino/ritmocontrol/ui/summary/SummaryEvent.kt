package com.faustino.ritmocontrol.ui.summary

sealed interface SummaryEvent {

    data object PreviousWeek : SummaryEvent

    data object NextWeek : SummaryEvent

    data object CurrentWeek : SummaryEvent

    data class ViewModeChanged(val mode: SummaryViewMode) : SummaryEvent
}
