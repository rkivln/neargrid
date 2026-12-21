package com.example.data.local

import androidx.room.TypeConverter
import org.json.JSONArray
import org.json.JSONObject

class StringListConverter {
    @TypeConverter
    fun fromString(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        return value.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    @TypeConverter
    fun fromList(list: List<String>?): String {
        return list?.joinToString(",") ?: ""
    }
}

class MessagingConverters {
    @TypeConverter
    fun fromStringMap(value: String?): Map<String, String> {
        if (value.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(value)
            val result = LinkedHashMap<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = obj.optString(key, "")
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    @TypeConverter
    fun stringMapToJson(map: Map<String, String>?): String {
        if (map.isNullOrEmpty()) return "{}"
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    @TypeConverter
    fun fromIntMap(value: String?): Map<String, Int> {
        if (value.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(value)
            val result = LinkedHashMap<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = obj.optInt(key, 0)
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    @TypeConverter
    fun intMapToJson(map: Map<String, Int>?): String {
        if (map.isNullOrEmpty()) return "{}"
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    @TypeConverter
    fun fromLongMap(value: String?): Map<String, Long> {
        if (value.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(value)
            val result = LinkedHashMap<String, Long>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = obj.optLong(key, 0L)
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    @TypeConverter
    fun longMapToJson(map: Map<String, Long>?): String {
        if (map.isNullOrEmpty()) return "{}"
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    @TypeConverter
    fun fromIntList(value: String?): List<Int> {
        if (value.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(value)
            List(arr.length()) { index -> arr.optInt(index, 0) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun intListToJson(list: List<Int>?): String {
        if (list.isNullOrEmpty()) return "[]"
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }
}
