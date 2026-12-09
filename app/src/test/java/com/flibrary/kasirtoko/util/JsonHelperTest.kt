package com.flibrary.kasirtoko.util

import com.flibrary.kasirtoko.data.model.CartItem
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.testutils.TestFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JsonHelperTest {

    @Test
    fun `toJson and fromJson round-trip an Order object`() {
        val order = TestFixtures.sampleOrder(trxID = 55, invoiceNumber = "MBL-55")
        val json = JsonHelper.toJson(order)
        val decoded = JsonHelper.fromJson(json, Order::class.java)

        assertEquals(order, decoded)
    }

    @Test
    fun `fromJson returns null on blank or malformed JSON`() {
        assertNull(JsonHelper.fromJson(null, Order::class.java))
        assertNull(JsonHelper.fromJson("   ", Order::class.java))
        assertNull(JsonHelper.fromJson("{not-valid-json", Order::class.java))
    }

    @Test
    fun `fromJsonList round-trips list of CartItem and returns emptyList on invalid input`() {
        val items = listOf(
            TestFixtures.sampleCartItem(TestFixtures.sampleProduct(id = 1), qty = 2),
            TestFixtures.sampleCartItem(TestFixtures.sampleProduct(id = 2, name = "Aqua"), qty = 1)
        )
        val json = JsonHelper.toJson(items)
        val decoded = JsonHelper.fromJsonList<CartItem>(json)

        assertEquals(items, decoded)
        assertTrue(JsonHelper.fromJsonList<CartItem>(null).isEmpty())
        assertTrue(JsonHelper.fromJsonList<CartItem>("{broken").isEmpty())
    }
}
