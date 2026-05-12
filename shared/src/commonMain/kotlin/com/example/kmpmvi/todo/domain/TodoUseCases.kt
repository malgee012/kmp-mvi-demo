package com.example.kmpmvi.todo.domain

/**
 * Todo 功能的所有业务操作，聚合在一个数据类里。
 *
 * 优点：
 * - ViewModel 只注入一个对象，构造参数不随功能增加而膨胀
 * - 每个操作仍然可以单独测试
 * - 有真实业务规则的操作（如 addTodo 的校验）集中在此，其余直接委托 Repository
 */
data class TodoUseCases(private val repository: TodoRepository) {

    fun getTodos(): List<TodoItem> =
        repository.getTodos()

    fun addTodo(title: String): TodoItem {
        val trimmedTitle = title.trim()
        require(trimmedTitle.isNotEmpty()) { "Title cannot be empty" }
        return repository.addTodo(trimmedTitle)
    }

    fun removeTodo(id: Long) =
        repository.removeTodo(id)

    fun toggleTodo(id: Long): TodoItem? =
        repository.toggleTodo(id)
}
