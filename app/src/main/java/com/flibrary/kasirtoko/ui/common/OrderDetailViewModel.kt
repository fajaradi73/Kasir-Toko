package com.flibrary.kasirtoko.ui.common

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.repository.transaction.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class OrderDetailActionState {
    object Idle : OrderDetailActionState()
    object Loading : OrderDetailActionState()
    data class Updated(val order: Order, val message: String) : OrderDetailActionState()
    data class Error(val message: String) : OrderDetailActionState()
}

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _order = MutableLiveData<Order>()
    val order: LiveData<Order> = _order

    private val _actionState = MutableLiveData<OrderDetailActionState>(OrderDetailActionState.Idle)
    val actionState: LiveData<OrderDetailActionState> = _actionState

    fun setInitialOrder(initial: Order) {
        _order.value = initial
    }

    fun refreshOrder(id: String) {
        viewModelScope.launch {
            transactionRepository.getOrderDetail(id).onSuccess { fresh ->
                _order.value = fresh
            }
        }
    }

    fun completeOrder(trxID: Int) {
        _actionState.value = OrderDetailActionState.Loading
        viewModelScope.launch {
            transactionRepository.completeOrder(trxID).onSuccess { updated ->
                _order.value = updated
                _actionState.value = OrderDetailActionState.Updated(
                    updated,
                    "Pesanan selesai dan dipindahkan ke Riwayat"
                )
            }.onFailure { err ->
                _actionState.value = OrderDetailActionState.Error(err.message ?: "Gagal menyelesaikan pesanan")
            }
        }
    }

    fun cancelOrder(trxID: Int) {
        _actionState.value = OrderDetailActionState.Loading
        viewModelScope.launch {
            transactionRepository.cancelOrder(trxID).onSuccess { updated ->
                _order.value = updated
                _actionState.value = OrderDetailActionState.Updated(
                    updated,
                    "Pesanan dibatalkan dan stok dikembalikan"
                )
            }.onFailure { err ->
                _actionState.value = OrderDetailActionState.Error(err.message ?: "Gagal membatalkan pesanan")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = OrderDetailActionState.Idle
    }
}
