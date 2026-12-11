package com.faustino.ritmocontrol.core.database

import androidx.room.TypeConverter
import java.time.Instant
import java.util.UUID

/**
 * Room no soporta UUID ni Instant de forma nativa.
 * Los UUID se guardan como TEXT y los instantes como epoch millis (UTC).
 */
class Converters {

    @TypeConverter
    fun uuidToString(value: UUID?): String? = value?.toString()

    @TypeConverter
    fun stringToUuid(value: String?): UUID? = value?.let(UUID::fromString)

    @TypeConverter
    fun instantToEpochMillis(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun epochMillisToInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)
}
