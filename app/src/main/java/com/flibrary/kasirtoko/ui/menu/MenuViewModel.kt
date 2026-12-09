package com.flibrary.kasirtoko.ui.menu

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flibrary.kasirtoko.data.model.CartItem
import com.flibrary.kasirtoko.data.model.CreateOrderRequest
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.data.model.OrderItemRequest
import com.flibrary.kasirtoko.data.model.Product
import com.flibrary.kasirtoko.repository.menu.MenuRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryTabItem(
    val name: String,
    val count: Int
)

sealed class ProductUiState {
    object Loading : ProductUiState()
    data class Success(val products: List<Product>) : ProductUiState()
    data class Error(val message: String) : ProductUiState()
}

sealed class OrderSubmitState {
    object Idle : OrderSubmitState()
    object Loading : OrderSubmitState()
    data class Success(val order: Order) : OrderSubmitState()
    data class Error(val message: String) : OrderSubmitState()
}

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val menuRepository: MenuRepository
) : ViewModel() {

    private var allProducts: List<Product> = emptyList()
    private var currentSearch: String = ""
    private var currentCategory: String = ""

    private val _uiState = MutableLiveData<ProductUiState>()
    val uiState: LiveData<ProductUiState> = _uiState

    private val _categoryTabs = MutableLiveData<List<CategoryTabItem>>(emptyList())
    val categoryTabs: LiveData<List<CategoryTabItem>> = _categoryTabs

    private val _selectedCategory = MutableLiveData<String>("")
    val selectedCategory: LiveData<String> = _selectedCategory

    private val _cart = MutableLiveData<Map<Int, CartItem>>(emptyMap())
    val cart: LiveData<Map<Int, CartItem>> = _cart

    private val _orderSubmitState = MutableLiveData<OrderSubmitState>(OrderSubmitState.Idle)
    val orderSubmitState: LiveData<OrderSubmitState> = _orderSubmitState

    fun loadProducts() {
        _uiState.value = ProductUiState.Loading
        viewModelScope.launch {
            val result = menuRepository.getProducts()
            result.onSuccess { list ->
                allProducts = list
                val grouped = list.groupBy { it.productCategory.ifBlank { "Umum" } }
                    .toSortedMap(String.CASE_INSENSITIVE_ORDER)
                val tabs = grouped.map { (name, items) -> CategoryTabItem(name, items.size) }

                if (tabs.isNotEmpty() && tabs.none { it.name.equals(currentCategory, ignoreCase = true) }) {
                    currentCategory = tabs.first().name
                } else if (tabs.isEmpty()) {
                    currentCategory = ""
                }

                _selectedCategory.value = currentCategory
                _categoryTabs.value = tabs
                applyFilter()
            }.onFailure { err ->
                _uiState.value = ProductUiState.Error(err.message ?: "Gagal memuat produk")
            }
        }
    }

    fun setSearch(query: String) {
        currentSearch = query.trim()
        applyFilter()
    }

    fun setCategory(category: String) {
        currentCategory = category
        _selectedCategory.value = category
        applyFilter()
    }

    private fun applyFilter() {
        val filtered = allProducts.filter { product ->
            val productCat = product.productCategory.ifBlank { "Umum" }
            if (currentSearch.isNotBlank()) {
                product.productName.contains(currentSearch, ignoreCase = true) ||
                    (product.productBarcode?.contains(currentSearch, ignoreCase = true) == true) ||
                    productCat.contains(currentSearch, ignoreCase = true)
            } else {
                currentCategory.isBlank() || productCat.equals(currentCategory, ignoreCase = true)
            }
        }
        _uiState.value = ProductUiState.Success(filtered)
    }

    fun incrementCart(product: Product) {
        val current = _cart.value.orEmpty().toMutableMap()
        val existing = current[product.productID]
        val nextQty = (existing?.qty ?: 0) + 1
        if (nextQty <= product.productStock) {
            current[product.productID] = CartItem(product, nextQty)
            _cart.value = current
        }
    }

    fun decrementCart(product: Product) {
        val current = _cart.value.orEmpty().toMutableMap()
        val existing = current[product.productID] ?: return
        val nextQty = existing.qty - 1
        if (nextQty <= 0) {
            current.remove(product.productID)
        } else {
            current[product.productID] = CartItem(product, nextQty)
        }
        _cart.value = current
    }

    fun setCartQty(productId: Int, qty: Int) {
        val product = allProducts.firstOrNull { it.productID == productId } ?: return
        val current = _cart.value.orEmpty().toMutableMap()
        val safeQty = qty.coerceIn(0, product.productStock)
        if (safeQty <= 0) {
            current.remove(productId)
        } else {
            current[productId] = CartItem(product, safeQty)
        }
        _cart.value = current
    }

    fun clearCart() {
        _cart.value = emptyMap()
    }

    fun getCartTotalAmount(): Double =
        _cart.value.orEmpty().values.sumOf { it.subtotal }

    fun getCartTotalItems(): Int =
        _cart.value.orEmpty().values.sumOf { it.qty }

    fun submitOrder(
        orderType: String,
        tableNumber: String?,
        customerName: String?,
        paymentMethod: String,
        paidAmount: Double,
        notes: String
    ) {
        val items = _cart.value.orEmpty().values.map {
            OrderItemRequest(productID = it.product.productID, qty = it.qty)
        }
        if (items.isEmpty()) {
            _orderSubmitState.value = OrderSubmitState.Error("Keranjang masih kosong")
            return
        }

        _orderSubmitState.value = OrderSubmitState.Loading
        viewModelScope.launch {
            val request = CreateOrderRequest(
                items = items,
                paidAmount = paidAmount,
                paymentMethod = paymentMethod,
                orderType = orderType,
                tableNumber = tableNumber?.takeIf { it.isNotBlank() },
                trxCustomer = customerName?.takeIf { it.isNotBlank() },
                notes = notes
            )
            val result = menuRepository.createOrder(request)
            result.onSuccess { order ->
                clearCart()
                _orderSubmitState.value = OrderSubmitState.Success(order)
                loadProducts()
            }.onFailure { err ->
                _orderSubmitState.value = OrderSubmitState.Error(err.message ?: "Gagal membuat pesanan")
            }
        }
    }

    fun resetOrderSubmitState() {
        _orderSubmitState.value = OrderSubmitState.Idle
    }
}
