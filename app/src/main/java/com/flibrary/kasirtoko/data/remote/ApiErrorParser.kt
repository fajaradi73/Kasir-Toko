package com.flibrary.kasirtoko.data.remote

import com.flibrary.kasirtoko.data.model.ApiErrorResponse
import com.flibrary.kasirtoko.util.JsonHelper
import retrofit2.Response

object ApiErrorParser {

    fun parseError(response: Response<*>, fallback: String): String {
        val raw = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        val err = JsonHelper.fromJson(raw, ApiErrorResponse::class.java) ?: return fallback
        val message = err.message
        return when {
            !message.isNullOrBlank() -> message
            err.error is String && err.error.isNotBlank() -> err.error
            else -> fallback
        }
    }
}
