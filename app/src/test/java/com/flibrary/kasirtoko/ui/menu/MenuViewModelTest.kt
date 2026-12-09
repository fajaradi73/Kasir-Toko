package com.flibrary.kasirtoko.ui.menu

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.flibrary.kasirtoko.testutils.FakeMenuRepository
import com.flibrary.kasirtoko.testutils.MainDispatcherRule
import com.flibrary.kasirtoko.testutils.TestFixtures
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var menuRepository: FakeMenuRepository
    private lateinit var viewModel: MenuViewModel

    private val aqua = TestFixtures.sampleProduct(
        id = 1,
        name = "Aqua 600 ml",
        category = "Minuman",
        price = 5000.0,
        stock = 3,
        barcode = "899001"
    )
    private val indomie = TestFixtures.sampleProduct(
        id = 2,
        name = "Indomie Goreng",
        category = "Makanan",
        price = 6000.0,
        stock = 5,
        barcode = "899002"
    )
    private val leMinerale = TestFixtures.sampleProduct(
        id = 3,
        name = "Le Minerale",
        category = "Minuman",
        price = 4500.0,
        stock = 10,
        barcode = "899003"
    )

    @Before
    fun setUp() {
        menuRepository = FakeMenuRepository()
        viewModel = MenuViewModel(menuRepository)
    }

    @Test
    fun `loadProducts builds sorted category tabs and auto-selects first category`() = runTest {
        menuRepository.getProductsHandler = { _, _ -> Result.success(listOf(aqua, indomie, leMinerale)) }

        viewModel.loadProducts()

        val tabs = viewModel.categoryTabs.value.orEmpty()
        assertEquals(
            listOf(CategoryTabItem("Makanan", 1), CategoryTabItem("Minuman", 2)),
            tabs
        )
        assertEquals("Makanan", viewModel.selectedCategory.value)

        val state = viewModel.uiState.value as? ProductUiState.Success
        assertEquals(listOf(indomie), state?.products)
    }

    @Test
    fun `setCategory and setSearch filter products properly`() = runTest {
        menuRepository.getProductsHandler = { _, _ -> Result.success(listOf(aqua, indomie, leMinerale)) }
        viewModel.loadProducts()

        viewModel.setCategory("Minuman")
        val minumanState = viewModel.uiState.value as? ProductUiState.Success
        assertEquals(listOf(aqua, leMinerale), minumanState?.products)

        viewModel.setSearch("899002")
        val barcodeState = viewModel.uiState.value as? ProductUiState.Success
        assertEquals(listOf(indomie), barcodeState?.products)

        viewModel.setSearch("aqua")
        val nameState = viewModel.uiState.value as? ProductUiState.Success
        assertEquals(listOf(aqua), nameState?.products)

        viewModel.setSearch("")
        val backToMinuman = viewModel.uiState.value as? ProductUiState.Success
        assertEquals(listOf(aqua, leMinerale), backToMinuman?.products)
    }

    @Test
    fun `loadProducts emits Error on repository failure`() = runTest {
        menuRepository.getProductsHandler = { _, _ -> Result.failure(Exception("Server error")) }

        viewModel.loadProducts()

        assertEquals(ProductUiState.Error("Server error"), viewModel.uiState.value)
    }

    @Test
    fun `cart increment decrement setCartQty and clearCart respect stock limits`() = runTest {
        menuRepository.getProductsHandler = { _, _ -> Result.success(listOf(aqua, indomie)) }
        viewModel.loadProducts()

        repeat(4) { viewModel.incrementCart(aqua) }
        assertEquals(3, viewModel.cart.value?.get(aqua.productID)?.qty)
        assertEquals(15000.0, viewModel.getCartTotalAmount(), 0.001)
        assertEquals(3, viewModel.getCartTotalItems())

        viewModel.decrementCart(aqua)
        assertEquals(2, viewModel.cart.value?.get(aqua.productID)?.qty)

        viewModel.setCartQty(indomie.productID, 99)
        assertEquals(5, viewModel.cart.value?.get(indomie.productID)?.qty)
        assertEquals(7, viewModel.getCartTotalItems())
        assertEquals(40000.0, viewModel.getCartTotalAmount(), 0.001)

        viewModel.setCartQty(indomie.productID, 0)
        assertEquals(null, viewModel.cart.value?.get(indomie.productID))

        viewModel.clearCart()
        assertTrue(viewModel.cart.value.orEmpty().isEmpty())
        assertEquals(0, viewModel.getCartTotalItems())
    }

    @Test
    fun `submitOrder rejects empty cart and clears cart then reloads on success`() = runTest {
        menuRepository.getProductsHandler = { _, _ -> Result.success(listOf(aqua)) }
        viewModel.loadProducts()

        viewModel.submitOrder("DINE_IN", "01", null, "CASH", 10000.0, "")
        assertEquals(OrderSubmitState.Error("Keranjang masih kosong"), viewModel.orderSubmitState.value)

        viewModel.resetOrderSubmitState()
        assertEquals(OrderSubmitState.Idle, viewModel.orderSubmitState.value)

        val createdOrder = TestFixtures.sampleOrder()
        menuRepository.createOrderHandler = { Result.success(createdOrder) }
        viewModel.incrementCart(aqua)
        viewModel.submitOrder("DINE_IN", "01", "Budi", "CASH", 10000.0, "Catatan")

        assertEquals(OrderSubmitState.Success(createdOrder), viewModel.orderSubmitState.value)
        assertTrue(viewModel.cart.value.orEmpty().isEmpty())
        assertEquals(2, menuRepository.getProductsCallCount)
    }
}
