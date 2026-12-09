package com.flibrary.kasirtoko.ui.transaction

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.flibrary.kasirtoko.testutils.FakeTransactionRepository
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
class TransactionViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var transactionRepository: FakeTransactionRepository
    private lateinit var viewModel: TransactionViewModel

    private val dineIn = TestFixtures.sampleOrder(trxID = 1, orderType = Constant.ORDER_TYPE_DINE_IN)
    private val takeaway = TestFixtures.sampleOrder(trxID = 2, orderType = Constant.ORDER_TYPE_TAKEAWAY)
    private val gofood = TestFixtures.sampleOrder(trxID = 3, orderType = Constant.ORDER_TYPE_GOFOOD)
    private val grabfood = TestFixtures.sampleOrder(trxID = 4, orderType = Constant.ORDER_TYPE_GRABFOOD)

    @Before
    fun setUp() {
        transactionRepository = FakeTransactionRepository()
        viewModel = TransactionViewModel(transactionRepository)
    }

    @Test
    fun `loadProcessOrders computes filter counts and setFilter filters orders`() = runTest {
        transactionRepository.getProcessOrdersHandler = {
            Result.success(listOf(dineIn, takeaway, gofood, grabfood))
        }

        viewModel.loadProcessOrders()

        assertEquals(
            OrderFilterCounts(all = 4, dineIn = 1, takeaway = 1, ojol = 2),
            viewModel.filterCounts.value
        )
        assertEquals(OrdersUiState.Success(listOf(dineIn, takeaway, gofood, grabfood)), viewModel.uiState.value)

        viewModel.setFilter(OrderTypeFilter.DINE_IN)
        assertEquals(OrdersUiState.Success(listOf(dineIn)), viewModel.uiState.value)

        viewModel.setFilter(OrderTypeFilter.TAKEAWAY)
        assertEquals(OrdersUiState.Success(listOf(takeaway)), viewModel.uiState.value)

        viewModel.setFilter(OrderTypeFilter.OJOL)
        assertEquals(OrdersUiState.Success(listOf(gofood, grabfood)), viewModel.uiState.value)
        assertEquals(OrderTypeFilter.OJOL, viewModel.activeFilter.value)
    }

    @Test
    fun `loadProcessOrders emits Error on failure`() = runTest {
        transactionRepository.getProcessOrdersHandler = { Result.failure(Exception("Timeout")) }

        viewModel.loadProcessOrders()

        assertEquals(OrdersUiState.Error("Timeout"), viewModel.uiState.value)
    }

    @Test
    fun `completeOrder and cancelOrder emit action state and refresh list on success`() = runTest {
        transactionRepository.completeOrderHandler = { Result.success(dineIn) }
        transactionRepository.cancelOrderHandler = { Result.success(takeaway) }
        transactionRepository.getProcessOrdersHandler = { Result.success(emptyList()) }

        viewModel.completeOrder(dineIn)
        assertEquals(
            OrderActionState.Success("Pesanan ${dineIn.invoiceNumber} selesai dan dipindah ke Riwayat"),
            viewModel.actionState.value
        )

        viewModel.resetActionState()
        assertEquals(OrderActionState.Idle, viewModel.actionState.value)

        viewModel.cancelOrder(takeaway)
        assertEquals(
            OrderActionState.Success("Pesanan ${takeaway.invoiceNumber} dibatalkan dan dipindah ke Riwayat"),
            viewModel.actionState.value
        )

        assertEquals(2, transactionRepository.getProcessOrdersCallCount)
    }

    @Test
    fun `completeOrder and cancelOrder emit Error when repository fails`() = runTest {
        transactionRepository.completeOrderHandler = { Result.failure(Exception("Gagal selesai")) }
        transactionRepository.cancelOrderHandler = { Result.failure(Exception("Gagal batal")) }

        viewModel.completeOrder(dineIn)
        assertEquals(OrderActionState.Error("Gagal selesai"), viewModel.actionState.value)

        viewModel.cancelOrder(takeaway)
        assertEquals(OrderActionState.Error("Gagal batal"), viewModel.actionState.value)
    }
}
