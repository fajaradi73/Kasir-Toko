package com.flibrary.kasirtoko.ui.common

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.databinding.ItemOrderBinding
import com.flibrary.kasirtoko.util.FormatUtils
import com.flibrary.kasirtoko.util.OrderStatusHelper
import com.flibrary.kasirtoko.util.bindOrderStatusBadge

class OrderAdapter(
    private val showActions: Boolean,
    private val onItemClick: (Order) -> Unit,
    private val onCompleteClick: ((Order) -> Unit)? = null,
    private val onCancelClick: ((Order) -> Unit)? = null
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    private var orders: List<Order> = emptyList()

    fun submitList(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    override fun getItemCount(): Int = orders.size

    inner class OrderViewHolder(
        private val binding: ItemOrderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(order: Order) {
            binding.tvInvoice.text = OrderStatusHelper.formatInvoice(order.invoiceNumber, order.trxID)
            binding.tvDate.text = order.trxDate
            binding.tvStatusBadge.bindOrderStatusBadge(order.paymentStatus)

            val typeLabel = OrderStatusHelper.formatOrderType(order)
            val customer = order.trxCustomer.ifBlank { "Umum" }
            binding.tvOrderMeta.text = "$typeLabel • $customer"

            val itemsPreview = if (order.items.isNotEmpty()) {
                order.items.joinToString(", ") { "${it.qty}x ${it.productName}" }
            } else {
                "${order.totalItem} item"
            }
            binding.tvItemsSummary.text = itemsPreview

            binding.tvPaymentInfo.text = "${order.totalItem} item • ${order.paymentMethod}"
            binding.tvTotal.text = FormatUtils.formatRupiah(order.grandTotal)

            if (showActions && OrderStatusHelper.isProcessStatus(order.paymentStatus)) {
                binding.llOrderActions.visibility = View.VISIBLE
                binding.btnCompleteOrder.setOnClickListener { onCompleteClick?.invoke(order) }
                binding.btnCancelOrder.setOnClickListener { onCancelClick?.invoke(order) }
            } else {
                binding.llOrderActions.visibility = View.GONE
            }

            binding.root.setOnClickListener { onItemClick(order) }
        }
    }
}
