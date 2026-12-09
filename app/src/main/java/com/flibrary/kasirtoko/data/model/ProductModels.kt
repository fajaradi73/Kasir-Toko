package com.flibrary.kasirtoko.data.model

import com.google.gson.annotations.SerializedName

data class ProductListResponse(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("products") val products: List<Product> = emptyList(),
    @SerializedName("total") val total: Int = 0,
    @SerializedName("page") val page: Int = 1,
    @SerializedName("totalPages") val totalPages: Int = 1
)

data class ProductDetailResponse(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: Product? = null
)

data class Product(
    @SerializedName("_id") val mongoId: String? = null,
    @SerializedName("productID") val productID: Int = 0,
    @SerializedName("productBarcode") val productBarcode: String? = null,
    @SerializedName("productName") val productName: String = "",
    @SerializedName("productCategory") val productCategory: String = "Umum",
    @SerializedName("productPrice") val productPrice: Double = 0.0,
    @SerializedName("productStock") val productStock: Int = 0,
    @SerializedName("minStock") val minStock: Int = 5,
    @SerializedName("productUnit") val productUnit: String = "pcs",
    @SerializedName("productImage") val productImage: String? = null,
    @SerializedName("productDesc") val productDesc: String? = null,
    @SerializedName("isActive") val isActive: Boolean = true
)
