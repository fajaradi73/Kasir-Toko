package com.flibrary.kasirtoko.ui.common

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.databinding.ActivityOrderDetailBinding
import com.flibrary.kasirtoko.ui.base.BaseActivity
import com.flibrary.kasirtoko.util.FormatUtils
import com.flibrary.kasirtoko.util.JsonHelper
import com.flibrary.kasirtoko.util.OrderStatusHelper
import com.flibrary.kasirtoko.util.applySystemBarsPadding
import com.flibrary.kasirtoko.util.bindOrderStatusBadge
import com.flibrary.kasirtoko.util.renderOrderLines
import com.flibrary.kasirtoko.util.showConfirmDialog
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OrderDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityOrderDetailBinding
    private val viewModel: OrderDetailViewModel by viewModels()
    private var currentOrder: Order? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.main.applySystemBarsPadding()
        binding.toolbar.setNavigationOnClickListener { finish() }

        val initialOrder = JsonHelper.fromJson(intent.getStringExtra(EXTRA_ORDER_JSON), Order::class.java)
        if (initialOrder == null) {
            finish()
            return
        }

        setupObservers()
        setupActions()

        viewModel.setInitialOrder(initialOrder)
        val lookupId = if (initialOrder.trxID > 0) initialOrder.trxID.toString() else initialOrder.invoiceNumber
        if (lookupId.isNotBlank()) {
            viewModel.refreshOrder(lookupId)
        }
    }

    private fun setupObservers() {
        viewModel.order.observe(this) { order ->
            currentOrder = order
            bindOrder(order)
        }

        viewModel.actionState.observe(this) { state ->
            when (state) {
                is OrderDetailActionState.Idle -> {
                    setActionButtonsEnabled(true)
                }
                is OrderDetailActionState.Loading -> {
                    setActionButtonsEnabled(false)
                }
                is OrderDetailActionState.Updated -> {
                    setActionButtonsEnabled(true)
                    setResult(RESULT_OK)
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                    viewModel.resetActionState()
                }
                is OrderDetailActionState.Error -> {
                    setActionButtonsEnabled(true)
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                    viewModel.resetActionState()
                }
            }
        }
    }

    private fun setActionButtonsEnabled(enabled: Boolean) {
        binding.btnCompleteOrder.isEnabled = enabled
        binding.btnCancelOrder.isEnabled = enabled
    }

    private fun setupActions() {
        binding.btnPrintReceipt.setOnClickListener {
            val order = currentOrder ?: return@setOnClickListener
            startActivity(ReceiptPreviewActivity.createIntent(this, order))
        }

        binding.btnCompleteOrder.setOnClickListener {
            val order = currentOrder ?: return@setOnClickListener
            showConfirmDialog(
                title = "Selesaikan Pesanan",
                message = "Tandai pesanan ${order.invoiceNumber} sebagai selesai?",
                positiveText = "Selesaikan"
            ) {
                viewModel.completeOrder(order.trxID)
            }
        }

        binding.btnCancelOrder.setOnClickListener {
            val order = currentOrder ?: return@setOnClickListener
            showConfirmDialog(
                title = "Batalkan Pesanan",
                message = "Batalkan pesanan ${order.invoiceNumber}? Stok produk akan dikembalikan.",
                positiveText = "Ya, Batalkan",
                negativeText = "Tidak"
            ) {
                viewModel.cancelOrder(order.trxID)
            }
        }
    }

    private fun bindOrder(order: Order) {
        binding.tvInvoice.text = OrderStatusHelper.formatInvoice(order.invoiceNumber, order.trxID)
        binding.tvDate.text = order.trxDate.ifBlank { "-" }
        binding.tvStatusBadge.bindOrderStatusBadge(order.paymentStatus)
        binding.tvOrderType.text = OrderStatusHelper.formatOrderType(order)
        binding.tvCustomer.text = order.trxCustomer.ifBlank { "Umum" }
        binding.tvStaff.text = order.trxStaff.ifBlank { "-" }
        binding.tvPaymentMethod.text = order.paymentMethod.ifBlank { "CASH" }

        binding.llItemsContainer.renderOrderLines(order.items)

        binding.tvSubtotal.text = FormatUtils.formatRupiah(order.subtotalAmount)
        if (order.discount > 0) {
            binding.llDiscountRow.visibility = View.VISIBLE
            binding.tvDiscount.text = "-${FormatUtils.formatRupiah(order.discount)}"
        } else {
            binding.llDiscountRow.visibility = View.GONE
        }

        if (order.tax > 0) {
            binding.llTaxRow.visibility = View.VISIBLE
            binding.tvTax.text = FormatUtils.formatRupiah(order.tax)
        } else {
            binding.llTaxRow.visibility = View.GONE
        }

        binding.tvGrandTotal.text = FormatUtils.formatRupiah(order.grandTotal)
        binding.tvPaidAmount.text = FormatUtils.formatRupiah(order.paidAmount)
        binding.tvChangeAmount.text = FormatUtils.formatRupiah(order.changeAmount)

        if (!order.notes.isNullOrBlank()) {
            binding.tvNotes.visibility = View.VISIBLE
            binding.tvNotes.text = "Catatan: ${order.notes}"
        } else {
            binding.tvNotes.visibility = View.GONE
        }

        binding.llProcessActions.visibility =
            if (OrderStatusHelper.isProcessStatus(order.paymentStatus)) View.VISIBLE else View.GONE
    }

    companion object {
        private const val EXTRA_ORDER_JSON = "extra_order_json"

        fun createIntent(context: Context, order: Order): Intent {
            return Intent(context, OrderDetailActivity::class.java).apply {
                putExtra(EXTRA_ORDER_JSON, JsonHelper.toJson(order))
            }
        }
    }
}
