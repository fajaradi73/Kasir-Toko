package com.flibrary.kasirtoko.util

import com.flibrary.kasirtoko.testutils.TestFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderStatusHelperTest {

    @Test
    fun `resolveStatus maps all known payment statuses and unknown fallback`() {
        assertEquals(OrderStatusStyle("IN PROGRESS", "#FB8C00"), OrderStatusHelper.resolveStatus("process"))
        assertEquals(OrderStatusStyle("SELESAI", "#2E7D32"), OrderStatusHelper.resolveStatus("COMPLETED"))
        assertEquals(OrderStatusStyle("SELESAI", "#2E7D32"), OrderStatusHelper.resolveStatus("paid"))
        assertEquals(OrderStatusStyle("BATAL", "#D32F2F"), OrderStatusHelper.resolveStatus("CANCELLED"))
        assertEquals(OrderStatusStyle("MENUNGGU", "#FB8C00"), OrderStatusHelper.resolveStatus("UNPAID"))
        assertEquals(OrderStatusStyle("CUSTOM", "#607D8B"), OrderStatusHelper.resolveStatus("custom"))
        assertEquals(OrderStatusStyle("-", "#607D8B"), OrderStatusHelper.resolveStatus(null))
    }

    @Test
    fun `formatInvoice returns invoiceNumber or formatted trxID fallback`() {
        assertEquals("MBL-001", OrderStatusHelper.formatInvoice("MBL-001", 9))
        assertEquals("TRX #9", OrderStatusHelper.formatInvoice("", 9))
        assertEquals("TRX-#9", OrderStatusHelper.formatInvoice("   ", 9, "TRX-#"))
    }

    @Test
    fun `formatOrderType and isProcessStatus delegate correctly`() {
        val order = TestFixtures.sampleOrder(
            orderType = Constant.ORDER_TYPE_GRABFOOD,
            externalOrderId = "GRB-10",
            paymentStatus = Constant.STATUS_PROCESS
        )

        assertEquals("GrabFood • #GRB-10", OrderStatusHelper.formatOrderType(order))
        assertTrue(OrderStatusHelper.isProcessStatus(order.paymentStatus))
        assertFalse(OrderStatusHelper.isProcessStatus(Constant.STATUS_COMPLETED))
    }
}
