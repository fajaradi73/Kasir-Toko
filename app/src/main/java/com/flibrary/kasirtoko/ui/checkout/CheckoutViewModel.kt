package com.flibrary.kasirtoko.ui.checkout

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flibrary.kasirtoko.data.model.CartItem
import com.flibrary.kasirtoko.data.model.CreateOrderRequest
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.data.model.OrderItemRequest
import com.flibrary.kasirtoko.repository.menu.MenuRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class CheckoutSubmitState {
    object Idle : CheckoutSubmitState()
    object Loading : CheckoutSubmitState()
    data class Success(val order: Order) : CheckoutSubmitState()
    data class Error(val message: String) : CheckoutSubmitState()
}

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val _submitState = MutableLiveData<CheckoutSubmitState>(CheckoutSubmitState.Idle)
    val submitState: LiveData<CheckoutSubmitState> = _submitState

    fun submitOrder(
        cartItems: List<CartItem>,
        orderType: String,
        tableNumber: String?,
        externalOrderId: String?,
        customerName: String?,
        paymentMethod: String,
        discount: Double,
        paidAmount: Double,
        notes: String
    ) {
        if (cartItems.isEmpty()) {
            _submitState.value = CheckoutSubmitState.Error("Keranjang belanja kosong")
            return
        }

        _submitState.value = CheckoutSubmitState.Loading
        viewModelScope.launch {
            val request = CreateOrderRequest(
                items = cartItems.map {
                    OrderItemRequest(productID = it.product.productID, qty = it.qty)
                },
                paidAmount = paidAmount,
                paymentMethod = paymentMethod,
                orderType = orderType,
                tableNumber = tableNumber?.takeIf { it.isNotBlank() },
                externalOrderId = externalOrderId?.takeIf { it.isNotBlank() },
                trxCustomer = customerName?.takeIf { it.isNotBlank() },
                discount = discount,
                notes = notes
            )
            menuRepository.createOrder(request).onSuccess { order ->
                _submitState.value = CheckoutSubmitState.Success(order)
            }.onFailure { err ->
                _submitState.value = CheckoutSubmitState.Error(err.message ?: "Gagal memproses pesanan")
            }
        }
    }

    fun resetState() {
        _submitState.value = CheckoutSubmitState.Idle
    }
}
