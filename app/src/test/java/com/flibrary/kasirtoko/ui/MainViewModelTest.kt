package com.flibrary.kasirtoko.ui

import com.flibrary.kasirtoko.repository.user.UserRepository
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class MainViewModelTest {

    @Test
    fun `getName returns username from UserRepository`() {
        val userRepository = mockk<UserRepository>()
        every { userRepository.getUsername() } returns "Fajar Adi Prasetyo"

        val viewModel = MainViewModel(userRepository)

        assertEquals("Fajar Adi Prasetyo", viewModel.getName())
    }
}
