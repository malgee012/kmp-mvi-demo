package com.example.kmpmvi.platform

/**
 * 平台信息接口
 * 使用 expect/actual 机制实现平台特定代码
 */
expect class Platform() {
    val platform: String
}

/**
 * 获取平台信息
 */
fun getPlatform(): Platform = Platform()
