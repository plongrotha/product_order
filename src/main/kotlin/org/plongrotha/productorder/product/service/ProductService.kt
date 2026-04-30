package org.plongrotha.productorder.product.service

import org.plongrotha.productorder.product.dto.ProductPriceUpdate
import org.plongrotha.productorder.product.dto.ProductRequest
import org.plongrotha.productorder.common.response.PaginationResponse
import org.plongrotha.productorder.product.dto.ProductResponse
import org.springframework.data.domain.Pageable

interface ProductService {

    fun createProduct(productRequest: ProductRequest): ProductResponse

    fun updateProduct(id: Long, request: ProductRequest): ProductResponse

    fun getAllProducts(): List<ProductResponse>

    fun deleteProductById(id: Long): Unit

    fun getProductById(id: Long): ProductResponse

    fun createBulkProduct(products: List<ProductRequest>): List<ProductResponse>

    fun getProductPagination(page: Pageable): PaginationResponse<ProductResponse>

    fun updatePrice(id: Long, priceUpdate: ProductPriceUpdate): ProductResponse

    fun getProductMostOrderAtTop(top: Int): List<ProductResponse>
}