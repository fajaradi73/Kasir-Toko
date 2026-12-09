package com.flibrary.kasirtoko.ui.checkout

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.data.model.CartItem
import com.flibrary.kasirtoko.databinding.ActivityCheckoutBinding
import com.flibrary.kasirtoko.ui.base.BaseActivity
import com.flibrary.kasirtoko.util.Constant
import com.flibrary.kasirtoko.util.FormatUtils
import com.flibrary.kasirtoko.util.JsonHelper
import com.flibrary.kasirtoko.util.applySystemBarsPadding
import com.flibrary.kasirtoko.util.renderCartLines
import com.google.android.material.card.MaterialCardView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CheckoutActivity : BaseActivity() {

    private lateinit var binding: ActivityCheckoutBinding
    private val viewModel: CheckoutViewModel by viewModels()
    private var cartItems: List<CartItem> = emptyList()
    private var subtotal: Double = 0.0
    private var selectedOrderType: String = Constant.ORDER_TYPE_DINE_IN
    private var selectedPaymentMethod: String = "CASH"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.main.applySystemBarsPadding()
        binding.toolbar.setNavigationOnClickListener { finish() }

        cartItems = JsonHelper.fromJsonList(intent.getStringExtra(EXTRA_CART_JSON))
        if (cartItems.isEmpty()) {
            finish()
            return
        }

        subtotal = cartItems.sumOf { it.subtotal }
        binding.llCartItems.renderCartLines(cartItems)
        setupListeners()
        setupObservers()

        binding.etPaidAmount.setText(subtotal.toLong().toString())
        selectOrderType(Constant.ORDER_TYPE_DINE_IN)
        selectPaymentMethod("CASH")
        recalculateTotals()
    }

    private fun setupListeners() {
        binding.cardDineIn.setOnClickListener { selectOrderType(Constant.ORDER_TYPE_DINE_IN) }
        binding.cardTakeaway.setOnClickListener { selectOrderType(Constant.ORDER_TYPE_TAKEAWAY) }
        binding.cardGoFood.setOnClickListener { selectOrderType(Constant.ORDER_TYPE_GOFOOD) }
        binding.cardGrabFood.setOnClickListener { selectOrderType(Constant.ORDER_TYPE_GRABFOOD) }
        binding.cardShopeeFood.setOnClickListener { selectOrderType(Constant.ORDER_TYPE_SHOPEEFOOD) }

        binding.cardPayCash.setOnClickListener { selectPaymentMethod("CASH") }
        binding.cardPayQris.setOnClickListener { selectPaymentMethod("QRIS") }
        binding.cardPayDebit.setOnClickListener { selectPaymentMethod("DEBIT") }

        val amountWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                recalculateTotals()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        }
        binding.etDiscount.addTextChangedListener(amountWatcher)
        binding.etPaidAmount.addTextChangedListener(amountWatcher)

        binding.btnSubmitCheckout.setOnClickListener {
            submitCheckout()
        }
    }

    private fun selectOrderType(orderType: String) {
        selectedOrderType = orderType
        val isDineIn = orderType == Constant.ORDER_TYPE_DINE_IN
        val isOjol = Constant.isOjolOrderType(orderType)
        val primaryColor = ContextCompat.getColor(this, R.color.colorPrimary)

        styleOptionCard(binding.cardDineIn, binding.tvDineInTitle, binding.ivDineIn, isDineIn, primaryColor, "#E0F2F1")
        styleOptionCard(binding.cardTakeaway, binding.tvTakeawayTitle, binding.ivTakeaway, orderType == Constant.ORDER_TYPE_TAKEAWAY, primaryColor, "#E0F2F1")
        styleOptionCard(binding.cardGoFood, binding.tvGoFoodTitle, binding.ivGoFood, orderType == Constant.ORDER_TYPE_GOFOOD, Color.parseColor("#00AA13"), "#E8F5E9")
        styleOptionCard(binding.cardGrabFood, binding.tvGrabFoodTitle, binding.ivGrabFood, orderType == Constant.ORDER_TYPE_GRABFOOD, Color.parseColor("#00B14F"), "#E8F5E9")
        styleOptionCard(binding.cardShopeeFood, binding.tvShopeeFoodTitle, binding.ivShopeeFood, orderType == Constant.ORDER_TYPE_SHOPEEFOOD, Color.parseColor("#EE4D2D"), "#FBE9E7")

        binding.tilTableNumber.visibility = if (isDineIn) View.VISIBLE else View.GONE
        binding.tilExternalOrderId.visibility = if (isOjol) View.VISIBLE else View.GONE
        if (!isDineIn) {
            binding.tilTableNumber.error = null
        }

        binding.tvOjolPaymentNotice.visibility = if (isOjol) View.VISIBLE else View.GONE
        binding.llPaymentRow1.visibility = if (isOjol) View.GONE else View.VISIBLE

        if (isOjol) {
            val channelLabel = FormatUtils.formatOrderTypeLabel(orderType, null)
            binding.tvOjolPaymentNotice.text = "Pembayaran otomatis tercatat via platform $channelLabel."
            binding.tvNonCashHint.visibility = View.GONE
            binding.tilPaidAmount.visibility = View.GONE
            binding.llChangeRow.visibility = View.GONE
            binding.tilPaidAmount.error = null
            binding.btnSubmitCheckout.text = getString(R.string.simpan_pesanan_ojol)
        } else {
            selectPaymentMethod(selectedPaymentMethod)
        }
        recalculateTotals()
    }

    private fun selectPaymentMethod(method: String) {
        selectedPaymentMethod = method
        val primaryColor = ContextCompat.getColor(this, R.color.colorPrimary)
        styleOptionCard(binding.cardPayCash, binding.tvPayCashTitle, binding.ivPayCash, method == "CASH", primaryColor, "#E0F2F1")
        styleOptionCard(binding.cardPayQris, binding.tvPayQrisTitle, binding.ivPayQris, method == "QRIS", primaryColor, "#E0F2F1")
        styleOptionCard(binding.cardPayDebit, binding.tvPayDebitTitle, binding.ivPayDebit, method == "DEBIT", primaryColor, "#E0F2F1")

        if (Constant.isOjolOrderType(selectedOrderType)) return

        val isCash = method == "CASH"
        binding.tilPaidAmount.visibility = if (isCash) View.VISIBLE else View.GONE
        binding.llChangeRow.visibility = if (isCash) View.VISIBLE else View.GONE
        binding.tvNonCashHint.visibility = if (isCash) View.GONE else View.VISIBLE
        if (method == "QRIS") {
            binding.tvNonCashHint.text = "QRIS dinamis Midtrans akan ditampilkan di layar berikutnya."
        } else if (method == "DEBIT") {
            binding.tvNonCashHint.text = "Siapkan mesin EDC Debit untuk gesek/tap kartu di layar berikutnya."
        }
        binding.btnSubmitCheckout.text = when (method) {
            "QRIS" -> "Lanjut ke Pembayaran QRIS"
            "DEBIT" -> "Lanjut ke Pembayaran Debit"
            else -> getString(R.string.bayar_dan_buat_pesanan)
        }
        if (!isCash) {
            binding.tilPaidAmount.error = null
        }
        recalculateTotals()
    }

    private fun styleOptionCard(
        card: MaterialCardView,
        titleView: TextView,
        iconView: ImageView,
        selected: Boolean,
        activeColor: Int,
        activeBgHex: String
    ) {
        val density = resources.displayMetrics.density
        val inactiveStroke = ContextCompat.getColor(this, R.color.grey_300)
        val inactiveIcon = ContextCompat.getColor(this, R.color.grey_600)
        val textBlack = ContextCompat.getColor(this, R.color.colorBlack)

        if (selected) {
            card.setCardBackgroundColor(Color.parseColor(activeBgHex))
            card.strokeColor = activeColor
            card.strokeWidth = (2 * density).toInt()
            titleView.setTextColor(activeColor)
            iconView.setColorFilter(activeColor)
        } else {
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
            card.strokeColor = inactiveStroke
            card.strokeWidth = (1 * density).toInt()
            titleView.setTextColor(textBlack)
            iconView.setColorFilter(inactiveIcon)
        }
    }

    private fun recalculateTotals() {
        val discount = binding.etDiscount.text?.toString()?.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val grandTotal = (subtotal - discount).coerceAtLeast(0.0)
        val isCash = !Constant.isOjolOrderType(selectedOrderType) && selectedPaymentMethod == "CASH"
        val paid = if (isCash) {
            binding.etPaidAmount.text?.toString()?.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        } else {
            grandTotal
        }
        val change = (paid - grandTotal).coerceAtLeast(0.0)

        binding.tvSubtotal.text = FormatUtils.formatRupiah(subtotal)
        binding.tvDiscount.text = if (discount > 0) "-${FormatUtils.formatRupiah(discount)}" else FormatUtils.formatRupiah(0)
        binding.tvGrandTotal.text = FormatUtils.formatRupiah(grandTotal)
        binding.tvChangeAmount.text = FormatUtils.formatRupiah(change)
    }

    private fun submitCheckout() {
        val isDineIn = selectedOrderType == Constant.ORDER_TYPE_DINE_IN
        val isOjol = Constant.isOjolOrderType(selectedOrderType)
        val tableNumber = binding.etTableNumber.text?.toString()?.trim()
        val externalOrderId = if (isOjol) binding.etExternalOrderId.text?.toString()?.trim() else null

        if (isDineIn && tableNumber.isNullOrBlank()) {
            binding.tilTableNumber.error = "Nomor meja wajib diisi untuk Dine In"
            return
        } else {
            binding.tilTableNumber.error = null
        }

        val effectivePaymentMethod = if (isOjol) "OJOL" else selectedPaymentMethod
        val discount = binding.etDiscount.text?.toString()?.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val grandTotal = (subtotal - discount).coerceAtLeast(0.0)
        val paidAmount = if (effectivePaymentMethod == "CASH") {
            binding.etPaidAmount.text?.toString()?.toDoubleOrNull() ?: grandTotal
        } else {
            grandTotal
        }

        if (effectivePaymentMethod == "CASH" && paidAmount < grandTotal) {
            binding.tilPaidAmount.error = "Nominal bayar kurang dari total (${FormatUtils.formatRupiah(grandTotal)})"
            return
        } else {
            binding.tilPaidAmount.error = null
        }

        val customerName = binding.etCustomerName.text?.toString()?.trim()
        val notes = binding.etNotes.text?.toString()?.trim() ?: ""

        viewModel.submitOrder(
            cartItems = cartItems,
            orderType = selectedOrderType,
            tableNumber = tableNumber,
            externalOrderId = externalOrderId,
            customerName = customerName,
            paymentMethod = effectivePaymentMethod,
            discount = discount,
            paidAmount = paidAmount,
            notes = notes
        )
    }

    private fun setupObservers() {
        viewModel.submitState.observe(this) { state ->
            when (state) {
                is CheckoutSubmitState.Idle -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSubmitCheckout.isEnabled = true
                }
                is CheckoutSubmitState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnSubmitCheckout.isEnabled = false
                }
                is CheckoutSubmitState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSubmitCheckout.isEnabled = true
                    setResult(RESULT_OK)
                    val isWaitingPayment = state.order.paymentStatus.equals(Constant.STATUS_UNPAID, ignoreCase = true)
                    val nextIntent = if (isWaitingPayment) {
                        WaitingPaymentActivity.createIntent(this, state.order)
                    } else {
                        CheckoutSuccessActivity.createIntent(this, state.order)
                    }
                    startActivity(nextIntent)
                    finish()
                }
                is CheckoutSubmitState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSubmitCheckout.isEnabled = true
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                    viewModel.resetState()
                }
            }
        }
    }

    companion object {
        private const val EXTRA_CART_JSON = "extra_cart_json"

        fun createIntent(context: Context, cartItems: List<CartItem>): Intent {
            return Intent(context, CheckoutActivity::class.java).apply {
                putExtra(EXTRA_CART_JSON, JsonHelper.toJson(cartItems))
            }
        }
    }
}
