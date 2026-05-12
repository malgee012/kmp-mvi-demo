package com.example.kmpmvi.form.presentation

import com.example.kmpmvi.mvi.UiEffect

/**
 * LoginScreen 的一次性副作用
 */
sealed class LoginEffect : UiEffect {
    data class LoginSuccess(val email: String) : LoginEffect()
}
