package ru.netology.nework.db

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ru.netology.nework.dto.EventType
import ru.netology.nework.dto.UserPreview

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromLongSet(value: Set<Long>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toLongSet(value: String?): Set<Long>? {
        if (value == null) return null
        val setType = object : TypeToken<Set<Long>>() {}.type
        return gson.fromJson(value, setType)
    }

    @TypeConverter
    fun fromUserPreviewMap(value: Map<Long, UserPreview>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toUserPreviewMap(value: String?): Map<Long, UserPreview>? {
        if (value == null) return null
        val mapType = object : TypeToken<Map<Long, UserPreview>>() {}.type
        return gson.fromJson(value, mapType)
    }

    @TypeConverter
    fun fromEventType(value: EventType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toEventType(value: String?): EventType? {
        return value?.let { EventType.valueOf(it) }
    }

    @TypeConverter
    fun fromUserPreviewList(value: List<UserPreview>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toUserPreviewList(value: String?): List<UserPreview>? {
        if (value == null) return null
        val listType = object : TypeToken<List<UserPreview>>() {}.type
        return gson.fromJson(value, listType)
    }
}
