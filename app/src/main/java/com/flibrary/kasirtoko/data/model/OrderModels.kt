package com.flibrary.kasirtoko.data.model

import com.google.gson.annotations.SerializedName

data class OrderItemRequest(
    @SerializedName("productID") val productID: Int,
    @SerializedName("qty") val qty: Int
)

data class CreateOrderRequest(
    @SerializedName("items") val items: List<OrderItemRequest>,
    @SerializedName("paidAmount") val paidAmount: Double,
    @SerializedName("paymentMethod") val paymentMethod: String = "CASH",
    @SerializedName("orderType") val orderType: String = "DINE_IN",
    @SerializedName("tableNumber") val tableNumber: String? = null,
    @SerializedName("externalOrderId") val externalOrderId: String? = null,
    @SerializedName("trxCustomer") val trxCustomer: String? = null,
    @SerializedName("discount") val discount: Double = 0.0,
    @SerializedName("tax") val tax: Double = 0.0,
    @SerializedName("notes") val notes: String = ""
)

data class ProcessOrdersResponse(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("orders") val orders: List<Order> = emptyList(),
    @SerializedName("total") val total: Int = 0,
    @SerializedName("page") val page: Int = 1,
    @SerializedName("totalPages") val totalPages: Int = 1
)

data class HistoryOrdersResponse(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("history") val history: List<Order> = emptyList(),
    @SerializedName("total") val total: Int = 0,
    @SerializedName("page") val page: Int = 1,
    @SerializedName("totalPages") val totalPages: Int = 1
)

data class OrderActionResponse(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: Order? = null
)

data class ConfirmPaymentRequest(
    @SerializedName("paymentReference") val paymentReference: String = ""
)

data class PaymentStatusResponse(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("paid") val paid: Boolean = false,
    @SerializedName("expired") val expired: Boolean = false,
    @SerializedName("midtransStatus") val midtransStatus: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: Order? = null
)

data class Order(
    @SerializedName("_id") val mongoId: String? = null,
    @SerializedName("trxID") val trxID: Int = 0,
    @SerializedName("invoiceNumber") val invoiceNumber: String = "",
    @SerializedName("trxDate") val trxDate: String = "",
    @SerializedName("trxCustomer") val trxCustomer: String = "Umum",
    @SerializedName("trxStaff") val trxStaff: String = "",
    @SerializedName("orderType") val orderType: String = "DINE_IN",
    @SerializedName("orderSource") val orderSource: String = "POS",
    @SerializedName("externalOrderId") val externalOrderId: String? = null,
    @SerializedName("tableNumber") val tableNumber: String? = null,
    @SerializedName("items") val items: List<OrderItem> = emptyList(),
    @SerializedName("totalItem") val totalItem: Int = 0,
    @SerializedName("subtotalAmount") val subtotalAmount: Double = 0.0,
    @SerializedName("discount") val discount: Double = 0.0,
    @SerializedName("tax") val tax: Double = 0.0,
    @SerializedName("grandTotal") val grandTotal: Double = 0.0,
    @SerializedName("paidAmount") val paidAmount: Double = 0.0,
    @SerializedName("changeAmount") val changeAmount: Double = 0.0,
    @SerializedName("paymentMethod") val paymentMethod: String = "CASH",
    @SerializedName("paymentStatus") val paymentStatus: String = "PROCESS",
    @SerializedName("paymentGatewayId") val paymentGatewayId: String? = null,
    @SerializedName("paymentQrUrl") val paymentQrUrl: String? = null,
    @SerializedName("paymentQrString") val paymentQrString: String? = null,
    @SerializedName("paymentExpiryTime") val paymentExpiryTime: String? = null,
    @SerializedName("paymentReference") val paymentReference: String? = null,
    @SerializedName("notes") val notes: String? = null
)

data class OrderItem(
    @SerializedName("productID") val productID: Int = 0,
    @SerializedName("productName") val productName: String = "",
    @SerializedName("productPrice") val productPrice: Double = 0.0,
    @SerializedName("qty") val qty: Int = 0,
    @SerializedName("subtotal") val subtotal: Double = 0.0
)

data class CartItem(
    val product: Product,
    val qty: Int
) {
    val subtotal: Double
        get() = product.productPrice * qty
}
