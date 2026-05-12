package com.example.kmpmvi.timer.presentation

import com.example.kmpmvi.mvi.UiState
import com.example.kmpmvi.timer.domain.TimerState

/**
 * TimerScreen 的 UI 状态
 */
data class TimerUiState(
    val seconds: Int = 0,
    val isRunning: Boolean = false
) : UiState {
    /**
     * 格式化时间显示
     */
    val formattedTime: String
        get() {
            val minutes = seconds / 60
            val secs = seconds % 60
            return "${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
        }

    /**
     * 是否可以开始
     */
    val canStart: Boolean
        get() = !isRunning

    /**
     * 是否可以暂停
     */
    val canPause: Boolean
        get() = isRunning

    /**
     * 是否可以重置
     */
    val canReset: Boolean
        get() = seconds > 0
}
