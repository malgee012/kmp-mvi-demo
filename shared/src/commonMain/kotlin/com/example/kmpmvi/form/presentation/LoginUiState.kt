package com.example.kmpmvi.form.presentation

import com.example.kmpmvi.form.domain.ValidationResult
import com.example.kmpmvi.mvi.UiState

/**
 * LoginScreen 的 UI 状态
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val loginError: String? = null
) : UiState {
    /**
     * 邮箱是否有效
     */
    val isEmailValid: Boolean
        get() = emailError == null && email.isNotBlank()

    /**
     * 密码是否有效
     */
    val isPasswordValid: Boolean
        get() = passwordError == null && password.isNotBlank()

    /**
     * 表单是否可以提交
     */
    val canSubmit: Boolean
        get() = isEmailValid && isPasswordValid && !isLoading

    companion object {
        fun fromValidationResult(
            email: String,
            password: String,
            emailResult: ValidationResult,
            passwordResult: ValidationResult
        ): LoginUiState {
            return LoginUiState(
                email = email,
                password = password,
                emailError = emailResult.error,
                passwordError = passwordResult.error
            )
        }
    }

    fun withLoginError(error: String): LoginUiState {
        return copy(
            isLoading = false,
            loginError = error
        )
    }

}
