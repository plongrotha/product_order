package org.plongrotha.productorder.dto.req

import jakarta.validation.constraints.NotNull


data class OrderItemRequest(

    @field:NotNull(message = "Product ID must not be null")
    var productId: Long,
    val qty: Int
)
