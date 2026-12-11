package com.faustino.ritmocontrol.activities.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tracked_activities")
data class TrackedActivityEntity(
    @PrimaryKey
    val id: UUID,
    val name: String,
    val color: Long,
    val isArchived: Boolean = false
)
