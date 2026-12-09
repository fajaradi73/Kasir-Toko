package com.flibrary.kasirtoko.ui.common

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.databinding.ActivityReceiptPreviewBinding
import com.flibrary.kasirtoko.ui.base.BaseActivity
import com.flibrary.kasirtoko.util.JsonHelper
import com.flibrary.kasirtoko.util.ReceiptPaperSize
import com.flibrary.kasirtoko.util.ReceiptPrinterHelper
import com.flibrary.kasirtoko.util.applySegmentTabStyle
import com.flibrary.kasirtoko.util.applySystemBarsPadding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReceiptPreviewActivity : BaseActivity() {

    private lateinit var binding: ActivityReceiptPreviewBinding
    private var order: Order? = null
    private var selectedPaperSize: ReceiptPaperSize = ReceiptPaperSize.THERMAL_80
    private var isPreviewReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityReceiptPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.main.applySystemBarsPadding()

        val parsed = JsonHelper.fromJson(intent.getStringExtra(EXTRA_ORDER_JSON), Order::class.java)
        if (parsed == null) {
            finish()
            return
        }

        order = parsed
        setupWebView()
        setupListeners(parsed)
        selectPaperSize(ReceiptPaperSize.THERMAL_80, parsed)
    }

    private fun setupWebView() {
        binding.webViewReceipt.apply {
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = false
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    isPreviewReady = true
                    binding.btnPrintNow.isEnabled = true
                }
            }
        }
    }

    private fun setupListeners(targetOrder: Order) {
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnBack.setOnClickListener { finish() }

        binding.tabPaper58.setOnClickListener {
            selectPaperSize(ReceiptPaperSize.THERMAL_58, targetOrder)
        }
        binding.tabPaper80.setOnClickListener {
            selectPaperSize(ReceiptPaperSize.THERMAL_80, targetOrder)
        }
        binding.tabPaperA6.setOnClickListener {
            selectPaperSize(ReceiptPaperSize.STANDARD_A6, targetOrder)
        }

        binding.btnPrintNow.setOnClickListener {
            if (!isPreviewReady) {
                Toast.makeText(this, "Menyiapkan preview struk...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            ReceiptPrinterHelper.printFromWebView(
                context = this,
                webView = binding.webViewReceipt,
                order = targetOrder,
                paperSize = selectedPaperSize
            )
        }
    }

    private fun selectPaperSize(size: ReceiptPaperSize, targetOrder: Order) {
        selectedPaperSize = size
        isPreviewReady = false
        binding.btnPrintNow.isEnabled = false

        val primary = ContextCompat.getColor(this, R.color.colorPrimary)
        binding.tabPaper58.applySegmentTabStyle(size == ReceiptPaperSize.THERMAL_58, primary)
        binding.tabPaper80.applySegmentTabStyle(size == ReceiptPaperSize.THERMAL_80, primary)
        binding.tabPaperA6.applySegmentTabStyle(size == ReceiptPaperSize.STANDARD_A6, primary)

        val html = ReceiptPrinterHelper.buildReceiptHtml(targetOrder, size)
        binding.webViewReceipt.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    companion object {
        private const val EXTRA_ORDER_JSON = "extra_order_json"

        fun createIntent(context: Context, order: Order): Intent {
            return Intent(context, ReceiptPreviewActivity::class.java).apply {
                putExtra(EXTRA_ORDER_JSON, JsonHelper.toJson(order))
            }
        }
    }
}
