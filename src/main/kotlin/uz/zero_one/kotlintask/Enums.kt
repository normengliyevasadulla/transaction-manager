package uz.zero_one.kotlintask

enum class ErrorCode(var code: Int){
    USER_NAME_EXISTS(100),
    USER_NOT_FOUND(101)
}
