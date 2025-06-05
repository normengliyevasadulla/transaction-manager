package uz.zero_one.kotlintask

import jakarta.persistence.*
import java.math.BigDecimal
import java.util.*


@Entity
class CategoryEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,
    var name: String,
    @Column(name = "category_order")
    var order: Long,
    var description: String
)

@Entity
class ProductEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    var name: String,
    var count: Long,
    @ManyToOne
    @JoinColumn(name = "category_id")
    val category: CategoryEntity
)

@Entity
class TransactionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @ManyToOne
    @JoinColumn(name = "user_id")
    val user: UserEntity,
    var totalAmount: BigDecimal,
    var date: Date,
)

@Entity
class UserEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    var fullName: String,
    var username: String,
    var balance: BigDecimal
)

@Entity
class TransactionItemEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @ManyToOne
    @JoinColumn(name = "product_id")
    val product: ProductEntity,
    var count: Long,
    var amount: BigDecimal,
    var totalAmount: BigDecimal,
    @ManyToOne
    @JoinColumn(name = "transaction_id")
    var transaction: TransactionEntity?
)

@Entity
class UserPaymentTransactionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @ManyToOne
    @JoinColumn(name = "user_id")
    val user: UserEntity,
    var amount: BigDecimal,
    var date: Date
)

