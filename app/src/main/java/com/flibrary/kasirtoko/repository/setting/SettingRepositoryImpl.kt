package com.flibrary.kasirtoko.repository.setting

import com.flibrary.kasirtoko.data.remote.ApiService
import javax.inject.Inject

class SettingRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : SettingRepository {
}
