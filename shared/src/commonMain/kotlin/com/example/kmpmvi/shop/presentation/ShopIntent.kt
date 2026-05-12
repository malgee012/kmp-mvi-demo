package com.example.kmpmvi.shop.presentation

import com.example.kmpmvi.mvi.Intent

sealed class ShopIntent : Intent {
    data object LoadProducts : ShopIntent()
    data class AddToCart(val productId: Int) : ShopIntent()
    data class RemoveFromCart(val productId: Int) : ShopIntent()
    data object Checkout : ShopIntent()
    data object DismissResult : ShopIntent()
}
