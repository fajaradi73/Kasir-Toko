package com.flibrary.kasirtoko.ui.setting

import com.flibrary.kasirtoko.repository.setting.SettingRepository
import com.flibrary.kasirtoko.testutils.TestFixtures
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SettingViewModelTest {

    private lateinit var settingRepository: SettingRepository
    private lateinit var viewModel: SettingViewModel

    @Before
    fun setUp() {
        settingRepository = mockk()
        viewModel = SettingViewModel(settingRepository)
    }

    @Test
    fun `getUserProfile returns profile and logout delegates to repository`() {
        val profile = TestFixtures.sampleUserSession()
        every { settingRepository.getUserProfile() } returns profile
        every { settingRepository.logout() } just runs

        assertEquals(profile, viewModel.getUserProfile())
        viewModel.logout()

        verify(exactly = 1) { settingRepository.logout() }
    }
}
