package com.flibrary.kasirtoko.ui.transaction

import androidx.lifecycle.ViewModel
import com.flibrary.kasirtoko.repository.transaction.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {
}
