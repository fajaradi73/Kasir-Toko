package com.flibrary.kasirtoko.util

import java.text.NumberFormat
import java.util.Locale

object FormatUtils {
    private val rupiahFormat: NumberFormat by lazy {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
    }

    fun formatRupiah(amount: Double): String {
        return rupiahFormat.format(amount).replace("Rp", "Rp ")
    }

    fun formatRupiah(amount: Long): String {
        return formatRupiah(amount.toDouble())
    }

    fun formatRupiah(amount: Int): String {
        return formatRupiah(amount.toDouble())
    }

    fun buildImageUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        val cleanPath = path.trimStart('/')
        return "${Constant.BASE_URL}$cleanPath"
    }

    fun formatOrderTypeLabel(
        orderType: String?,
        tableNumber: String?,
        externalOrderId: String? = null
    ): String {
        val ext = externalOrderId?.takeIf { it.isNotBlank() }
        return when (orderType?.uppercase()) {
            Constant.ORDER_TYPE_TAKEAWAY -> "Takeaway"
            Constant.ORDER_TYPE_GOFOOD -> if (ext != null) "GoFood • #$ext" else "GoFood"
            Constant.ORDER_TYPE_GRABFOOD -> if (ext != null) "GrabFood • #$ext" else "GrabFood"
            Constant.ORDER_TYPE_SHOPEEFOOD -> if (ext != null) "ShopeeFood • #$ext" else "ShopeeFood"
            else -> {
                val table = tableNumber?.takeIf { it.isNotBlank() }
                if (table != null) "Dine In • $table" else "Dine In"
            }
        }
    }
}
