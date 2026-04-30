package org.plongrotha.productorder.product.service

import org.plongrotha.productorder.common.util.toPaginationResponse
import org.plongrotha.productorder.common.exceptions.ResourceNotFoundException
import org.plongrotha.productorder.common.response.PaginationResponse
import org.plongrotha.productorder.product.domain.Product
import org.plongrotha.productorder.product.dto.ProductPriceUpdate
import org.plongrotha.productorder.product.dto.ProductRequest
import org.plongrotha.productorder.product.dto.ProductResponse
import org.plongrotha.productorder.product.dto.toResponse
import org.plongrotha.productorder.product.repository.ProductRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class ProductServiceImpl(
    private val productRepository: ProductRepository,
) : ProductService {

    /**
     * Create a new product from the request object
     */
    override fun createProduct(productRequest: ProductRequest): ProductResponse {
        // Map request to entity
        val newProduct = Product(
            productName = productRequest.productName,
            description = productRequest.description,
            price = productRequest.price,
            imageUrl = productRequest.imageUrl,
            stockQuantity = productRequest.stockQuantity
        )

        // Save to database and convert to response DTO
        return productRepository.save(newProduct).toResponse()
    }

    /**
     * Update an existing product by ID
     */
    override fun updateProduct(id: Long, request: ProductRequest): ProductResponse {
        // Fetch existing product (throws exception if not found)
        val product = getById(id)

        // Create updated copy (Kotlin data class copy)
        val productUpdate =
            product.copy(productName = request.productName.takeIf { !it.isNullOrBlank() } ?: product.productName,
                description = request.description.takeIf { !it.isNullOrBlank() } ?: product.description,
                price = request.price ?: product.price,
                imageUrl = request.imageUrl.takeIf { !it.isNullOrBlank() } ?: product.imageUrl,
                stockQuantity = request.stockQuantity ?: product.stockQuantity)

        // Save updated product and return response
        return productRepository.save(productUpdate).toResponse()
    }

    /**
     * Retrieve all products from database
     */
    override fun getAllProducts(): List<ProductResponse> {
        return productRepository.findAll().map { it.toResponse() }
    }

    /**
     * Delete a product by ID
     */
    override fun deleteProductById(id: Long) {
        // Ensure product exists before deleting
        val product = getById(id)
        productRepository.delete(product)
    }

    /**
     * Get a single product by ID
     */
    override fun getProductById(id: Long): ProductResponse {
        return getById(id).toResponse()
    }

    /**
     * Create multiple products in bulk
     */
    override fun createBulkProduct(products: List<ProductRequest>): List<ProductResponse> {

        // Return empty list if input is empty
        if (products.isEmpty()) return emptyList()

        // Validate duplicate product names in request
        val name = products.map { it.productName }
        if (name.size != name.distinct().size) throw IllegalArgumentException("Duplicate product name in the request")

        // Map request list to entity list
        val productList = products.map { request ->
            Product(
                productName = request.productName,
                description = request.description,
                price = request.price,
                imageUrl = request.imageUrl,
                stockQuantity = request.stockQuantity
            )
        }

        // Save all products and map to response
        val savedAllProduct = productRepository.saveAll(productList)
        return savedAllProduct.map { it.toResponse() }
    }

    /**
     * Get paginated list of products
     */
    override fun getProductPagination(page: Pageable): PaginationResponse<ProductResponse> {
        // Fetch paginated data and map each item to response
        return productRepository.findAllPagination(page).toPaginationResponse {
            it.toResponse()
        }
    }

    /**
     * Update only the price of a product
     */
    override fun updatePrice(id: Long, priceUpdate: ProductPriceUpdate): ProductResponse {
        // Fetch existing product
        val product = getById(id)

        // Update price using copy
        val updatePrice = product.copy(price = priceUpdate.price)

        // Save and return updated product
        return productRepository.save(updatePrice).toResponse()
    }

    /**
     * Get top N most ordered products
     */
    override fun getProductMostOrderAtTop(top: Int): List<ProductResponse> {
        // Create pageable for top N records
        val pageable = PageRequest.of(0, top)

        // Fetch top ordered products and map to response
        return productRepository.findTopOrderedProducts(pageable).map { it.toResponse() }
    }

    /**
     * Helper method to fetch product by ID
     * Throws ResourceNotFoundException if product does not exist
     */
    private fun getById(id: Long): Product {
        return productRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Product with id $id is not found") }
    }
}