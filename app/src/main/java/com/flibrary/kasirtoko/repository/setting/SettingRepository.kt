package com.flibrary.kasirtoko.repository.setting

import com.flibrary.kasirtoko.data.model.UserSession

interface SettingRepository {
    fun getUserProfile(): UserSession
    fun logout()
}
