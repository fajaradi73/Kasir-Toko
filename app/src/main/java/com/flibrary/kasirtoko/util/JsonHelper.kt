package com.flibrary.kasirtoko.util

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object JsonHelper {
    val gson: Gson = Gson()

    fun toJson(value: Any?): String = gson.toJson(value)

    fun <T> fromJson(json: String?, clazz: Class<T>): T? {
        if (json.isNullOrBlank()) return null
        return try {
            gson.fromJson(json, clazz)
        } catch (_: Exception) {
            null
        }
    }

    inline fun <reified T> fromJsonList(json: String?): List<T> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val type = TypeToken.getParameterized(List::class.java, T::class.java).type
            gson.fromJson<List<T>>(json, type).orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
    }
}
