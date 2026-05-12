package com.example.kmpmvi.shop.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kmpmvi.shop.domain.Product

//这段逻辑放在哪里？
//│
//├─ 纯 CRUD，没有业务规则
//│   └─ → 直接调 Repository，不需要 UseCase
//│
//├─ 有业务规则，但只被一个 ViewModel 用
//│   └─ → 聚合进 XxxUseCases 数据类（本项目改后的方式）
//│
//├─ 有业务规则，被多个 ViewModel / 模块复用
//│   └─ → 单独 UseCase 类（如 PlaceOrderUseCase 被购物车和立即购买共用）
//│
//└─ 需要跨多个 Repository 协调
//└─ → 单独 UseCase 类（这是 UseCase 最核心的价值所在） 这一块还是不太明白, 那你在给我加一个示例demo, 帮我搞明白usecase 怎么用


//          真正的区别：写操作涉及几个域
//
//          ┌──────────────────────┬──────────────────────────┬─────────────────┐
//          │                      │       CartUseCases       │ CheckoutUseCase │
//          ├──────────────────────┼──────────────────────────┼─────────────────┤
//          │ 读 ProductRepository │ 是（查库存做校验）       │ 否              │
//          ├──────────────────────┼──────────────────────────┼─────────────────┤
//          │ 读 CartRepository    │ 是                       │ 是              │
//          ├──────────────────────┼──────────────────────────┼─────────────────┤
//          │ 写 CartRepository    │ 是（addItem/removeItem） │ 是（clear）     │
//          ├──────────────────────┼──────────────────────────┼─────────────────┤
//          │ 写 UserRepository    │ 否                       │ 是（addPoints） │
//          └──────────────────────┴──────────────────────────┴─────────────────┘
//
//          - CartUseCases：只写购物车，读商品信息只是为了做校验（只读引用），本质上还是"购物车"这一个域的操作
//          - CheckoutUseCase：同时写购物车 + 写用户积分，横跨两个域都发生了状态变更，这才是真正的"跨域协调"
//
//          ---
//          更准确的判断标准
//
//          这个操作写了几个域？
//          │
//          ├─ 只写一个域（其他 Repository 只是读来做校验/查询）
//          │   └─ → 属于那个域，放进聚合的 XxxUseCases
//          │
//          └─ 同时写多个域（多个 Repository 都发生状态变更）
//          └─ → 没有单一归属，抽成独立 UseCase 类
//
//          ---
//          把 CartUseCases 的例子改得更清晰
//
//          让 CartUseCases 只依赖 CartRepository，把库存校验交给调用方传进来，避免引入 ProductRepository 造成混淆：



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    onBack: () -> Unit = {},
    viewModel: ShopViewModel = remember { ShopViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shop Demo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── 说明 ──────────────────────────────────────────────
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "UseCase 三种场景演示",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "场景1: 直接调Repository  场景2: CartUseCases  场景3: CheckoutUseCase",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Spacer(Modifier.height(4.dp))
            }

            // ── 用户信息（场景1：直接调Repository读取） ───────────
            uiState.user?.let { user ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "场景1: userRepository.getUser() 直接调用",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                            }
                            Text(
                                text = "${user.points} 积分",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ── 商品列表（场景2：加入购物车通过 CartUseCases） ────
            item {
                Text(
                    text = "商品列表",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "场景2: AddToCart → cartUseCases.addToCart()（含限购/库存规则）",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            items(uiState.products) { product ->
                val qty = uiState.cart.find { it.product.id == product.id }?.quantity ?: 0
                ProductCard(
                    product = product,
                    cartQuantity = qty,
                    onAdd = { viewModel.handleIntent(ShopIntent.AddToCart(product.id)) },
                    onRemove = { viewModel.handleIntent(ShopIntent.RemoveFromCart(product.id)) }
                )
            }

            // ── 错误提示 ───────────────────────────────────────────
            uiState.errorMessage?.let { msg ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = msg,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { viewModel.handleIntent(ShopIntent.DismissResult) }
                            ) { Text("关闭") }
                        }
                    }
                }
            }

            // ── 购物车结算（场景3：Checkout 通过 CheckoutUseCase） ─
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "购物车 (${uiState.cartCount} 件)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "场景3: Checkout → checkoutUseCase()（跨 Cart + User Repository）",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "合计: ¥${uiState.totalPrice.toPrice()}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(
                                onClick = { viewModel.handleIntent(ShopIntent.Checkout) },
                                enabled = uiState.canCheckout
                            ) {
                                if (uiState.isCheckingOut) {
                                    CircularProgressIndicator(
                                        modifier = Modifier
                                            .height(16.dp)
                                            .width(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("结算中...")
                                } else {
                                    Text(if (uiState.cart.isEmpty()) "购物车为空" else "立即结算")
                                }
                            }
                        }
                    }
                }
            }

            // ── 结算结果 ───────────────────────────────────────────
            uiState.checkoutResult?.let { result ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "结算成功",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("原价：¥${result.originalPrice.toPrice()}")
                            if (result.discountRate < 1.0) {
                                Text(
                                    text = "会员折扣：${(result.discountRate * 10).toInt()} 折",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "实付：¥${result.finalPrice.toPrice()}",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "本次获得 ${result.pointsEarned} 积分",
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { viewModel.handleIntent(ShopIntent.DismissResult) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("继续购物") }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    cartQuantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "¥${product.price}  库存 ${product.stock} 件  限购 3 件",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (cartQuantity > 0) {
                    TextButton(onClick = onRemove) { Text("-") }
                    Text(
                        text = "$cartQuantity",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                Button(onClick = onAdd) { Text("+") }
            }
        }
    }
}

/** Double 保留两位小数，KMP commonMain 兼容写法 */
private fun Double.toPrice(): String {
    val intPart = toLong()
    val decPart = ((this - intPart) * 100).toLong()
    return "$intPart.${decPart.toString().padStart(2, '0')}"
}

