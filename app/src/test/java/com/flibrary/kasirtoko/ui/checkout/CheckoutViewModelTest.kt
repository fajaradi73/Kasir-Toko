package com.flibrary.kasirtoko.ui.checkout

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.flibrary.kasirtoko.testutils.FakeMenuRepository
import com.flibrary.kasirtoko.testutils.MainDispatcherRule
import com.flibrary.kasirtoko.testutils.TestFixtures
import com.flibrary.kasirtoko.util.Constant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CheckoutViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var menuRepository: FakeMenuRepository
    private lateinit var viewModel: CheckoutViewModel

    @Before
    fun setUp() {
        menuRepository = FakeMenuRepository()
        viewModel = CheckoutViewModel(menuRepository)
    }

    @Test
    fun `submitOrder fails immediately when cart is empty`() = runTest {
        viewModel.submitOrder(
            cartItems = emptyList(),
            orderType = Constant.ORDER_TYPE_DINE_IN,
            tableNumber = "01",
            externalOrderId = null,
            customerName = null,
            paymentMethod = "CASH",
            discount = 0.0,
            paidAmount = 0.0,
            notes = ""
        )

        assertEquals(CheckoutSubmitState.Error("Keranjang belanja kosong"), viewModel.submitState.value)
        assertEquals(0, menuRepository.createOrderCallCount)
    }

    @Test
    fun `submitOrder builds request cleanly and emits Success`() = runTest {
        val created = TestFixtures.sampleOrder(
            orderType = Constant.ORDER_TYPE_GOFOOD,
            externalOrderId = "GF-8899",
            paymentMethod = "OJOL"
        )
        menuRepository.createOrderHandler = { Result.success(created) }

        viewModel.submitOrder(
            cartItems = listOf(TestFixtures.sampleCartItem(qty = 2)),
            orderType = Constant.ORDER_TYPE_GOFOOD,
            tableNumber = "   ",
            externalOrderId = "GF-8899",
            customerName = "  ",
            paymentMethod = "OJOL",
            discount = 1000.0,
            paidAmount = 9000.0,
            notes = "Tanpa sendok"
        )

        assertEquals(CheckoutSubmitState.Success(created), viewModel.submitState.value)
        val req = menuRepository.lastCreateOrderRequest
        assertNotNull(req)
        assertEquals(1, req?.items?.size)
        assertEquals(2, req?.items?.firstOrNull()?.qty)
        assertNull(req?.tableNumber)
        assertNull(req?.trxCustomer)
        assertEquals("GF-8899", req?.externalOrderId)
        assertEquals("OJOL", req?.paymentMethod)
        assertEquals(1000.0, req?.discount ?: -1.0, 0.001)
        assertEquals("Tanpa sendok", req?.notes)

        viewModel.resetState()
        assertEquals(CheckoutSubmitState.Idle, viewModel.submitState.value)
    }

    @Test
    fun `submitOrder emits Error when repository fails`() = runTest {
        menuRepository.createOrderHandler = { Result.failure(Exception("Midtrans error")) }

        viewModel.submitOrder(
            cartItems = listOf(TestFixtures.sampleCartItem()),
            orderType = Constant.ORDER_TYPE_DINE_IN,
            tableNumber = "02",
            externalOrderId = null,
            customerName = "Andi",
            paymentMethod = "QRIS",
            discount = 0.0,
            paidAmount = 10000.0,
            notes = ""
        )

        assertEquals(CheckoutSubmitState.Error("Midtrans error"), viewModel.submitState.value)
    }
}
