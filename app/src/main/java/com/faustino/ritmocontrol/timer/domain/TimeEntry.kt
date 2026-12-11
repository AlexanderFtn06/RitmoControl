package com.faustino.ritmocontrol.timer.domain

import java.time.Instant
import java.util.UUID

data class TimeEntry(
    val id: UUID,
    val activityId: UUID,
    val startTime: Instant,
    val endTime: Instant?
) {
    val isActive: Boolean get() = endTime == null
}
