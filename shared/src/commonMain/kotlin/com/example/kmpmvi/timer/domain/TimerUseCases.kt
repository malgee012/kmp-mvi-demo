package com.example.kmpmvi.timer.domain

/**
 * 计时器状态
 */
data class TimerState(
    val seconds: Int = 0,
    val isRunning: Boolean = false
) {
    /**
     * 格式化时间显示 (MM:SS)
     */
    val formattedTime: String
        get() {
            val minutes = seconds / 60
            val secs = seconds % 60
            return "${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
        }
}


/**
 * 开始计时器 UseCase
 */
class StartTimerUseCase {
    operator fun invoke(currentSeconds: Int): TimerState {
        return TimerState(seconds = currentSeconds, isRunning = true)
    }
}

/**
 * 暂停计时器 UseCase
 */
class PauseTimerUseCase {
    operator fun invoke(currentSeconds: Int): TimerState {
        return TimerState(seconds = currentSeconds, isRunning = false)
    }
}

/**
 * 重置计时器 UseCase
 */
class ResetTimerUseCase {
    operator fun invoke(): TimerState {
        return TimerState(seconds = 0, isRunning = false)
    }
}

/**
 * 计时 UseCase（每秒调用）
 */
class TickUseCase {
    operator fun invoke(currentSeconds: Int): Int {
        return currentSeconds + 1
    }
}
