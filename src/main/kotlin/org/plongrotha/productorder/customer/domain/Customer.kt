package org.plongrotha.productorder.customer.model

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import org.plongrotha.productorder.order.model.Order
import org.springframework.format.annotation.DateTimeFormat
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "customers")
data class Customer(

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val customerId: Long = 0,

    var firstName: String?,

    var lastName: String?,

//    @DateTimeFormat(pattern = "dd/MM/yyyy")
    var dateOfBirth: LocalDate?,

    var age: Int? = null,

    var phone: String?,

    var email: String?,

    var createdAt: LocalDateTime? = null,

    var updatedAt: LocalDateTime? = null,

    @JsonIgnore @OneToMany(
        mappedBy = "customer", orphanRemoval = true, cascade = [CascadeType.ALL]
    ) var order: MutableList<Order> = mutableListOf()
) {
    @PrePersist
    fun onCreate() {
        val now = LocalDateTime.now()
        createdAt = now
    }

    @PreUpdate
    fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }
}