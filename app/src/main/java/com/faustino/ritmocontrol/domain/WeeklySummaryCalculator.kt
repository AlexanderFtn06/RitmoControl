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

    /** Agrupa los totales de actividad por categoría.
     *
     *  - La key del mapa es UUID (no nulo): la categoryId de cada actividad.
     *  - Si categoryId es nulo o la categoría no está en el mapa, el tiempo va a "Sin categoría" (category = null).
     *  - No se pierde ningún tiempo: la suma de totalSeconds por categoría (incluido "Sin categoría")
     *    debe ser igual al total semanal.
     *  - El resultado está ordenado con comparadores de Kotlin:
     *      1) duration descendente (totalSeconds)
     *      2) category == null va al final (después de todas las categorías con nombre)
     *      3) nombre de la categoría en minúsculas (order lexicographic)
     *
     *  @param summary el WeeklySummary ya calculado (no se recalculan tramos)
     *  @param categoriesMap mapa de categoría: la key es la categoryId de la actividad (siempre no nulo);
     *                       la value es el objeto Category. Si una activity tiene categoryId que no
     *                       aparece en este mapa, o su categoryId es null, su tiempo va a "Sin categoría".
     *  @return lista de WeeklyCategoryTotal ordenada, cuya suma de totalSeconds equivale a summary.total.seconds
     */
    fun groupByCategory(
        summary: WeeklySummary,
        categoriesMap: Map<UUID, Category>
    ): List<WeeklyCategoryTotal> {
        val totalSeconds = summary.total.seconds.coerceAtLeast(0)
        // Mapa interno con clave nullable: catId de la categoría, o null para "Sin categoría".
        // Acumula [totalSeconds, entryCount] por grupo.
        val grouped = mutableMapOf<UUID?, LongArray>()

        summary.activities.forEach { activityTotal ->
            val catId = activityTotal.activity.categoryId
            // Si categoryId es null o no está en categoriesMap, va a "Sin categoría" (clave null).
            val groupKey: UUID? = if (catId != null && categoriesMap.containsKey(catId)) catId else null
            val acc = grouped.getOrPut(groupKey) { longArrayOf(0L, 0L) }
            acc[0] += activityTotal.total.seconds
            acc[1] += activityTotal.entryCount.toLong()
        }

        return grouped.map { (catId, acc) ->
            val seconds = acc[0]
            val percentage = if (totalSeconds > 0) {
                ((seconds * 100.0) / totalSeconds).roundToInt().coerceIn(0, 100)
            } else {
                0
            }
            WeeklyCategoryTotal(
                category = catId?.let { categoriesMap[it] },
                totalSeconds = seconds,
                entryCount = acc[1].toInt(),
                percentage = percentage
            )
        }.sortedWith(
            compareByDescending<WeeklyCategoryTotal> { it.totalSeconds }
                .thenBy { it.category == null }
                .thenBy { it.category?.name?.lowercase() ?: "" }
        )
    }
}