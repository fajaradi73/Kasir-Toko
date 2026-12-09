package com.flibrary.kasirtoko.util

import com.flibrary.kasirtoko.BuildConfig

/**
 * Created by fajar on 17/09/2026.
 * Email: fajaradiprast@gmail.com
 */
object Constant {
    val BASE_URL: String
        get() = BuildConfig.BASE_URL

    val ENV_NAME: String
        get() = BuildConfig.ENV_NAME

    const val MENU = "Menu"
    const val TRANSACTION = "Transaction"
    const val HISTORY = "History"
    const val SETTING = "Setting"

    const val STATUS_PROCESS = "PROCESS"
    const val STATUS_COMPLETED = "COMPLETED"
    const val STATUS_PAID = "PAID"
    const val STATUS_UNPAID = "UNPAID"
    const val STATUS_CANCELLED = "CANCELLED"

    const val ORDER_TYPE_DINE_IN = "DINE_IN"
    const val ORDER_TYPE_TAKEAWAY = "TAKEAWAY"
    const val ORDER_TYPE_GOFOOD = "GOFOOD"
    const val ORDER_TYPE_GRABFOOD = "GRABFOOD"
    const val ORDER_TYPE_SHOPEEFOOD = "SHOPEEFOOD"

    fun isOjolOrderType(orderType: String?): Boolean {
        return when (orderType?.uppercase()) {
            ORDER_TYPE_GOFOOD, ORDER_TYPE_GRABFOOD, ORDER_TYPE_SHOPEEFOOD -> true
            else -> false
        }
    }
}
