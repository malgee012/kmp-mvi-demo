package com.example.kmpmvi.counter.presentation

import com.example.kmpmvi.counter.domain.IncrementCounterUseCase
import com.example.kmpmvi.mvi.MviViewModel
import com.example.kmpmvi.mvi.NoEffect

/**
 * Counter ViewModel - 实现 MVI 架构
 * 接收 Intent，调用 UseCase，更新 UiState
 */
class CounterViewModel(
    private val incrementCounterUseCase: IncrementCounterUseCase = IncrementCounterUseCase()
) : MviViewModel<CounterUiState, CounterIntent, NoEffect>(CounterUiState()) {

    override fun handleIntent(intent: CounterIntent) {
        when (intent) {
            CounterIntent.Increment -> increment()
            CounterIntent.Reset -> reset()
        }
    }

    /**
     * 增加计数
     * 调用 UseCase 处理业务逻辑
     */
    private fun increment() {
        val newCount = incrementCounterUseCase(currentState.count)
        updateState { copy(count = newCount) }
    }

    /**
     * 重置计数
     */
    private fun reset() {
        updateState { copy(count = 0) }
    }
}
