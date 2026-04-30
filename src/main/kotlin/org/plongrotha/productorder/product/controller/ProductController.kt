package org.plongrotha.productorder.product.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Positive
import org.plongrotha.productorder.product.dto.ProductPriceUpdate
import org.plongrotha.productorder.product.dto.ProductRequest
import org.plongrotha.productorder.common.response.ApiResponse
import org.plongrotha.productorder.common.response.PaginationResponse
import org.plongrotha.productorder.product.dto.ProductResponse
import org.plongrotha.productorder.product.service.ProductService
import org.plongrotha.productorder.common.util.delete
import org.plongrotha.productorder.common.util.success
import org.springframework.data.domain.PageRequest
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/products")
class ProductController(private val productService: ProductService) {

    @PostMapping("AddNew")
    @Operation(summary = "Create a new product")
    fun createProduct(@RequestBody request: ProductRequest): ResponseEntity<ApiResponse<Unit>> {
        productService.createProduct(request)
        return success(data = null, message = "Product created successfully")
    }

    @Deprecated(level = DeprecationLevel.HIDDEN, message = "Not needed")
    @GetMapping
    @Operation(summary = "Get a list of all products")
    fun getAllProducts() = success(
        data = productService.getAllProducts(), message = "All products retrieved successfully"
    )

    @GetMapping("/{id}")
    @Operation(summary = "Get product details by ID")
    fun getProductById(@PathVariable @Positive id: Long) = success(
        data = productService.getProductById(id), message = "Product details retrieved successfully"
    )

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    fun updateProduct(@PathVariable @Positive id: Long, @RequestBody request: ProductRequest) = success(
        data = productService.updateProduct(id, request), message = "Product updated successfully"
    )

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product by ID")
    fun deleteProduct(@PathVariable @Positive id: Long) {
        productService.deleteProductById(id)
        delete(message = "Product deleted successfully")
    }

    @Deprecated(level = DeprecationLevel.HIDDEN, message = "Not needed")
    @PostMapping("/bulk")
    @Operation(summary = "Create multiple products")
    fun createBulkProduct(
        @RequestBody request: List<ProductRequest>
    ) = success(
        data = productService.createBulkProduct(request), message = "Bulk product creation completed successfully"
    )

    @Deprecated(level = DeprecationLevel.HIDDEN, message = "Not needed")
    @GetMapping("/pagination")
    @Operation(
        summary = "Get products with pagination",
        description = "Retrieve a paginated list of products. You can control page number and page size using query parameters."
    )
    fun getAllProductWithPagination(
        @Parameter(description = "Page number (starts from 0)") @RequestParam(defaultValue = "0") @Min(
            0
        ) page: Int, @Parameter(
            description = "Number of records per page", example = "10"
        ) @RequestParam(defaultValue = "10") @Positive size: Int
    ): ResponseEntity<PaginationResponse<ProductResponse>> {

        val pageable = PageRequest.of(page, size)
        val response = productService.getProductPagination(pageable)

        return ResponseEntity.ok(response)
    }

    @PatchMapping("/{id}/price")
    @Operation(summary = "Update product price")
    fun updateProductPrice(@PathVariable id: Long, @RequestBody request: ProductPriceUpdate) =
        success(data = productService.updatePrice(id, request))

    @GetMapping("/top")
    @Operation(summary = "Get top products")
    fun getProductMostOrderAtTop(@RequestParam top: Int) = success(
        data = productService.getProductMostOrderAtTop(top), message = "Product retrieved successfully"
    )

    @GetMapping("/pagination")
    @Operation(summary = "Get all products or with pagination")
    fun getAllCustomerOrWithPagination(page: Int = 0, size: Int = 10): ResponseEntity<Any> {
        val pageable = PageRequest.of(page, size)
        val response = productService.getProductPagination(pageable)
        return ResponseEntity.ok(response)
    }
}