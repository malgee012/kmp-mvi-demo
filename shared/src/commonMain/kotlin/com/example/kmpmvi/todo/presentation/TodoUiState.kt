package com.example.kmpmvi.todo.presentation

import com.example.kmpmvi.mvi.UiState
import com.example.kmpmvi.todo.domain.TodoItem

/**
 * TodoScreen 的 UI 状态
 */
data class TodoUiState(
    val isLoading: Boolean = false,
    val todos: List<TodoItem> = emptyList(),
    val errorMessage: String? = null
) : UiState {
    /**
     * 统计完成的数量
     */
    val completedCount: Int
        get() = todos.count { it.isCompleted }

    /**
     * 统计未完成的数量
     */
    val pendingCount: Int
        get() = todos.size - completedCount
}
