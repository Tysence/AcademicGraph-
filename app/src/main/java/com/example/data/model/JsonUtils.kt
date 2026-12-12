package com.example.data.model

import org.json.JSONObject

object JsonUtils {
    fun parseCustomFields(jsonStr: String?): Map<String, String> {
        if (jsonStr.isNullOrBlank()) return emptyMap()
        return try {
            val json = JSONObject(jsonStr)
            val result = mutableMapOf<String, String>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = json.optString(key, "")
            }
            result
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun toJson(map: Map<String, String>): String {
        return try {
            val json = JSONObject()
            for ((k, v) in map) {
                json.put(k, v)
            }
            json.toString()
        } catch (e: Exception) {
            "{}"
        }
    }
}
