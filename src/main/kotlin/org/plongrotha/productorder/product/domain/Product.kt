package org.plongrotha.productorder.product.domain

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import org.plongrotha.productorder.order.domain.OrderItem
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "products")
data class Product(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val productId: Long = 0,

    @Column(name = "product_name") var productName: String? = "",

    @Column(name = "description") var description: String? = "",

    @Column(name = "price") var price: BigDecimal?,

    @Column(name = "stockQuantity") var stockQuantity: Int,

    var imageUrl: String? = "",

    var createdAt: LocalDateTime? = LocalDateTime.now(),

    var updatedAt: LocalDateTime? = LocalDateTime.now(),

    @OneToMany(
        mappedBy = "product", cascade = [CascadeType.ALL]
    ) val orderItems: MutableList<OrderItem> = mutableListOf()
) {
    @PrePersist
    fun onCreate(): Unit {
        createdAt = LocalDateTime.now()
    }

    @PreUpdate
    fun onUpdate(): Unit {
        updatedAt = LocalDateTime.now()
    }
}