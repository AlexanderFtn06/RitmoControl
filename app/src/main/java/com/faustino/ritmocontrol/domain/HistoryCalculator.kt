package com.faustino.ritmocontrol.domain

import java.time.LocalDate
import java.time.ZoneId

/**
 * Cálculo puro del historial por días locales.
 *
 * Los registros se guardan en UTC; la zona horaria solo se usa aquí para
 * decidir a qué día local pertenece cada tramo. Un registro que cruza la
 * medianoche genera un tramo por cada día que toca.
 */
object HistoryCalculator {

    fun dayRange(date: LocalDate, zone: ZoneId): TimeRange {
        val start = date.atStartOfDay(zone).toInstant()
        val end = date.plusDays(1).atStartOfDay(zone).toInstant()
        return TimeRange(start, end)
    }

    fun groupByDay(entries: List<TimeEntry>, zone: ZoneId): List<HistoryDay> {
        val segmentsByDate = mutableMapOf<LocalDate, MutableList<DaySegment>>()

        entries.forEach { entry ->
            val end = entry.endTime ?: return@forEach
            if (!end.isAfter(entry.startTime)) return@forEach

            val range = TimeRange(entry.startTime, end)
            val startDate = entry.startTime.atZone(zone).toLocalDate()
            val endDate = end.minusNanos(1).atZone(zone).toLocalDate()

            var date = startDate
            while (!date.isAfter(endDate)) {
                val overlap = range.intersection(dayRange(date, zone))
                if (overlap != null) {
                    segmentsByDate.getOrPut(date) { mutableListOf() }
                        .add(DaySegment(entry = entry, start = overlap.start, end = overlap.end))
                }
                date = date.plusDays(1)
            }
        }

        return segmentsByDate
            .map { (date, segments) ->
                HistoryDay(
                    date = date,
                    segments = segments.sortedByDescending { it.start }
                )
            }
            .sortedByDescending { it.date }
    }
}
