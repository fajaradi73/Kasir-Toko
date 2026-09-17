package com.flibrary.kasirtoko.repository.transaction

import com.flibrary.kasirtoko.data.remote.ApiService
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : TransactionRepository {
}
