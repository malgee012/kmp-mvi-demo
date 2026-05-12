package com.example.kmpmvi.shop.domain

import kotlinx.coroutines.delay

/**
 * 【UseCase 场景3】独立 UseCase：需要跨多个 Repository 协调
 *
 * 结算操作需要同时操作 CartRepository 和 UserRepository，
 * 涉及复杂的业务规则：
 *   1. 读取购物车，计算原价
 *   2. 会员享受 9 折优惠
 *   3. 每消费 10 元获得 1 积分
 *   4. 清空购物车（写 CartRepository）
 *   5. 给用户加积分（写 UserRepository）
 *
 * 跨 Repository 的协调逻辑放到 UseCase 里，ViewModel 只需要
 * 调一次 checkoutUseCase()，不需要关心内部细节。
 */
class CheckoutUseCase(
    private val cartRepository: CartRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): CheckoutResult {
        val cart = cartRepository.getCart()
        if (cart.isEmpty()) throw Exception("购物车为空")

        val user = userRepository.getUser()
        val originalPrice = cart.sumOf { it.product.price * it.quantity }

        // 业务规则1：会员 9 折
        val discountRate = if (user.isMember) 0.9 else 1.0
        val finalPrice = originalPrice * discountRate

        // 业务规则2：每消费 10 元获得 1 积分
        val pointsEarned = (finalPrice / 10).toInt()

        // 模拟网络请求
        delay(1200)

        // 跨 Repository 写操作
        cartRepository.clear()
        userRepository.addPoints(pointsEarned)

        return CheckoutResult(
            originalPrice = originalPrice,
            finalPrice = finalPrice,
            discountRate = discountRate,
            pointsEarned = pointsEarned
        )
    }
}
