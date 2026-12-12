package com.faustino.ritmocontrol.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ActivityNameValidationTest {

    @Test
    fun `un nombre vacio es invalido`() {
        assertNull(ActivityNameValidator.normalize(""))
    }

    @Test
    fun `un nombre con solo espacios es invalido`() {
        assertNull(ActivityNameValidator.normalize("   "))
    }

    @Test
    fun `un nombre con tabulaciones y saltos de linea es invalido`() {
        assertNull(ActivityNameValidator.normalize("\t\n "))
    }

    @Test
    fun `un nombre valido se devuelve recortado`() {
        assertEquals("Correr", ActivityNameValidator.normalize("  Correr  "))
    }

    @Test
    fun `un nombre sin espacios se conserva igual`() {
        assertEquals("Leer", ActivityNameValidator.normalize("Leer"))
    }
}
