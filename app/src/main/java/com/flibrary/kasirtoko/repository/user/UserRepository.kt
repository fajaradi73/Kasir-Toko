package com.flibrary.kasirtoko.repository.user

/**
 * Created by fajar on 16/09/2026.
 * Email: fajar.prasetyo@jatis.com
 * Company: Jatis Solusindo
 */

interface UserRepository {
    fun getUsername(): String
    suspend fun login(userId: String, password: String): Result<Boolean>
}