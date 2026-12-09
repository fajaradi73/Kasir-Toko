package com.flibrary.kasirtoko.ui.history

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.flibrary.kasirtoko.testutils.FakeHistoryRepository
import com.flibrary.kasirtoko.testutils.MainDispatcherRule
import com.flibrary.kasirtoko.testutils.TestFixtures
import com.flibrary.kasirtoko.util.Constant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var historyRepository: FakeHistoryRepository
    private lateinit var viewModel: HistoryViewModel

    private val completed = TestFixtures.sampleOrder(trxID = 1, paymentStatus = Constant.STATUS_COMPLETED)
    private val paid = TestFixtures.sampleOrder(trxID = 2, paymentStatus = Constant.STATUS_PAID)
    private val cancelled = TestFixtures.sampleOrder(trxID = 3, paymentStatus = Constant.STATUS_CANCELLED)

    @Before
    fun setUp() {
        historyRepository = FakeHistoryRepository()
        viewModel = HistoryViewModel(historyRepository)
    }

    @Test
    fun `loadHistory computes counts for COMPLETED PAID and CANCELLED and filters accurately`() = runTest {
        historyRepository.getOrderHistoryHandler = {
            Result.success(listOf(completed, paid, cancelled))
        }

        viewModel.loadHistory()

        assertEquals(
            HistoryFilterCounts(all = 3, completed = 2, cancelled = 1),
            viewModel.filterCounts.value
        )
        assertEquals(HistoryUiState.Success(listOf(completed, paid, cancelled)), viewModel.uiState.value)

        viewModel.setFilter(HistoryFilter.COMPLETED)
        assertEquals(HistoryUiState.Success(listOf(completed, paid)), viewModel.uiState.value)

        viewModel.setFilter(HistoryFilter.CANCELLED)
        assertEquals(HistoryUiState.Success(listOf(cancelled)), viewModel.uiState.value)
        assertEquals(HistoryFilter.CANCELLED, viewModel.activeFilter.value)
    }

    @Test
    fun `loadHistory emits Error when repository fails`() = runTest {
        historyRepository.getOrderHistoryHandler = { Result.failure(Exception("Network error")) }

        viewModel.loadHistory()

        assertEquals(HistoryUiState.Error("Network error"), viewModel.uiState.value)
    }
}
