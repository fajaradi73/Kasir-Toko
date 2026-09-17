package com.flibrary.kasirtoko.ui.history

import androidx.lifecycle.ViewModel
import com.flibrary.kasirtoko.repository.history.HistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository
) : ViewModel() {
}
