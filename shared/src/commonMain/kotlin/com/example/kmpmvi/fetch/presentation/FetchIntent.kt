package com.example.kmpmvi.fetch.presentation

import com.example.kmpmvi.mvi.Intent

/**
 * FetchScreen 的 Intent 定义
 * 展示异步数据加载场景
 */
sealed class FetchIntent : Intent {
    /**
     * 加载文章列表
     */
    data object LoadArticles : FetchIntent()

    /**
     * 刷新文章列表
     */
    data object Refresh : FetchIntent()

    /**
     * 清除错误信息
     */
    data object DismissError : FetchIntent()
}
