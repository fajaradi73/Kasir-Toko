package com.flibrary.kasirtoko.ui.transaction

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.repository.transaction.TransactionRepository
import com.flibrary.kasirtoko.util.Constant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class OrderTypeFilter {
    ALL, DINE_IN, TAKEAWAY, OJOL
}

data class OrderFilterCounts(
    val all: Int = 0,
    val dineIn: Int = 0,
    val takeaway: Int = 0,
    val ojol: Int = 0
)

sealed class OrdersUiState {
    object Loading : OrdersUiState()
    data class Success(val orders: List<Order>) : OrdersUiState()
    data class Error(val message: String) : OrdersUiState()
}

sealed class OrderActionState {
    object Idle : OrderActionState()
    data class Success(val message: String) : OrderActionState()
    data class Error(val message: String) : OrderActionState()
}

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private var allOrders: List<Order> = emptyList()
    private var currentFilter: OrderTypeFilter = OrderTypeFilter.ALL

    private val _uiState = MutableLiveData<OrdersUiState>()
    val uiState: LiveData<OrdersUiState> = _uiState

    private val _filterCounts = MutableLiveData(OrderFilterCounts())
    val filterCounts: LiveData<OrderFilterCounts> = _filterCounts

    private val _activeFilter = MutableLiveData(OrderTypeFilter.ALL)
    val activeFilter: LiveData<OrderTypeFilter> = _activeFilter

    private val _actionState = MutableLiveData<OrderActionState>(OrderActionState.Idle)
    val actionState: LiveData<OrderActionState> = _actionState

    fun loadProcessOrders() {
        _uiState.value = OrdersUiState.Loading
        viewModelScope.launch {
            val result = transactionRepository.getProcessOrders()
            result.onSuccess { list ->
                allOrders = list
                val ojolCount = list.count { Constant.isOjolOrderType(it.orderType) }
                val takeawayCount = list.count {
                    it.orderType.equals(Constant.ORDER_TYPE_TAKEAWAY, ignoreCase = true)
                }
                val dineInCount = list.size - takeawayCount - ojolCount
                _filterCounts.value = OrderFilterCounts(
                    all = list.size,
                    dineIn = dineInCount,
                    takeaway = takeawayCount,
                    ojol = ojolCount
                )
                applyFilter()
            }.onFailure { err ->
                _uiState.value = OrdersUiState.Error(err.message ?: "Gagal mengambil pesanan in-progress")
            }
        }
    }

    fun setFilter(filter: OrderTypeFilter) {
        currentFilter = filter
        _activeFilter.value = filter
        applyFilter()
    }

    private fun applyFilter() {
        val filtered = when (currentFilter) {
            OrderTypeFilter.ALL -> allOrders
            OrderTypeFilter.DINE_IN -> allOrders.filter {
                !it.orderType.equals(Constant.ORDER_TYPE_TAKEAWAY, ignoreCase = true) &&
                    !Constant.isOjolOrderType(it.orderType)
            }
            OrderTypeFilter.TAKEAWAY -> allOrders.filter {
                it.orderType.equals(Constant.ORDER_TYPE_TAKEAWAY, ignoreCase = true)
            }
            OrderTypeFilter.OJOL -> allOrders.filter {
                Constant.isOjolOrderType(it.orderType)
            }
        }
        _uiState.value = OrdersUiState.Success(filtered)
    }

    fun completeOrder(order: Order) {
        viewModelScope.launch {
            val result = transactionRepository.completeOrder(order.trxID)
            result.onSuccess {
                _actionState.value = OrderActionState.Success("Pesanan ${order.invoiceNumber} selesai dan dipindah ke Riwayat")
                loadProcessOrders()
            }.onFailure { err ->
                _actionState.value = OrderActionState.Error(err.message ?: "Gagal menyelesaikan pesanan")
            }
        }
    }

    fun cancelOrder(order: Order) {
        viewModelScope.launch {
            val result = transactionRepository.cancelOrder(order.trxID)
            result.onSuccess {
                _actionState.value = OrderActionState.Success("Pesanan ${order.invoiceNumber} dibatalkan dan dipindah ke Riwayat")
                loadProcessOrders()
            }.onFailure { err ->
                _actionState.value = OrderActionState.Error(err.message ?: "Gagal membatalkan pesanan")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = OrderActionState.Idle
    }
}
