package com.faustino.ritmocontrol.ui.common

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatDayHeader(
    date: LocalDate,
    locale: Locale = Locale.getDefault()
): String {
    val formatted = date.format(
        DateTimeFormatter.ofPattern("EEE d MMM yyyy", locale)
    )
    return formatted
        .replace(".", "")
        .replace(",", "")
        .replaceFirstChar { character ->
            if (character.isLowerCase()) {
                character.titlecase(locale)
            } else {
                character.toString()
            }
        }
}
