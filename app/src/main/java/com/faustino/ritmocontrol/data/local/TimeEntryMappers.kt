package com.faustino.ritmocontrol.data.local

import com.faustino.ritmocontrol.domain.TimeEntry

fun TimeEntryEntity.toDomain(): TimeEntry = TimeEntry(
    id = id,
    activityId = activityId,
    startTime = startTime,
    endTime = endTime
)

fun TimeEntry.toEntity(): TimeEntryEntity = TimeEntryEntity(
    id = id,
    activityId = activityId,
    startTime = startTime,
    endTime = endTime
)
