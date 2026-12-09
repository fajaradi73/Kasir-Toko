package com.flibrary.kasirtoko.util

import com.flibrary.kasirtoko.testutils.TestFixtures
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReceiptPrinterHelperTest {

    @Test
    fun `buildReceiptHtml renders paper width and font size per ReceiptPaperSize`() {
        val order = TestFixtures.sampleOrder()

        val html58 = ReceiptPrinterHelper.buildReceiptHtml(order, ReceiptPaperSize.THERMAL_58)
        assertTrue(html58.contains("max-width: 260px;"))
        assertTrue(html58.contains("font-size: 11px;"))

        val html80 = ReceiptPrinterHelper.buildReceiptHtml(order, ReceiptPaperSize.THERMAL_80)
        assertTrue(html80.contains("max-width: 340px;"))
        assertTrue(html80.contains("font-size: 12px;"))

        val htmlA6 = ReceiptPrinterHelper.buildReceiptHtml(order, ReceiptPaperSize.STANDARD_A6)
        assertTrue(htmlA6.contains("max-width: 400px;"))
        assertTrue(htmlA6.contains("font-size: 12px;"))
    }

    @Test
    fun `buildReceiptHtml maps status labels and optional sections accurately`() {
        val processOrder = TestFixtures.sampleOrder(
            paymentStatus = Constant.STATUS_PROCESS,
            discount = 1000.0,
            tax = 500.0,
            paymentReference = "APPROVAL-1234567890-LONG",
            notes = "Tanpa sambal"
        )
        val htmlProcess = ReceiptPrinterHelper.buildReceiptHtml(processOrder)
        assertTrue(htmlProcess.contains("IN PROGRESS"))
        assertTrue(htmlProcess.contains("Diskon"))
        assertTrue(htmlProcess.contains("Pajak"))
        assertTrue(htmlProcess.contains("Ref Bayar"))
        assertTrue(htmlProcess.contains("APPROVAL-123456789"))
        assertFalse(htmlProcess.contains("APPROVAL-1234567890-LONG"))
        assertTrue(htmlProcess.contains("Catatan: Tanpa sambal"))

        val completedOrder = TestFixtures.sampleOrder(paymentStatus = Constant.STATUS_COMPLETED)
        val htmlCompleted = ReceiptPrinterHelper.buildReceiptHtml(completedOrder)
        assertTrue(htmlCompleted.contains("SELESAI"))
        assertFalse(htmlCompleted.contains("Diskon"))
        assertFalse(htmlCompleted.contains("Pajak"))
        assertFalse(htmlCompleted.contains("Ref Bayar"))
        assertFalse(htmlCompleted.contains("Catatan:"))

        val cancelledOrder = TestFixtures.sampleOrder(paymentStatus = Constant.STATUS_CANCELLED)
        assertTrue(ReceiptPrinterHelper.buildReceiptHtml(cancelledOrder).contains("BATAL"))
    }

    @Test
    fun `buildReceiptHtml uses fallbacks and escapes HTML special characters`() {
        val order = TestFixtures.sampleOrder(
            trxID = 77,
            invoiceNumber = "",
            trxCustomer = "<script>\"A&B\"</script>",
            trxStaff = "",
            paymentMethod = "",
            notes = "Pedas <sedang> & \"extra\""
        )
        val html = ReceiptPrinterHelper.buildReceiptHtml(order)

        assertTrue(html.contains("TRX-#77"))
        assertTrue(html.contains("&lt;script&gt;&quot;A&amp;B&quot;&lt;/script&gt;"))
        assertFalse(html.contains("<script>"))
        assertTrue(html.contains("Bayar (CASH)"))
        assertTrue(html.contains("Pedas &lt;sedang&gt; &amp; &quot;extra&quot;"))
    }
}
