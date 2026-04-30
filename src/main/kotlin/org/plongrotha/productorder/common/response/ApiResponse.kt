package org.plongrotha.productorder.common.response

import com.fasterxml.jackson.annotation.JsonInclude
import org.springframework.http.HttpStatus
import java.time.Instant
import java.time.LocalDateTime

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ApiResponse<T>(
    val status: HttpStatus? = HttpStatus.OK,
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val timestamp: String = Instant.now().toString()
)

data class ApiErrorResponse(
    val status: Int,
    val message: String,
    val path: String,
    val timestamp: String = LocalDateTime.now().toString()
)