package com.example.kmpmvi.app.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kmpmvi.platform.PlatformBackHandler

/**
 * 主菜单示例选项
 */
enum class DemoExample(val title: String, val description: String) {
    COUNTER(
        title = "Counter",
        description = "基础计数器 - 理解 MVI 基本流程"
    ),
    TODO(
        title = "Todo List",
        description = "待办事项 - 列表操作和状态管理"
    ),
    TIMER(
        title = "Timer",
        description = "计时器 - 异步操作和协程使用"
    ),
    LOGIN(
        title = "Login Form",
        description = "登录表单 - 输入验证和表单提交"
    ),
    FETCH(
        title = "Async Fetch",
        description = "异步加载 - handleIntentAsync 使用"
    ),
    SHOP(
        title = "Shop Demo",
        description = "UseCase 三种场景 - 直接调/聚合/跨Repository"
    )
}

/**
 * 应用主屏幕
 */
@Composable
fun AppScreen() {
    var currentExample by remember { mutableStateOf<DemoExample?>(null) }

    if (currentExample == null) {
        // 显示主菜单
        MenuScreen(
            onExampleSelected = { example ->
                currentExample = example
            }
        )
    } else {
        // 系统返回键拦截：在示例页面按返回键回到主菜单
        PlatformBackHandler { currentExample = null }

        // 显示选中的示例
        ExampleScreen(
            example = currentExample!!,
            onBack = { currentExample = null }
        )
    }
}

/**
 * 主菜单屏幕
 */
@Composable
private fun MenuScreen(
    onExampleSelected: (DemoExample) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

             // 标题
             Text(
                 text = "KMP MVI Demo",
                 style = MaterialTheme.typography.headlineLarge,
                 fontWeight = FontWeight.Bold
             )

             Spacer(modifier = Modifier.height(8.dp))

             Text(
                 text = "选择一个示例开始学习",
                 style = MaterialTheme.typography.bodyLarge,
                 color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
             )

            Spacer(modifier = Modifier.height(32.dp))

            // 示例卡片列表
            ExampleCard(
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                title = DemoExample.COUNTER.title,
                description = DemoExample.COUNTER.description,
                onClick = { onExampleSelected(DemoExample.COUNTER) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExampleCard(
                icon = { Icon(Icons.Default.Check, contentDescription = null) },
                title = DemoExample.TODO.title,
                description = DemoExample.TODO.description,
                onClick = { onExampleSelected(DemoExample.TODO) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExampleCard(
                icon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                title = DemoExample.TIMER.title,
                description = DemoExample.TIMER.description,
                onClick = { onExampleSelected(DemoExample.TIMER) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExampleCard(
                icon = { Icon(Icons.Default.Check, contentDescription = null) },
                title = DemoExample.LOGIN.title,
                description = DemoExample.LOGIN.description,
                onClick = { onExampleSelected(DemoExample.LOGIN) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExampleCard(
                icon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                title = DemoExample.FETCH.title,
                description = DemoExample.FETCH.description,
                onClick = { onExampleSelected(DemoExample.FETCH) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExampleCard(
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                title = DemoExample.SHOP.title,
                description = DemoExample.SHOP.description,
                onClick = { onExampleSelected(DemoExample.SHOP) }
            )
        }
    }
}

/**
 * 示例卡片
 */
@Composable
private fun ExampleCard(
    icon: @Composable () -> Unit,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    imageVector = when (title) {
                        DemoExample.COUNTER.title -> Icons.Default.Add
                        DemoExample.TODO.title -> Icons.Default.Check
                        DemoExample.TIMER.title -> Icons.Default.Refresh
                        DemoExample.LOGIN.title -> Icons.Default.Check
                        DemoExample.FETCH.title -> Icons.Default.Refresh
                        else -> Icons.Default.Add
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.size(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

/**
 * 示例屏幕 - 显示具体的示例内容
 */
@Composable
private fun ExampleScreen(
    example: DemoExample,
    onBack: () -> Unit
) {
    when (example) {
        DemoExample.COUNTER -> com.example.kmpmvi.counter.presentation.CounterScreen(onBack = onBack)
        DemoExample.TODO -> com.example.kmpmvi.todo.presentation.TodoScreen(onBack = onBack)
        DemoExample.TIMER -> com.example.kmpmvi.timer.presentation.TimerScreen(onBack = onBack)
        DemoExample.LOGIN -> com.example.kmpmvi.form.presentation.LoginScreen(onBack = onBack)
        DemoExample.FETCH -> com.example.kmpmvi.fetch.presentation.FetchScreen(onBack = onBack)
        DemoExample.SHOP -> com.example.kmpmvi.shop.presentation.ShopScreen(onBack = onBack)
    }
}
