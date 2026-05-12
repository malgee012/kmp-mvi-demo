package com.example.kmpmvi.fetch.presentation

import com.example.kmpmvi.fetch.domain.Article
import com.example.kmpmvi.mvi.UiState

/**
 * FetchScreen 的 UI 状态
 */
data class FetchUiState(
    val isLoading: Boolean = false,
    val articles: List<Article> = emptyList(),
    val errorMessage: String? = null,
    val loadCount: Int = 0
) : UiState {
    /**
     * 是否有数据
     */
    val hasData: Boolean
        get() = articles.isNotEmpty()

    /**
     * 是否显示空状态
     */
    val showEmpty: Boolean
        get() = !isLoading && articles.isEmpty() && errorMessage == null
}
