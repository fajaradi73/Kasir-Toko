package com.flibrary.kasirtoko.ui.menu

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.data.model.Product
import com.flibrary.kasirtoko.databinding.ItemCategoryHeaderBinding
import com.flibrary.kasirtoko.databinding.ItemProductBinding
import com.flibrary.kasirtoko.util.FormatUtils
import com.flibrary.kasirtoko.util.loadRemoteImage

sealed class MenuListItem {
    data class Header(val categoryName: String, val itemCount: Int) : MenuListItem()
    data class ProductRow(val product: Product) : MenuListItem()
}

class ProductAdapter(
    private val onProductClick: (Product) -> Unit,
    private val onIncrement: (Product) -> Unit,
    private val onDecrement: (Product) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var rows: List<MenuListItem> = emptyList()
    private var cartQuantities: Map<Int, Int> = emptyMap()

    fun submitData(products: List<Product>, quantities: Map<Int, Int>) {
        cartQuantities = quantities
        val grouped = products.groupBy { it.productCategory.ifBlank { "Umum" } }
            .toSortedMap(String.CASE_INSENSITIVE_ORDER)

        val newRows = mutableListOf<MenuListItem>()
        grouped.forEach { (category, list) ->
            newRows.add(MenuListItem.Header(category, list.size))
            list.forEach { product ->
                newRows.add(MenuListItem.ProductRow(product))
            }
        }
        rows = newRows
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (rows[position]) {
            is MenuListItem.Header -> TYPE_HEADER
            is MenuListItem.ProductRow -> TYPE_PRODUCT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(ItemCategoryHeaderBinding.inflate(inflater, parent, false))
        } else {
            ProductViewHolder(ItemProductBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = rows[position]) {
            is MenuListItem.Header -> (holder as? HeaderViewHolder)?.bind(item)
            is MenuListItem.ProductRow -> (holder as? ProductViewHolder)?.bind(item.product)
        }
    }

    override fun getItemCount(): Int = rows.size

    inner class HeaderViewHolder(
        private val binding: ItemCategoryHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(header: MenuListItem.Header) {
            binding.tvSectionTitle.text = header.categoryName
            binding.tvSectionCount.text = "${header.itemCount} menu"
        }
    }

    inner class ProductViewHolder(
        private val binding: ItemProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            val ctx = binding.root.context
            binding.tvCategory.text = product.productCategory.ifBlank { "Umum" }
            binding.tvProductName.text = product.productName
            binding.tvProductPrice.text = FormatUtils.formatRupiah(product.productPrice)

            val outOfStock = product.productStock <= 0
            binding.tvProductStock.text = if (outOfStock) {
                "Stok habis"
            } else {
                "Stok: ${product.productStock} ${product.productUnit}"
            }
            binding.tvProductStock.setTextColor(
                ContextCompat.getColor(
                    ctx,
                    if (outOfStock || product.productStock <= product.minStock) R.color.red_500 else R.color.textColorSecondary
                )
            )

            binding.ivProduct.loadRemoteImage(
                path = product.productImage,
                placeholderRes = R.drawable.ic_product_placeholder,
                centerCrop = true
            )

            val qty = cartQuantities[product.productID] ?: 0
            if (qty > 0) {
                binding.btnMinus.visibility = View.VISIBLE
                binding.tvQty.visibility = View.VISIBLE
                binding.tvQty.text = qty.toString()
            } else {
                binding.btnMinus.visibility = View.GONE
                binding.tvQty.visibility = View.GONE
            }

            binding.btnPlus.isEnabled = !outOfStock && qty < product.productStock
            binding.btnPlus.alpha = if (binding.btnPlus.isEnabled) 1f else 0.4f

            binding.root.setOnClickListener { onProductClick(product) }
            binding.btnPlus.setOnClickListener { onIncrement(product) }
            binding.btnMinus.setOnClickListener { onDecrement(product) }
        }
    }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_PRODUCT = 1
    }
}
