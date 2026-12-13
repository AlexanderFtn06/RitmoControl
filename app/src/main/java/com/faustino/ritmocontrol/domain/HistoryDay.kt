package com.faustino.ritmocontrol.domain

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

data class DaySegment(
    val entry: TimeEntry,
    val start: Instant,
    val end: Instant
) {
    val duration: Duration get() = Duration.between(start, end)
}

data class HistoryDay(
    val date: LocalDate,
    val segments: List<DaySegment>
) {
    val total: Duration
        get() = segments.fold(Duration.ZERO) { total, segment ->
            total.plus(segment.duration)
        }
}
