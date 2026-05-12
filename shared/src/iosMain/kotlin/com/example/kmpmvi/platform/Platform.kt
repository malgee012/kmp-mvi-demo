package com.example.kmpmvi.platform

import platform.UIKit.UIDevice

/**
 * iOS 平台实现
 */
actual class Platform {
    actual val platform: String = "iOS ${UIDevice.currentDevice.systemVersion}"
}
