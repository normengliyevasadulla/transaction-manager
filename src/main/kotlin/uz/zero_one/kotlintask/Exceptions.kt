package uz.zero_one.kotlintask

import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.context.support.ResourceBundleMessageSource
import java.lang.RuntimeException
import java.util.Locale

sealed class DemoExceptions(message: String? = null): RuntimeException(message){
    abstract fun errorType(): ErrorCode

    fun getErrorMessage(errorMessageSource: ResourceBundleMessageSource,vararg array: Any?): BaseMessage {
        return BaseMessage(
            errorType().code,errorMessageSource.getMessage(
                errorType().toString(),array, Locale(
                    LocaleContextHolder.getLocale().language
                )
            )
        )
    }
}

class RecordNotFoundException(message: String) : RuntimeException(message){
    override val message: String?
        get() = super.message
}

class UserNameExistsException(val username: String): DemoExceptions(){
    override fun errorType(): ErrorCode {
        return ErrorCode.USER_NAME_EXISTS
    }
}

class UserNotFoundException(val mess: String): DemoExceptions(){
    override fun errorType(): ErrorCode {
        return ErrorCode.USER_NOT_FOUND
    }
}