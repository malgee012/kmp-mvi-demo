package com.example.kmpmvi.todo.presentation

import androidx.lifecycle.viewModelScope
import com.example.kmpmvi.mvi.MviViewModel
import com.example.kmpmvi.mvi.NoEffect
import com.example.kmpmvi.todo.domain.InMemoryTodoRepository
import com.example.kmpmvi.todo.domain.TodoUseCases
import kotlinx.coroutines.launch

/**
 * Todo ViewModel - 实现 MVI 架构
 */
class TodoViewModel(
    private val useCases: TodoUseCases = TodoUseCases(InMemoryTodoRepository())
) : MviViewModel<TodoUiState, TodoIntent, NoEffect>(TodoUiState(isLoading = true)) {

    init {
        // 初始化时自动加载列表
        handleIntent(TodoIntent.LoadTodos)
    }

    override fun handleIntent(intent: TodoIntent) {
        when (intent) {
            TodoIntent.LoadTodos -> loadTodos()
            is TodoIntent.AddTodo -> addTodo(intent.title)
            is TodoIntent.RemoveTodo -> removeTodo(intent.id)
            is TodoIntent.ToggleTodo -> toggleTodo(intent.id)
        }
    }

    private fun loadTodos() {
        viewModelScope.launch {
            // 设置加载状态
            updateState { copy(isLoading = true, errorMessage = null) }

            try {
                // 调用 UseCase
                val todos = useCases.getTodos()
                // 更新状态
                updateState { copy(isLoading = false, todos = todos) }
            } catch (e: Exception) {
                // 错误处理
                updateState {
                    copy(isLoading = false, errorMessage = "加载失败: ${e.message}")
                }
            }
        }
    }

    private fun addTodo(title: String) {
        viewModelScope.launch {
            try {
                // 调用 UseCase 添加
                useCases.addTodo(title)
                // 重新加载列表
                val todos = useCases.getTodos()
                updateState { copy(todos = todos, errorMessage = null) }
            } catch (e: Exception) {
                updateState { copy(errorMessage = "添加失败: ${e.message}") }
            }
        }
    }

    private fun removeTodo(id: Long) {
        viewModelScope.launch {
            // 调用 UseCase 删除
            useCases.removeTodo(id)
            // 更新本地列表（直接过滤，避免重新加载）
            updateState {
                copy(todos = currentState.todos.filterNot { it.id == id })
            }
        }
    }

    private fun toggleTodo(id: Long) {
        viewModelScope.launch {
            // 调用 UseCase 切换状态
            useCases.toggleTodo(id)
            // 更新本地列表
            updateState {
                copy(
                    todos = currentState.todos.map { todo ->
                        if (todo.id == id) todo.copy(isCompleted = !todo.isCompleted)
                        else todo
                    }
                )
            }
        }
    }
}
