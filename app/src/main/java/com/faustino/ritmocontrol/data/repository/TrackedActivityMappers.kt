package com.faustino.ritmocontrol.data.repository

import com.faustino.ritmocontrol.data.local.TrackedActivityEntity
import com.faustino.ritmocontrol.domain.TrackedActivity

fun TrackedActivityEntity.toDomain(): TrackedActivity = TrackedActivity(
    id = id,
    name = name,
    color = color,
    isArchived = isArchived
)

fun TrackedActivity.toEntity(): TrackedActivityEntity = TrackedActivityEntity(
    id = id,
    name = name,
    color = color,
    isArchived = isArchived
)
