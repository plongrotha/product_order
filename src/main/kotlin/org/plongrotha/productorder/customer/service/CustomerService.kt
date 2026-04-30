package org.plongrotha.productorder.customer.service

import org.plongrotha.productorder.customer.dto.CustomerRequest
import org.plongrotha.productorder.customer.dto.CustomerResponse
import org.plongrotha.productorder.common.response.PaginationResponse
import org.springframework.data.domain.Pageable

interface CustomerService {

    fun getCustomerById(id: Long): CustomerResponse?

    fun getCustomersPagination(pageable: Pageable): PaginationResponse<CustomerResponse>

    fun updateCustomer(id: Long, request: CustomerRequest): CustomerResponse

    fun deleteCustomer(id: Long): Unit

    fun createCustomer(request: CustomerRequest): Unit

    fun getAllCustomer(): List<CustomerResponse>

    fun getUserOrderedToday(): List<CustomerResponse?>

}