package com.faustino.ritmocontrol.domain

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/**
 * Totales por actividad para una fecha local.
 * La entrada activa se cuenta hasta [now].
 */
object DailyTotals {

    fun totalsForDate(
        entries: List<TimeEntry>,
        date: LocalDate,
        zone: ZoneId,
        now: Instant
    ): Map<UUID, Duration> {
        val dayRange = HistoryCalculator.dayRange(date, zone)
        val totals = mutableMapOf<UUID, Duration>()

        entries.forEach { entry ->
            val end = entry.endTime ?: now
            if (!end.isAfter(entry.startTime)) return@forEach

            val overlap = TimeRange(entry.startTime, end).intersection(dayRange)
                ?: return@forEach
            totals[entry.activityId] = (totals[entry.activityId] ?: Duration.ZERO)
                .plus(overlap.duration)
        }

        return totals
    }
}
