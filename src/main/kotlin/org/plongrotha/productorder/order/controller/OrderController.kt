package org.plongrotha.productorder.order.controller

import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import jakarta.validation.constraints.Positive
import org.plongrotha.productorder.order.dto.OrderRequest
import org.plongrotha.productorder.order.dto.OrderResponse
import org.plongrotha.productorder.common.response.PaginationResponse
import org.plongrotha.productorder.order.service.OrderService
import org.plongrotha.productorder.common.util.success
import org.springframework.data.domain.PageRequest
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/orders")
class OrderController(private val orderService: OrderService) {

    @PostMapping
    @Operation(summary = "Create an order")
    fun createOrder(@Valid @RequestBody orderRequest: OrderRequest) =
        success(data = orderService.createOrder(orderRequest), message = "Order created successfully")

    @GetMapping("/{id}")
    @Operation(summary = "Get order by id")
    fun getOrderById(@PathVariable @Positive id: Long) =
        success(data = orderService.getOrderById(id), message = "Order retrieved successfully")

    @Deprecated(level = DeprecationLevel.HIDDEN, message = "Use paginated endpoint instead")
    @GetMapping
    @Operation(summary = "Get all orders")
    fun getAllOrders() = success(data = orderService.getAllOrders(), message = "Orders retrieved successfully")

    @GetMapping
    @Operation(
        summary = "Get paginated orders",
    )
    fun getAllOrderPage(page: Int = 0, size: Int = 10): ResponseEntity<PaginationResponse<OrderResponse>> {
        val pageable = PageRequest.of(page, size)
        val response = orderService.getAllOrderPage(pageable)
        return ResponseEntity.ok(response)
    }
}