package uz.zero_one.kotlintask

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal

@RestController
@RequestMapping("/api/v1/task/category")
class CategoryController(private val categoryService: CategoryServiceImpl) {

    @PostMapping("/add")
    fun create(@RequestBody request: CategoryRequest): CategoryResponse{
        return categoryService.create(request)
    }

    @GetMapping("/list")
    fun list(pageable: Pageable): Page<CategoryResponse>{
        return categoryService.list(pageable)
    }

    @PutMapping("/update/{id}")
    fun update(@PathVariable id: Long,@RequestBody request: CategoryUpdateRequest): CategoryResponse{
        return categoryService.update(id,request)
    }

    @DeleteMapping("/delete/{id}")
    fun delete(@PathVariable id: Long){
        categoryService.delete(id)
    }

    @GetMapping("get/{id}")
    fun getCategory(@PathVariable id: Long): CategoryResponse{
        return categoryService.getCategory(id)
    }
}

@RestController
@RequestMapping("/api/v1/task/product")
class ProductController(private val productService: ProductServiceImpl){

    @PostMapping("/add")
    fun create(@RequestBody request: ProductCreateRequest): ProductResponse{
        return productService.create(request)
    }

    @GetMapping("/list")
    fun list(pageable: Pageable): Page<ProductResponse>{
        return productService.list(pageable)
    }

    @PutMapping("/update/{id}")
    fun update(@PathVariable id: Long,@RequestBody request: ProductUpdateRequest): ProductResponse{
        return productService.update(id,request)
    }

    @DeleteMapping("/delete/{id}")
    fun delete(@PathVariable id: Long){
        productService.delete(id)
    }

    @GetMapping("/get/{id}")
    fun getProduct(@PathVariable id: Long): ProductResponse{
        return productService.getProduct(id)
    }

}

@RestController
@RequestMapping("/api/v1/task/users")
class UserController(private val userService: UserServiceImpl){

    @PostMapping("/add")
    fun create(@RequestBody request: UserCreateRequest): UserResponse{
        return userService.create(request)
    }

    @GetMapping("/list")
    fun list(pageable: Pageable): Page<UserResponse>{
        return userService.list(pageable)
    }

    @PutMapping("/update/{id}")
    fun update(@PathVariable id: Long,@RequestBody request: UserUpdateRequest): UserResponse{
        return userService.update(id,request)
    }

    @DeleteMapping("/delete/{id}")
    fun delete(@PathVariable id: Long){
        userService.delete(id)
    }

    @GetMapping("getUser/{id}")
    fun getUser(@PathVariable id: Long): UserResponse{
        return userService.getUser(id)
    }
}

@RestController
@RequestMapping("/api/v1/task/user_payment")
class UserPaymentController(private val userPaymentService: UserPaymentServiceImpl){

    @PostMapping("/add")
    fun create(@RequestParam userId: Long, @RequestParam amount: BigDecimal): UserResponse{
        return userPaymentService.addBalance(userId,amount)
    }

    @GetMapping("/get/{userId}")
    fun getUserPayments(@PathVariable userId: Long): List<UserPaymentTransactionResponse>{
        return userPaymentService.getUserPayments(userId)
    }
}

@RestController
@RequestMapping("/api/v1/task/transaction")
class TransactionController(private val transactionService: TransactionServiceImpl){

    @PostMapping("/add")
    fun create(@RequestBody requestDto: TransactionRequestDto): TransactionResponseDto{
        return transactionService.create(requestDto)
    }

    @GetMapping("/getUserTransaction/{userId}")
    fun getUserTransactions(@PathVariable userId: Long):List<TransactionResponseDto>{
       return transactionService.getUserTransactions(userId)
    }

    @GetMapping("/getAllTransaction")
    fun getAllTransactions(): List<TransactionResponseDto>{
       return transactionService.getAllTransactions()
    }

}