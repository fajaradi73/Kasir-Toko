package com.flibrary.kasirtoko.repository.transaction

import com.flibrary.kasirtoko.data.model.ConfirmPaymentRequest
import com.flibrary.kasirtoko.data.model.OrderActionResponse
import com.flibrary.kasirtoko.data.model.PaymentStatusResponse
import com.flibrary.kasirtoko.data.model.ProcessOrdersResponse
import com.flibrary.kasirtoko.data.remote.ApiService
import com.flibrary.kasirtoko.testutils.TestFixtures
import com.flibrary.kasirtoko.util.Constant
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

class TransactionRepositoryImplTest {

    private lateinit var apiService: ApiService
    private lateinit var repository: TransactionRepositoryImpl
    private val jsonType = "application/json".toMediaType()

    @Before
    fun setUp() {
        apiService = mockk()
        repository = TransactionRepositoryImpl(apiService)
    }

    @Test
    fun `getProcessOrders returns list on success and failure on error or exception`() = runTest {
        val orders = listOf(TestFixtures.sampleOrder())
        coEvery { apiService.getProcessOrders(page = 1, limit = 50) } returns Response.success(
            ProcessOrdersResponse(status = true, orders = orders)
        )
        assertEquals(orders, repository.getProcessOrders().getOrNull())

        coEvery { apiService.getProcessOrders(any(), any()) } returns Response.success(
            ProcessOrdersResponse(status = false, message = "Gagal load")
        )
        assertEquals("Gagal load", repository.getProcessOrders().exceptionOrNull()?.message)

        coEvery { apiService.getProcessOrders(any(), any()) } returns Response.error(
            500,
            """{"message":"Server error"}""".toResponseBody(jsonType)
        )
        assertEquals("Server error", repository.getProcessOrders().exceptionOrNull()?.message)

        coEvery { apiService.getProcessOrders(any(), any()) } throws IOException("Offline")
        assertTrue(repository.getProcessOrders().exceptionOrNull()?.message?.contains("Offline") == true)
    }

    @Test
    fun `getOrderDetail returns order on success and fails when missing`() = runTest {
        val order = TestFixtures.sampleOrder()
        coEvery { apiService.getOrderDetail("101") } returns Response.success(
            OrderActionResponse(status = true, data = order)
        )
        assertEquals(order, repository.getOrderDetail("101").getOrNull())

        coEvery { apiService.getOrderDetail("999") } returns Response.success(
            OrderActionResponse(status = true, data = null)
        )
        assertEquals("Detail pesanan tidak ditemukan", repository.getOrderDetail("999").exceptionOrNull()?.message)
    }

    @Test
    fun `checkPaymentStatus returns PaymentStatusResponse on success and fails on error`() = runTest {
        val payload = PaymentStatusResponse(
            status = true,
            paid = true,
            expired = false,
            midtransStatus = "settlement",
            data = TestFixtures.sampleOrder(paymentMethod = "QRIS")
        )
        coEvery { apiService.checkPaymentStatus("101") } returns Response.success(payload)

        val res = repository.checkPaymentStatus("101")
        assertTrue(res.isSuccess)
        assertEquals(true, res.getOrNull()?.paid)

        coEvery { apiService.checkPaymentStatus("101") } returns Response.error(
            404,
            """{"message":"Transaksi tidak ditemukan"}""".toResponseBody(jsonType)
        )
        assertEquals("Transaksi tidak ditemukan", repository.checkPaymentStatus("101").exceptionOrNull()?.message)
    }

    @Test
    fun `confirmPayment forwards paymentReference and returns updated order`() = runTest {
        val updated = TestFixtures.sampleOrder(paymentMethod = "DEBIT", paymentReference = "EDC-9988")
        coEvery {
            apiService.confirmPayment("101", ConfirmPaymentRequest("EDC-9988"))
        } returns Response.success(OrderActionResponse(status = true, data = updated))

        val result = repository.confirmPayment("101", "EDC-9988")

        assertTrue(result.isSuccess)
        assertEquals("EDC-9988", result.getOrNull()?.paymentReference)
        coVerify(exactly = 1) {
            apiService.confirmPayment("101", ConfirmPaymentRequest("EDC-9988"))
        }
    }

    @Test
    fun `completeOrder and cancelOrder return updated orders and handle errors`() = runTest {
        val completed = TestFixtures.sampleOrder(paymentStatus = Constant.STATUS_COMPLETED)
        coEvery { apiService.completeOrder(101) } returns Response.success(
            OrderActionResponse(status = true, data = completed)
        )
        assertEquals(Constant.STATUS_COMPLETED, repository.completeOrder(101).getOrNull()?.paymentStatus)

        val cancelled = TestFixtures.sampleOrder(paymentStatus = Constant.STATUS_CANCELLED)
        coEvery { apiService.cancelOrder(101) } returns Response.success(
            OrderActionResponse(status = true, data = cancelled)
        )
        assertEquals(Constant.STATUS_CANCELLED, repository.cancelOrder(101).getOrNull()?.paymentStatus)

        coEvery { apiService.completeOrder(102) } throws IOException("Socket closed")
        assertTrue(repository.completeOrder(102).exceptionOrNull()?.message?.contains("Socket closed") == true)

        coEvery { apiService.cancelOrder(102) } returns Response.error(
            400,
            """{"message":"Sudah dibatalkan"}""".toResponseBody(jsonType)
        )
        assertEquals("Sudah dibatalkan", repository.cancelOrder(102).exceptionOrNull()?.message)
    }
}
