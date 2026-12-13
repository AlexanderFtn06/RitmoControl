package com.faustino.ritmocontrol.domain

import java.util.UUID

data class TrackedActivity(
    val id: UUID,
    val name: String,
    val color: Long,
    val isArchived: Boolean = false,
    val categoryId: UUID? = null
)
