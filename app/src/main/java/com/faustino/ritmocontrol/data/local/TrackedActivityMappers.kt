package com.faustino.ritmocontrol.data.local

import com.faustino.ritmocontrol.domain.TrackedActivity

fun TrackedActivityEntity.toDomain(): TrackedActivity = TrackedActivity(
    id = id,
    name = name,
    color = color,
    isArchived = isArchived,
    categoryId = categoryId
)

fun TrackedActivity.toEntity(): TrackedActivityEntity = TrackedActivityEntity(
    id = id,
    name = name,
    color = color,
    isArchived = isArchived,
    categoryId = categoryId
)
