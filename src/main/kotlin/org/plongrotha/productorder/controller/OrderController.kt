package org.plongrotha.productorder.controller

import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import jakarta.validation.constraints.Positive
import org.plongrotha.productorder.dto.req.OrderRequest
import org.plongrotha.productorder.service.OrderService
import org.plongrotha.productorder.util.success
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/orders")
class OrderController(private val orderService: OrderService) {

    @Operation(summary = "Create an order")
    @PostMapping
    fun createOrder(@Valid @RequestBody orderRequest: OrderRequest) =
        success(data = orderService.createOrder(orderRequest), message = "Order created successfully")

    @Operation(summary = "Get order by id")
    @GetMapping("/{id}")
    fun getOrderById(@PathVariable @Positive id: Long) =
        success(data = orderService.getOrderById(id), message = "Order retrieved successfully")

    @Operation(summary = "Get all orders")
    @GetMapping
    fun getAllOrders() = success(data = orderService.getAllOrders(), message = "Orders retrieved successfully")
}