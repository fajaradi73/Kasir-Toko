package com.flibrary.kasirtoko.ui.history

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.repository.history.HistoryRepository
import com.flibrary.kasirtoko.util.Constant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class HistoryFilter {
    ALL, COMPLETED, CANCELLED
}

data class HistoryFilterCounts(
    val all: Int = 0,
    val completed: Int = 0,
    val cancelled: Int = 0
)

sealed class HistoryUiState {
    object Loading : HistoryUiState()
    data class Success(val orders: List<Order>) : HistoryUiState()
    data class Error(val message: String) : HistoryUiState()
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private var allHistory: List<Order> = emptyList()
    private var currentFilter: HistoryFilter = HistoryFilter.ALL

    private val _uiState = MutableLiveData<HistoryUiState>()
    val uiState: LiveData<HistoryUiState> = _uiState

    private val _filterCounts = MutableLiveData(HistoryFilterCounts())
    val filterCounts: LiveData<HistoryFilterCounts> = _filterCounts

    private val _activeFilter = MutableLiveData(HistoryFilter.ALL)
    val activeFilter: LiveData<HistoryFilter> = _activeFilter

    fun loadHistory() {
        _uiState.value = HistoryUiState.Loading
        viewModelScope.launch {
            val result = historyRepository.getOrderHistory()
            result.onSuccess { list ->
                allHistory = list
                val completedCount = list.count {
                    it.paymentStatus.equals(Constant.STATUS_COMPLETED, ignoreCase = true) ||
                        it.paymentStatus.equals(Constant.STATUS_PAID, ignoreCase = true)
                }
                val cancelledCount = list.count {
                    it.paymentStatus.equals(Constant.STATUS_CANCELLED, ignoreCase = true)
                }
                _filterCounts.value = HistoryFilterCounts(
                    all = list.size,
                    completed = completedCount,
                    cancelled = cancelledCount
                )
                applyFilter()
            }.onFailure { err ->
                _uiState.value = HistoryUiState.Error(err.message ?: "Gagal mengambil riwayat pesanan")
            }
        }
    }

    fun setFilter(filter: HistoryFilter) {
        currentFilter = filter
        _activeFilter.value = filter
        applyFilter()
    }

    private fun applyFilter() {
        val filtered = when (currentFilter) {
            HistoryFilter.ALL -> allHistory
            HistoryFilter.COMPLETED -> allHistory.filter {
                it.paymentStatus.equals(Constant.STATUS_COMPLETED, ignoreCase = true) ||
                    it.paymentStatus.equals(Constant.STATUS_PAID, ignoreCase = true)
            }
            HistoryFilter.CANCELLED -> allHistory.filter {
                it.paymentStatus.equals(Constant.STATUS_CANCELLED, ignoreCase = true)
            }
        }
        _uiState.value = HistoryUiState.Success(filtered)
    }
}
