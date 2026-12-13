package com.faustino.ritmocontrol.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "tracked_activities",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("categoryId")]
)
data class TrackedActivityEntity(
    @PrimaryKey
    val id: UUID,
    val name: String,
    val color: Long,
    val isArchived: Boolean = false,
    val categoryId: UUID? = null
)
