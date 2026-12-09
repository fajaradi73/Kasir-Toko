package com.flibrary.kasirtoko.repository.transaction

import com.flibrary.kasirtoko.data.model.ConfirmPaymentRequest
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.data.model.PaymentStatusResponse
import com.flibrary.kasirtoko.data.remote.ApiService
import com.flibrary.kasirtoko.data.remote.safeApiCall
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : TransactionRepository {

    override suspend fun getProcessOrders(): Result<List<Order>> = safeApiCall(
        httpErrorPrefix = "Gagal mengambil pesanan",
        apiCall = { apiService.getProcessOrders(page = 1, limit = 50) }
    ) { body ->
        if (body?.status == true) {
            Result.success(body.orders)
        } else {
            Result.failure(Exception(body?.message ?: "Gagal mengambil pesanan in-progress"))
        }
    }

    override suspend fun getOrderDetail(id: String): Result<Order> = safeApiCall(
        httpErrorPrefix = "Gagal mengambil detail",
        apiCall = { apiService.getOrderDetail(id) }
    ) { body ->
        val data = body?.data
        if (body?.status == true && data != null) {
            Result.success(data)
        } else {
            Result.failure(Exception(body?.message ?: "Detail pesanan tidak ditemukan"))
        }
    }

    override suspend fun checkPaymentStatus(id: String): Result<PaymentStatusResponse> = safeApiCall(
        httpErrorPrefix = "Gagal memeriksa status",
        networkErrorPrefix = "Koneksi terputus",
        apiCall = { apiService.checkPaymentStatus(id) }
    ) { body ->
        if (body != null && body.status) {
            Result.success(body)
        } else {
            Result.failure(Exception(body?.message ?: "Gagal memeriksa status pembayaran"))
        }
    }

    override suspend fun confirmPayment(id: String, paymentReference: String): Result<Order> = safeApiCall(
        httpErrorPrefix = "Gagal konfirmasi",
        networkErrorPrefix = "Gagal konfirmasi",
        apiCall = { apiService.confirmPayment(id, ConfirmPaymentRequest(paymentReference)) }
    ) { body ->
        val data = body?.data
        if (body?.status == true && data != null) {
            Result.success(data)
        } else {
            Result.failure(Exception(body?.message ?: "Gagal mengonfirmasi pembayaran"))
        }
    }

    override suspend fun completeOrder(trxID: Int): Result<Order> = safeApiCall(
        httpErrorPrefix = "Gagal menyelesaikan pesanan",
        networkErrorPrefix = "Gagal menyelesaikan pesanan",
        apiCall = { apiService.completeOrder(trxID) }
    ) { body ->
        val data = body?.data
        if (body?.status == true && data != null) {
            Result.success(data)
        } else {
            Result.failure(Exception(body?.message ?: "Gagal menyelesaikan pesanan"))
        }
    }

    override suspend fun cancelOrder(trxID: Int): Result<Order> = safeApiCall(
        httpErrorPrefix = "Gagal membatalkan pesanan",
        networkErrorPrefix = "Gagal membatalkan pesanan",
        apiCall = { apiService.cancelOrder(trxID) }
    ) { body ->
        val data = body?.data
        if (body?.status == true && data != null) {
            Result.success(data)
        } else {
            Result.failure(Exception(body?.message ?: "Gagal membatalkan pesanan"))
        }
    }
}
