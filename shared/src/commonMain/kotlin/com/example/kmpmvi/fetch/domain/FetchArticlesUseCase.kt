package com.example.kmpmvi.fetch.domain

import kotlinx.coroutines.delay

/**
 * 文章数据模型
 */
data class Article(
    val id: Int,
    val title: String,
    val summary: String
)

/**
 * 获取文章列表的 UseCase
 * 模拟异步网络请求，随机返回成功或失败
 */
class FetchArticlesUseCase {

    private var requestCount = 0

    /**
     * 模拟从服务器获取文章列表
     * 每第 3 次请求会模拟失败，用于展示错误处理
     */
    suspend operator fun invoke(): List<Article> {
        requestCount++

        // 模拟网络延迟 1~2 秒
        delay(1500)

        // 每第 3 次请求模拟网络错误
        if (requestCount % 3 == 0) {
            throw RuntimeException("网络连接超时，请重试")
        }

        return generateArticles()
    }

    private fun generateArticles(): List<Article> {
        val titles = listOf(
            "Kotlin Multiplatform 入门指南",
            "MVI 架构模式详解",
            "Compose Multiplatform 实战",
            "协程与异步编程",
            "KMP 项目最佳实践",
            "StateFlow vs SharedFlow",
            "ViewModel 生命周期管理",
            "跨平台 UI 开发技巧"
        )
        // 每次随机打乱顺序，模拟不同的请求结果
        return titles.shuffled().take(5).mapIndexed { index, title ->
            Article(
                id = index + 1,
                title = title,
                summary = "这是关于「$title」的详细介绍，点击查看更多内容..."
            )
        }
    }
}
