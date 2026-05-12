package com.example.kmpmvi.form.domain

/**
 * 登录表单验证器
 */
class LoginValidator {

    /**
     * 验证邮箱格式
     * @param email 邮箱地址
     * @return 验证结果
     */
    fun validateEmail(email: String): ValidationResult {
        return when {
            email.isBlank() -> ValidationResult(isEmpty = true)
            !isValidEmailFormat(email) -> ValidationResult(error = "邮箱格式不正确")
            else -> ValidationResult(isValid = true)
        }
    }

    /**
     * 验证密码
     * @param password 密码
     * @return 验证结果
     */
    fun validatePassword(password: String): ValidationResult {
        return when {
            password.isBlank() -> ValidationResult(isEmpty = true)
            password.length < 6 -> ValidationResult(error = "密码至少需要 6 位")
            else -> ValidationResult(isValid = true)
        }
    }

    /**
     * 验证整个表单
     * @param email 邮箱
     * @param password 密码
     * @return 表单验证结果
     */
    fun validateForm(email: String, password: String): FormValidationResult {
        val emailResult = validateEmail(email)
        val passwordResult = validatePassword(password)

        return FormValidationResult(
            emailResult = emailResult,
            passwordResult = passwordResult,
            isValid = emailResult.isValid && passwordResult.isValid
        )
    }

    private fun isValidEmailFormat(email: String): Boolean {
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return emailRegex.matches(email)
    }
}

/**
 * 单个字段的验证结果
 */
data class ValidationResult(
    val isValid: Boolean = false,
    val isError: Boolean = false,
    val isEmpty: Boolean = false,
    val error: String? = null
) {
    companion object {
        val Valid = ValidationResult(isValid = true)
        val Empty = ValidationResult(isEmpty = true)
    }
}

/**
 * 整个表单的验证结果
 */
data class FormValidationResult(
    val emailResult: ValidationResult,
    val passwordResult: ValidationResult,
    val isValid: Boolean
)

/**
 * 提交登录表单的 UseCase
 */
class SubmitLoginUseCase(
    private val validator: LoginValidator = LoginValidator()
) {
    /**
     * 执行登录提交
     * @param email 邮箱
     * @param password 密码
     * @return 登录结果
     */
    suspend operator fun invoke(email: String, password: String): LoginResult {
        // 先验证表单
        val validation = validator.validateForm(email, password)
        if (!validation.isValid) {
            return LoginResult.ValidationError(validation)
        }

        // 模拟网络请求
        kotlinx.coroutines.delay(1000)

        // 模拟登录逻辑
        return if (email == "demo@example.com" && password == "123456") {
            LoginResult.Success
        } else if (email == "demo@example.com") {
            LoginResult.Failure("密码错误")
        } else {
            LoginResult.Failure("用户不存在")
        }
    }
}

/**
 * 登录结果
 */
sealed class LoginResult {
    data object Success : LoginResult()
    data class Failure(val message: String) : LoginResult()
    data class ValidationError(val validation: FormValidationResult) : LoginResult()
}
