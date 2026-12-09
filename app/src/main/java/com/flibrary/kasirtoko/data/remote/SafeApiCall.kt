package com.flibrary.kasirtoko.data.remote

import retrofit2.Response

suspend fun <Res, T> safeApiCall(
    httpErrorPrefix: String,
    networkErrorPrefix: String = "Tidak dapat terhubung ke server",
    apiCall: suspend () -> Response<Res>,
    onSuccess: (Res?) -> Result<T>
): Result<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            onSuccess(response.body())
        } else {
            val message = ApiErrorParser.parseError(
                response,
                "$httpErrorPrefix (${response.code()})"
            )
            Result.failure(Exception(message))
        }
    } catch (e: Exception) {
        Result.failure(Exception("$networkErrorPrefix: ${e.localizedMessage ?: "Periksa koneksi"}"))
    }
}
