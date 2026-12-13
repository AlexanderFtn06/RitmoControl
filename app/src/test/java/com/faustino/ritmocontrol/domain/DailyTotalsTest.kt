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

class DailyTotalsTest {

    private val utc = ZoneOffset.UTC
    private val madrid = ZoneId.of("Europe/Madrid")
    private val newYork = ZoneId.of("America/New_York")
    private val activityA = UUID.fromString("00000000-0000-0000-0000-00000000000a")
    private val activityB = UUID.fromString("00000000-0000-0000-0000-00000000000b")

    @Test
    fun `suma los registros de la misma actividad en el dia`() {
        val first = entry(activityA, "2026-01-01T10:00:00Z", "2026-01-01T11:00:00Z")
        val second = entry(activityA, "2026-01-01T12:00:00Z", "2026-01-01T13:00:00Z")

        val totals = DailyTotals.totalsForDate(
            entries = listOf(first, second),
            date = LocalDate.of(2026, 1, 1),
            zone = utc,
            now = Instant.parse("2026-01-01T14:00:00Z")
        )

        assertEquals(Duration.ofHours(2), totals[activityA])
    }

    @Test
    fun `separa los totales por actividad`() {
        val first = entry(activityA, "2026-01-01T10:00:00Z", "2026-01-01T11:00:00Z")
        val second = entry(activityB, "2026-01-01T12:00:00Z", "2026-01-01T12:30:00Z")

        val totals = DailyTotals.totalsForDate(
            entries = listOf(first, second),
            date = LocalDate.of(2026, 1, 1),
            zone = utc,
            now = Instant.parse("2026-01-01T14:00:00Z")
        )

        assertEquals(Duration.ofHours(1), totals[activityA])
        assertEquals(Duration.ofMinutes(30), totals[activityB])
    }

    @Test
    fun `la sesion activa cuenta hasta now`() {
        val active = entry(activityA, "2026-01-01T10:00:00Z", null)

        val totals = DailyTotals.totalsForDate(
            entries = listOf(active),
            date = LocalDate.of(2026, 1, 1),
            zone = utc,
            now = Instant.parse("2026-01-01T10:30:00Z")
        )

        assertEquals(Duration.ofMinutes(30), totals[activityA])
    }

    @Test
    fun `una sesion empezada ayer solo cuenta la parte de hoy`() {
        val active = entry(activityA, "2026-01-01T23:00:00Z", null)

        val totals = DailyTotals.totalsForDate(
            entries = listOf(active),
            date = LocalDate.of(2026, 1, 2),
            zone = utc,
            now = Instant.parse("2026-01-02T00:30:00Z")
        )

        assertEquals(Duration.ofMinutes(30), totals[activityA])
    }

    @Test
    fun `un registro que cruza medianoche aporta a cada dia solo su parte`() {
        val entry = entry(activityA, "2026-01-01T23:30:00Z", "2026-01-02T00:30:00Z")

        val firstDay = DailyTotals.totalsForDate(
            entries = listOf(entry),
            date = LocalDate.of(2026, 1, 1),
            zone = utc,
            now = Instant.parse("2026-01-02T10:00:00Z")
        )
        val secondDay = DailyTotals.totalsForDate(
            entries = listOf(entry),
            date = LocalDate.of(2026, 1, 2),
            zone = utc,
            now = Instant.parse("2026-01-02T10:00:00Z")
        )

        assertEquals(Duration.ofMinutes(30), firstDay[activityA])
        assertEquals(Duration.ofMinutes(30), secondDay[activityA])
    }

    @Test
    fun `una sesion futura no suma`() {
        val active = entry(activityA, "2026-01-01T12:00:00Z", null)

        val totals = DailyTotals.totalsForDate(
            entries = listOf(active),
            date = LocalDate.of(2026, 1, 1),
            zone = utc,
            now = Instant.parse("2026-01-01T11:00:00Z")
        )

        assertTrue(totals.isEmpty())
    }

    @Test
    fun `la zona horaria decide a que dia pertenece el total`() {
        val entry = entry(activityA, "2026-01-02T02:00:00Z", "2026-01-02T03:00:00Z")

        val newYorkTotals = DailyTotals.totalsForDate(
            entries = listOf(entry),
            date = LocalDate.of(2026, 1, 1),
            zone = newYork,
            now = Instant.parse("2026-01-02T10:00:00Z")
        )
        val madridTotals = DailyTotals.totalsForDate(
            entries = listOf(entry),
            date = LocalDate.of(2026, 1, 2),
            zone = madrid,
            now = Instant.parse("2026-01-02T10:00:00Z")
        )

        assertEquals(Duration.ofHours(1), newYorkTotals[activityA])
        assertEquals(Duration.ofHours(1), madridTotals[activityA])
    }

    private fun entry(
        activityId: UUID,
        start: String,
        end: String?
    ): TimeEntry = TimeEntry(
        id = UUID.randomUUID(),
        activityId = activityId,
        startTime = Instant.parse(start),
        endTime = end?.let(Instant::parse)
    )
}
