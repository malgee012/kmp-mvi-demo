package com.example.kmpmvi.shop.presentation

import androidx.lifecycle.viewModelScope
import com.example.kmpmvi.mvi.MviViewModel
import com.example.kmpmvi.mvi.NoEffect
import com.example.kmpmvi.shop.domain.CartUseCases
import com.example.kmpmvi.shop.domain.CheckoutUseCase
import com.example.kmpmvi.shop.domain.InMemoryCartRepository
import com.example.kmpmvi.shop.domain.InMemoryProductRepository
import com.example.kmpmvi.shop.domain.InMemoryUserRepository
import com.example.kmpmvi.shop.domain.ProductRepository
import com.example.kmpmvi.shop.domain.UserRepository
import kotlinx.coroutines.launch

/**
 * Shop ViewModel —— UseCase 三种使用场景的完整示例
 *
 * 场景1：纯 CRUD，无业务规则        → 直接调 Repository
 * 场景2：有业务规则，只写一个域      → 聚合的 CartUseCases（只写 CartRepository）
 * 场景3：同时写多个域（跨域写）      → 独立的 CheckoutUseCase（写 Cart + User 两个域）
 */
class ShopViewModel(
    private val productRepository: ProductRepository = InMemoryProductRepository(),
    private val userRepository: UserRepository = InMemoryUserRepository(),
    cartRepository: InMemoryCartRepository = InMemoryCartRepository()
) : MviViewModel<ShopUiState, ShopIntent, NoEffect>(ShopUiState()) {

    // 场景2：CartUseCases 只依赖 CartRepository，职责单一
    private val cartUseCases = CartUseCases(cartRepository)

    // 场景3：CheckoutUseCase 同时写 CartRepository + UserRepository（跨域写）
    private val checkoutUseCase = CheckoutUseCase(cartRepository, userRepository)

    init {
        handleIntent(ShopIntent.LoadProducts)
    }

    override fun handleIntent(intent: ShopIntent) {
        when (intent) {
            ShopIntent.LoadProducts      -> loadProducts()
            is ShopIntent.AddToCart      -> addToCart(intent.productId)
            is ShopIntent.RemoveFromCart -> removeFromCart(intent.productId)
            ShopIntent.Checkout          -> checkout()
            ShopIntent.DismissResult     -> updateState { copy(checkoutResult = null, errorMessage = null) }
        }
    }

    /**
     * 场景1：纯 CRUD，无任何业务规则 → 直接调 Repository
     */
    private fun loadProducts() {
        viewModelScope.launch {
            val products = productRepository.getProducts()
            val user = userRepository.getUser()
            updateState { copy(products = products, user = user) }
        }
    }

    /**
     * 场景2：有业务规则（限购 + 库存），但只写购物车一个域 → CartUseCases
     *
     * ViewModel 负责从 ProductRepository 查出商品对象，
     * CartUseCases 只负责规则校验 + 写 CartRepository，不依赖 ProductRepository。
     */
    private fun addToCart(productId: Int) {
        val product = currentState.products.find { it.id == productId }
            ?: return
        cartUseCases.addToCart(product).fold(
            onSuccess = {
                updateState { copy(cart = cartUseCases.getCart(), errorMessage = null) }
            },
            onFailure = {
                updateState { copy(errorMessage = it.message) }
            }
        )
    }

    /**
     * 场景2：同属购物车功能 → CartUseCases
     */
    private fun removeFromCart(productId: Int) {
        cartUseCases.removeFromCart(productId)
        updateState { copy(cart = cartUseCases.getCart()) }
    }

    /**
     * 场景3：结算同时写 CartRepository（清空）+ UserRepository（加积分）→ CheckoutUseCase
     *
     * 跨域写操作的判断依据：不是"读了几个 Repository"，
     * 而是"写了几个域的状态"。这里两个域都发生了状态变更。
     */
    private fun checkout() {
        handleIntentExclusive("checkout") {
            updateState { copy(isCheckingOut = true, errorMessage = null) }
            try {
                val result = checkoutUseCase()
                updateState {
                    copy(
                        isCheckingOut = false,
                        checkoutResult = result,
                        cart = emptyList(),
                        user = userRepository.getUser()
                    )
                }
            } catch (e: Exception) {
                updateState { copy(isCheckingOut = false, errorMessage = e.message) }
            }
        }
    }
}
