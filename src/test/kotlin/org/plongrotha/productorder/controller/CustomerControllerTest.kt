package org.plongrotha.productorder.controller

import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import org.junit.jupiter.api.Test
import org.plongrotha.productorder.customer.controller.CustomerController
import org.plongrotha.productorder.customer.domain.Customer
import org.plongrotha.productorder.customer.service.CustomerService
import org.plongrotha.productorder.customer.dto.toResponse
import org.plongrotha.productorder.common.exceptions.ResourceNotFoundException
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDate

@WebMvcTest(CustomerController::class)
@AutoConfigureMockMvc(addFilters = false)
class CustomerControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var customerService: CustomerService

    @Test
    fun `debug controllers`() {
        println(mockMvc)
    }

    @Test
    fun `should return all the customer`() {

        val customers = listOf(
            Customer(
                1L, "tota", "pin", LocalDate.of(1970, 1, 1), 12, "8654545", "totapin@gmail.com"
            ), Customer(
                2L, "khem", "samnang", LocalDate.of(1995, 5, 15), 29, "8765432", "khems@gmail.com"
            ), Customer(
                3L, "sokha", "meng", LocalDate.of(1988, 3, 22), 36, "8987654", "sokham@gmail.com"
            )
        ).map { it.toResponse() }

        every { customerService.getAllCustomer() } returns customers

        mockMvc.perform(get("/api/v1/customers")).andExpect(status().isOk)
            .andExpect(jsonPath("$.data.size()").value(customers.size))
            .andExpect(jsonPath("$.message").value("All customer retrieve successfully"))
    }

    @Test
    fun `should return customer by id`() {
        val customer = Customer(
            1L, "tota", "pin", LocalDate.of(1970, 1, 1), 12, "8654545", ""
        )

        val response = customer.toResponse()

        every { customerService.getCustomerById(any()) } returns response

        mockMvc.perform(get("/api/v1/customers/$customer.id")).andExpect { status().isOk }.andExpect {
            jsonPath("$.data.firstName").value(customer.firstName)
        }.andExpect {
            jsonPath("$.data.email").value(customer.email)
        }.andExpect {
            jsonPath("$.message").value("Customer details retrieved successfully")
        }
    }

    @Test
    fun `should create a new customer`() {

        every { customerService.createCustomer(any()) } returns Unit
        mockMvc.perform(
            post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content(
                """
                {
                    "firstName": "John",
                    "lastName": "Doe",
                    "email": "john@gmail.com",
                    "phone": "123456",
                    "dateOfBirth": "2000-01-01"
                }
            """.trimIndent()
            )
        ).andExpect(jsonPath("$.data").doesNotExist()).andExpect(jsonPath("$.status").value("201 CREATED"))
            .andExpect(jsonPath("$.message").value("Customer created successfully"))
            .andExpect(jsonPath("$.success").value(true))
    }

    @Test
    fun `should return 404 when not found`() {
        val id = 2000L
        every { customerService.getCustomerById(any()) } throws ResourceNotFoundException("customer with id $id is not found")
        mockMvc.perform(get("/api/v1/customers/${id}")).andExpect(status().isNotFound)
            .andExpect(jsonPath("$.message").value("customer with id $id is not found"))
    }

    @Test
    fun `should update customer successfully`() {
        val response = Customer(
            1L, "John", "Doe", LocalDate.of(2000, 1, 1), 24, "123456", "john@gmail.com"
        ).toResponse()

        val id = 90

        every { customerService.updateCustomer(any<Long>(), any()) } returns response

        mockMvc.perform(
            put("/api/v1/customers/$id").contentType(MediaType.APPLICATION_JSON).content(
                """
                {
                    "firstName": "John",
                    "lastName": "Doe",
                    "email": "johnupdated@gmail.com",
                    "phone": "123456",
                    "dateOfBirth": "2000-01-01"
                }
            """.trimIndent()
            )
        ).andExpect(jsonPath("$.status").value("200 OK")).andExpect(jsonPath("$.data.firstName").value("John"))
            .andExpect(jsonPath("$.data.email").value("john@gmail.com"))
            .andExpect(jsonPath("$.message").value("Customer updated successfully"))
    }


    @Test
    fun `should return 404 when non exist customer to update`() {

        val id = 9L

        every {
            customerService.updateCustomer(
                any<Long>(), any()
            )
        } throws ResourceNotFoundException("customer with id $id is not found")

        mockMvc.perform(
            put("/api/v1/customers/$id").contentType(MediaType.APPLICATION_JSON).content(
                """
                {
                    "firstName": "John",
                    "lastName": "Doe",
                    "email": "johnupdated@gmail.com",
                    "phone": "123456",
                    "dateOfBirth": "2000-01-01"
                }
            """.trimIndent()
            )
        ).andExpect { jsonPath("$.data.firstName").value("string") }.andExpect { status().isNotFound }.andExpect {
                jsonPath("$.message").value("customer with id $id is not found")
            }
    }
}