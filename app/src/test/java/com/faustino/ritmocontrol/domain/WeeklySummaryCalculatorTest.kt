package com.faustino.ritmocontrol.domain

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklySummaryCalculatorTest {

    private val utc = ZoneOffset.UTC
    private val madrid = ZoneId.of("Europe/Madrid")
    private val weekStart = LocalDate.of(2026, 1, 5)

    private val activityA = activity(
        id = "00000000-0000-0000-0000-00000000000a",
        name = "Correr"
    )
    private val activityB = activity(
        id = "00000000-0000-0000-0000-00000000000b",
        name = "Leer"
    )
    private val activityC = activity(
        id = "00000000-0000-0000-0000-00000000000c",
        name = "Estudiar"
    )

    @Test
    fun `ordena por tiempo y calcula totales, registros y porcentajes`() {
        val summary = WeeklySummaryCalculator.summarize(
            entries = listOf(
                entry(activityA, "2026-01-05T10:00:00Z", "2026-01-05T12:00:00Z"),
                entry(activityB, "2026-01-06T13:00:00Z", "2026-01-06T14:00:00Z"),
                entry(activityC, "2026-01-07T15:00:00Z", "2026-01-07T15:30:00Z")
            ),
            activities = listOf(activityA, activityB, activityC),
            weekStart = weekStart,
            zone = utc,
            now = Instant.parse("2026-01-08T00:00:00Z")
        )

        assertEquals(weekStart, summary.weekStart)
        assertEquals(LocalDate.of(2026, 1, 11), summary.weekEnd)
        assertEquals(Duration.ofMinutes(210), summary.total)
        assertEquals(
            listOf(activityA, activityB, activityC),
            summary.activities.map { it.activity }
        )
        assertEquals(
            listOf(
                Duration.ofHours(2),
                Duration.ofHours(1),
                Duration.ofMinutes(30)
            ),
            summary.activities.map { it.total }
        )
        assertEquals(listOf(1, 1, 1), summary.activities.map { it.entryCount })
        assertEquals(listOf(57, 29, 14), summary.activities.map { it.percentage })
    }

    @Test
    fun `suma varios registros de la misma actividad y los cuenta`() {
        val summary = WeeklySummaryCalculator.summarize(
            entries = listOf(
                entry(activityA, "2026-01-05T10:00:00Z", "2026-01-05T11:00:00Z"),
                entry(activityA, "2026-01-06T10:00:00Z", "2026-01-06T11:30:00Z")
            ),
            activities = listOf(activityA),
            weekStart = weekStart,
            zone = utc,
            now = Instant.parse("2026-01-07T00:00:00Z")
        )

        val total = summary.activities.single()
        assertEquals(Duration.ofMinutes(150), summary.total)
        assertEquals(Duration.ofMinutes(150), total.total)
        assertEquals(2, total.entryCount)
        assertEquals(100, total.percentage)
    }

    @Test
    fun `un registro que cruza la medianoche del domingo se reparte entre dos semanas`() {
        val nextWeekStart = weekStart.plusWeeks(1)
        val crossing = entry(
            activityA,
            "2026-01-11T23:30:00Z",
            "2026-01-12T00:30:00Z"
        )
        val now = Instant.parse("2026-01-12T01:00:00Z")

        val firstWeek = WeeklySummaryCalculator.summarize(
            entries = listOf(crossing),
            activities = listOf(activityA),
            weekStart = weekStart,
            zone = utc,
            now = now
        )
        val secondWeek = WeeklySummaryCalculator.summarize(
            entries = listOf(crossing),
            activities = listOf(activityA),
            weekStart = nextWeekStart,
            zone = utc,
            now = now
        )

        assertEquals(Duration.ofMinutes(30), firstWeek.total)
        assertEquals(1, firstWeek.activities.single().entryCount)
        assertEquals(100, firstWeek.activities.single().percentage)

        assertEquals(Duration.ofMinutes(30), secondWeek.total)
        assertEquals(1, secondWeek.activities.single().entryCount)
        assertEquals(100, secondWeek.activities.single().percentage)
    }

    @Test
    fun `una semana sin registros no divide entre cero`() {
        val summary = WeeklySummaryCalculator.summarize(
            entries = listOf(
                entry(activityA, "2026-01-04T10:00:00Z", "2026-01-04T11:00:00Z"),
                entry(activityA, "2026-01-12T10:00:00Z", "2026-01-12T11:00:00Z")
            ),
            activities = listOf(activityA),
            weekStart = weekStart,
            zone = utc,
            now = Instant.parse("2026-01-12T12:00:00Z")
        )

        assertEquals(Duration.ZERO, summary.total)
        assertTrue(summary.activities.isEmpty())
    }

    @Test
    fun `incluye una actividad archivada si tiene tiempo en la semana`() {
        val archived = activityA.copy(isArchived = true)
        val unusedArchived = activityB.copy(isArchived = true)

        val summary = WeeklySummaryCalculator.summarize(
            entries = listOf(
                entry(archived, "2026-01-05T10:00:00Z", "2026-01-05T11:00:00Z")
            ),
            activities = listOf(archived, unusedArchived),
            weekStart = weekStart,
            zone = utc,
            now = Instant.parse("2026-01-06T00:00:00Z")
        )

        val item = summary.activities.single()
        assertTrue(item.activity.isArchived)
        assertEquals(Duration.ofHours(1), item.total)
        assertEquals(100, item.percentage)
    }

    @Test
    fun `la sesion activa cuenta hasta now`() {
        val active = entry(activityA, "2026-01-07T10:00:00Z", null)

        val summary = WeeklySummaryCalculator.summarize(
            entries = listOf(active),
            activities = listOf(activityA),
            weekStart = weekStart,
            zone = utc,
            now = Instant.parse("2026-01-07T10:30:00Z")
        )

        val item = summary.activities.single()
        assertEquals(Duration.ofMinutes(30), summary.total)
        assertEquals(1, item.entryCount)
        assertEquals(100, item.percentage)
    }

    @Test
    fun `la sesion activa se recorta al final de la semana`() {
        val active = entry(activityA, "2026-01-11T23:00:00Z", null)

        val summary = WeeklySummaryCalculator.summarize(
            entries = listOf(active),
            activities = listOf(activityA),
            weekStart = weekStart,
            zone = utc,
            now = Instant.parse("2026-01-12T02:00:00Z")
        )

        assertEquals(Duration.ofHours(1), summary.total)
        assertEquals(1, summary.activities.single().entryCount)
    }

    @Test
    fun `el total semanal coincide con la suma de los totales diarios del historial`() {
        val entries = listOf(
            entry(activityA, "2026-01-05T22:00:00Z", "2026-01-06T02:00:00Z"),
            entry(activityB, "2026-01-07T10:00:00Z", "2026-01-07T11:30:00Z"),
            entry(activityA, "2026-01-11T23:30:00Z", "2026-01-12T00:30:00Z")
        )
        val summary = WeeklySummaryCalculator.summarize(
            entries = entries,
            activities = listOf(activityA, activityB),
            weekStart = weekStart,
            zone = utc,
            now = Instant.parse("2026-01-12T01:00:00Z")
        )
        val historyTotal = HistoryCalculator.groupByDay(entries, utc)
            .filter { it.date in weekStart..weekStart.plusDays(6) }
            .fold(Duration.ZERO) { total, day -> total.plus(day.total) }

        assertEquals(Duration.ofHours(6), summary.total)
        assertEquals(historyTotal, summary.total)
        assertEquals(2, summary.activities.single { it.activity == activityA }.entryCount)
        assertEquals(1, summary.activities.single { it.activity == activityB }.entryCount)
    }

    @Test
    fun `situa el inicio de la semana en el lunes`() {
        assertEquals(
            weekStart,
            WeeklySummaryCalculator.weekStartFor(LocalDate.of(2026, 1, 5))
        )
        assertEquals(
            weekStart,
            WeeklySummaryCalculator.weekStartFor(LocalDate.of(2026, 1, 11))
        )
    }

    @Test
    fun `el rango semanal respeta el cambio de horario`() {
        val range = WeeklySummaryCalculator.weekRange(
            weekStart = LocalDate.of(2026, 3, 23),
            zone = madrid
        )

        assertEquals(Duration.ofHours(167), range.duration)
    }

    private fun activity(id: String, name: String): TrackedActivity = TrackedActivity(
        id = UUID.fromString(id),
        name = name,
        color = 0xFF000000
    )

    private fun entry(
        activity: TrackedActivity,
        start: String,
        end: String?
    ): TimeEntry = TimeEntry(
        id = UUID.randomUUID(),
        activityId = activity.id,
        startTime = Instant.parse(start),
        endTime = end?.let(Instant::parse)
    )
}
