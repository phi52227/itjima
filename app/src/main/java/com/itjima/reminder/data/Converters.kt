package com.itjima.reminder.data

import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun fromAlarmIdList(ids: List<Int>): String = ids.joinToString(",")

    @TypeConverter
    fun toAlarmIdList(value: String): List<Int> =
        if (value.isEmpty()) emptyList() else value.split(",").map { it.toInt() }
}
