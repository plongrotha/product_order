package org.plongrotha.productorder.dto.req

import jakarta.validation.constraints.Min
import java.time.LocalDate

data class CustomerRequest(
    val firstName: String?,
    val lastName: String?,
    val dob: LocalDate?,
    val email: String?,
    val phone: String?,
)
