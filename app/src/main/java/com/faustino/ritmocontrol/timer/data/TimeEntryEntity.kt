package com.faustino.ritmocontrol.timer.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.faustino.ritmocontrol.activities.data.TrackedActivityEntity
import java.time.Instant
import java.util.UUID

@Entity(
    tableName = "time_entries",
    foreignKeys = [
        ForeignKey(
            entity = TrackedActivityEntity::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("activityId"),
        Index("startTime")
    ]
)
data class TimeEntryEntity(
    @PrimaryKey
    val id: UUID,
    val activityId: UUID,
    val startTime: Instant,
    val endTime: Instant? = null
)
