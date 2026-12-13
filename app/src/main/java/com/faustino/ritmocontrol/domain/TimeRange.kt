package com.faustino.ritmocontrol.domain

import java.time.Duration
import java.time.Instant

/**
 * Rango semiabierto [start, end): incluye el inicio y excluye el fin.
 */
data class TimeRange(
    val start: Instant,
    val end: Instant
) {
    init {
        require(!end.isBefore(start)) { "El fin no puede ser anterior al inicio" }
    }

    val duration: Duration get() = Duration.between(start, end)

    fun intersection(other: TimeRange): TimeRange? {
        val clippedStart = maxOf(start, other.start)
        val clippedEnd = minOf(end, other.end)
        return if (clippedStart < clippedEnd) {
            TimeRange(clippedStart, clippedEnd)
        } else {
            null
        }
    }
}
