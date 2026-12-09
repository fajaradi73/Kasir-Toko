package com.flibrary.kasirtoko.data.remote

import com.flibrary.kasirtoko.data.model.ConfirmPaymentRequest
import com.flibrary.kasirtoko.data.model.CreateOrderRequest
import com.flibrary.kasirtoko.data.model.HistoryOrdersResponse
import com.flibrary.kasirtoko.data.model.LoginRequest
import com.flibrary.kasirtoko.data.model.LoginResponse
import com.flibrary.kasirtoko.data.model.OrderActionResponse
import com.flibrary.kasirtoko.data.model.PaymentStatusResponse
import com.flibrary.kasirtoko.data.model.ProcessOrdersResponse
import com.flibrary.kasirtoko.data.model.ProductDetailResponse
import com.flibrary.kasirtoko.data.model.ProductListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Created by fajar on 16/09/2026.
 * Email: fajaradiprast@gmail.com
 */
interface ApiService {

    @POST("mobile/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("mobile/product")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("category") category: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<ProductListResponse>

    @GET("mobile/product/{id}")
    suspend fun getProductById(@Path("id") id: Int): Response<ProductDetailResponse>

    @POST("mobile/order")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<OrderActionResponse>

    @GET("mobile/order/process")
    suspend fun getProcessOrders(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): Response<ProcessOrdersResponse>

    @GET("mobile/order/history")
    suspend fun getOrderHistory(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): Response<HistoryOrdersResponse>

    @GET("mobile/order/{id}/payment-status")
    suspend fun checkPaymentStatus(@Path("id") id: String): Response<PaymentStatusResponse>

    @POST("mobile/order/{id}/confirm-payment")
    suspend fun confirmPayment(
        @Path("id") id: String,
        @Body request: ConfirmPaymentRequest
    ): Response<OrderActionResponse>

    @GET("mobile/order/{id}")
    suspend fun getOrderDetail(@Path("id") id: String): Response<OrderActionResponse>

    @PATCH("mobile/order/{id}/complete")
    suspend fun completeOrder(@Path("id") id: Int): Response<OrderActionResponse>

    @PATCH("mobile/order/{id}/cancel")
    suspend fun cancelOrder(@Path("id") id: Int): Response<OrderActionResponse>
}
