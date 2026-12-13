package com.faustino.ritmocontrol.domain

import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

/**
 * Cálculo puro del resumen semanal.
 *
 * La semana empieza el lunes a las 00:00 locales y termina al inicio del lunes
 * siguiente. Los registros se recortan con [TimeRange.intersection], igual que
 * en el historial diario, para que un tramo que cruza el límite semanal solo
 * aporte a cada semana la parte que le corresponde.
 */
object WeeklySummaryCalculator {

    fun weekStartFor(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun weekRange(weekStart: LocalDate, zone: ZoneId): TimeRange {
        val start = weekStart.atStartOfDay(zone).toInstant()
        val end = weekStart.plusWeeks(1).atStartOfDay(zone).toInstant()
        return TimeRange(start, end)
    }

    fun summarize(
        entries: List<TimeEntry>,
        activities: List<TrackedActivity>,
        weekStart: LocalDate,
        zone: ZoneId,
        now: Instant
    ): WeeklySummary {
        val range = weekRange(weekStart, zone)
        val activitiesById = activities.associateBy { it.id }
        val totals = mutableMapOf<UUID, Duration>()
        val counts = mutableMapOf<UUID, Int>()

        entries.forEach { entry ->
            if (activitiesById[entry.activityId] == null) return@forEach

            val end = entry.endTime ?: now
            if (!end.isAfter(entry.startTime)) return@forEach

            val overlap = TimeRange(entry.startTime, end).intersection(range)
                ?: return@forEach

            totals[entry.activityId] = (totals[entry.activityId] ?: Duration.ZERO)
                .plus(overlap.duration)
            counts[entry.activityId] = (counts[entry.activityId] ?: 0) + 1
        }

        val total = totals.values.fold(Duration.ZERO) { sum, duration ->
            sum.plus(duration)
        }
        val totalSeconds = total.seconds

        val activityTotals = totals.map { (activityId, duration) ->
            val activity = activitiesById.getValue(activityId)
            val percentage = if (totalSeconds > 0) {
                ((duration.seconds * 100.0) / totalSeconds)
                    .roundToInt()
                    .coerceIn(0, 100)
            } else {
                0
            }

            WeeklyActivityTotal(
                activity = activity,
                total = duration,
                entryCount = counts.getValue(activityId),
                percentage = percentage
            )
        }.sortedWith(
            compareByDescending<WeeklyActivityTotal> { it.total }
                .thenBy { it.activity.name.lowercase(Locale.ROOT) }
                .thenBy { it.activity.id }
        )

        return WeeklySummary(
            weekStart = weekStart,
            weekEnd = weekStart.plusDays(6),
            total = total,
            activities = activityTotals
        )
    }
}
