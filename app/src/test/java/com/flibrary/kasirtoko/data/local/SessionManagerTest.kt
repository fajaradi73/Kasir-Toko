package com.flibrary.kasirtoko.data.local

import android.content.Context
import com.flibrary.kasirtoko.testutils.FakeSharedPreferences
import com.flibrary.kasirtoko.testutils.TestFixtures
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SessionManagerTest {

    private lateinit var fakePrefs: FakeSharedPreferences
    private lateinit var sessionManager: SessionManager

    @Before
    fun setUp() {
        fakePrefs = FakeSharedPreferences()
        val context = mockk<Context>()
        every { context.getSharedPreferences("kasir_toko_session", Context.MODE_PRIVATE) } returns fakePrefs
        sessionManager = SessionManager(context)
    }

    @Test
    fun `fresh SessionManager is logged out and returns default UserSession`() {
        assertFalse(sessionManager.isLoggedIn())
        assertNull(sessionManager.getToken())

        val user = sessionManager.getUserSession()
        assertEquals(0, user.userID)
        assertEquals("", user.username)
        assertEquals("", user.fullname)
        assertEquals("Kasir", user.role)
        assertEquals("", user.token)
    }

    @Test
    fun `saveSession stores all fields and marks user as logged in`() {
        val sample = TestFixtures.sampleUserSession()
        sessionManager.saveSession(sample)

        assertTrue(sessionManager.isLoggedIn())
        assertEquals(sample.token, sessionManager.getToken())
        assertEquals(sample, sessionManager.getUserSession())
    }

    @Test
    fun `saveSession handles null userID as zero`() {
        val sample = TestFixtures.sampleUserSession(userID = null)
        sessionManager.saveSession(sample)

        assertEquals(0, sessionManager.getUserSession().userID)
    }

    @Test
    fun `clearSession wipes stored credentials and logs user out`() {
        sessionManager.saveSession(TestFixtures.sampleUserSession())
        assertTrue(sessionManager.isLoggedIn())

        sessionManager.clearSession()

        assertFalse(sessionManager.isLoggedIn())
        assertNull(sessionManager.getToken())
        assertEquals("", sessionManager.getUserSession().username)
    }
}
