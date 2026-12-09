package com.flibrary.kasirtoko.repository.menu

import com.flibrary.kasirtoko.data.model.CreateOrderRequest
import com.flibrary.kasirtoko.data.model.OrderActionResponse
import com.flibrary.kasirtoko.data.model.OrderItemRequest
import com.flibrary.kasirtoko.data.model.ProductListResponse
import com.flibrary.kasirtoko.data.remote.ApiService
import com.flibrary.kasirtoko.testutils.TestFixtures
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class MenuRepositoryImplTest {

    private lateinit var apiService: ApiService
    private lateinit var repository: MenuRepositoryImpl

    @Before
    fun setUp() {
        apiService = mockk()
        repository = MenuRepositoryImpl(apiService)
    }

    @Test
    fun `getProducts omits blank search and Semua category`() = runTest {
        val products = listOf(TestFixtures.sampleProduct())
        coEvery {
            apiService.getProducts(search = null, category = null, page = 1, limit = 100)
        } returns Response.success(ProductListResponse(status = true, products = products))

        val result = repository.getProducts(search = "   ", category = "Semua")

        assertTrue(result.isSuccess)
        assertEquals(products, result.getOrNull())
        coVerify(exactly = 1) {
            apiService.getProducts(search = null, category = null, page = 1, limit = 100)
        }
    }

    @Test
    fun `getProducts passes non-blank search and category`() = runTest {
        val products = listOf(TestFixtures.sampleProduct(name = "Aqua 600 ml", category = "Minuman"))
        coEvery {
            apiService.getProducts(search = "Aqua", category = "Minuman", page = 1, limit = 100)
        } returns Response.success(ProductListResponse(status = true, products = products))

        val result = repository.getProducts(search = "Aqua", category = "Minuman")

        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.size)
    }

    @Test
    fun `getProducts handles status false HTTP error and exception`() = runTest {
        coEvery { apiService.getProducts(any(), any(), any(), any()) } returns Response.success(
            ProductListResponse(status = false, message = "Database offline")
        )
        assertEquals("Database offline", repository.getProducts().exceptionOrNull()?.message)

        val errBody = """{"status":false,"message":"Unauthorized"}"""
            .toResponseBody("application/json".toMediaType())
        coEvery { apiService.getProducts(any(), any(), any(), any()) } returns Response.error(401, errBody)
        assertEquals("Unauthorized", repository.getProducts().exceptionOrNull()?.message)

        coEvery { apiService.getProducts(any(), any(), any(), any()) } throws IOException("No network")
        assertTrue(repository.getProducts().exceptionOrNull()?.message?.contains("No network") == true)
    }

    @Test
    fun `createOrder returns order on success and parses errors on failure`() = runTest {
        val request = CreateOrderRequest(
            items = listOf(OrderItemRequest(productID = 1, qty = 2)),
            paidAmount = 10000.0,
            paymentMethod = "CASH"
        )
        val expectedOrder = TestFixtures.sampleOrder()
        coEvery { apiService.createOrder(request) } returns Response.success(
            OrderActionResponse(status = true, data = expectedOrder)
        )

        val success = repository.createOrder(request)
        assertTrue(success.isSuccess)
        assertEquals(expectedOrder, success.getOrNull())

        coEvery { apiService.createOrder(request) } returns Response.success(
            OrderActionResponse(status = false, message = "Stok habis", data = null)
        )
        assertEquals("Stok habis", repository.createOrder(request).exceptionOrNull()?.message)

        val errBody = """{"status":false,"message":"Nominal kurang"}"""
            .toResponseBody("application/json".toMediaType())
        coEvery { apiService.createOrder(request) } returns Response.error(400, errBody)
        assertEquals("Nominal kurang", repository.createOrder(request).exceptionOrNull()?.message)

        coEvery { apiService.createOrder(request) } throws IOException("Timeout")
        assertTrue(repository.createOrder(request).exceptionOrNull()?.message?.contains("Timeout") == true)
    }
}
