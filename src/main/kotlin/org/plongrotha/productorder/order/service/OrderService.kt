package org.plongrotha.productorder.order.service

import org.plongrotha.productorder.order.dto.OrderRequest
import org.plongrotha.productorder.order.dto.OrderResponse
import org.plongrotha.productorder.common.response.PaginationResponse
import org.springframework.data.domain.Pageable

interface OrderService {

    fun createOrder(orderRequest: OrderRequest): Unit

    fun getAllOrders(): List<OrderResponse>

    fun getOrderById(id: Long): OrderResponse

    fun getAllOrderPage(page: Pageable): PaginationResponse<OrderResponse>

}