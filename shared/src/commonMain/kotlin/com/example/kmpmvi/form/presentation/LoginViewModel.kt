package com.example.kmpmvi.form.presentation

import androidx.lifecycle.viewModelScope
import com.example.kmpmvi.form.domain.LoginResult
import com.example.kmpmvi.form.domain.LoginValidator
import com.example.kmpmvi.form.domain.SubmitLoginUseCase
import com.example.kmpmvi.mvi.MviViewModel
import kotlinx.coroutines.launch

/**
 * Login ViewModel - 实现 MVI 架构
 * 展示表单验证和提交的场景
 */
class LoginViewModel(
    private val submitLoginUseCase: SubmitLoginUseCase = SubmitLoginUseCase(),
    private val validator: LoginValidator = LoginValidator()
) : MviViewModel<LoginUiState, LoginIntent, LoginEffect>(LoginUiState()) {

    override fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.UpdateEmail -> updateEmail(intent.email)
            is LoginIntent.UpdatePassword -> updatePassword(intent.password)
            LoginIntent.Submit -> submitLogin()
            LoginIntent.ClearError -> clearError()
            LoginIntent.Reset -> resetForm()
        }
    }

    /**
     * 更新邮箱
     * 实时验证邮箱格式
     */
    private fun updateEmail(email: String) {
        val validationResult = validator.validateEmail(email)
        val error = when {
            email.isBlank() -> null  // 空时不显示错误
            !validationResult.isEmpty -> validationResult.error
            else -> null
        }

        updateState {
            copy(
                email = email,
                emailError = error,
                loginError = null  // 清除登录错误
            )
        }
    }

    /**
     * 更新密码
     * 实时验证密码
     */
    private fun updatePassword(password: String) {
        val validationResult = validator.validatePassword(password)
        val error = when {
            password.isBlank() -> null  // 空时不显示错误
            !validationResult.isEmpty -> validationResult.error
            else -> null
        }

        updateState {
            copy(
                password = password,
                passwordError = error,
                loginError = null  // 清除登录错误
            )
        }
    }

    /**
     * 提交登录
     */
    private fun submitLogin() {
        if (!currentState.canSubmit) return

        val email = currentState.email
        val password = currentState.password

        viewModelScope.launch {
            // 设置加载状态
            updateState { copy(isLoading = true, loginError = null) }

            try {
                // 调用 UseCase 提交登录
                val result = submitLoginUseCase(email, password)

                when (result) {
                    is LoginResult.Success -> {
                        updateState { copy(isLoading = false, loginError = null) }
                        emitEffect(LoginEffect.LoginSuccess(email))
                    }
                    is LoginResult.Failure -> {
                        updateState { withLoginError(result.message) }
                    }
                    is LoginResult.ValidationError -> {
                        // 显示验证错误
                        updateState {
                            copy(
                                isLoading = false,
                                emailError = result.validation.emailResult.error,
                                passwordError = result.validation.passwordResult.error
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                updateState { withLoginError("登录失败: ${e.message}") }
            }
        }
    }

    /**
     * 清除错误信息
     */
    private fun clearError() {
        updateState { copy(loginError = null) }
    }

    /**
     * 重置表单
     */
    private fun resetForm() {
        updateState {
            LoginUiState()
        }
    }
}
