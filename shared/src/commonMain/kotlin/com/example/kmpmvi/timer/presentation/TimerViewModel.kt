package com.example.kmpmvi.timer.presentation

import androidx.lifecycle.viewModelScope
import com.example.kmpmvi.mvi.MviViewModel
import com.example.kmpmvi.mvi.NoEffect
import com.example.kmpmvi.timer.domain.PauseTimerUseCase
import com.example.kmpmvi.timer.domain.ResetTimerUseCase
import com.example.kmpmvi.timer.domain.StartTimerUseCase
import com.example.kmpmvi.timer.domain.TickUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Timer ViewModel - 实现 MVI 架构
 * 展示异步操作和定期更新的场景
 */
class TimerViewModel(
    private val startTimerUseCase: StartTimerUseCase = StartTimerUseCase(),
    private val pauseTimerUseCase: PauseTimerUseCase = PauseTimerUseCase(),
    private val resetTimerUseCase: ResetTimerUseCase = ResetTimerUseCase(),
    private val tickUseCase: TickUseCase = TickUseCase()
) : MviViewModel<TimerUiState, TimerIntent, NoEffect>(TimerUiState()) {

    private var timerJob: Job? = null

    override fun handleIntent(intent: TimerIntent) {
        when (intent) {
            TimerIntent.Start -> startTimer()
            TimerIntent.Pause -> pauseTimer()
            TimerIntent.Reset -> resetTimer()
            TimerIntent.Tick -> tick()  // 内部 Intent，由定时器触发
        }
    }

    /**
     * 启动计时器
     * 创建一个每秒执行的协程
     */
    private fun startTimer() {
        if (currentState.isRunning) return

        // 更新状态为运行中
        val newState = startTimerUseCase(currentState.seconds)
        updateState { copy(isRunning = newState.isRunning) }

        // 启动定时器协程
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000)  // 等待 1 秒
                // 发送 Tick Intent（内部调用）
                tick()
            }
        }
    }

    /**
     * 暂停计时器
     * 取消定时器协程
     */
    private fun pauseTimer() {
        timerJob?.cancel()
        timerJob = null

        val newState = pauseTimerUseCase(currentState.seconds)
        updateState { copy(isRunning = newState.isRunning) }
    }

    /**
     * 重置计时器
     * 取消定时器并重置状态
     */
    private fun resetTimer() {
        pauseTimer()  // 先暂停
        val newState = resetTimerUseCase()
        updateState { copy(seconds = newState.seconds, isRunning = newState.isRunning) }
    }

    /**
     * 计时器滴答
     * 每秒调用一次，增加秒数
     */
    private fun tick() {
        val newSeconds = tickUseCase(currentState.seconds)
        updateState { copy(seconds = newSeconds) }
    }

    override fun onCleared() {
        super.onCleared()
        // 清理定时器
        timerJob?.cancel()
    }
}
