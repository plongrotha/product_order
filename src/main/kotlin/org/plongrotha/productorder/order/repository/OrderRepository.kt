package org.plongrotha.productorder.order.repository

import org.plongrotha.productorder.order.domain.Order
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface OrderRepository : JpaRepository<Order, Long> {

    @Query("select o from Order o order by o.orderDate desc")
    fun getAllOrderPage(page: Pageable): Page<Order>

}