package com.flibrary.kasirtoko.ui.checkout

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.flibrary.kasirtoko.data.model.PaymentStatusResponse
import com.flibrary.kasirtoko.testutils.FakeTransactionRepository
import com.flibrary.kasirtoko.testutils.MainDispatcherRule
import com.flibrary.kasirtoko.testutils.TestFixtures
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WaitingPaymentViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private lateinit var transactionRepository: FakeTransactionRepository
    private lateinit var viewModel: WaitingPaymentViewModel

    @Before
    fun setUp() {
        transactionRepository = FakeTransactionRepository()
        viewModel = WaitingPaymentViewModel(transactionRepository)
    }

    @Test
    fun `startPolling retries silently on error then transitions to Paid and stops`() = runTest(testDispatcher) {
        val paidOrder = TestFixtures.sampleOrder(paymentMethod = "QRIS")
        val responses = ArrayDeque(
            listOf(
                Result.failure(Exception("Temporary network blip")),
                Result.success(PaymentStatusResponse(status = true, paid = false, expired = false)),
                Result.success(PaymentStatusResponse(status = true, paid = true, expired = false, data = paidOrder))
            )
        )
        transactionRepository.checkPaymentStatusHandler = {
            responses.removeFirst()
        }

        viewModel.startPolling("101")

        advanceTimeBy(3000L)
        runCurrent()
        assertEquals(WaitingPaymentState.Waiting, viewModel.paymentState.value)

        advanceTimeBy(3000L)
        runCurrent()
        assertEquals(WaitingPaymentState.Waiting, viewModel.paymentState.value)

        advanceTimeBy(3000L)
        runCurrent()
        assertEquals(WaitingPaymentState.Paid(paidOrder), viewModel.paymentState.value)

        advanceTimeBy(9000L)
        runCurrent()
        assertEquals(3, transactionRepository.checkPaymentStatusCallCount)
    }

    @Test
    fun `startPolling transitions to ExpiredOrCancelled when expired`() = runTest(testDispatcher) {
        transactionRepository.checkPaymentStatusHandler = {
            Result.success(
                PaymentStatusResponse(status = true, paid = false, expired = true, message = "QRIS kadaluarsa")
            )
        }

        viewModel.startPolling("101")
        advanceTimeBy(3000L)
        runCurrent()

        assertEquals(WaitingPaymentState.ExpiredOrCancelled("QRIS kadaluarsa"), viewModel.paymentState.value)
    }

    @Test
    fun `checkStatusManually shows error on failure and clears busy flag`() = runTest(testDispatcher) {
        transactionRepository.checkPaymentStatusHandler = {
            Result.failure(Exception("Server unreachable"))
        }

        viewModel.checkStatusManually("101")
        advanceUntilIdle()

        assertEquals(WaitingPaymentState.Error("Server unreachable"), viewModel.paymentState.value)
        assertFalse(viewModel.isBusy.value ?: true)
    }

    @Test
    fun `confirmManualPayment transitions to Paid on success and Error on failure`() = runTest(testDispatcher) {
        val paidDebit = TestFixtures.sampleOrder(paymentMethod = "DEBIT", paymentReference = "EDC-4412")
        transactionRepository.confirmPaymentHandler = { _, _ -> Result.success(paidDebit) }

        viewModel.confirmManualPayment("101", "EDC-4412")
        advanceUntilIdle()

        assertEquals("EDC-4412", transactionRepository.lastConfirmPaymentRef)
        assertEquals(WaitingPaymentState.Paid(paidDebit), viewModel.paymentState.value)
        assertFalse(viewModel.isBusy.value ?: true)

        transactionRepository.confirmPaymentHandler = { _, _ -> Result.failure(Exception("Konfirmasi ditolak")) }
        viewModel.confirmManualPayment("101", "BAD")
        advanceUntilIdle()

        assertEquals(WaitingPaymentState.Error("Konfirmasi ditolak"), viewModel.paymentState.value)
    }

    @Test
    fun `cancelPayment transitions to ExpiredOrCancelled on success and Error on failure`() = runTest(testDispatcher) {
        transactionRepository.cancelOrderHandler = { Result.success(TestFixtures.sampleOrder()) }

        viewModel.cancelPayment(101)
        advanceUntilIdle()

        assertEquals(WaitingPaymentState.ExpiredOrCancelled("Pembayaran dibatalkan"), viewModel.paymentState.value)

        transactionRepository.cancelOrderHandler = { Result.failure(Exception("Gagal batal")) }
        viewModel.cancelPayment(102)
        advanceUntilIdle()

        assertEquals(WaitingPaymentState.Error("Gagal batal"), viewModel.paymentState.value)
    }
}
