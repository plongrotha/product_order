package org.plongrotha.productorder.common.response

data class PaginationResponse<T>(
    var items: List<T>,
    val page: Int,
    val size:    Int,
    val totalPages: Int,
    val totalItems: Long,
    val hasNext: Boolean,
    val hasPre: Boolean,
    val isFirst: Boolean,
    val isLast: Boolean
)