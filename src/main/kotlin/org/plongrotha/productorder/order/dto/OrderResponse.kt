package org.plongrotha.productorder.order.dto

import org.plongrotha.productorder.order.domain.Order
import org.plongrotha.productorder.order.domain.OrderItem
import java.math.BigDecimal
import java.time.LocalDateTime

data class OrderResponse(
    val orderId: Long?,
    val customerId: Long?,
    val customerName: String?,
    val totalPrice: BigDecimal?,
    val items: List<OrderItemResponse> = listOf(),
    val orderDate: LocalDateTime?
)

data class OrderItemResponse(
    val productId: Long?, val productName: String?, val quantity: Int?
)

fun OrderItem.toResponse(): OrderItemResponse = OrderItemResponse(
    productId = product?.productId, quantity = quantity, productName = product?.productName
)


fun Order.toResponse(): OrderResponse = OrderResponse(
    orderId = orderId,
    customerId = customer?.customerId,
    customerName = customer?.let { "${it.firstName} ${it.lastName}" },
    totalPrice = totalAmount,
    orderDate = orderDate,
    items = items.map { it.toResponse() })
