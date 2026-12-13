package com.faustino.ritmocontrol.domain

/**
 * Regla de negocio única para el nombre de una entidad.
 * Devuelve el nombre recortado o null si queda vacío.
 */
object NameValidator {

    fun normalize(raw: String): String? {
        val trimmed = raw.trim()
        return if (trimmed.isEmpty()) null else trimmed
    }
}
