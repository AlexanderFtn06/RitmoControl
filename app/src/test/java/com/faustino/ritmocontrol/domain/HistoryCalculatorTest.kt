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

class HistoryCalculatorTest {

    private val utc = ZoneOffset.UTC
    private val madrid = ZoneId.of("Europe/Madrid")
    private val newYork = ZoneId.of("America/New_York")

    @Test
    fun `un registro que cruza medianoche se reparte en dos dias`() {
        val entry = entry(
            start = "2026-01-01T23:30:00Z",
            end = "2026-01-02T00:30:00Z"
        )

        val days = HistoryCalculator.groupByDay(listOf(entry), utc)

        assertEquals(
            listOf(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 1)),
            days.map { it.date }
        )
        val firstDay = days.single { it.date == LocalDate.of(2026, 1, 1) }
        val secondDay = days.single { it.date == LocalDate.of(2026, 1, 2) }

        assertEquals(Duration.ofMinutes(30), firstDay.total)
        assertEquals(Instant.parse("2026-01-01T23:30:00Z"), firstDay.segments.single().start)
        assertEquals(Instant.parse("2026-01-02T00:00:00Z"), firstDay.segments.single().end)

        assertEquals(Duration.ofMinutes(30), secondDay.total)
        assertEquals(Instant.parse("2026-01-02T00:00:00Z"), secondDay.segments.single().start)
        assertEquals(Instant.parse("2026-01-02T00:30:00Z"), secondDay.segments.single().end)
    }

    @Test
    fun `un fin exactamente a medianoche pertenece solo al dia anterior`() {
        val entry = entry(
            start = "2026-01-01T22:00:00Z",
            end = "2026-01-02T00:00:00Z"
        )

        val days = HistoryCalculator.groupByDay(listOf(entry), utc)

        assertEquals(listOf(LocalDate.of(2026, 1, 1)), days.map { it.date })
        assertEquals(Duration.ofHours(2), days.single().total)
    }

    @Test
    fun `un registro de varios dias genera un tramo por dia`() {
        val entry = entry(
            start = "2026-01-01T22:00:00Z",
            end = "2026-01-03T02:00:00Z"
        )

        val days = HistoryCalculator.groupByDay(listOf(entry), utc)

        assertEquals(
            listOf(
                LocalDate.of(2026, 1, 3),
                LocalDate.of(2026, 1, 2),
                LocalDate.of(2026, 1, 1)
            ),
            days.map { it.date }
        )
        assertEquals(Duration.ofHours(2), days[0].total)
        assertEquals(Duration.ofHours(24), days[1].total)
        assertEquals(Duration.ofHours(2), days[2].total)
    }

    @Test
    fun `dentro de un dia los registros van del mas reciente al mas antiguo`() {
        val early = entry(
            start = "2026-01-01T10:00:00Z",
            end = "2026-01-01T11:00:00Z"
        )
        val late = entry(
            start = "2026-01-01T12:00:00Z",
            end = "2026-01-01T13:00:00Z"
        )

        val day = HistoryCalculator.groupByDay(listOf(early, late), utc).single()

        assertEquals(
            listOf(Instant.parse("2026-01-01T12:00:00Z"), Instant.parse("2026-01-01T10:00:00Z")),
            day.segments.map { it.start }
        )
    }

    @Test
    fun `la entrada activa no aparece en el historial`() {
        val active = entry(
            start = "2026-01-01T10:00:00Z",
            end = null
        )

        assertTrue(HistoryCalculator.groupByDay(listOf(active), utc).isEmpty())
    }

    @Test
    fun `el mismo instante puede caer en dias distintos segun la zona`() {
        val entry = entry(
            start = "2026-01-02T02:00:00Z",
            end = "2026-01-02T03:00:00Z"
        )

        val madridDay = HistoryCalculator.groupByDay(listOf(entry), madrid).single().date
        val newYorkDay = HistoryCalculator.groupByDay(listOf(entry), newYork).single().date

        assertEquals(LocalDate.of(2026, 1, 2), madridDay)
        assertEquals(LocalDate.of(2026, 1, 1), newYorkDay)
    }

    @Test
    fun `el cambio de horario de verano usa la duracion real del dia`() {
        val day = HistoryCalculator.dayRange(LocalDate.of(2026, 3, 29), madrid)

        assertEquals(Duration.ofHours(23), day.duration)
    }

    private fun entry(start: String, end: String?): TimeEntry = TimeEntry(
        id = UUID.randomUUID(),
        activityId = UUID.randomUUID(),
        startTime = Instant.parse(start),
        endTime = end?.let(Instant::parse)
    )
}
