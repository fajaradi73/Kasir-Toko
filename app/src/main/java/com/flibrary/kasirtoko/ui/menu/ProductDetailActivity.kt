package com.flibrary.kasirtoko.ui.menu

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.data.model.Product
import com.flibrary.kasirtoko.databinding.ActivityProductDetailBinding
import com.flibrary.kasirtoko.ui.base.BaseActivity
import com.flibrary.kasirtoko.util.FormatUtils
import com.flibrary.kasirtoko.util.JsonHelper
import com.flibrary.kasirtoko.util.applySystemBarsPadding
import com.flibrary.kasirtoko.util.loadRemoteImage
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProductDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private var product: Product? = null
    private var selectedQty: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.main.applySystemBarsPadding()
        binding.toolbar.setNavigationOnClickListener { finish() }

        product = JsonHelper.fromJson(intent.getStringExtra(EXTRA_PRODUCT_JSON), Product::class.java)
        val currentCartQty = intent.getIntExtra(EXTRA_CURRENT_QTY, 0)

        val item = product
        if (item == null) {
            finish()
            return
        }

        selectedQty = when {
            item.productStock <= 0 -> 0
            currentCartQty > 0 -> currentCartQty
            else -> 1
        }

        bindProduct(item)
        setupActions(item, currentCartQty)
    }

    private fun bindProduct(item: Product) {
        binding.tvCategory.text = item.productCategory.ifBlank { "Umum" }
        binding.tvProductName.text = item.productName
        binding.tvProductPrice.text = FormatUtils.formatRupiah(item.productPrice)

        val outOfStock = item.productStock <= 0
        binding.tvStock.text = if (outOfStock) {
            "Stok Habis"
        } else {
            "${item.productStock} ${item.productUnit}"
        }
        binding.tvStock.setTextColor(
            ContextCompat.getColor(
                this,
                if (outOfStock || item.productStock <= item.minStock) R.color.red_500 else R.color.colorBlack
            )
        )
        binding.tvBarcode.text = item.productBarcode?.takeIf { it.isNotBlank() } ?: "-"
        binding.tvDescription.text = item.productDesc?.takeIf { it.isNotBlank() }
            ?: "Tidak ada deskripsi tambahan untuk produk ini."

        binding.ivProductBanner.loadRemoteImage(
            path = item.productImage,
            placeholderRes = R.drawable.ic_product_placeholder,
            centerCrop = true
        )

        updateQtyControls(item)
    }

    private fun setupActions(item: Product, initialCartQty: Int) {
        binding.btnMinus.setOnClickListener {
            if (selectedQty > 0) {
                selectedQty--
                updateQtyControls(item)
            }
        }

        binding.btnPlus.setOnClickListener {
            if (selectedQty < item.productStock) {
                selectedQty++
                updateQtyControls(item)
            }
        }

        binding.btnAddToCart.setOnClickListener {
            val resultIntent = Intent().apply {
                putExtra(RESULT_PRODUCT_ID, item.productID)
                putExtra(RESULT_QTY, selectedQty)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        if (item.productStock <= 0) {
            binding.btnAddToCart.isEnabled = false
            binding.btnAddToCart.text = getString(R.string.stok_habis)
        } else if (initialCartQty > 0) {
            binding.btnAddToCart.text = getString(R.string.perbarui_keranjang)
        }
    }

    private fun updateQtyControls(item: Product) {
        binding.tvQty.text = selectedQty.toString()
        binding.btnMinus.isEnabled = selectedQty > 0
        binding.btnPlus.isEnabled = selectedQty < item.productStock
        if (item.productStock > 0) {
            val subtotal = item.productPrice * selectedQty
            binding.btnAddToCart.text = if (selectedQty == 0) {
                getString(R.string.hapus_dari_keranjang)
            } else {
                "Simpan • ${FormatUtils.formatRupiah(subtotal)}"
            }
        }
    }

    companion object {
        private const val EXTRA_PRODUCT_JSON = "extra_product_json"
        private const val EXTRA_CURRENT_QTY = "extra_current_qty"
        const val RESULT_PRODUCT_ID = "result_product_id"
        const val RESULT_QTY = "result_qty"

        fun createIntent(context: Context, product: Product, currentQty: Int): Intent {
            return Intent(context, ProductDetailActivity::class.java).apply {
                putExtra(EXTRA_PRODUCT_JSON, JsonHelper.toJson(product))
                putExtra(EXTRA_CURRENT_QTY, currentQty)
            }
        }
    }
}
