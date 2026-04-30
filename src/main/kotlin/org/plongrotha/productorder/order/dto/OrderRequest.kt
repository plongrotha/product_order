package org.plongrotha.productorder.order.dto

import org.plongrotha.productorder.order.dto.OrderItemRequest

data class OrderRequest(
    val customerId: Long,
    val items: List<OrderItemRequest>,
)