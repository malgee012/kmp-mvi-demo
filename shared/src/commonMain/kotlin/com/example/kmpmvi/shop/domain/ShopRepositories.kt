package com.example.kmpmvi.shop.domain

// ─── Repository 接口 ───────────────────────────────────────────────────────────

interface ProductRepository {
    fun getProducts(): List<Product>
}

interface CartRepository {
    fun getCart(): List<CartItem>
    fun getQuantity(productId: Int): Int
    fun addItem(product: Product)
    fun removeItem(productId: Int)
    fun clear()
}

interface UserRepository {
    fun getUser(): User
    fun addPoints(points: Int)
}

// ─── 内存实现 ──────────────────────────────────────────────────────────────────

class InMemoryProductRepository : ProductRepository {
    private val products = listOf(
        Product(id = 1, name = "无线耳机", price = 299.0, stock = 10),
        Product(id = 2, name = "充电宝",   price = 99.0,  stock = 5),
        Product(id = 3, name = "手机支架", price = 39.0,  stock = 3)
    )
    override fun getProducts() = products
}

class InMemoryCartRepository : CartRepository {
    private val items = mutableMapOf<Int, CartItem>()

    override fun getCart() = items.values.toList()

    override fun getQuantity(productId: Int) = items[productId]?.quantity ?: 0

    override fun addItem(product: Product) {
        val current = items[product.id]
        items[product.id] = if (current == null) {
            CartItem(product, 1)
        } else {
            current.copy(quantity = current.quantity + 1)
        }
    }

    override fun removeItem(productId: Int) {
        val current = items[productId] ?: return
        if (current.quantity <= 1) items.remove(productId)
        else items[productId] = current.copy(quantity = current.quantity - 1)
    }

    override fun clear() = items.clear()
}

class InMemoryUserRepository : UserRepository {
    private var user = User(name = "张三（会员）", points = 100, isMember = true)
    override fun getUser() = user
    override fun addPoints(points: Int) {
        user = user.copy(points = user.points + points)
    }
}
