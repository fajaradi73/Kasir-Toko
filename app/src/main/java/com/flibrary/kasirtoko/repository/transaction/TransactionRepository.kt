package com.flibrary.kasirtoko.repository.transaction

import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.data.model.PaymentStatusResponse

interface TransactionRepository {
    suspend fun getProcessOrders(): Result<List<Order>>
    suspend fun getOrderDetail(id: String): Result<Order>
    suspend fun checkPaymentStatus(id: String): Result<PaymentStatusResponse>
    suspend fun confirmPayment(id: String, paymentReference: String): Result<Order>
    suspend fun completeOrder(trxID: Int): Result<Order>
    suspend fun cancelOrder(trxID: Int): Result<Order>
}
