package com.example.kmpmvi.todo.domain

/**
 * Todo 数据模型
 */
data class TodoItem(
    val id: Long,
    val title: String,
    val isCompleted: Boolean = false
)

/**
 * Todo 仓库接口（简化版，实际项目中会有真实实现）
 */
interface TodoRepository {
    fun getTodos(): List<TodoItem>
    fun addTodo(title: String): TodoItem
    fun removeTodo(id: Long)
    fun toggleTodo(id: Long): TodoItem?
}

/**
 * 内存中的 Todo 仓库实现
 */
class InMemoryTodoRepository : TodoRepository {
    private val todos = mutableListOf<TodoItem>()
    private var nextId = 1L

    init {
        // 添加一些初始数据
        todos.add(TodoItem(nextId++, "学习 MVI 架构", false))
        todos.add(TodoItem(nextId++, "理解 Intent 概念", false))
        todos.add(TodoItem(nextId++, "掌握 StateFlow", true))
    }

    override fun getTodos(): List<TodoItem> = todos.toList()

    override fun addTodo(title: String): TodoItem {
        val todo = TodoItem(nextId++, title)
        todos.add(0, todo) // 添加到顶部
        return todo
    }

    override fun removeTodo(id: Long) {
        todos.removeAll { it.id == id }
    }

    override fun toggleTodo(id: Long): TodoItem? {
        val index = todos.indexOfFirst { it.id == id }
        if (index == -1) return null
        val updated = todos[index].copy(isCompleted = !todos[index].isCompleted)
        todos[index] = updated
        return updated
    }
}
