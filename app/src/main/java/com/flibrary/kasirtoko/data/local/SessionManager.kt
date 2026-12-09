package com.flibrary.kasirtoko.data.local

import android.content.Context
import android.content.SharedPreferences
import com.flibrary.kasirtoko.data.model.UserSession
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(user: UserSession) {
        prefs.edit().apply {
            putString(KEY_TOKEN, user.token)
            putInt(KEY_USER_ID, user.userID ?: 0)
            putString(KEY_USERNAME, user.username)
            putString(KEY_FULLNAME, user.fullname)
            putString(KEY_EMAIL, user.email)
            putString(KEY_ROLE, user.role)
            putString(KEY_MOBILE_PHONE, user.mobilePhone)
            putString(KEY_PICTURE, user.picture)
            apply()
        }
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun getUserSession(): UserSession {
        return UserSession(
            userID = prefs.getInt(KEY_USER_ID, 0),
            username = prefs.getString(KEY_USERNAME, "") ?: "",
            fullname = prefs.getString(KEY_FULLNAME, "") ?: "",
            email = prefs.getString(KEY_EMAIL, "") ?: "",
            role = prefs.getString(KEY_ROLE, "Kasir") ?: "Kasir",
            mobilePhone = prefs.getString(KEY_MOBILE_PHONE, "") ?: "",
            picture = prefs.getString(KEY_PICTURE, "") ?: "",
            token = getToken() ?: ""
        )
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "kasir_toko_session"
        private const val KEY_TOKEN = "token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_FULLNAME = "fullname"
        private const val KEY_EMAIL = "email"
        private const val KEY_ROLE = "role"
        private const val KEY_MOBILE_PHONE = "mobile_phone"
        private const val KEY_PICTURE = "picture"
    }
}
