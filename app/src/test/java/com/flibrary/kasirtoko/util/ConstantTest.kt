package com.flibrary.kasirtoko.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConstantTest {

    @Test
    fun `isOjolOrderType returns true for GoFood GrabFood ShopeeFood case insensitively`() {
        assertTrue(Constant.isOjolOrderType("GOFOOD"))
        assertTrue(Constant.isOjolOrderType("gofood"))
        assertTrue(Constant.isOjolOrderType("GRABFOOD"))
        assertTrue(Constant.isOjolOrderType("GrabFood"))
        assertTrue(Constant.isOjolOrderType("SHOPEEFOOD"))
        assertTrue(Constant.isOjolOrderType("shopeefood"))
    }

    @Test
    fun `isOjolOrderType returns false for non-ojol types or null`() {
        assertFalse(Constant.isOjolOrderType("DINE_IN"))
        assertFalse(Constant.isOjolOrderType("TAKEAWAY"))
        assertFalse(Constant.isOjolOrderType(""))
        assertFalse(Constant.isOjolOrderType(null))
        assertFalse(Constant.isOjolOrderType("UNKNOWN"))
    }
}
