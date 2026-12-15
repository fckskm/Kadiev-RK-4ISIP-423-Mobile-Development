package com.example.roomlab.data

import androidx.room.TypeConverter
import java.util.Date

/** Room умеет хранить только простые типы, поэтому Date превращается в Long (миллисекунды) и обратно. */
class Converters {
    @TypeConverter
    fun fromDate(date: Date?): Long? = date?.time

    @TypeConverter
    fun toDate(value: Long?): Date? = value?.let { Date(it) }
}
