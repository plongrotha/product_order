package org.plongrotha.productorder.customer.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import jakarta.validation.constraints.Positive
import org.plongrotha.productorder.customer.dto.CustomerRequest
import org.plongrotha.productorder.common.response.ApiResponse
import org.plongrotha.productorder.customer.dto.CustomerResponse
import org.plongrotha.productorder.common.response.PaginationResponse
import org.plongrotha.productorder.customer.service.CustomerService
import org.plongrotha.productorder.common.util.delete
import org.plongrotha.productorder.common.util.success
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/customers")
class CustomerController(private val customerService: CustomerService) {

    @PostMapping
    @Operation(summary = "Create a new customer")
    fun createCustomer(@RequestBody request: CustomerRequest): ResponseEntity<ApiResponse<Unit>> {
        customerService.createCustomer(request)
        return success(data = null, message = "Customer created successfully", status = HttpStatus.CREATED)
    }

    @GetMapping("/pagination")
    @Operation(summary = "Get a list of all customers with pagination")
    fun getCustomersPagination(
        @RequestParam page: Int = 0, @Positive size: Int = 10
    ): ResponseEntity<PaginationResponse<CustomerResponse>> {

        val pageable = PageRequest.of(page, size)
        val response = customerService.getCustomersPagination(pageable)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer details by ID")
    fun getCustomerById(@PathVariable @Positive id: Long) = success(
        data = customerService.getCustomerById(id), message = "Customer details retrieved successfully"
    )

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing customer")
    fun updateCustomer(
        @PathVariable @Positive id: Long, @RequestBody request: CustomerRequest
    ) = success(
        data = customerService.updateCustomer(id, request), message = "Customer updated successfully"
    )

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a customer by ID")
    fun deleteCustomer(@PathVariable @Positive @Parameter(description = "Customer Id") id: Long): ResponseEntity<ApiResponse<Nothing>> {
        customerService.deleteCustomer(id)
        return delete(message = "delete customer successfully")
    }

    @Deprecated(level = DeprecationLevel.HIDDEN, message = "Customer not found")
    @GetMapping
    @Operation(summary = "Get All customer")
    fun getAllCustomer() = success(
        data = customerService.getAllCustomer(), message = "All customer retrieve successfully"
    )

    @GetMapping("/ordered-today")
    @Operation(summary = "Get the customers that ordered today")
    fun getCustomersOrderedToday() = success(data = customerService.getUserOrderedToday())
}