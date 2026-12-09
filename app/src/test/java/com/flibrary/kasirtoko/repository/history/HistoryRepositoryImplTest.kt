package com.flibrary.kasirtoko.repository.history

import com.flibrary.kasirtoko.data.model.HistoryOrdersResponse
import com.flibrary.kasirtoko.data.remote.ApiService
import com.flibrary.kasirtoko.testutils.TestFixtures
import com.flibrary.kasirtoko.util.Constant
import io.mockk.coEvery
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

class HistoryRepositoryImplTest {

    private lateinit var apiService: ApiService
    private lateinit var repository: HistoryRepositoryImpl

    @Before
    fun setUp() {
        apiService = mockk()
        repository = HistoryRepositoryImpl(apiService)
    }

    @Test
    fun `getOrderHistory returns list on success`() = runTest {
        val orders = listOf(
            TestFixtures.sampleOrder(trxID = 1, paymentStatus = Constant.STATUS_COMPLETED),
            TestFixtures.sampleOrder(trxID = 2, paymentStatus = Constant.STATUS_CANCELLED)
        )
        coEvery { apiService.getOrderHistory(page = 1, limit = 50) } returns Response.success(
            HistoryOrdersResponse(status = true, history = orders)
        )

        val result = repository.getOrderHistory()
        assertTrue(result.isSuccess)
        assertEquals(orders, result.getOrNull())
    }

    @Test
    fun `getOrderHistory handles status false HTTP error and network exception`() = runTest {
        coEvery { apiService.getOrderHistory(any(), any()) } returns Response.success(
            HistoryOrdersResponse(status = false, message = "Riwayat kosong")
        )
        assertEquals("Riwayat kosong", repository.getOrderHistory().exceptionOrNull()?.message)

        val errBody = """{"message":"Forbidden"}""".toResponseBody("application/json".toMediaType())
        coEvery { apiService.getOrderHistory(any(), any()) } returns Response.error(403, errBody)
        assertEquals("Forbidden", repository.getOrderHistory().exceptionOrNull()?.message)

        coEvery { apiService.getOrderHistory(any(), any()) } throws IOException("Connection refused")
        assertTrue(repository.getOrderHistory().exceptionOrNull()?.message?.contains("Connection refused") == true)
    }
}
