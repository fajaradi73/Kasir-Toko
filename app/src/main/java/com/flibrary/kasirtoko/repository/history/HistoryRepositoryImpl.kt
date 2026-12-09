package com.flibrary.kasirtoko.repository.history

import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.data.remote.ApiService
import com.flibrary.kasirtoko.data.remote.safeApiCall
import javax.inject.Inject

class HistoryRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : HistoryRepository {

    override suspend fun getOrderHistory(): Result<List<Order>> = safeApiCall(
        httpErrorPrefix = "Gagal mengambil riwayat",
        apiCall = { apiService.getOrderHistory(page = 1, limit = 50) }
    ) { body ->
        if (body?.status == true) {
            Result.success(body.history)
        } else {
            Result.failure(Exception(body?.message ?: "Gagal mengambil riwayat pesanan"))
        }
    }
}
