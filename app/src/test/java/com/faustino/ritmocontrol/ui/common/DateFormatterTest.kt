package com.faustino.ritmocontrol.ui.common

import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DateFormatterTest {

    @Test
    fun `formatea el dia con abreviatura y sin puntos ni comas`() {
        val result = formatDayHeader(
            date = LocalDate.of(2026, 12, 13),
            locale = Locale.forLanguageTag("es-ES")
        )

        assertEquals("Dom 13 dic 2026", result)
        assertFalse(result.contains('.'))
        assertFalse(result.contains(','))
    }
}
