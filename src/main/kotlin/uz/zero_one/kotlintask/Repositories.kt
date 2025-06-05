package uz.zero_one.kotlintask

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CategoryRepository : JpaRepository<CategoryEntity, Long>{

}

@Repository
interface ProductRepository : JpaRepository<ProductEntity, Long> {
    fun findAllByCategoryId(categoryId: Long): List<ProductEntity>
}

@Repository
interface TransactionRepository : JpaRepository<TransactionEntity, Long> {
    fun findAllByUserId(userId: Long): List<TransactionEntity>
}

@Repository
interface UserRepository : JpaRepository<UserEntity, Long> {
    fun findByUsername(username: String): UserEntity?
    fun existsByUsername(username: String): Boolean
}

@Repository
interface TransactionItemRepository : JpaRepository<TransactionItemEntity, Long> {
    fun findAllByTransactionId(transactionId: Long): List<TransactionItemEntity>
}

@Repository
interface UserPaymentTransactionRepository : JpaRepository<UserPaymentTransactionEntity, Long> {
    fun findAllByUserId(userId: Long): List<UserPaymentTransactionEntity>
    fun findAllByUser(user: UserEntity): List<UserPaymentTransactionEntity>
}


