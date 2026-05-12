package com.example.kmpmvi.counter.domain

/**
 * 增加计数器的 UseCase
 * 这是一个纯业务逻辑层，不依赖任何 UI 框架
 */
class IncrementCounterUseCase {

    /**
     * 执行增加计数操作
     * @param currentCount 当前计数值
     * @return 新的计数值
     */
    operator fun invoke(currentCount: Int): Int {
        return currentCount + 1
    }
}
