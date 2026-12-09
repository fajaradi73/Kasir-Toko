package com.flibrary.kasirtoko.util

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.data.model.CartItem
import com.flibrary.kasirtoko.data.model.OrderItem
import com.flibrary.kasirtoko.databinding.ItemOrderDetailLineBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

fun View.applySystemBarsPadding(applyBottom: Boolean = true) {
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(
            systemBars.left,
            systemBars.top,
            systemBars.right,
            if (applyBottom) systemBars.bottom else 0
        )
        insets
    }
}

fun TextView.applySegmentTabStyle(selected: Boolean, activeColor: Int) {
    if (selected) {
        setBackgroundResource(R.drawable.bg_badge_rounded)
        backgroundTintList = ColorStateList.valueOf(activeColor)
        setTextColor(ContextCompat.getColor(context, R.color.white))
        setTypeface(null, Typeface.BOLD)
        elevation = 2f * resources.displayMetrics.density
    } else {
        background = null
        setTextColor(ContextCompat.getColor(context, R.color.colorPrimaryDark))
        setTypeface(null, Typeface.NORMAL)
        elevation = 0f
    }
}

fun TextView.bindOrderStatusBadge(paymentStatus: String?) {
    val style = OrderStatusHelper.resolveStatus(paymentStatus)
    text = style.label
    backgroundTintList = ColorStateList.valueOf(Color.parseColor(style.colorHex))
}

fun ImageView.loadRemoteImage(
    path: String?,
    @DrawableRes placeholderRes: Int,
    circleCrop: Boolean = false,
    centerCrop: Boolean = false
) {
    val url = FormatUtils.buildImageUrl(path)
    if (url != null) {
        val request = Glide.with(this)
            .load(url)
            .placeholder(placeholderRes)
            .error(placeholderRes)
        when {
            circleCrop -> request.circleCrop()
            centerCrop -> request.centerCrop()
        }
        request.into(this)
    } else {
        setImageResource(placeholderRes)
    }
}

fun LinearLayout.renderOrderLines(items: List<OrderItem>) {
    removeAllViews()
    val inflater = LayoutInflater.from(context)
    items.forEach { item ->
        val lineBinding = ItemOrderDetailLineBinding.inflate(inflater, this, false)
        lineBinding.tvItemName.text = item.productName
        lineBinding.tvItemQtyPrice.text = "${item.qty} x ${FormatUtils.formatRupiah(item.productPrice)}"
        lineBinding.tvItemSubtotal.text = FormatUtils.formatRupiah(item.subtotal)
        addView(lineBinding.root)
    }
}

fun LinearLayout.renderCartLines(items: List<CartItem>) {
    removeAllViews()
    val inflater = LayoutInflater.from(context)
    items.forEach { item ->
        val lineBinding = ItemOrderDetailLineBinding.inflate(inflater, this, false)
        lineBinding.tvItemName.text = item.product.productName
        lineBinding.tvItemQtyPrice.text = "${item.qty} x ${FormatUtils.formatRupiah(item.product.productPrice)}"
        lineBinding.tvItemSubtotal.text = FormatUtils.formatRupiah(item.subtotal)
        addView(lineBinding.root)
    }
}

fun Context.showConfirmDialog(
    title: String,
    message: String,
    positiveText: String,
    negativeText: String = "Batal",
    onConfirm: () -> Unit
) {
    MaterialAlertDialogBuilder(this)
        .setTitle(title)
        .setMessage(message)
        .setNegativeButton(negativeText, null)
        .setPositiveButton(positiveText) { _, _ -> onConfirm() }
        .show()
}
