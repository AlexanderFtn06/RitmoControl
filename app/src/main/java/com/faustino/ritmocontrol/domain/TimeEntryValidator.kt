package com.faustino.ritmocontrol.domain

import java.time.Instant
import java.util.UUID

enum class TimeEntryValidationError {
    INVALID_RANGE,
    OVERLAP
}

object TimeEntryValidator {

    fun validate(
        start: Instant,
        end: Instant,
        entries: List<TimeEntry>,
        excludeId: UUID? = null
    ): TimeEntryValidationError? {
        if (!end.isAfter(start)) return TimeEntryValidationError.INVALID_RANGE

        val overlaps = entries.any { entry ->
            entry.id != excludeId && overlaps(entry, start, end)
        }
        return if (overlaps) TimeEntryValidationError.OVERLAP else null
    }

    /**
     * Misma condición que la consulta SQL de solapamiento:
     * startTime < fin AND (endTime IS NULL OR endTime > inicio).
     */
    fun overlaps(entry: TimeEntry, start: Instant, end: Instant): Boolean =
        entry.startTime < end && (entry.endTime == null || entry.endTime > start)
}
