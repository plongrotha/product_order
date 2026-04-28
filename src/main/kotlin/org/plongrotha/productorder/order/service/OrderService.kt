package org.plongrotha.productorder.order.service

import org.plongrotha.productorder.dto.req.OrderRequest
import org.plongrotha.productorder.dto.res.OrderResponse
import org.plongrotha.productorder.dto.res.PaginationResponse
import org.springframework.data.domain.Pageable

interface OrderService {

    fun createOrder(orderRequest: OrderRequest): Unit

    fun getAllOrders(): List<OrderResponse>

    fun getOrderById(id: Long): OrderResponse

    fun getAllOrderPage(page: Pageable): PaginationResponse<OrderResponse>

}