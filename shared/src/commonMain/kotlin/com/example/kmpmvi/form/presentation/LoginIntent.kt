package com.example.kmpmvi.form.presentation

import com.example.kmpmvi.mvi.Intent

/**
 * LoginScreen 的 Intent 定义
 */
sealed class LoginIntent : Intent {
    /**
     * 更新邮箱
     */
    data class UpdateEmail(val email: String) : LoginIntent()

    /**
     * 更新密码
     */
    data class UpdatePassword(val password: String) : LoginIntent()

    /**
     * 提交登录
     */
    data object Submit : LoginIntent()

    /**
     * 清除错误
     */
    data object ClearError : LoginIntent()

    /**
     * 重置表单
     */
    data object Reset : LoginIntent()
}
