package com.flibrary.kasirtoko.ui.checkout

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.databinding.ActivityCheckoutSuccessBinding
import com.flibrary.kasirtoko.ui.base.BaseActivity
import com.flibrary.kasirtoko.ui.common.ReceiptPreviewActivity
import com.flibrary.kasirtoko.ui.home.HomeActivity
import com.flibrary.kasirtoko.util.Constant
import com.flibrary.kasirtoko.util.FormatUtils
import com.flibrary.kasirtoko.util.JsonHelper
import com.flibrary.kasirtoko.util.OrderStatusHelper
import com.flibrary.kasirtoko.util.applySystemBarsPadding
import com.flibrary.kasirtoko.util.renderOrderLines
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CheckoutSuccessActivity : BaseActivity() {

    private lateinit var binding: ActivityCheckoutSuccessBinding
    private var order: Order? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCheckoutSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.main.applySystemBarsPadding()

        order = JsonHelper.fromJson(intent.getStringExtra(EXTRA_ORDER_JSON), Order::class.java)
        val completedOrder = order
        if (completedOrder == null) {
            finish()
            return
        }

        bindReceipt(completedOrder)
        setupActions(completedOrder)
    }

    private fun bindReceipt(order: Order) {
        binding.tvInvoice.text = OrderStatusHelper.formatInvoice(order.invoiceNumber, order.trxID)
        binding.tvDate.text = order.trxDate.ifBlank { "-" }
        binding.tvOrderType.text = OrderStatusHelper.formatOrderType(order)
        binding.tvCustomer.text = order.trxCustomer.ifBlank { "Umum" }
        binding.tvPaymentMethod.text = order.paymentMethod.ifBlank { "CASH" }

        binding.llReceiptItems.renderOrderLines(order.items)

        binding.tvSubtotal.text = FormatUtils.formatRupiah(order.subtotalAmount)
        if (order.discount > 0) {
            binding.llDiscountRow.visibility = View.VISIBLE
            binding.tvDiscount.text = "-${FormatUtils.formatRupiah(order.discount)}"
        } else {
            binding.llDiscountRow.visibility = View.GONE
        }

        binding.tvGrandTotal.text = FormatUtils.formatRupiah(order.grandTotal)
        binding.tvPaidAmount.text = FormatUtils.formatRupiah(order.paidAmount)
        binding.tvChangeAmount.text = FormatUtils.formatRupiah(order.changeAmount)
    }

    private fun setupActions(order: Order) {
        binding.btnPrintReceipt.setOnClickListener {
            startActivity(ReceiptPreviewActivity.createIntent(this, order))
        }

        binding.btnViewOrders.setOnClickListener {
            navigateToHome(Constant.TRANSACTION)
        }

        binding.btnBackToMenu.setOnClickListener {
            navigateToHome(Constant.MENU)
        }
    }

    private fun navigateToHome(targetTab: String) {
        val intent = Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(HomeActivity.EXTRA_TARGET_TAB, targetTab)
        }
        startActivity(intent)
        finish()
    }

    companion object {
        private const val EXTRA_ORDER_JSON = "extra_order_json"

        fun createIntent(context: Context, order: Order): Intent {
            return Intent(context, CheckoutSuccessActivity::class.java).apply {
                putExtra(EXTRA_ORDER_JSON, JsonHelper.toJson(order))
            }
        }
    }
}
