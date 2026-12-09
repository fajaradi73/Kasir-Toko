package com.flibrary.kasirtoko.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.flibrary.kasirtoko.data.model.Order

enum class ReceiptPaperSize(val label: String, val maxWidthPx: Int) {
    THERMAL_58("58mm", 260),
    THERMAL_80("80mm", 340),
    STANDARD_A6("Standar", 400)
}

object ReceiptPrinterHelper {

    private var activeWebView: WebView? = null

    fun printReceipt(
        context: Context,
        order: Order,
        paperSize: ReceiptPaperSize = ReceiptPaperSize.THERMAL_80
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            Toast.makeText(context, "Layanan cetak tidak tersedia di perangkat ini", Toast.LENGTH_SHORT).show()
            return
        }

        val html = buildReceiptHtml(order, paperSize)
        val webView = WebView(context)
        activeWebView = webView

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

            override fun onPageFinished(view: WebView?, url: String?) {
                val targetView = view ?: return
                printFromWebView(context, targetView, order, paperSize)
                activeWebView = null
            }
        }

        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    fun printFromWebView(
        context: Context,
        webView: WebView,
        order: Order,
        paperSize: ReceiptPaperSize = ReceiptPaperSize.THERMAL_80
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            Toast.makeText(context, "Layanan cetak tidak tersedia di perangkat ini", Toast.LENGTH_SHORT).show()
            return
        }

        val jobName = "Struk_${order.invoiceNumber.ifBlank { order.trxID.toString() }}"
        val printAdapter = webView.createPrintDocumentAdapter(jobName)
        val mediaSize = when (paperSize) {
            ReceiptPaperSize.THERMAL_58 -> PrintAttributes.MediaSize(
                "THERMAL_58MM",
                "Thermal 58mm",
                2283,
                5905
            )
            ReceiptPaperSize.THERMAL_80 -> PrintAttributes.MediaSize(
                "THERMAL_80MM",
                "Thermal 80mm",
                3150,
                5905
            )
            ReceiptPaperSize.STANDARD_A6 -> PrintAttributes.MediaSize.ISO_A6
        }

        val attributes = PrintAttributes.Builder()
            .setMediaSize(mediaSize)
            .setResolution(PrintAttributes.Resolution("receipt", "Receipt", 300, 300))
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        printManager.print(jobName, printAdapter, attributes)
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }

    fun buildReceiptHtml(
        order: Order,
        paperSize: ReceiptPaperSize = ReceiptPaperSize.THERMAL_80
    ): String {
        val invoice = escapeHtml(OrderStatusHelper.formatInvoice(order.invoiceNumber, order.trxID, "TRX-#"))
        val date = escapeHtml(order.trxDate.ifBlank { "-" })
        val customer = escapeHtml(order.trxCustomer.ifBlank { "Umum" })
        val staff = escapeHtml(order.trxStaff.ifBlank { "-" })
        val paymentMethod = escapeHtml(order.paymentMethod.ifBlank { "CASH" })
        val statusText = escapeHtml(OrderStatusHelper.resolveStatus(order.paymentStatus).label)
        val orderTypeLabel = escapeHtml(OrderStatusHelper.formatOrderType(order))

        val itemsHtml = order.items.joinToString("") { item ->
            val name = escapeHtml(item.productName)
            val priceText = FormatUtils.formatRupiah(item.productPrice)
            val subtotalText = FormatUtils.formatRupiah(item.subtotal)
            """
            <tr>
              <td colspan="2" class="item-name">$name</td>
            </tr>
            <tr>
              <td class="item-qty">${item.qty} x $priceText</td>
              <td class="right">$subtotalText</td>
            </tr>
            """.trimIndent()
        }

        val discountRow = if (order.discount > 0) {
            """<tr><td>Diskon</td><td class="right">-${FormatUtils.formatRupiah(order.discount)}</td></tr>"""
        } else ""

        val taxRow = if (order.tax > 0) {
            """<tr><td>Pajak</td><td class="right">${FormatUtils.formatRupiah(order.tax)}</td></tr>"""
        } else ""

        val refRow = if (!order.paymentReference.isNullOrBlank()) {
            """<tr><td>Ref Bayar</td><td class="right">${escapeHtml(order.paymentReference.take(18))}</td></tr>"""
        } else ""

        val notesSection = if (!order.notes.isNullOrBlank()) {
            """<div class="divider"></div><div class="notes">Catatan: ${escapeHtml(order.notes)}</div>"""
        } else ""

        val fontSize = if (paperSize == ReceiptPaperSize.THERMAL_58) "11px" else "12px"

        return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <style>
            * { box-sizing: border-box; }
            body {
              font-family: 'Courier New', Courier, monospace;
              font-size: $fontSize;
              color: #111;
              background: #fff;
              margin: 0 auto;
              padding: 18px 16px;
              max-width: ${paperSize.maxWidthPx}px;
            }
            .center { text-align: center; }
            .right { text-align: right; }
            .bold { font-weight: bold; }
            .title { font-size: 18px; font-weight: bold; letter-spacing: 1px; margin-bottom: 3px; }
            .subtitle { font-size: 11px; color: #555; margin-bottom: 8px; }
            .divider { border-top: 1px dashed #333; margin: 10px 0; }
            table { width: 100%; border-collapse: collapse; }
            td { padding: 2px 0; vertical-align: top; }
            .item-name { font-weight: bold; padding-top: 4px; }
            .item-qty { color: #444; padding-bottom: 4px; }
            .grand-total td { font-size: 14px; font-weight: bold; padding-top: 6px; padding-bottom: 4px; }
            .notes { font-size: 11px; color: #333; }
            .footer { margin-top: 14px; font-size: 11px; color: #555; line-height: 1.5; }
          </style>
        </head>
        <body>
          <div class="center">
            <div class="title">KASIR TOKO</div>
            <div class="subtitle">Struk Transaksi Resmi</div>
          </div>
          <div class="divider"></div>
          <table>
            <tr><td>Invoice</td><td class="right bold">$invoice</td></tr>
            <tr><td>Tanggal</td><td class="right">$date</td></tr>
            <tr><td>Status</td><td class="right bold">$statusText</td></tr>
            <tr><td>Tipe</td><td class="right">$orderTypeLabel</td></tr>
            <tr><td>Pelanggan</td><td class="right">$customer</td></tr>
            <tr><td>Kasir</td><td class="right">$staff</td></tr>
          </table>
          <div class="divider"></div>
          <table>
            $itemsHtml
          </table>
          <div class="divider"></div>
          <table>
            <tr><td>Subtotal</td><td class="right">${FormatUtils.formatRupiah(order.subtotalAmount)}</td></tr>
            $discountRow
            $taxRow
            <tr class="grand-total"><td>GRAND TOTAL</td><td class="right">${FormatUtils.formatRupiah(order.grandTotal)}</td></tr>
            <tr><td>Bayar ($paymentMethod)</td><td class="right">${FormatUtils.formatRupiah(order.paidAmount)}</td></tr>
            <tr><td>Kembalian</td><td class="right">${FormatUtils.formatRupiah(order.changeAmount)}</td></tr>
            $refRow
          </table>
          $notesSection
          <div class="divider"></div>
          <div class="center footer">
            Terima kasih atas kunjungan Anda!<br/>
            © 2026 Kasir Toko
          </div>
        </body>
        </html>
        """.trimIndent()
    }
}
