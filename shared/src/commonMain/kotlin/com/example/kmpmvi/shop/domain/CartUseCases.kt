package com.example.kmpmvi.shop.domain

/**
 * 【UseCase 场景2】聚合 UseCases：有业务规则，且只被 ShopViewModel 使用
 *
 * 购物车操作只写 CartRepository，是"购物车"这一个域的操作。
 * 业务规则（限购、库存）通过参数传入，不依赖 ProductRepository，
 * 保持职责单一：CartUseCases 只管购物车的读写。
 *
 * 对比场景3 CheckoutUseCase：
 *   - CartUseCases  → 只写 CartRepository（单域写）
 *   - CheckoutUseCase → 同时写 CartRepository + UserRepository（跨域写）
 */
data class CartUseCases(
    private val cartRepository: CartRepository
) {
    fun getCart(): List<CartItem> = cartRepository.getCart()

    fun getQuantity(productId: Int): Int = cartRepository.getQuantity(productId)

    /**
     * 加入购物车
     * 业务规则由调用方（ViewModel）提供 product 对象，校验在此完成。
     * 写操作只发生在 CartRepository，没有跨域。
     *
     * @param product  要加入的商品（由 ViewModel 从 ProductRepository 查好传入）
     * @param maxQty   单品限购数量
     */
    fun addToCart(product: Product, maxQty: Int = 3): Result<Unit> {
        val currentQty = cartRepository.getQuantity(product.id)
        if (currentQty >= maxQty)
            return Result.failure(Exception("「${product.name}」单品最多购买 ${maxQty} 件"))
        if (currentQty >= product.stock)
            return Result.failure(Exception("「${product.name}」库存不足"))

        cartRepository.addItem(product)
        return Result.success(Unit)
    }

    fun removeFromCart(productId: Int) = cartRepository.removeItem(productId)
}
