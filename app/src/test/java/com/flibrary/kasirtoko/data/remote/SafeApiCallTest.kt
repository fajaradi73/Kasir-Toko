package com.flibrary.kasirtoko.data.remote

import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class SafeApiCallTest {

    @Test
    fun `safeApiCall delegates body to onSuccess when response is successful`() = runTest {
        val result = safeApiCall(
            httpErrorPrefix = "Error",
            apiCall = { Response.success("hello") }
        ) { body ->
            Result.success((body ?: "").uppercase())
        }

        assertTrue(result.isSuccess)
        assertEquals("HELLO", result.getOrNull())
    }

    @Test
    fun `safeApiCall parses API error body or uses httpErrorPrefix fallback`() = runTest {
        val jsonBody = """{"status":false,"message":"Token tidak valid"}"""
            .toResponseBody("application/json".toMediaType())
        val parsed = safeApiCall<String, String>(
            httpErrorPrefix = "Gagal",
            apiCall = { Response.error(401, jsonBody) }
        ) { Result.success("ok") }
        assertEquals("Token tidak valid", parsed.exceptionOrNull()?.message)

        val plainBody = "".toResponseBody("text/plain".toMediaType())
        val fallback = safeApiCall<String, String>(
            httpErrorPrefix = "Gagal muat",
            apiCall = { Response.error(503, plainBody) }
        ) { Result.success("ok") }
        assertEquals("Gagal muat (503)", fallback.exceptionOrNull()?.message)
    }

    @Test
    fun `safeApiCall catches exceptions with networkErrorPrefix`() = runTest {
        val result = safeApiCall<String, String>(
            httpErrorPrefix = "Gagal",
            networkErrorPrefix = "Koneksi terputus",
            apiCall = { throw IOException("Reset by peer") }
        ) { Result.success("ok") }

        assertTrue(result.isFailure)
        assertEquals("Koneksi terputus: Reset by peer", result.exceptionOrNull()?.message)
    }
}
