package com.flibrary.kasirtoko.repository.menu

import com.flibrary.kasirtoko.data.remote.ApiService
import javax.inject.Inject

class MenuRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : MenuRepository {
}
