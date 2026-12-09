package com.flibrary.kasirtoko.repository.setting

import com.flibrary.kasirtoko.data.local.SessionManager
import com.flibrary.kasirtoko.testutils.TestFixtures
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SettingRepositoryImplTest {

    private lateinit var sessionManager: SessionManager
    private lateinit var repository: SettingRepositoryImpl

    @Before
    fun setUp() {
        sessionManager = mockk()
        repository = SettingRepositoryImpl(sessionManager)
    }

    @Test
    fun `getUserProfile returns session from SessionManager`() {
        val expected = TestFixtures.sampleUserSession()
        every { sessionManager.getUserSession() } returns expected

        assertEquals(expected, repository.getUserProfile())
    }

    @Test
    fun `logout clears session via SessionManager`() {
        every { sessionManager.clearSession() } just runs

        repository.logout()

        verify(exactly = 1) { sessionManager.clearSession() }
    }
}
