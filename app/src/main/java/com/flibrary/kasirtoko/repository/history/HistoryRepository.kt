package com.flibrary.kasirtoko.repository.history

import com.flibrary.kasirtoko.data.model.Order

interface HistoryRepository {
    suspend fun getOrderHistory(): Result<List<Order>>
}
