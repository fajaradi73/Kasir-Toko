package com.flibrary.kasirtoko.repository.user

import com.flibrary.kasirtoko.data.local.SessionManager
import com.flibrary.kasirtoko.data.model.LoginRequest
import com.flibrary.kasirtoko.data.model.UserSession
import com.flibrary.kasirtoko.data.remote.ApiService
import com.flibrary.kasirtoko.data.remote.safeApiCall
import javax.inject.Inject

/**
 * Created by fajar on 16/09/2026.
 * Email: fajaradiprast@gmail.com
 */
class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) : UserRepository {

    override fun getUsername(): String =
        sessionManager.getUserSession().fullname.ifBlank {
            sessionManager.getUserSession().username
        }

    override fun getUserSession(): UserSession = sessionManager.getUserSession()

    override fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    override fun logout() {
        sessionManager.clearSession()
    }

    override suspend fun login(userId: String, password: String): Result<UserSession> {
        if (userId.isBlank()) {
            return Result.failure(IllegalArgumentException("Username atau Email tidak boleh kosong"))
        }
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password tidak boleh kosong"))
        }

        val request = if (userId.contains("@")) {
            LoginRequest(email = userId, password = password)
        } else {
            LoginRequest(username = userId, password = password)
        }

        return safeApiCall(
            httpErrorPrefix = "Login gagal",
            apiCall = { apiService.login(request) }
        ) { body ->
            val session = body?.data
            if (body?.status == true && session != null && session.token.isNotBlank()) {
                sessionManager.saveSession(session)
                Result.success(session)
            } else {
                Result.failure(Exception(body?.message ?: "Login gagal, data sesi tidak valid"))
            }
        }
    }
}
