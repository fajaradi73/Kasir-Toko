package com.flibrary.kasirtoko.repository.user

import com.flibrary.kasirtoko.data.remote.ApiService
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Created by fajar on 16/09/2026.
 * Email: fajar.prasetyo@jatis.com
 * Company: Jatis Solusindo
 */

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserRepository {

    override fun getUsername(): String = "User Testing"

    override suspend fun login(userId: String, password: String): Result<Boolean> {
        // Validasi input
        if (userId.isBlank()) {
            return Result.failure(IllegalArgumentException("User ID tidak boleh kosong"))
        }
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password tidak boleh kosong"))
        }

        // Simulasi verifikasi asynchronous (delay 1 detik untuk efek loading)
        delay(1000)

        // Contoh verifikasi: password minimal 4 karakter
        return if (password.length >= 4) {
            Result.success(true)
        } else {
            Result.failure(IllegalArgumentException("Password minimal 4 karakter!"))
        }
    }
}