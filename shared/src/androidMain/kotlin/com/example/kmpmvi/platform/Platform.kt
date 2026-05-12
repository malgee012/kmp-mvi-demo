package com.example.kmpmvi.platform

/**
 * Android 平台实现
 */
actual class Platform {
    actual val platform: String = "Android ${android.os.Build.VERSION.SDK_INT}"
}
