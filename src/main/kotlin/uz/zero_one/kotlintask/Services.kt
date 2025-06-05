package uz.zero_one.kotlintask

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.util.Date

interface CategoryService {
    fun create(request: CategoryRequest): CategoryResponse
    fun list(pageable: Pageable): Page<CategoryResponse>
    fun update(id: Long, request: CategoryUpdateRequest): CategoryResponse
    fun delete(id: Long)
    fun getCategory(id: Long): CategoryResponse
}

interface ProductService {
    fun create(request: ProductCreateRequest): ProductResponse
    fun list(pageable: Pageable): Page<ProductResponse>
    fun update(id: Long, request: ProductUpdateRequest): ProductResponse
    fun delete(id: Long)
    fun getProduct(id: Long): ProductResponse
}

interface UserService {
    fun create(request: UserCreateRequest): UserResponse
    fun list(pageable: Pageable): Page<UserResponse>
    fun update(id: Long, update: UserUpdateRequest): UserResponse
    fun delete(id: Long)
    fun getUser(id: Long): UserResponse
}

interface UserPaymentService {
    fun addBalance(userId: Long, amount: BigDecimal): UserResponse
    fun getUserPayments(userId: Long): List<UserPaymentTransactionResponse>
}

interface TransactionService {
    fun create(request: TransactionRequestDto): TransactionResponseDto
    fun getUserTransactions(userId: Long): List<TransactionResponseDto>
    fun getAllTransactions(): List<TransactionResponseDto>
}

@Service
class CategoryServiceImpl(private val categoryRepository: CategoryRepository) : CategoryService {

    override fun create(request: CategoryRequest): CategoryResponse {
        val categoryEntity = CategoryEntity(
            name = request.name, order = request.order, description = request.description
        )
        val save = categoryRepository.save(categoryEntity)
        return toResponse(save)
    }

    override fun list(pageable: Pageable): Page<CategoryResponse> {
        return categoryRepository.findAll(pageable).map { categoryEntity -> toResponse(categoryEntity) }
    }

    override fun update(
        id: Long, request: CategoryUpdateRequest
    ): CategoryResponse {
        val entity =
            categoryRepository.findById(id).orElseThrow { RecordNotFoundException("category id not found $id") }
        if (request.name != null) entity.name = request.name
        if (request.order != null) entity.order = request.order

        if (request.description != null) entity.description = request.description

        val save = categoryRepository.save(entity)
        return toResponse(save)
    }

    override fun delete(id: Long) {
        categoryRepository.deleteById(id)
    }

    override fun getCategory(id: Long): CategoryResponse {
        val entity = categoryRepository.findById(id).orElseThrow { RecordNotFoundException("Category not found") }
        return toResponse(entity)
    }

    fun toResponse(categoryEntity: CategoryEntity): CategoryResponse {
        return CategoryResponse(
            id = categoryEntity.id,
            name = categoryEntity.name,
            order = categoryEntity.order,
            description = categoryEntity.description
        )
    }
}

@Service
class ProductServiceImpl(
    private val productRepository: ProductRepository, private val categoryRepository: CategoryRepository
) : ProductService {

    override fun create(request: ProductCreateRequest): ProductResponse {
        val categoryEntity = categoryRepository.findById(request.categoryId)
            .orElseThrow { RecordNotFoundException("Category id not found") }
        val productEntity = ProductEntity(
            name = request.name, count = request.count, category = categoryEntity
        )
        val entity = productRepository.save(productEntity)
        return toResponse(entity)
    }

    override fun list(pageable: Pageable): Page<ProductResponse> {
        return productRepository.findAll(pageable).map { productEntity -> toResponse(productEntity) }
    }

    override fun update(
        id: Long, request: ProductUpdateRequest
    ): ProductResponse {
        val productEntity = productRepository.findById(id).orElseThrow { RecordNotFoundException("product not found") }
        if (request.name != null) productEntity.name = request.name
        if (request.count != null) productEntity.count = request.count
        if (request.categoryId != null) productEntity.category.id = request.categoryId
        val save = productRepository.save(productEntity)
        return toResponse(save)
    }

    override fun delete(id: Long) {
        productRepository.deleteById(id)
    }

    override fun getProduct(id: Long): ProductResponse {
        val productEntity =
            productRepository.findById(id).orElseThrow { RecordNotFoundException("Product id not found") }
        return toResponse(productEntity)
    }

    fun toResponse(productEntity: ProductEntity): ProductResponse {
        return ProductResponse(
            id = productEntity.id,
            name = productEntity.name,
            count = productEntity.count,
            categoryId = productEntity.category.id
        )
    }
}

@Service
class UserServiceImpl(private val userRepository: UserRepository) : UserService {

    override fun create(request: UserCreateRequest): UserResponse {

        if (userRepository.existsByUsername(request.username)){
            throw UserNameExistsException(request.username)
        }

        if (request.balance < BigDecimal.ZERO) {
            throw IllegalArgumentException("Balance manfiy bo'lishi mumkin emas.")
        }

        val userEntity = UserEntity(
            fullName = request.fullName,
            username = request.username,
            balance = request.balance,

        )
        val save = userRepository.save(userEntity)
        return toResponse(save)
    }

    override fun list(pageable: Pageable): Page<UserResponse> {
        return userRepository.findAll(pageable).map { userEntity -> toResponse(userEntity) }
    }

    override fun update(
        id: Long, update: UserUpdateRequest
    ): UserResponse {
        val userEntity = userRepository.findById(id).orElseThrow { UserNotFoundException("User id $id not found") }
        if (update.fullName != null) userEntity.fullName = update.fullName
        if (update.username != null) userEntity.username = update.username
        if (update.balance != null) userEntity.balance = update.balance
        val save = userRepository.save(userEntity)
        return toResponse(save)
    }

    override fun delete(id: Long) {
        userRepository.deleteById(id)
    }

    override fun getUser(id: Long): UserResponse {
        val userEntity = userRepository.findById(id).orElseThrow { RecordNotFoundException("User id not found") }
        return toResponse(userEntity)
    }

    fun toResponse(userEntity: UserEntity): UserResponse {
        return UserResponse(
            id = userEntity.id,
            fullName = userEntity.fullName,
            username = userEntity.username,
            balance = userEntity.balance
        )
    }
}

@Service
class UserPaymentServiceImpl(
    private val userRepository: UserRepository,
    private val userPaymentTransactionRepository: UserPaymentTransactionRepository
) : UserPaymentService {

    override fun addBalance(userId: Long, amount: BigDecimal): UserResponse {
        if (amount < BigDecimal.ZERO) {
            throw IllegalArgumentException("Amount cannot be negative")
        }
        val user =
            userRepository.findById(userId).orElseThrow { RecordNotFoundException("User with id $userId not found") }

        user.balance += amount
        val paymentTransaction = UserPaymentTransactionEntity(
            user = user, amount = amount, date = Date()
        )
        userPaymentTransactionRepository.save(paymentTransaction)
        val save = userRepository.save(user)
        return toResponse(save)
    }

    override fun getUserPayments(userId: Long): List<UserPaymentTransactionResponse> {
        val user =
            userRepository.findById(userId).orElseThrow { RecordNotFoundException("User with id $userId not found") }
        val payments = userPaymentTransactionRepository.findAllByUser(user)
        return payments.map { payment ->
            toResponse(payment)
        }
    }

    fun toResponse(transaction: UserPaymentTransactionEntity): UserPaymentTransactionResponse {
        return UserPaymentTransactionResponse(
            id = transaction.id, userId = transaction.user.id, amount = transaction.amount, date = transaction.date
        )
    }

    fun toResponse(userEntity: UserEntity): UserResponse {
        return UserResponse(
            id = userEntity.id,
            fullName = userEntity.fullName,
            username = userEntity.username,
            balance = userEntity.balance
        )
    }
}

@Service
class TransactionServiceImpl(
    private val userRepository: UserRepository,
    private val productRepository: ProductRepository,
    private val transactionRepository: TransactionRepository,
    private val transactionItemRepository: TransactionItemRepository
) : TransactionService {

    override fun create(request: TransactionRequestDto): TransactionResponseDto {
        val user = userRepository.findById(request.userId).orElseThrow { RecordNotFoundException("User not found") }

        var totalTransactionAmount = BigDecimal.ZERO
        val transactionItems = mutableListOf<TransactionItemEntity>()

        for (item in request.items) {
            val product =
                productRepository.findById(item.productId).orElseThrow { RecordNotFoundException("Product not found") }

            if (product.count < item.count) {
                throw IllegalArgumentException("Product count is not enough")
            }

            val totalAmount = item.amount.multiply(BigDecimal(item.count))
            totalTransactionAmount += totalAmount

            product.count -= item.count

            val transactionItem = TransactionItemEntity(
                product = product,
                count = item.count,
                amount = item.amount,
                totalAmount = totalAmount,
                transaction = null
            )
            transactionItems.add(transactionItem)
        }
        if (user.balance < totalTransactionAmount){
            throw RecordNotFoundException("User does not have enough funds")
        }
        user.balance -=totalTransactionAmount
        val transaction = TransactionEntity(
            user = user, totalAmount = totalTransactionAmount, date = Date()
        )
        val savedTransaction = transactionRepository.save(transaction)
        userRepository.save(user)
        transactionItems.forEach {
            it.transaction = savedTransaction
        }
        val savedItems = transactionItemRepository.saveAll(transactionItems)
        return toResponse(savedTransaction, savedItems)
    }

    override fun getUserTransactions(userId: Long): List<TransactionResponseDto> {

        val transactionEntities = transactionRepository.findAllByUserId(userId)
        val responseList = mutableListOf<TransactionResponseDto>()
        for (transaction in transactionEntities){
            val transactionItemEntities = transactionItemRepository.findAllByTransactionId(transaction.id)
            val transactionItemResponse = mutableListOf<TransactionItemResponseDto>()

            for (item in transactionItemEntities){
                val itemResponseDto = TransactionItemResponseDto(
                    id = item.id,
                    productId = item.product.id,
                    productName = item.product.name,
                    count = item.count,
                    amount = item.amount,
                    totalAmount = item.totalAmount
                )
                transactionItemResponse.add(itemResponseDto)
            }

            val transactionResponseDto = TransactionResponseDto(
                id = transaction.id,
                userId = transaction.user.id,
                username = transaction.user.username,
                totalAmount = transaction.totalAmount,
                date = transaction.date,
                items = transactionItemResponse,
            )
            responseList.add(transactionResponseDto)
        }
        return responseList
    }

    override fun getAllTransactions(): List<TransactionResponseDto> {
        val findAll = transactionRepository.findAll()
        val transactionResponseDto = mutableListOf<TransactionResponseDto>()

        for (transaction in findAll){
            val transactionItemEntities = transactionItemRepository.findAllByTransactionId(transaction.id)
            val transactionItemResponseDto = mutableListOf<TransactionItemResponseDto>()

            for (item in transactionItemEntities){
                val itemResponseDto = TransactionItemResponseDto(
                    id = item.id,
                    productId = item.product.id,
                    productName = item.product.name,
                    count = item.count,
                    amount = item.amount,
                    totalAmount = item.totalAmount
                )
                transactionItemResponseDto.add(itemResponseDto)
            }

            val transactionResponse = TransactionResponseDto(
                id = transaction.id,
                userId = transaction.user.id,
                username = transaction.user.username,
                totalAmount = transaction.totalAmount,
                date = transaction.date,
                items = transactionItemResponseDto,
            )
            transactionResponseDto.add(transactionResponse)
        }
        return transactionResponseDto
    }

    private fun toResponse(
        transaction: TransactionEntity, items: List<TransactionItemEntity>
    ): TransactionResponseDto {
        return TransactionResponseDto(
            id = transaction.id,
            userId = transaction.user.id,
            username = transaction.user.username,
            totalAmount = transaction.totalAmount,
            date = transaction.date,
            items = items.map {
                TransactionItemResponseDto(
                    id = it.id,
                    productId = it.product.id,
                    productName = it.product.name,
                    count = it.count,
                    amount = it.amount,
                    totalAmount = it.totalAmount
                )
            })
    }
}