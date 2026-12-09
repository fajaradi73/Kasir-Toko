package com.flibrary.kasirtoko.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun `formatRupiah formats double long and int amounts without decimals`() {
        val doubleText = FormatUtils.formatRupiah(15000.0)
        val longText = FormatUtils.formatRupiah(15000L)
        val intText = FormatUtils.formatRupiah(15000)

        assertTrue("Expected Rp prefix, got $doubleText", doubleText.startsWith("Rp "))
        assertTrue("Expected 15.000 formatting, got $doubleText", doubleText.contains("15.000"))
        assertEquals(doubleText, longText)
        assertEquals(doubleText, intText)
    }

    @Test
    fun `formatRupiah handles zero correctly`() {
        val formatted = FormatUtils.formatRupiah(0)
        assertTrue("Expected Rp 0, got $formatted", formatted.contains("Rp ") && formatted.endsWith("0"))
    }

    @Test
    fun `buildImageUrl returns null for null or blank paths`() {
        assertNull(FormatUtils.buildImageUrl(null))
        assertNull(FormatUtils.buildImageUrl(""))
        assertNull(FormatUtils.buildImageUrl("   "))
    }

    @Test
    fun `buildImageUrl preserves absolute http and https URLs`() {
        val httpUrl = "http://cdn.example.com/pic.png"
        val httpsUrl = "https://cdn.example.com/pic.png"

        assertEquals(httpUrl, FormatUtils.buildImageUrl(httpUrl))
        assertEquals(httpsUrl, FormatUtils.buildImageUrl(httpsUrl))
    }

    @Test
    fun `buildImageUrl prepends BASE_URL and trims leading slashes`() {
        assertEquals(
            "${Constant.BASE_URL}storage/uploads/product/a.png",
            FormatUtils.buildImageUrl("/storage/uploads/product/a.png")
        )
        assertEquals(
            "${Constant.BASE_URL}storage/uploads/product/a.png",
            FormatUtils.buildImageUrl("storage/uploads/product/a.png")
        )
    }

    @Test
    fun `formatOrderTypeLabel formats all order types properly`() {
        assertEquals("Takeaway", FormatUtils.formatOrderTypeLabel("TAKEAWAY", "01"))
        assertEquals("GoFood • #GF-123", FormatUtils.formatOrderTypeLabel("GOFOOD", null, "GF-123"))
        assertEquals("GoFood", FormatUtils.formatOrderTypeLabel("gofood", null, "  "))
        assertEquals("GrabFood • #GRB-9", FormatUtils.formatOrderTypeLabel("GRABFOOD", null, "GRB-9"))
        assertEquals("GrabFood", FormatUtils.formatOrderTypeLabel("GRABFOOD", null, null))
        assertEquals("ShopeeFood • #SPF-7", FormatUtils.formatOrderTypeLabel("SHOPEEFOOD", null, "SPF-7"))
        assertEquals("ShopeeFood", FormatUtils.formatOrderTypeLabel("SHOPEEFOOD", null, ""))
        assertEquals("Dine In • Meja 05", FormatUtils.formatOrderTypeLabel("DINE_IN", "Meja 05"))
        assertEquals("Dine In", FormatUtils.formatOrderTypeLabel("DINE_IN", "  "))
        assertEquals("Dine In", FormatUtils.formatOrderTypeLabel(null, null))
    }
}
