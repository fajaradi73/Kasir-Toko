package com.flibrary.kasirtoko.data.model

import com.flibrary.kasirtoko.testutils.TestFixtures
import org.junit.Assert.assertEquals
import org.junit.Test

class CartItemTest {

    @Test
    fun `subtotal equals productPrice multiplied by qty`() {
        val product = TestFixtures.sampleProduct(price = 7500.0)
        val item = CartItem(product = product, qty = 3)

        assertEquals(22500.0, item.subtotal, 0.001)
    }
}
