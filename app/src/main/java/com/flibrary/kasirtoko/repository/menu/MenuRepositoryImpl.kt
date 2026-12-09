package com.flibrary.kasirtoko.repository.menu

import com.flibrary.kasirtoko.data.model.CreateOrderRequest
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.data.model.Product
import com.flibrary.kasirtoko.data.remote.ApiService
import com.flibrary.kasirtoko.data.remote.safeApiCall
import javax.inject.Inject

class MenuRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : MenuRepository {

    override suspend fun getProducts(
        search: String?,
        category: String?
    ): Result<List<Product>> = safeApiCall(
        httpErrorPrefix = "Gagal memuat produk",
        apiCall = {
            apiService.getProducts(
                search = search?.takeIf { it.isNotBlank() },
                category = category?.takeIf { it.isNotBlank() && it != "Semua" },
                page = 1,
                limit = 100
            )
        }
    ) { body ->
        if (body?.status == true) {
            Result.success(body.products)
        } else {
            Result.failure(Exception(body?.message ?: "Gagal memuat produk"))
        }
    }

    override suspend fun createOrder(request: CreateOrderRequest): Result<Order> = safeApiCall(
        httpErrorPrefix = "Gagal membuat pesanan",
        networkErrorPrefix = "Gagal membuat pesanan",
        apiCall = { apiService.createOrder(request) }
    ) { body ->
        val order = body?.data
        if (body?.status == true && order != null) {
            Result.success(order)
        } else {
            Result.failure(Exception(body?.message ?: "Gagal membuat pesanan"))
        }
    }
}
