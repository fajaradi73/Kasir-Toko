package com.flibrary.kasirtoko.ui.checkout

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.repository.transaction.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class WaitingPaymentState {
    object Waiting : WaitingPaymentState()
    data class Paid(val order: Order) : WaitingPaymentState()
    data class ExpiredOrCancelled(val message: String) : WaitingPaymentState()
    data class Error(val message: String) : WaitingPaymentState()
}

@HiltViewModel
class WaitingPaymentViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _paymentState = MutableLiveData<WaitingPaymentState>(WaitingPaymentState.Waiting)
    val paymentState: LiveData<WaitingPaymentState> = _paymentState

    private val _isBusy = MutableLiveData(false)
    val isBusy: LiveData<Boolean> = _isBusy

    private var pollingJob: Job? = null

    fun startPolling(orderLookupId: String) {
        stopPolling()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(3000L)
                val shouldContinue = pollOnce(orderLookupId, showErrorToast = false)
                if (!shouldContinue) break
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    fun checkStatusManually(orderLookupId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            pollOnce(orderLookupId, showErrorToast = true)
            _isBusy.value = false
        }
    }

    private suspend fun pollOnce(orderLookupId: String, showErrorToast: Boolean): Boolean {
        val result = transactionRepository.checkPaymentStatus(orderLookupId)
        var keepPolling = true
        result.onSuccess { response ->
            val updatedOrder = response.data
            when {
                response.paid && updatedOrder != null -> {
                    stopPolling()
                    _paymentState.value = WaitingPaymentState.Paid(updatedOrder)
                    keepPolling = false
                }
                response.expired -> {
                    stopPolling()
                    _paymentState.value = WaitingPaymentState.ExpiredOrCancelled(
                        response.message ?: "Pembayaran kadaluarsa atau dibatalkan"
                    )
                    keepPolling = false
                }
            }
        }.onFailure { err ->
            if (showErrorToast) {
                _paymentState.value = WaitingPaymentState.Error(
                    err.message ?: "Gagal memeriksa status pembayaran"
                )
            }
        }
        return keepPolling
    }

    fun confirmManualPayment(orderLookupId: String, paymentReference: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = transactionRepository.confirmPayment(orderLookupId, paymentReference)
            _isBusy.value = false
            result.onSuccess { updatedOrder ->
                stopPolling()
                _paymentState.value = WaitingPaymentState.Paid(updatedOrder)
            }.onFailure { err ->
                _paymentState.value = WaitingPaymentState.Error(
                    err.message ?: "Gagal mengonfirmasi pembayaran"
                )
            }
        }
    }

    fun cancelPayment(trxID: Int) {
        viewModelScope.launch {
            _isBusy.value = true
            stopPolling()
            val result = transactionRepository.cancelOrder(trxID)
            _isBusy.value = false
            result.onSuccess {
                _paymentState.value = WaitingPaymentState.ExpiredOrCancelled("Pembayaran dibatalkan")
            }.onFailure { err ->
                _paymentState.value = WaitingPaymentState.Error(
                    err.message ?: "Gagal membatalkan pembayaran"
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPolling()
    }
}
