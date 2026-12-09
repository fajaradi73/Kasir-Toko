package com.flibrary.kasirtoko.ui.checkout

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.flibrary.kasirtoko.BuildConfig
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.databinding.ActivityWaitingPaymentBinding
import com.flibrary.kasirtoko.ui.base.BaseActivity
import com.flibrary.kasirtoko.util.FormatUtils
import com.flibrary.kasirtoko.util.JsonHelper
import com.flibrary.kasirtoko.util.OrderStatusHelper
import com.flibrary.kasirtoko.util.applySystemBarsPadding
import com.flibrary.kasirtoko.util.loadRemoteImage
import com.flibrary.kasirtoko.util.showConfirmDialog
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Locale

@AndroidEntryPoint
class WaitingPaymentActivity : BaseActivity() {

    private lateinit var binding: ActivityWaitingPaymentBinding
    private val viewModel: WaitingPaymentViewModel by viewModels()
    private var countDownTimer: CountDownTimer? = null
    private var activeOrder: Order? = null
    private var navigatedToSuccess = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityWaitingPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.main.applySystemBarsPadding()

        val parsedOrder = JsonHelper.fromJson(intent.getStringExtra(EXTRA_ORDER_JSON), Order::class.java)
        if (parsedOrder == null) {
            finish()
            return
        }

        activeOrder = parsedOrder
        bindUi(parsedOrder)
        setupListeners(parsedOrder)
        setupObservers()
        startCountdown(parsedOrder.paymentExpiryTime)

        val lookupId = getLookupId(parsedOrder)
        if (lookupId.isNotBlank()) {
            viewModel.startPolling(lookupId)
        }
    }

    private fun getLookupId(order: Order): String {
        return order.invoiceNumber.ifBlank { order.trxID.toString() }
    }

    private fun bindUi(order: Order) {
        val method = order.paymentMethod.uppercase()
        binding.tvInvoice.text = "${OrderStatusHelper.formatInvoice(order.invoiceNumber, order.trxID)} • $method"
        binding.tvGrandTotal.text = FormatUtils.formatRupiah(order.grandTotal)

        if (method == "QRIS") {
            binding.cardQris.visibility = View.VISIBLE
            binding.cardDebitTransfer.visibility = View.GONE

            val qrUrl = order.paymentQrUrl
            if (!qrUrl.isNullOrBlank()) {
                binding.ivQrCode.loadRemoteImage(qrUrl, R.drawable.ic_product_placeholder)

                if (BuildConfig.ENV_NAME == "DEV") {
                    binding.llSandboxHelper.visibility = View.VISIBLE
                    binding.btnCopyQrUrl.setOnClickListener {
                        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Midtrans QR URL", qrUrl))
                        Toast.makeText(
                            this,
                            "URL QR disalin! Paste di Midtrans QRIS Simulator",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        } else {
            binding.cardQris.visibility = View.GONE
            binding.cardDebitTransfer.visibility = View.VISIBLE
            if (method == "TRANSFER") {
                binding.tvManualTitle.text = getString(R.string.instruksi_transfer_title)
                binding.tvManualDesc.text = getString(R.string.instruksi_transfer_desc)
            } else {
                binding.tvManualTitle.text = getString(R.string.instruksi_debit_title)
                binding.tvManualDesc.text = getString(R.string.instruksi_debit_desc)
            }
        }
    }

    private fun setupListeners(order: Order) {
        binding.toolbar.setNavigationOnClickListener {
            confirmCancelDialog(order)
        }

        binding.btnCheckStatus.setOnClickListener {
            viewModel.checkStatusManually(getLookupId(order))
        }

        binding.btnCancelPayment.setOnClickListener {
            confirmCancelDialog(order)
        }

        binding.btnConfirmManualPayment.setOnClickListener {
            val reference = binding.etPaymentReference.text?.toString()?.trim() ?: ""
            viewModel.confirmManualPayment(getLookupId(order), reference)
        }
    }

    private fun setupObservers() {
        viewModel.isBusy.observe(this) { busy ->
            binding.btnCheckStatus.isEnabled = !busy
            binding.btnCancelPayment.isEnabled = !busy
            binding.btnConfirmManualPayment.isEnabled = !busy
        }

        viewModel.paymentState.observe(this) { state ->
            when (state) {
                is WaitingPaymentState.Waiting -> Unit
                is WaitingPaymentState.Paid -> {
                    if (!navigatedToSuccess) {
                        navigatedToSuccess = true
                        countDownTimer?.cancel()
                        Toast.makeText(this, "Pembayaran diterima!", Toast.LENGTH_SHORT).show()
                        startActivity(CheckoutSuccessActivity.createIntent(this, state.order))
                        finish()
                    }
                }
                is WaitingPaymentState.ExpiredOrCancelled -> {
                    countDownTimer?.cancel()
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                    finish()
                }
                is WaitingPaymentState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun confirmCancelDialog(order: Order) {
        showConfirmDialog(
            title = getString(R.string.batalkan_pembayaran),
            message = "Batalkan pembayaran untuk pesanan ${order.invoiceNumber}? Stok akan dikembalikan.",
            positiveText = "Ya, Batalkan",
            negativeText = "Lanjut Tunggu"
        ) {
            viewModel.cancelPayment(order.trxID)
        }
    }

    private fun startCountdown(expiryTime: String?) {
        val defaultDurationMs = 15L * 60L * 1000L
        val remainingMs = parseRemainingMillis(expiryTime) ?: defaultDurationMs

        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(remainingMs, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSeconds = millisUntilFinished / 1000L
                val minutes = totalSeconds / 60L
                val seconds = totalSeconds % 60L
                binding.tvCountdown.text = String.format(
                    Locale.getDefault(),
                    "Batas waktu: %02d:%02d",
                    minutes,
                    seconds
                )
            }

            override fun onFinish() {
                binding.tvCountdown.text = "Waktu pembayaran habis"
                val order = activeOrder ?: return
                viewModel.checkStatusManually(getLookupId(order))
            }
        }.start()
    }

    private fun parseRemainingMillis(expiryTime: String?): Long? {
        if (expiryTime.isNullOrBlank()) return null
        val patterns = listOf("yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd'T'HH:mm:ss")
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.getDefault())
                val parsed = sdf.parse(expiryTime.take(19))
                if (parsed != null) {
                    val diff = parsed.time - System.currentTimeMillis()
                    if (diff > 5000L) return diff
                }
            } catch (_: Exception) {
                // Coba format berikutnya
            }
        }
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
        viewModel.stopPolling()
    }

    companion object {
        private const val EXTRA_ORDER_JSON = "extra_order_json"

        fun createIntent(context: Context, order: Order): Intent {
            return Intent(context, WaitingPaymentActivity::class.java).apply {
                putExtra(EXTRA_ORDER_JSON, JsonHelper.toJson(order))
            }
        }
    }
}
