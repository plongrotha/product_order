package org.plongrotha.productorder.customer.service.impl

import org.plongrotha.productorder.customer.model.Customer
import org.plongrotha.productorder.customer.repository.CustomerRepository
import org.plongrotha.productorder.customer.service.CustomerService
import org.plongrotha.productorder.dto.req.CustomerRequest
import org.plongrotha.productorder.dto.res.CustomerResponse
import org.plongrotha.productorder.dto.res.PaginationResponse
import org.plongrotha.productorder.dto.res.toResponse
import org.plongrotha.productorder.exception.ResourceNotFoundException
import org.plongrotha.productorder.common.config.util.toPaginationResponse
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.Period

@Service
class CustomerServiceImpl(
    private val customerRepo: CustomerRepository,
//    private val log: Logger = LoggerFactory.getLogger(CustomerService::class.java)
) : CustomerService {

    /**
     *  Get a customer by id
     */
    override fun getCustomerById(id: Long): CustomerResponse? {
        return getById(id).toResponse()
    }

    /**
     * Get all customer with pagination
     */
    override fun getCustomersPagination(pageable: Pageable): PaginationResponse<CustomerResponse> {
        return customerRepo.findAllPagination(pageable).toPaginationResponse { it.toResponse() }
    }

    /**
     * Update a customer
     */
    override fun updateCustomer(
        id: Long, request: CustomerRequest
    ): CustomerResponse {

        val customer = getById(id)

        val updatedCustomer = customer.copy(
            firstName = request.firstName,
            lastName = request.lastName,
            email = request.email,
            phone = request.phone,
            dateOfBirth = request.dob,
            age = Period.between(request.dob, LocalDate.now()).years
        )

        return customerRepo.save(updatedCustomer).toResponse()
    }

    /**
     * Delete a customer
     */
    @Transactional
    override fun deleteCustomer(id: Long) {
        val customer = getById(id)
        customerRepo.delete(customer)
    }

    /**
     * Create a new customer
     */
    override fun createCustomer(request: CustomerRequest) {
        val newCustomerV2 = request.let { it ->
            Customer(
                firstName = it.firstName,
                lastName = it.lastName,
                email = it.email,
                phone = it.phone,
                dateOfBirth = it.dob,
                age = it.dob?.let { Period.between(it, LocalDate.now()).years },
            )
        }
        customerRepo.save(newCustomerV2)
    }

    /**
     * Get all customer
     */
    override fun getAllCustomer(): List<CustomerResponse> {
        return customerRepo.findAll().map { it.toResponse() }
    }

    /**
     * Get user that order today
     */
    override fun getUserOrderedToday(): List<CustomerResponse?> {
        val today = LocalDate.now()
        return customerRepo.findAll().filter { customer ->
            customer.order.any { order -> order.orderDate.toLocalDate() == today }
        }.map { it.toResponse() }
    }

    /**
     * Get customer by id
     */
    private fun getById(id: Long): Customer {
        return customerRepo.findByIdOrNull(id) ?: throw ResourceNotFoundException("customer with id $id is not found")
    }
}