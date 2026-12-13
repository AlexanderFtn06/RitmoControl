package com.faustino.ritmocontrol.data.local

import com.faustino.ritmocontrol.domain.Category

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    color = color,
    isArchived = isArchived
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    color = color,
    isArchived = isArchived
)
