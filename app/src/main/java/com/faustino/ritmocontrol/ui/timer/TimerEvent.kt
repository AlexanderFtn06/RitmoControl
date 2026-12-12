package com.faustino.ritmocontrol.ui.timer

import java.util.UUID

sealed interface TimerEvent {

    data class StartClicked(val activityId: UUID) : TimerEvent

    data object StopClicked : TimerEvent
}
