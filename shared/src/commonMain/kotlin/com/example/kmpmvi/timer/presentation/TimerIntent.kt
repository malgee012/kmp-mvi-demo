package com.example.kmpmvi.timer.presentation

import com.example.kmpmvi.mvi.Intent

/**
 * TimerScreen 的 Intent 定义
 */
sealed class TimerIntent : Intent {
    /**
     * 开始计时
     */
    data object Start : TimerIntent()

    /**
     * 暂停计时
     */
    data object Pause : TimerIntent()

    /**
     * 重置计时器
     */
    data object Reset : TimerIntent()

    /**
     * 计时器滴答（内部使用）
     */
    data object Tick : TimerIntent()
}
