package com.example.kmpmvi.mvi

/**
 * MVI UiEffect - 代表一次性 UI 副作用，例如导航、Toast、Snackbar
 */
interface UiEffect

/**
 * 用于没有副作用的 MVI ViewModel
 */
data object NoEffect : UiEffect
