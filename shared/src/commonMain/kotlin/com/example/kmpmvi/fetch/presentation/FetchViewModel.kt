package com.example.kmpmvi.fetch.presentation

import com.example.kmpmvi.fetch.domain.FetchArticlesUseCase
import com.example.kmpmvi.mvi.MviViewModel
import com.example.kmpmvi.mvi.NoEffect

/**
 * Fetch ViewModel - 实现 MVI 架构
 * 展示使用 handleIntentAsync 处理异步操作的场景
 *
 * 与其他示例不同，本示例通过基类提供的 handleIntentAsync 方法
 * 来处理异步 Intent，而不是直接使用 viewModelScope.launch
 */
class FetchViewModel(
    private val fetchArticlesUseCase: FetchArticlesUseCase = FetchArticlesUseCase()
) : MviViewModel<FetchUiState, FetchIntent, NoEffect>(FetchUiState()) {

    override fun handleIntent(intent: FetchIntent) {
        when (intent) {
            // 互斥异步：新请求自动取消上一个未完成的请求
            FetchIntent.LoadArticles -> handleIntentExclusive { loadArticles() }
            FetchIntent.Refresh -> handleIntentExclusive { refreshArticles() }
            // 同步操作直接处理
            FetchIntent.DismissError -> dismissError()
        }
    }

    /**
     * 加载文章列表
     * 仅在没有数据时显示全屏 loading
     */
    private suspend fun loadArticles() {
        updateState { copy(isLoading = true, errorMessage = null) }

        try {
            val articles = fetchArticlesUseCase()
            updateState {
                copy(
                    isLoading = false,
                    articles = articles,
                    loadCount = loadCount + 1
                )
            }
        } catch (e: Exception) {
            updateState {
                copy(
                    isLoading = false,
                    errorMessage = e.message ?: "未知错误"
                )
            }
        }
    }

    /**
     * 刷新文章列表
     * 保留现有数据，刷新时显示 loading 指示器
     */
    private suspend fun refreshArticles() {
        updateState { copy(isLoading = true, errorMessage = null) }

        try {
            val articles = fetchArticlesUseCase()
            updateState {
                copy(
                    isLoading = false,
                    articles = articles,
                    loadCount = loadCount + 1
                )
            }
        } catch (e: Exception) {
            updateState {
                copy(
                    isLoading = false,
                    errorMessage = e.message ?: "刷新失败"
                )
            }
        }
    }

    /**
     * 清除错误信息
     */
    private fun dismissError() {
        updateState { copy(errorMessage = null) }
    }
}
