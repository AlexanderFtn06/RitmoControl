package com.faustino.ritmocontrol.domain

sealed interface TimeEntrySaveResult {

    data class Success(val entry: TimeEntry) : TimeEntrySaveResult

    data class Failure(val error: TimeEntryValidationError) : TimeEntrySaveResult
}
