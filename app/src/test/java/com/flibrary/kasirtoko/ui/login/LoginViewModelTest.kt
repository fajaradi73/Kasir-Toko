package com.flibrary.kasirtoko.ui.login

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.flibrary.kasirtoko.testutils.FakeUserRepository
import com.flibrary.kasirtoko.testutils.MainDispatcherRule
import com.flibrary.kasirtoko.testutils.TestFixtures
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var userRepository: FakeUserRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        userRepository = FakeUserRepository()
        viewModel = LoginViewModel(userRepository)
    }

    @Test
    fun `initial state is Idle`() {
        assertEquals(LoginResult.Idle, viewModel.loginResult.value)
    }

    @Test
    fun `login emits Success with fullname greeting`() = runTest {
        userRepository.loginHandler = { _, _ ->
            Result.success(TestFixtures.sampleUserSession(username = "admin", fullname = "Fajar Adi Prasetyo"))
        }

        viewModel.login("admin", "123456")

        assertEquals(LoginResult.Success("Selamat datang, Fajar Adi Prasetyo!"), viewModel.loginResult.value)
    }

    @Test
    fun `login falls back to username when fullname is blank`() = runTest {
        userRepository.loginHandler = { _, _ ->
            Result.success(TestFixtures.sampleUserSession(username = "kasir01", fullname = ""))
        }

        viewModel.login("kasir01", "123456")

        assertEquals(LoginResult.Success("Selamat datang, kasir01!"), viewModel.loginResult.value)
    }

    @Test
    fun `login emits Error when repository fails`() = runTest {
        userRepository.loginHandler = { _, _ ->
            Result.failure(Exception("Password salah"))
        }

        viewModel.login("admin", "wrong")

        assertEquals(LoginResult.Error("Password salah"), viewModel.loginResult.value)
    }
}
