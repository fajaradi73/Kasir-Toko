package com.flibrary.kasirtoko.data.remote

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class ApiErrorParserTest {

    private val jsonType = "application/json".toMediaType()

    @Test
    fun `parseError extracts message field when present`() {
        val body = """{"status":false,"message":"Password salah"}""".toResponseBody(jsonType)
        val response = Response.error<String>(401, body)

        assertEquals("Password salah", ApiErrorParser.parseError(response, "Fallback"))
    }

    @Test
    fun `parseError falls back to error string when message is blank`() {
        val body = """{"status":false,"message":"","error":"Stok tidak cukup"}""".toResponseBody(jsonType)
        val response = Response.error<String>(400, body)

        assertEquals("Stok tidak cukup", ApiErrorParser.parseError(response, "Fallback"))
    }

    @Test
    fun `parseError returns fallback when error is non-string or body is invalid JSON`() {
        val objError = """{"status":false,"error":{"code":500}}""".toResponseBody(jsonType)
        assertEquals("Fallback", ApiErrorParser.parseError(Response.error<String>(500, objError), "Fallback"))

        val invalidJson = "Internal Server Error".toResponseBody("text/plain".toMediaType())
        assertEquals("Fallback", ApiErrorParser.parseError(Response.error<String>(500, invalidJson), "Fallback"))

        val emptyBody = "".toResponseBody(jsonType)
        assertEquals("Fallback", ApiErrorParser.parseError(Response.error<String>(404, emptyBody), "Fallback"))
    }
}
