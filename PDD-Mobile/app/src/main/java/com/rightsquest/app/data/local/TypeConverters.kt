package com.rightsquest.app.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rightsquest.app.data.model.OutcomeType
import com.rightsquest.app.data.model.ScenarioStageType

class TypeConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        if (value == null) return null
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        if (value == null) return null
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromScenarioStageType(value: ScenarioStageType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toScenarioStageType(value: String?): ScenarioStageType? {
        if (value == null) return null
        return try {
            ScenarioStageType.valueOf(value)
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    @TypeConverter
    fun fromOutcomeType(value: OutcomeType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toOutcomeType(value: String?): OutcomeType? {
        if (value == null) return null
        return try {
            OutcomeType.valueOf(value)
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}
