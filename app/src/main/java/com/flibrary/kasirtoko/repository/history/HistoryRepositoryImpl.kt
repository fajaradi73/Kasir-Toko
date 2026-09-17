package com.flibrary.kasirtoko.repository.history

import com.flibrary.kasirtoko.data.remote.ApiService
import javax.inject.Inject

class HistoryRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : HistoryRepository {
}
