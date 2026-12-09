package com.flibrary.kasirtoko.util

import com.flibrary.kasirtoko.data.model.Order

data class OrderStatusStyle(
    val label: String,
    val colorHex: String
)

object OrderStatusHelper {

    fun resolveStatus(paymentStatus: String?): OrderStatusStyle {
        val normalized = paymentStatus?.trim()?.uppercase().orEmpty()
        return when (normalized) {
            Constant.STATUS_PROCESS -> OrderStatusStyle("IN PROGRESS", "#FB8C00")
            Constant.STATUS_COMPLETED, Constant.STATUS_PAID -> OrderStatusStyle("SELESAI", "#2E7D32")
            Constant.STATUS_CANCELLED -> OrderStatusStyle("BATAL", "#D32F2F")
            Constant.STATUS_UNPAID -> OrderStatusStyle("MENUNGGU", "#FB8C00")
            else -> OrderStatusStyle(normalized.ifBlank { "-" }, "#607D8B")
        }
    }

    fun formatInvoice(invoiceNumber: String?, trxID: Int, fallbackPrefix: String = "TRX #"): String {
        return invoiceNumber?.takeIf { it.isNotBlank() } ?: "$fallbackPrefix$trxID"
    }

    fun formatOrderType(order: Order): String {
        return FormatUtils.formatOrderTypeLabel(
            order.orderType,
            order.tableNumber,
            order.externalOrderId
        )
    }

    fun isProcessStatus(paymentStatus: String?): Boolean {
        return paymentStatus.equals(Constant.STATUS_PROCESS, ignoreCase = true)
    }
}
