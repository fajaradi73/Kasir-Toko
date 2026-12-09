package com.flibrary.kasirtoko.repository.user

import com.flibrary.kasirtoko.data.model.UserSession

/**
 * Created by fajar on 16/09/2026.
 * Email: fajaradiprast@gmail.com
 */
interface UserRepository {
    fun getUsername(): String
    fun getUserSession(): UserSession
    fun isLoggedIn(): Boolean
    fun logout()
    suspend fun login(userId: String, password: String): Result<UserSession>
}
