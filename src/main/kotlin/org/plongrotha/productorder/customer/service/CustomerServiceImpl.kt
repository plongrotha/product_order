package org.plongrotha.productorder.customer.service

import org.plongrotha.productorder.common.util.toPaginationResponse
import org.plongrotha.productorder.common.exceptions.ResourceNotFoundException
import org.plongrotha.productorder.customer.domain.Customer
import org.plongrotha.productorder.customer.repository.CustomerRepository
import org.plongrotha.productorder.customer.dto.CustomerRequest
import org.plongrotha.productorder.customer.dto.CustomerResponse
import org.plongrotha.productorder.common.response.PaginationResponse
import org.plongrotha.productorder.customer.dto.toResponse
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.Period

@Service
class CustomerServiceImpl(
    private val customerRepo: CustomerRepository,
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
            firstName = request.firstName.takeIf { !it.isNullOrBlank() } ?: customer.firstName,
            lastName = request.lastName.takeIf { !it.isNullOrBlank() } ?: customer.lastName,
            email = request.email.takeIf { !it.isNullOrBlank() } ?: customer.email,
            phone = request.phone.takeIf { !it.isNullOrBlank() } ?: customer.phone,
            dateOfBirth = request.dob ?: customer.dateOfBirth,
        )

        val response = updatedCustomer.copy(
            age = updatedCustomer.dateOfBirth?.let { Period.between(it, LocalDate.now()).years })

        return customerRepo.save(response).toResponse()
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

        //  save the user to db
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