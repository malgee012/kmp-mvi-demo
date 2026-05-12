package com.example.kmpmvi.platform

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

/**
 * Android 实现：使用 androidx BackHandler 拦截系统返回键/手势
 */
@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}
