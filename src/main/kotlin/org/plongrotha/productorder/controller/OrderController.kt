package org.plongrotha.productorder.controller

import io.swagger.v3.oas.annotations.Operation
import org.plongrotha.productorder.dto.req.OrderRequest
import org.plongrotha.productorder.dto.res.OrderResponse
import org.plongrotha.productorder.service.OrderService
import org.plongrotha.productorder.util.success
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/orders")
class OrderController(private val orderService: OrderService) {

    @Operation(summary = "Create a order")
    @PostMapping
    fun createOrder(@RequestBody orderRequest: OrderRequest): Any {
        orderService.createOrder(orderRequest)
        return success(data = null, message = "Order created successfully")
    }


    @Deprecated(message = "Deprecated", level = DeprecationLevel.HIDDEN)
    @PostMapping("/createOrderV2")
    @Operation(summary = "Create a order V2")
    fun createOrderV2(@RequestBody orderRequest: OrderRequest) = success(
        data = orderService.createOrderV2(orderRequest), message = "Ordering created successfully"
    )

    @Operation(summary = "Get order by id")
    @GetMapping("/{id}")
    fun getOrderById(@PathVariable id: Long) =
        success(data = orderService.getOrderById(id), message = "Order with id: $id")

    @Operation(summary = "Get all order")
    @GetMapping
    fun getAllOrders() = success(data = orderService.getAllOrders())
}