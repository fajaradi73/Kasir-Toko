package com.flibrary.kasirtoko.repository.user

import com.flibrary.kasirtoko.data.local.SessionManager
import com.flibrary.kasirtoko.data.model.LoginRequest
import com.flibrary.kasirtoko.data.model.LoginResponse
import com.flibrary.kasirtoko.data.remote.ApiService
import com.flibrary.kasirtoko.testutils.TestFixtures
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class UserRepositoryImplTest {

    private lateinit var apiService: ApiService
    private lateinit var sessionManager: SessionManager
    private lateinit var repository: UserRepositoryImpl

    @Before
    fun setUp() {
        apiService = mockk()
        sessionManager = mockk(relaxed = true)
        repository = UserRepositoryImpl(apiService, sessionManager)
    }

    @Test
    fun `getUsername returns fullname when available else falls back to username`() {
        every { sessionManager.getUserSession() } returns TestFixtures.sampleUserSession(
            username = "kasir1",
            fullname = "Budi Santoso"
        )
        assertEquals("Budi Santoso", repository.getUsername())

        every { sessionManager.getUserSession() } returns TestFixtures.sampleUserSession(
            username = "kasir1",
            fullname = ""
        )
        assertEquals("kasir1", repository.getUsername())
    }

    @Test
    fun `isLoggedIn getUserSession and logout delegate to SessionManager`() {
        val session = TestFixtures.sampleUserSession()
        every { sessionManager.isLoggedIn() } returns true
        every { sessionManager.getUserSession() } returns session
        every { sessionManager.clearSession() } just runs

        assertTrue(repository.isLoggedIn())
        assertEquals(session, repository.getUserSession())
        repository.logout()
        verify(exactly = 1) { sessionManager.clearSession() }
    }

    @Test
    fun `login fails fast when userId or password is blank`() = runTest {
        val blankUserResult = repository.login("   ", "123456")
        assertTrue(blankUserResult.isFailure)
        assertEquals("Username atau Email tidak boleh kosong", blankUserResult.exceptionOrNull()?.message)

        val blankPassResult = repository.login("admin", " ")
        assertTrue(blankPassResult.isFailure)
        assertEquals("Password tidak boleh kosong", blankPassResult.exceptionOrNull()?.message)

        coVerify(exactly = 0) { apiService.login(any()) }
    }

    @Test
    fun `login sends email when userId contains at sign and saves session on success`() = runTest {
        val requestSlot = slot<LoginRequest>()
        val session = TestFixtures.sampleUserSession()
        coEvery { apiService.login(capture(requestSlot)) } returns Response.success(
            LoginResponse(status = true, message = "OK", data = session)
        )

        val result = repository.login("admin@fajar-productions.com", "secret")

        assertTrue(result.isSuccess)
        assertEquals(session, result.getOrNull())
        assertEquals("admin@fajar-productions.com", requestSlot.captured.email)
        assertNull(requestSlot.captured.username)
        verify(exactly = 1) { sessionManager.saveSession(session) }
    }

    @Test
    fun `login sends username when userId has no at sign`() = runTest {
        val requestSlot = slot<LoginRequest>()
        val session = TestFixtures.sampleUserSession()
        coEvery { apiService.login(capture(requestSlot)) } returns Response.success(
            LoginResponse(status = true, data = session)
        )

        val result = repository.login("admin", "secret")

        assertTrue(result.isSuccess)
        assertEquals("admin", requestSlot.captured.username)
        assertNull(requestSlot.captured.email)
    }

    @Test
    fun `login returns failure when token is blank or status is false`() = runTest {
        val blankTokenSession = TestFixtures.sampleUserSession(token = "")
        coEvery { apiService.login(any()) } returns Response.success(
            LoginResponse(status = true, message = "Token kosong", data = blankTokenSession)
        )

        val result = repository.login("admin", "secret")

        assertTrue(result.isFailure)
        assertEquals("Token kosong", result.exceptionOrNull()?.message)
        verify(exactly = 0) { sessionManager.saveSession(any()) }
    }

    @Test
    fun `login parses API error body on HTTP error and handles network exception`() = runTest {
        val errorBody = """{"status":false,"message":"Akun tidak ditemukan"}"""
            .toResponseBody("application/json".toMediaType())
        coEvery { apiService.login(any()) } returns Response.error(401, errorBody)

        val httpResult = repository.login("admin", "wrong")
        assertFalse(httpResult.isSuccess)
        assertEquals("Akun tidak ditemukan", httpResult.exceptionOrNull()?.message)

        coEvery { apiService.login(any()) } throws IOException("Timeout")
        val netResult = repository.login("admin", "secret")
        assertTrue(netResult.isFailure)
        assertTrue(netResult.exceptionOrNull()?.message?.contains("Tidak dapat terhubung ke server") == true)
    }
}
