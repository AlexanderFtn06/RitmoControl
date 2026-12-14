package com.faustino.ritmocontrol.domain

import java.time.Duration
import java.time.LocalDate
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de [WeeklySummaryCalculator.groupByCategory].
 *
 * Archivo independiente de WeeklySummaryCalculatorTest: sus ayudantes privados
 * usan nombres propios (catXxx) y no reutilizan los del otro archivo.
 */
class WeeklyCategoryGroupingTest {

    private fun catCategory(
        id: String,
        name: String,
        isArchived: Boolean = false
    ): Category = Category(
        id = UUID.fromString(id),
        name = name,
        color = 0xFF000000,
        isArchived = isArchived
    )

    private fun catActivityTotal(
        name: String,
        seconds: Long,
        entries: Int,
        categoryId: UUID? = null
    ): WeeklyActivityTotal = WeeklyActivityTotal(
        activity = TrackedActivity(
            id = UUID.randomUUID(),
            name = name,
            color = 0xFF000000,
            categoryId = categoryId
        ),
        total = Duration.ofSeconds(seconds),
        entryCount = entries,
        percentage = 0
    )

    private fun catSummary(
        totalSeconds: Long,
        activities: List<WeeklyActivityTotal>
    ): WeeklySummary = WeeklySummary(
        weekStart = LocalDate.of(2026, 1, 5),
        weekEnd = LocalDate.of(2026, 1, 11),
        total = Duration.ofSeconds(totalSeconds),
        activities = activities
    )

    @Test
    fun `agrupa y suma duraciones y registros por categoria con porcentajes enteros`() {
        val deporte = catCategory("11111111-1111-1111-1111-111111111111", "Deporte")
        val estudio = catCategory("22222222-2222-2222-2222-222222222222", "Estudio", isArchived = true)

        val summary = catSummary(
            totalSeconds = 3600,
            activities = listOf(
                catActivityTotal("Correr", 2700, 2, deporte.id),
                catActivityTotal("Leer", 600, 1, estudio.id),
                catActivityTotal("Otro", 300, 3)
            )
        )

        val result = WeeklySummaryCalculator.groupByCategory(
            summary,
            mapOf(deporte.id to deporte, estudio.id to estudio)
        )

        assertEquals(3, result.size)

        val deporteTotal = result.single { it.category == deporte }
        assertEquals(2700L, deporteTotal.totalSeconds)
        assertEquals(2, deporteTotal.entryCount)
        assertEquals(75, deporteTotal.percentage)

        val estudioTotal = result.single { it.category == estudio }
        assertEquals(600L, estudioTotal.totalSeconds)
        assertEquals(1, estudioTotal.entryCount)
        assertEquals(17, estudioTotal.percentage)

        val sinCategoria = result.single { it.category == null }
        assertEquals(300L, sinCategoria.totalSeconds)
        assertEquals(3, sinCategoria.entryCount)
        assertEquals(8, sinCategoria.percentage)

        assertEquals(listOf(deporte, estudio, null), result.map { it.category })
    }

    @Test
    fun `una actividad sin categoria va a Sin categoria`() {
        val cat = catCategory("11111111-1111-1111-1111-111111111111", "Deportes")

        val summary = catSummary(
            totalSeconds = 600,
            activities = listOf(catActivityTotal("Nada", 600, 1)) // categoryId nulo
        )

        val result = WeeklySummaryCalculator.groupByCategory(summary, mapOf(cat.id to cat))

        assertEquals(1, result.size)
        val only = result.single()
        assertNull(only.category)
        assertEquals(600L, only.totalSeconds)
        assertEquals(1, only.entryCount)
        assertEquals(100, only.percentage)
    }

    @Test
    fun `una actividad con categoryId que no esta en el mapa va a Sin categoria`() {
        val cat = catCategory("11111111-1111-1111-1111-111111111111", "Deportes")
        val unknownId = UUID.fromString("99999999-9999-9999-9999-999999999999")

        val summary = catSummary(
            totalSeconds = 600,
            activities = listOf(catActivityTotal("Otra", 600, 1, unknownId))
        )

        val result = WeeklySummaryCalculator.groupByCategory(summary, mapOf(cat.id to cat))

        assertEquals(1, result.size)
        val only = result.single()
        assertNull(only.category)
        assertEquals(600L, only.totalSeconds)
    }

    @Test
    fun `ordena por duracion descendente`() {
        val alpha = catCategory("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa", "Alpha")
        val beta = catCategory("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb", "Beta")
        val gamma = catCategory("cccccccc-cccc-cccc-cccc-cccccccccccc", "Gamma")

        val summary = catSummary(
            totalSeconds = 600,
            activities = listOf(
                catActivityTotal("A", 100, 1, alpha.id),
                catActivityTotal("B", 300, 1, beta.id),
                catActivityTotal("C", 200, 1, gamma.id)
            )
        )

        val result = WeeklySummaryCalculator.groupByCategory(
            summary,
            mapOf(alpha.id to alpha, beta.id to beta, gamma.id to gamma)
        )

        // Beta (300) > Gamma (200) > Alpha (100)
        assertEquals(listOf(beta, gamma, alpha), result.map { it.category })
    }

    @Test
    fun `en empate de duracion ordena por nombre y deja Sin categoria al final`() {
        val alpha = catCategory("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa", "Alpha")
        val beta = catCategory("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb", "Beta")

        val summary = catSummary(
            totalSeconds = 300,
            activities = listOf(
                catActivityTotal("X", 100, 1, alpha.id),
                catActivityTotal("Y", 100, 1, beta.id),
                catActivityTotal("Z", 100, 1) // "Sin categoría", mismo tiempo
            )
        )

        val result = WeeklySummaryCalculator.groupByCategory(
            summary,
            mapOf(alpha.id to alpha, beta.id to beta)
        )

        // Empate a 100 s: Alpha < Beta por nombre, y "Sin categoría" (null) al final.
        assertEquals(listOf(alpha, beta, null), result.map { it.category })
    }

    @Test
    fun `una categoria archivada con tiempo aparece`() {
        val archivada = catCategory(
            "11111111-1111-1111-1111-111111111111",
            "Archivada",
            isArchived = true
        )

        val summary = catSummary(
            totalSeconds = 120,
            activities = listOf(catActivityTotal("Tiempo", 120, 1, archivada.id))
        )

        val result = WeeklySummaryCalculator.groupByCategory(summary, mapOf(archivada.id to archivada))

        assertEquals(1, result.size)
        val only = result.single()
        assertEquals(archivada, only.category)
        assertTrue(only.category!!.isArchived)
        assertEquals(120L, only.totalSeconds)
        assertEquals(1, only.entryCount)
        assertEquals(100, only.percentage)
    }

    @Test
    fun `una semana vacia devuelve lista vacia`() {
        val summary = catSummary(totalSeconds = 0, activities = emptyList())

        val result = WeeklySummaryCalculator.groupByCategory(summary, emptyMap())

        assertTrue(result.isEmpty())
    }

    @Test
    fun `la suma de totalSeconds por categoria es igual al total semanal`() {
        val cat1 = catCategory("11111111-1111-1111-1111-111111111111", "C1")
        val cat2 = catCategory("22222222-2222-2222-2222-222222222222", "C2", isArchived = true)

        val summary = catSummary(
            totalSeconds = 500,
            activities = listOf(
                catActivityTotal("A", 200, 1, cat1.id),
                catActivityTotal("B", 300, 1, cat2.id),
                catActivityTotal("C", 0, 1) // "Sin categoría", sin tiempo
            )
        )

        val result = WeeklySummaryCalculator.groupByCategory(
            summary,
            mapOf(cat1.id to cat1, cat2.id to cat2)
        )

        assertEquals(summary.total.seconds, result.sumOf { it.totalSeconds })
    }
}
