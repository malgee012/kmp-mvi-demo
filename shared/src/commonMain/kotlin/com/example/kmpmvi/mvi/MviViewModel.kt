package com.example.kmpmvi.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MVI ViewModel 基类
 * @param S UiState 类型
 * @param I Intent 类型
 * @param E UiEffect 类型
 * @param initialState 初始状态
 */
abstract class MviViewModel<S : UiState, I : Intent, E : UiEffect>(initialState: S) : ViewModel() {

    // 使用 StateFlow 管理状态
    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<S> = _uiState.asStateFlow()

    // 使用 SharedFlow 管理一次性副作用
    private val _effect = MutableSharedFlow<E>()
    val effect: SharedFlow<E> = _effect.asSharedFlow()

    /**
     * 当前状态
     */
    protected val currentState: S
        get() = _uiState.value

    /**
     * 处理 Intent 的入口点
     * 子类应该实现具体的 Intent 处理逻辑
     */
    abstract fun handleIntent(intent: I)

    /**
     * 更新状态
     */
    protected fun updateState(reducer: S.() -> S) {
        _uiState.update { state -> state.reducer() }
    }

    /**
     * 发送一次性 UI 副作用
     */
    protected suspend fun emitEffect(effect: E) {
        _effect.emit(effect)
    }

    // 用于 handleIntentExclusive：每个 key 只保留一个在途 Job
    private val exclusiveJobs = mutableMapOf<String, Job>()

    /**
     * 互斥异步 Intent：同一 key 的新请求到来时，自动取消上一个未完成的请求。
     * 适用于"加载/刷新"类操作，防止并发重复请求。
     *
     * @param key    请求标识，相同 key 的并发调用只保留最新一个。
     *               默认 "default"，ViewModel 内只有一个异步操作时可省略；
     *               有多个独立异步操作时须传不同 key，否则会互相取消。
     * @param block  异步执行体
     */
    protected fun handleIntentExclusive(key: String = "default", block: suspend () -> Unit) {
        exclusiveJobs[key]?.cancel()
        exclusiveJobs[key] = viewModelScope.launch {
            block()
        }
    }
}
