package com.flibrary.kasirtoko.repository.setting

import com.flibrary.kasirtoko.data.local.SessionManager
import com.flibrary.kasirtoko.data.model.UserSession
import javax.inject.Inject

class SettingRepositoryImpl @Inject constructor(
    private val sessionManager: SessionManager
) : SettingRepository {

    override fun getUserProfile(): UserSession = sessionManager.getUserSession()

    override fun logout() {
        sessionManager.clearSession()
    }
}
