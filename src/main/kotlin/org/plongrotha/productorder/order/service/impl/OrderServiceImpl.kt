package org.plongrotha.productorder.order.service.impl

import lombok.extern.slf4j.Slf4j
import org.plongrotha.productorder.dto.req.OrderRequest
import org.plongrotha.productorder.dto.res.OrderResponse
import org.plongrotha.productorder.dto.res.PaginationResponse
import org.plongrotha.productorder.dto.res.toResponse
import org.plongrotha.productorder.exception.ResourceNotFoundException
import org.plongrotha.productorder.order.model.OrderItem
import org.plongrotha.productorder.order.model.Order
import org.plongrotha.productorder.order.repository.OrderRepository
import org.plongrotha.productorder.order.service.OrderService
import org.plongrotha.productorder.product.repository.ProductRepository
import org.plongrotha.productorder.customer.repository.CustomerRepository
import org.plongrotha.productorder.order.repository.OrderItemRepository
import org.plongrotha.productorder.common.config.util.toPaginationResponse
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Slf4j
@Service
class OrderServiceImpl(
    private val orderRepo: OrderRepository,
    private val customerRepo: CustomerRepository,
    private val productRepo: ProductRepository,
    private val orderItemRepo: OrderItemRepository,
) : OrderService {

    @Transactional
    override fun createOrder(orderRequest: OrderRequest) {
        val customer = customerRepo.findByIdOrNull(orderRequest.customerId) ?: throw ResourceNotFoundException(
            "Customer with with id ${orderRequest.customerId} is not found"
        )

        val order = orderRepo.save(Order(customer = customer, totalAmount = BigDecimal.ZERO))

        val orderItem = orderRequest.items.map { itemRequest ->

            val product = productRepo.findByIdOrNull(itemRequest.productId)
                ?: throw ResourceNotFoundException("Product with Id : ${itemRequest.productId} is not found.")

            val stock = product.stockQuantity

            if (stock < itemRequest.qty) {
                throw IllegalArgumentException("Not enough stock for product ${product.productName}, In stock is ${product.stockQuantity} but order qty is ${itemRequest.qty}")
            }

            product.stockQuantity = stock - itemRequest.qty
            productRepo.save(product)

            val itemPrice = product.price ?: BigDecimal.ZERO

            OrderItem(
                order = order, product = product, quantity = itemRequest.qty, unitPrice = itemPrice
            )
        }

        val totalAmount = orderItem.sumOf { it.unitPrice!!.multiply(BigDecimal(it.quantity)) }

        order.totalAmount = totalAmount
        order.items.addAll(orderItem)

        orderRepo.save(order)
        orderItemRepo.saveAll(orderItem)
    }

    override fun getAllOrders(): List<OrderResponse> {
        return orderRepo.findAll().map { it.toResponse() }.sortedByDescending { it.orderDate }
    }

    override fun getOrderById(id: Long): OrderResponse {
        return orderRepo.findByIdOrNull(id)?.toResponse()
            ?: throw ResourceNotFoundException("Order with id $id is not found")
    }

    override fun getAllOrderPage(page: Pageable): PaginationResponse<OrderResponse> {
        return orderRepo.getAllOrderPage(page).toPaginationResponse { it.toResponse() }
    }

}