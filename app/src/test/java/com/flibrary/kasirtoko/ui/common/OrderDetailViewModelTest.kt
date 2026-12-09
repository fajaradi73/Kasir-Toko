package com.flibrary.kasirtoko.ui.common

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
class OrderDetailViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var transactionRepository: FakeTransactionRepository
    private lateinit var viewModel: OrderDetailViewModel

    @Before
    fun setUp() {
        transactionRepository = FakeTransactionRepository()
        viewModel = OrderDetailViewModel(transactionRepository)
    }

    @Test
    fun `setInitialOrder and refreshOrder update order LiveData`() = runTest {
        val initial = TestFixtures.sampleOrder(trxID = 10, notes = "Awal")
        val fresh = TestFixtures.sampleOrder(trxID = 10, notes = "Terbaru")

        viewModel.setInitialOrder(initial)
        assertEquals(initial, viewModel.order.value)

        transactionRepository.getOrderDetailHandler = { Result.success(fresh) }
        viewModel.refreshOrder("10")
        assertEquals(fresh, viewModel.order.value)

        transactionRepository.getOrderDetailHandler = { Result.failure(Exception("Offline")) }
        viewModel.refreshOrder("10")
        assertEquals(fresh, viewModel.order.value)
    }

    @Test
    fun `completeOrder and cancelOrder update order and emit Updated or Error`() = runTest {
        val completed = TestFixtures.sampleOrder(trxID = 10, paymentStatus = Constant.STATUS_COMPLETED)
        transactionRepository.completeOrderHandler = { Result.success(completed) }

        viewModel.completeOrder(10)
        assertEquals(completed, viewModel.order.value)
        assertEquals(
            OrderDetailActionState.Updated(completed, "Pesanan selesai dan dipindahkan ke Riwayat"),
            viewModel.actionState.value
        )

        viewModel.resetActionState()
        assertEquals(OrderDetailActionState.Idle, viewModel.actionState.value)

        val cancelled = TestFixtures.sampleOrder(trxID = 10, paymentStatus = Constant.STATUS_CANCELLED)
        transactionRepository.cancelOrderHandler = { Result.success(cancelled) }

        viewModel.cancelOrder(10)
        assertEquals(cancelled, viewModel.order.value)
        assertEquals(
            OrderDetailActionState.Updated(cancelled, "Pesanan dibatalkan dan stok dikembalikan"),
            viewModel.actionState.value
        )

        transactionRepository.cancelOrderHandler = { Result.failure(Exception("Gagal cancel")) }
        viewModel.cancelOrder(11)
        assertEquals(OrderDetailActionState.Error("Gagal cancel"), viewModel.actionState.value)
    }
}
