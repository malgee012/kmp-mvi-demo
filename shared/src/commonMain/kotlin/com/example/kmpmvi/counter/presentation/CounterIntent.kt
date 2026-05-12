package com.example.kmpmvi.counter.presentation

import com.example.kmpmvi.mvi.Intent

/**
 * CounterScreen 的 Intent 定义
 */
sealed class CounterIntent : Intent {
    /**
     * 增加计数
     */
    data object Increment : CounterIntent()

    /**
     * 重置计数
     */
    data object Reset : CounterIntent()
}
