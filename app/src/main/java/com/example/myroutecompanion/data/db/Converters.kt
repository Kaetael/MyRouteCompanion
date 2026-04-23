package com.example.myroutecompanion.data.db

import androidx.room.TypeConverter
import com.example.myroutecompanion.data.model.WorkType

class Converters {

    @TypeConverter
    fun fromWorkType(type: WorkType?): String? {
        return type?.name
    }

    @TypeConverter
    fun toWorkType(value: String?): WorkType? {
        return value?.let { WorkType.valueOf(it) }
    }
}