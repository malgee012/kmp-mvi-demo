package com.example.kmpmvi.counter.presentation

import com.example.kmpmvi.mvi.UiState

/**
 * CounterScreen 的 UI 状态
 */
data class CounterUiState(
    val count: Int = 0
) : UiState
