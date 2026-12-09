package com.flibrary.kasirtoko.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flibrary.kasirtoko.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginResult {
    object Idle : LoginResult()
    object Loading : LoginResult()
    data class Success(val message: String) : LoginResult()
    data class Error(val message: String) : LoginResult()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _loginResult = MutableLiveData<LoginResult>(LoginResult.Idle)
    val loginResult: LiveData<LoginResult> = _loginResult

    fun login(userId: String, password: String) {
        _loginResult.value = LoginResult.Loading
        viewModelScope.launch {
            val result = userRepository.login(userId, password)
            result.onSuccess { session ->
                val name = session.fullname.ifBlank { session.username }
                _loginResult.value = LoginResult.Success("Selamat datang, $name!")
            }.onFailure { exception ->
                _loginResult.value = LoginResult.Error(exception.message ?: "Verifikasi login gagal!")
            }
        }
    }
}
