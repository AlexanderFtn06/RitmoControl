package com.faustino.ritmocontrol.domain

import java.time.Instant
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimeEntryValidatorTest {

    private val ownId = UUID.fromString("00000000-0000-0000-0000-000000000001")
    private val otherId = UUID.fromString("00000000-0000-0000-0000-000000000002")
    private val activityId = UUID.fromString("00000000-0000-0000-0000-00000000000a")

    @Test
    fun `un rango valido sin registros es correcto`() {
        val error = TimeEntryValidator.validate(
            start = instant("2026-01-01T10:00:00Z"),
            end = instant("2026-01-01T11:00:00Z"),
            entries = emptyList()
        )

        assertNull(error)
    }

    @Test
    fun `un fin igual al inicio es invalido`() {
        val error = TimeEntryValidator.validate(
            start = instant("2026-01-01T10:00:00Z"),
            end = instant("2026-01-01T10:00:00Z"),
            entries = emptyList()
        )

        assertEquals(TimeEntryValidationError.INVALID_RANGE, error)
    }

    @Test
    fun `un fin anterior al inicio es invalido`() {
        val error = TimeEntryValidator.validate(
            start = instant("2026-01-01T11:00:00Z"),
            end = instant("2026-01-01T10:00:00Z"),
            entries = emptyList()
        )

        assertEquals(TimeEntryValidationError.INVALID_RANGE, error)
    }

    @Test
    fun `se rechaza si se solapa con un registro cerrado`() {
        val existing = entry(otherId, "2026-01-01T10:00:00Z", "2026-01-01T11:00:00Z")

        val error = TimeEntryValidator.validate(
            start = instant("2026-01-01T10:30:00Z"),
            end = instant("2026-01-01T11:30:00Z"),
            entries = listOf(existing)
        )

        assertEquals(TimeEntryValidationError.OVERLAP, error)
    }

    @Test
    fun `un registro que empieza justo al terminar otro no se solapa`() {
        val existing = entry(otherId, "2026-01-01T10:00:00Z", "2026-01-01T11:00:00Z")

        val error = TimeEntryValidator.validate(
            start = instant("2026-01-01T11:00:00Z"),
            end = instant("2026-01-01T12:00:00Z"),
            entries = listOf(existing)
        )

        assertNull(error)
    }

    @Test
    fun `se rechaza si se solapa con la sesion activa`() {
        val active = entry(otherId, "2026-01-01T10:00:00Z", null)

        val error = TimeEntryValidator.validate(
            start = instant("2026-01-01T09:00:00Z"),
            end = instant("2026-01-01T10:30:00Z"),
            entries = listOf(active)
        )

        assertEquals(TimeEntryValidationError.OVERLAP, error)
    }

    @Test
    fun `el propio registro excluido no provoca solapamiento`() {
        val own = entry(ownId, "2026-01-01T10:00:00Z", "2026-01-01T11:00:00Z")

        val error = TimeEntryValidator.validate(
            start = instant("2026-01-01T10:15:00Z"),
            end = instant("2026-01-01T10:45:00Z"),
            entries = listOf(own),
            excludeId = ownId
        )

        assertNull(error)
    }

    private fun entry(id: UUID, start: String, end: String?): TimeEntry = TimeEntry(
        id = id,
        activityId = activityId,
        startTime = instant(start),
        endTime = end?.let(::instant)
    )

    private fun instant(value: String): Instant = Instant.parse(value)
}
