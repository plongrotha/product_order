package org.plongrotha.productorder.service

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.justRun
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.plongrotha.productorder.customer.domain.Customer
import org.plongrotha.productorder.customer.repository.CustomerRepository
import org.plongrotha.productorder.customer.service.CustomerServiceImpl
import org.plongrotha.productorder.customer.dto.CustomerRequest
import org.springframework.data.domain.PageRequest
import java.time.LocalDate
import java.util.*
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl

@ExtendWith(MockKExtension::class)
class CustomerServiceTest {

    @MockK
    lateinit var customerRepo: CustomerRepository

    @InjectMockKs
    lateinit var customerService: CustomerServiceImpl

    @Test
    fun `should return customer when found by id`() {
        val customer = Customer(
            1L,
            firstName = "rota",
            lastName = "long",
            email = "rothaplong12@gmail.com",
            phone = "887554454",
            dateOfBirth = LocalDate.of(1970, 1, 1)
        )

        every { customerRepo.findById(1L) } returns Optional.of(customer)

        val result = customerService.getCustomerById(1L)

        assertEquals("rota", result?.firstName)
        assertEquals("rothaplong12@gmail.com", result?.email)
        verify(exactly = 1) { customerRepo.findById(1L) }
    }

    @Test
    fun `should return all customers when exists`() {
        val customers = listOf(
            Customer(
                1L,
                firstName = "rota",
                lastName = "long",
                email = "rota.long@example.com",
                phone = "887554454",
                dateOfBirth = LocalDate.of(1970, 1, 1)
            ), Customer(
                2L,
                firstName = "dara",
                lastName = "kim",
                email = "dara.kim@example.com",
                phone = "812345678",
                dateOfBirth = LocalDate.of(1995, 5, 10)
            ), Customer(
                3L,
                firstName = "sok",
                lastName = "chan",
                email = "sok.chan@example.com",
                phone = "855112233",
                dateOfBirth = LocalDate.of(1990, 3, 22)
            ), Customer(
                4L,
                firstName = "vanna",
                lastName = "ly",
                email = "vanna.ly@example.com",
                phone = "889900112",
                dateOfBirth = LocalDate.of(1988, 7, 15)
            ), Customer(
                5L,
                firstName = "bopha",
                lastName = "heng",
                email = "bopha.heng@example.com",
                phone = "877665544",
                dateOfBirth = LocalDate.of(2000, 12, 1)
            ), Customer(
                6L,
                firstName = "ith",
                lastName = "sok",
                email = "rith.sok@example.com",
                phone = "866554433",
                dateOfBirth = LocalDate.of(1992, 9, 9)
            ), Customer(
                7L,
                firstName = "ly",
                lastName = "che",
                email = "maly.chea@example.com",
                phone = "855667788",
                dateOfBirth = LocalDate.of(1998, 11, 30)
            ), Customer(
                8L,
                firstName = "pisey",
                lastName = "tan",
                email = "pisey.tan@example.com",
                phone = "844332211",
                dateOfBirth = LocalDate.of(1985, 4, 18)
            ), Customer(
                9L,
                firstName = "srey",
                lastName = "pov",
                email = "srey.pov@example.com",
                phone = "833221100",
                dateOfBirth = LocalDate.of(1993, 6, 25)
            ), Customer(
                10L,
                firstName = "kosal",
                lastName = "nou",
                email = "kosal.nou@example.com",
                phone = "822110099",
                dateOfBirth = LocalDate.of(1997, 8, 5)
            )
        )

        every { customerRepo.findAll() } returns customers
        val result = customerService.getAllCustomer()

        assertEquals(10, result.size)
        assertEquals(result[0].firstName, result[0].firstName)
        verify(exactly = 1) { customerRepo.findAll() }
    }

    @Test
    fun `should update the customer`() {

        val existing = Customer(
            10L,
            firstName = "kosal",
            lastName = "nou",
            email = "kosal.nou@example.com",
            phone = "822110099",
            dateOfBirth = LocalDate.of(1997, 8, 5)
        )

        val request = CustomerRequest(
            firstName = "sal", lastName = "nou", email = "", phone = "822110099", dob = LocalDate.of(1997, 8, 5)
        )

        every { customerRepo.findById(10L) } returns Optional.of(existing)

        every { customerRepo.save(any()) } answers { firstArg() }

        val result = customerService.updateCustomer(10L, request)

        assertEquals("sal", result.firstName)
        assertEquals("nou", result.lastname)
        assertEquals("822110099", result.phone)
        verify(exactly = 1) { customerRepo.findById(10L) }
    }


    @Test
    fun `should get customers with pagination`() {
        val customers = listOf(
            Customer(
                1L,
                firstName = "rota",
                lastName = "long",
                email = "rota.long@example.com",
                phone = "887554454",
                dateOfBirth = LocalDate.of(1970, 1, 1)
            ), Customer(
                2L,
                firstName = "dara",
                lastName = "kim",
                email = "dara.kim@example.com",
                phone = "812345678",
                dateOfBirth = LocalDate.of(1995, 5, 10)
            ), Customer(
                3L,
                firstName = "sok",
                lastName = "chan",
                email = "sok.chan@example.com",
                phone = "855112233",
                dateOfBirth = LocalDate.of(1990, 3, 22)
            ), Customer(
                4L,
                firstName = "vanna",
                lastName = "ly",
                email = "vanna.ly@example.com",
                phone = "889900112",
                dateOfBirth = LocalDate.of(1988, 7, 15)
            ), Customer(
                5L,
                firstName = "bopha",
                lastName = "heng",
                email = "bopha.heng@example.com",
                phone = "877665544",
                dateOfBirth = LocalDate.of(2000, 12, 1)
            )
        )

        val pageRequest = PageRequest.of(0, 5)
        val customPage: Page<Customer> = PageImpl(customers, pageRequest, customers.size.toLong())

        every { customerRepo.findAllPagination(any()) } returns customPage

        val result = customerService.getCustomersPagination(pageRequest)
        assertEquals(customers.size, result.size)
        assertEquals(true, result.isFirst)
        assertEquals(true, result.isLast)
        verify(exactly = 1) { customerRepo.findAllPagination(pageRequest) }
    }

    @Test
    fun `should delete customer by id`() {
        val customerId = 1L
        val customer = Customer(
            customerId = customerId,
            firstName = "rota",
            lastName = "long",
            email = "rothaplong12@gmail.com",
            phone = "887554454",
            dateOfBirth = LocalDate.of(1970, 1, 1)
        )

        every { customerRepo.findById(customerId) } returns Optional.of(customer)
        justRun { customerRepo.delete(customer) }

        customerService.deleteCustomer(customerId)

        verify(exactly = 1) { customerRepo.findById(customerId) }
        verify(exactly = 1) { customerRepo.delete(customer) }
    }
}