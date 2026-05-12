package com.example.kmpmvi.shop.domain

/** 商品 */
data class Product(
    val id: Int,
    val name: String,
    val price: Double,
    val stock: Int
)

/** 购物车条目 */
data class CartItem(
    val product: Product,
    val quantity: Int
)

/** 用户信息 */
data class User(
    val name: String,
    val points: Int,
    val isMember: Boolean
)

/** 结算结果 */
data class CheckoutResult(
    val originalPrice: Double,
    val finalPrice: Double,
    val discountRate: Double,
    val pointsEarned: Int
)
