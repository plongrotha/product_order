package org.plongrotha.productorder.product.repository

import org.plongrotha.productorder.product.domain.Product
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface ProductRepository : JpaRepository<Product, Long> {


    @Query("SELECT p FROM Product p")
    fun findAllPagination(pageable: Pageable): Page<Product>

    fun existsProductByProductName(productName: String): Boolean


    @Query("""
    SELECT p FROM Product p 
    LEFT JOIN OrderItem oi ON p.productId = oi.product.productId 
    GROUP BY p.productId 
    ORDER BY COALESCE(SUM(oi.quantity), 0) DESC
""")
    fun findTopOrderedProducts(pageable: Pageable): List<Product>

}