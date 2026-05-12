package com.example.kmpmvi.shop.presentation

import com.example.kmpmvi.mvi.UiState
import com.example.kmpmvi.shop.domain.CartItem
import com.example.kmpmvi.shop.domain.CheckoutResult
import com.example.kmpmvi.shop.domain.Product
import com.example.kmpmvi.shop.domain.User

data class ShopUiState(
    val products: List<Product> = emptyList(),
    val cart: List<CartItem> = emptyList(),
    val user: User? = null,
    val isCheckingOut: Boolean = false,
    val checkoutResult: CheckoutResult? = null,
    val errorMessage: String? = null
) : UiState {
    val totalPrice: Double get() = cart.sumOf { it.product.price * it.quantity }
    val cartCount: Int get() = cart.sumOf { it.quantity }
    val canCheckout: Boolean get() = cart.isNotEmpty() && !isCheckingOut
}
