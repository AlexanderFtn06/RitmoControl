package com.faustino.ritmocontrol.ui.summary

/**
 * Modo de visualización del resumen semanal.
 *
 * - [BY_ACTIVITY]: una fila por actividad (comportamiento original).
 * - [BY_CATEGORY]: una fila por categoría, con "Sin categoría" para las
 *   actividades sin categoría o con una categoría desconocida.
 *
 * Es estado interno del ViewModel y se cambia con [SummaryEvent.ViewModeChanged].
 */
enum class SummaryViewMode {
    BY_ACTIVITY,
    BY_CATEGORY
}
