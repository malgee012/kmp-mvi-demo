package com.example.kmpmvi.platform

import androidx.compose.runtime.Composable

/**
 * iOS 实现：iOS 没有系统返回键，返回通过 UI 上的返回按钮处理
 */
@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // iOS 无系统返回键，不需要额外处理
}
