package com.faustino.ritmocontrol.ui.timer

import java.util.UUID

data class TimerUiState(
    val activities: List<TimerActivityItem> = emptyList(),
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean get() = !isLoading && activities.isEmpty()
}

data class TimerActivityItem(
    val id: UUID,
    val name: String,
    val color: Long,
    val isActive: Boolean,
    val elapsedSeconds: Long,
    val todaySeconds: Long = 0L
)
