package com.flibrary.kasirtoko.testutils

import android.content.SharedPreferences
import com.flibrary.kasirtoko.data.model.CartItem
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.data.model.OrderItem
import com.flibrary.kasirtoko.data.model.Product
import com.flibrary.kasirtoko.data.model.UserSession
import com.flibrary.kasirtoko.util.Constant

object TestFixtures {

    fun sampleUserSession(
        userID: Int? = 3,
        username: String = "admin",
        fullname: String = "Fajar Adi Prasetyo",
        email: String = "admin@fajar-productions.com",
        role: String = "Manager",
        mobilePhone: String = "08123456789",
        picture: String = "storage/uploads/user/avatar.png",
        token: String = "jwt-sample-token-123"
    ) = UserSession(
        userID = userID,
        username = username,
        fullname = fullname,
        email = email,
        role = role,
        mobilePhone = mobilePhone,
        picture = picture,
        token = token
    )

    fun sampleProduct(
        id: Int = 1,
        name: String = "Indomie Goreng",
        category: String = "Makanan",
        price: Double = 5000.0,
        stock: Int = 10,
        barcode: String? = "899123456",
        unit: String = "pcs"
    ) = Product(
        mongoId = "prod-$id",
        productID = id,
        productBarcode = barcode,
        productName = name,
        productCategory = category,
        productPrice = price,
        productStock = stock,
        minStock = 3,
        productUnit = unit,
        productImage = "storage/uploads/product/p$id.png",
        productDesc = "Produk enak",
        isActive = true
    )

    fun sampleOrder(
        trxID: Int = 101,
        invoiceNumber: String = "MBL-20261209-001",
        orderType: String = Constant.ORDER_TYPE_DINE_IN,
        tableNumber: String? = "Meja 01",
        externalOrderId: String? = null,
        paymentMethod: String = "CASH",
        paymentStatus: String = Constant.STATUS_PROCESS,
        subtotal: Double = 10000.0,
        discount: Double = 0.0,
        tax: Double = 0.0,
        grandTotal: Double = 10000.0,
        paidAmount: Double = 20000.0,
        changeAmount: Double = 10000.0,
        paymentReference: String? = null,
        notes: String? = null,
        trxCustomer: String = "Fajar Adi Prasetyo",
        trxStaff: String = "Fajar Adi Prasetyo"
    ) = Order(
        mongoId = "order-$trxID",
        trxID = trxID,
        invoiceNumber = invoiceNumber,
        trxDate = "2026-12-09 14:00:00",
        trxCustomer = trxCustomer,
        trxStaff = trxStaff,
        orderType = orderType,
        orderSource = if (Constant.isOjolOrderType(orderType)) orderType else "POS",
        externalOrderId = externalOrderId,
        tableNumber = tableNumber,
        items = listOf(
            OrderItem(
                productID = 1,
                productName = "Indomie Goreng",
                productPrice = 5000.0,
                qty = 2,
                subtotal = 10000.0
            )
        ),
        totalItem = 2,
        subtotalAmount = subtotal,
        discount = discount,
        tax = tax,
        grandTotal = grandTotal,
        paidAmount = paidAmount,
        changeAmount = changeAmount,
        paymentMethod = paymentMethod,
        paymentStatus = paymentStatus,
        paymentReference = paymentReference,
        notes = notes
    )

    fun sampleCartItem(
        product: Product = sampleProduct(),
        qty: Int = 2
    ) = CartItem(product = product, qty = qty)
}

class FakeSharedPreferences : SharedPreferences {
    private val data = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = data.toMutableMap()

    override fun getString(key: String?, defValue: String?): String? =
        (data[key] as? String) ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
        (data[key] as? MutableSet<String>) ?: defValues

    override fun getInt(key: String?, defValue: Int): Int =
        (data[key] as? Int) ?: defValue

    override fun getLong(key: String?, defValue: Long): Long =
        (data[key] as? Long) ?: defValue

    override fun getFloat(key: String?, defValue: Float): Float =
        (data[key] as? Float) ?: defValue

    override fun getBoolean(key: String?, defValue: Boolean): Boolean =
        (data[key] as? Boolean) ?: defValue

    override fun contains(key: String?): Boolean = data.containsKey(key)

    override fun edit(): SharedPreferences.Editor = FakeEditor(data)

    override fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?
    ) = Unit

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?
    ) = Unit

    private class FakeEditor(
        private val backing: MutableMap<String, Any?>
    ) : SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        private var clearRequested = false

        override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = values
        }

        override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun remove(key: String?): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = REMOVED
        }

        override fun clear(): SharedPreferences.Editor = apply {
            clearRequested = true
        }

        override fun commit(): Boolean {
            apply()
            return true
        }

        override fun apply() {
            if (clearRequested) {
                backing.clear()
                clearRequested = false
            }
            pending.forEach { (k, v) ->
                if (v === REMOVED) {
                    backing.remove(k)
                } else {
                    backing[k] = v
                }
            }
            pending.clear()
        }

        companion object {
            private val REMOVED = Any()
        }
    }
}
