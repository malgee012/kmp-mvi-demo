package com.example.kmpmvi.todo.presentation

import com.example.kmpmvi.mvi.Intent

/**
 * TodoScreen 的 Intent 定义
 */
sealed class TodoIntent : Intent {
    /**
     * 加载 Todo 列表
     */
    data object LoadTodos : TodoIntent()

    /**
     * 添加新 Todo
     */
    data class AddTodo(val title: String) : TodoIntent()

    /**
     * 删除 Todo
     */
    data class RemoveTodo(val id: Long) : TodoIntent()

    /**
     * 切换 Todo 完成状态
     */
    data class ToggleTodo(val id: Long) : TodoIntent()
}
