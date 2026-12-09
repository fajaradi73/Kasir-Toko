package com.flibrary.kasirtoko.testutils

import com.flibrary.kasirtoko.data.model.CreateOrderRequest
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.data.model.PaymentStatusResponse
import com.flibrary.kasirtoko.data.model.Product
import com.flibrary.kasirtoko.data.model.UserSession
import com.flibrary.kasirtoko.repository.history.HistoryRepository
import com.flibrary.kasirtoko.repository.menu.MenuRepository
import com.flibrary.kasirtoko.repository.transaction.TransactionRepository
import com.flibrary.kasirtoko.repository.user.UserRepository

class FakeUserRepository : UserRepository {
    var session: UserSession = TestFixtures.sampleUserSession()
    var loggedIn: Boolean = true
    var logoutCalled: Boolean = false
    var loginHandler: suspend (String, String) -> Result<UserSession> = { _, _ ->
        Result.success(session)
    }

    override fun getUsername(): String = session.fullname.ifBlank { session.username }

    override fun getUserSession(): UserSession = session

    override fun isLoggedIn(): Boolean = loggedIn

    override fun logout() {
        logoutCalled = true
        loggedIn = false
    }

    override suspend fun login(userId: String, password: String): Result<UserSession> =
        loginHandler(userId, password)
}

class FakeMenuRepository : MenuRepository {
    var getProductsCallCount: Int = 0
    var createOrderCallCount: Int = 0
    var lastCreateOrderRequest: CreateOrderRequest? = null

    var getProductsHandler: suspend (String?, String?) -> Result<List<Product>> = { _, _ ->
        Result.success(emptyList())
    }
    var createOrderHandler: suspend (CreateOrderRequest) -> Result<Order> = {
        Result.success(TestFixtures.sampleOrder())
    }

    override suspend fun getProducts(search: String?, category: String?): Result<List<Product>> {
        getProductsCallCount++
        return getProductsHandler(search, category)
    }

    override suspend fun createOrder(request: CreateOrderRequest): Result<Order> {
        createOrderCallCount++
        lastCreateOrderRequest = request
        return createOrderHandler(request)
    }
}

class FakeTransactionRepository : TransactionRepository {
    var getProcessOrdersCallCount: Int = 0
    var checkPaymentStatusCallCount: Int = 0
    var lastConfirmPaymentRef: String? = null

    var getProcessOrdersHandler: suspend () -> Result<List<Order>> = {
        Result.success(emptyList())
    }
    var getOrderDetailHandler: suspend (String) -> Result<Order> = {
        Result.success(TestFixtures.sampleOrder())
    }
    var checkPaymentStatusHandler: suspend (String) -> Result<PaymentStatusResponse> = {
        Result.success(PaymentStatusResponse(status = true))
    }
    var confirmPaymentHandler: suspend (String, String) -> Result<Order> = { _, _ ->
        Result.success(TestFixtures.sampleOrder())
    }
    var completeOrderHandler: suspend (Int) -> Result<Order> = {
        Result.success(TestFixtures.sampleOrder())
    }
    var cancelOrderHandler: suspend (Int) -> Result<Order> = {
        Result.success(TestFixtures.sampleOrder())
    }

    override suspend fun getProcessOrders(): Result<List<Order>> {
        getProcessOrdersCallCount++
        return getProcessOrdersHandler()
    }

    override suspend fun getOrderDetail(id: String): Result<Order> = getOrderDetailHandler(id)

    override suspend fun checkPaymentStatus(id: String): Result<PaymentStatusResponse> {
        checkPaymentStatusCallCount++
        return checkPaymentStatusHandler(id)
    }

    override suspend fun confirmPayment(id: String, paymentReference: String): Result<Order> {
        lastConfirmPaymentRef = paymentReference
        return confirmPaymentHandler(id, paymentReference)
    }

    override suspend fun completeOrder(trxID: Int): Result<Order> = completeOrderHandler(trxID)

    override suspend fun cancelOrder(trxID: Int): Result<Order> = cancelOrderHandler(trxID)
}

class FakeHistoryRepository : HistoryRepository {
    var getOrderHistoryHandler: suspend () -> Result<List<Order>> = {
        Result.success(emptyList())
    }

    override suspend fun getOrderHistory(): Result<List<Order>> = getOrderHistoryHandler()
}
