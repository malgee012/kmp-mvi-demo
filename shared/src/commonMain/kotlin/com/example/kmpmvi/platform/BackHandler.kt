package com.example.kmpmvi.platform

import androidx.compose.runtime.Composable

/**
 * 跨平台返回键处理
 * Android: 拦截系统返回键/手势
 * iOS: 空实现（iOS 无系统返回键）
 */
@Composable
expect fun PlatformBackHandler(enabled: Boolean = true, onBack: () -> Unit)
