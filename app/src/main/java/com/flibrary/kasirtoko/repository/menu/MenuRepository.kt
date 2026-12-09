package com.flibrary.kasirtoko.repository.menu

import com.flibrary.kasirtoko.data.model.CreateOrderRequest
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.data.model.Product

interface MenuRepository {
    suspend fun getProducts(search: String? = null, category: String? = null): Result<List<Product>>
    suspend fun createOrder(request: CreateOrderRequest): Result<Order>
}
