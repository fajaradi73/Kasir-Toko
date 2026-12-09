package com.flibrary.kasirtoko.module

import com.flibrary.kasirtoko.data.local.SessionManager
import com.flibrary.kasirtoko.util.Constant
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NetworkModuleTest {

    @Test
    fun `auth interceptor adds Accept and Bearer token when token is present`() {
        val sessionManager = mockk<SessionManager>()
        every { sessionManager.getToken() } returns "jwt-abc-123"

        val client = NetworkModule.provideOkHttpClient(sessionManager)
        val authInterceptor = client.interceptors.first()

        val initialRequest = Request.Builder().url("http://localhost:6425/mobile/product").build()
        val forwardedSlot = slot<Request>()
        val chain = mockk<Interceptor.Chain>()
        every { chain.request() } returns initialRequest
        every { chain.proceed(capture(forwardedSlot)) } answers {
            Response.Builder()
                .request(forwardedSlot.captured)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body("{}".toResponseBody())
                .build()
        }

        authInterceptor.intercept(chain)

        assertEquals("application/json", forwardedSlot.captured.header("Accept"))
        assertEquals("Bearer jwt-abc-123", forwardedSlot.captured.header("Authorization"))
    }

    @Test
    fun `auth interceptor omits Authorization header when token is null or blank`() {
        val sessionManager = mockk<SessionManager>()
        every { sessionManager.getToken() } returns null

        val client = NetworkModule.provideOkHttpClient(sessionManager)
        val authInterceptor = client.interceptors.first()

        val initialRequest = Request.Builder().url("http://localhost:6425/mobile/auth/login").build()
        val forwardedSlot = slot<Request>()
        val chain = mockk<Interceptor.Chain>()
        every { chain.request() } returns initialRequest
        every { chain.proceed(capture(forwardedSlot)) } answers {
            Response.Builder()
                .request(forwardedSlot.captured)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body("{}".toResponseBody())
                .build()
        }

        authInterceptor.intercept(chain)

        assertEquals("application/json", forwardedSlot.captured.header("Accept"))
        assertNull(forwardedSlot.captured.header("Authorization"))
    }

    @Test
    fun `provideRetrofit configures Constant BASE_URL`() {
        val sessionManager = mockk<SessionManager>(relaxed = true)
        val client = NetworkModule.provideOkHttpClient(sessionManager)
        val retrofit = NetworkModule.provideRetrofit(client)

        assertEquals(Constant.BASE_URL, retrofit.baseUrl().toString())
    }
}
