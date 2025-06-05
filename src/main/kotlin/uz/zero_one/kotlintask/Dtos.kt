package uz.zero_one.kotlintask

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.Date

data class BaseMessage(val code: Int,val message: String?)

data class UserCreateRequest(
    val fullName: String,
    val username: String,
    val balance: BigDecimal
)

data class UserResponse(
    val id: Long,
    val fullName: String,
    val username: String,
    val balance: BigDecimal
)

data class UserUpdateRequest(
    val fullName: String?,
    val username: String?,
    val balance: BigDecimal?
)

data class CategoryRequest(
    val name: String,
    val order: Long,
    val description: String
)

data class CategoryUpdateRequest(
    val name: String?,
    val order: Long?,
    val description: String?
)

data class CategoryResponse(
    val id: Long,
    val name: String,
    val order: Long,
    val description: String
)

data class ProductCreateRequest(
    val name: String,
    val count: Long,
    val categoryId: Long
)

data class ProductUpdateRequest(
    val name: String?,
    val count: Long?,
    val categoryId: Long?
)

data class ProductResponse(
    val id: Long,
    val name: String,
    val count: Long,
    val categoryId: Long
)

data class UserPaymentTransactionResponse(
    val id: Long,
    val userId: Long,
    val amount: BigDecimal,
    val date: Date
)

data class TransactionItemRequestDto(
    val productId: Long,
    val count: Long,
    val amount: BigDecimal
)

data class TransactionRequestDto(
    val userId: Long,
    val items: List<TransactionItemRequestDto>
)

data class TransactionItemResponseDto(
    val id: Long,
    val productId: Long,
    val productName: String,
    val count: Long,
    val amount: BigDecimal,
    val totalAmount: BigDecimal
)

data class TransactionResponseDto(
    val id: Long,
    val userId: Long,
    val username: String,
    val totalAmount: BigDecimal,
    val date: Date,
    val items: List<TransactionItemResponseDto>
)

