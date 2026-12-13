package com.faustino.ritmocontrol.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NameValidationTest {

    @Test
    fun `un nombre vacio es invalido`() {
        assertNull(NameValidator.normalize(""))
    }

    @Test
    fun `un nombre con solo espacios es invalido`() {
        assertNull(NameValidator.normalize("   "))
    }

    @Test
    fun `un nombre con tabulaciones y saltos de linea es invalido`() {
        assertNull(NameValidator.normalize("\t\n "))
    }

    @Test
    fun `un nombre valido se devuelve recortado`() {
        assertEquals("Correr", NameValidator.normalize("  Correr  "))
    }

    @Test
    fun `un nombre sin espacios se conserva igual`() {
        assertEquals("Leer", NameValidator.normalize("Leer"))
    }
}
