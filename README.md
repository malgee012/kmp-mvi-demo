# KMP MVI Demo

一个使用 Kotlin Multiplatform (KMP) 和 MVI 架构的示例项目。

## 项目架构

本项目采用以下架构：

```
┌─────────────────────────────────────────────────────────┐
│                    UI Layer (Compose)                    │
│  ┌───────────────────────────────────────────────────┐  │
│  │  CounterScreen                                     │  │
│  │  - 观察 UiState (StateFlow)                       │  │
│  │  - 发送 Intent 到 ViewModel                        │  │
│  └───────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────┐
│              Presentation Layer (ViewModel)              │
│  ┌───────────────────────────────────────────────────┐  │
│  │  CounterViewModel (继承 MviViewModel)             │  │
│  │  - 接收 Intent                                     │  │
│  │  - 调用 UseCase                                    │  │
│  │  - 更新 UiState                                    │  │
│  └───────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────┐
│                 Domain Layer (UseCase)                   │
│  ┌───────────────────────────────────────────────────┐  │
│  │  IncrementCounterUseCase                          │  │
│  │  - 纯业务逻辑                                      │  │
│  │  - 不依赖 UI 框架                                 │  │
│  └───────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

## 技术栈

| 组件 | 选择 |
|------|------|
| KMP 版本 | 2.1.0 |
| Kotlin | 2.1.0 |
| Compose Multiplatform | 1.7.1 |
| ViewModel | JetBrains lifecycle |
| 状态管理 | StateFlow |

## 项目结构

```
kmp-mvi-demo/
├── gradle/
│   ├── libs.versions.toml       # 版本管理
│   └── wrapper/
├── shared/                      # 共享模块 (业务逻辑 + UI)
│   └── build.gradle.kts
├── androidApp/                  # Android 应用
│   └── build.gradle.kts
├── iosApp/                      # iOS 应用
├── build.gradle.kts             # 根级构建配置
└── settings.gradle.kts
```

## Shared 模块架构

```
shared/commonMain/
└── com/example/kmpmvi/
    ├── mvi/                     # MVI 基础组件
    │   ├── Intent.kt           # 意图接口
    │   ├── UiState.kt          # UI 状态基类
    │   └── MviViewModel.kt     # MVI ViewModel 基类
    ├── app/                    # 应用入口和导航
    │   └── presentation/
    │       └── AppScreen.kt    # 主菜单屏幕
    ├── counter/                 # 示例 1：计数器（基础）
    │   ├── domain/
    │   │   └── IncrementCounterUseCase.kt
    │   └── presentation/
    │       ├── CounterIntent.kt
    │       ├── CounterUiState.kt
    │       ├── CounterViewModel.kt
    │       └── CounterScreen.kt
    ├── todo/                    # 示例 2：待办事项（列表操作）
    │   ├── domain/
    │   │   ├── TodoRepository.kt
    │   │   └── TodoUseCases.kt
    │   └── presentation/
    │       ├── TodoIntent.kt
    │       ├── TodoUiState.kt
    │       ├── TodoViewModel.kt
    │       └── TodoScreen.kt
    ├── timer/                   # 示例 3：计时器（异步操作）
    │   ├── domain/
    │   │   └── TimerUseCases.kt
    │   └── presentation/
    │       ├── TimerIntent.kt
    │       ├── TimerUiState.kt
    │       ├── TimerViewModel.kt
    │       └── TimerScreen.kt
    ├── form/                    # 示例 4：登录表单（输入验证）
    │   ├── domain/
    │   │   └── LoginUseCase.kt
    │   └── presentation/
    │       ├── LoginIntent.kt
    │       ├── LoginUiState.kt
    │       ├── LoginViewModel.kt
    │       └── LoginScreen.kt
    └── platform/                # 平台特定
        └── Platform.kt          # expect/actual
```

## 运行项目

### Android

```bash
cd kmp-mvi-demo
./gradlew :androidApp:installDebug
```

或在 Android Studio 中打开项目并运行。

### iOS

```bash
cd kmp-mvi-demo
./gradlew :shared:linkReleaseFrameworkIosArm64
```

然后在 Xcode 中打开 `iosApp/iosApp.xcodeproj` 并运行。

## 示例说明

本项目包含 4 个示例，从简单到复杂，帮助你逐步理解 MVI 架构：

### 1. Counter（计数器）- 基础入门

**学习目标**: 理解 MVI 的基本流程

**特点**:
- 最简单的状态管理
- 同步操作
- 无副作用

**MVI 流程**:
```
用户点击 "+" → Increment Intent → ViewModel → UseCase(count+1) → Update State → UI 更新
```

### 2. Todo List（待办事项）- 列表操作

**学习目标**: 掌握列表状态管理和多个 UseCase

**特点**:
- 列表数据管理
- 多个 UseCase（添加、删除、切换状态）
- 加载状态处理
- 错误处理

**UseCase 示例**:
```kotlin
class AddTodoUseCase(private val repository: TodoRepository) {
    operator fun invoke(title: String): TodoItem {
        require(title.trim().isNotEmpty()) { "Title cannot be empty" }
        return repository.addTodo(title)
    }
}
```

### 3. Timer（计时器）- 异步操作

**学习目标**: 理解协程和异步操作

**特点**:
- 使用协程处理定时任务
- 每秒自动发送 Tick Intent
- 生命周期管理（取消协程）
- 资源清理

**关键代码**:
```kotlin
private fun startTimer() {
    timerJob = viewModelScope.launch {
        while (isActive) {
            delay(1000)  // 等待 1 秒
            tick()       // 发送 Tick Intent
        }
    }
}
```

### 4. Login Form（登录表单）- 输入验证

**学习目标**: 掌握表单验证和提交

**特点**:
- 实时输入验证
- 异步表单提交
- 加载状态
- 错误提示

**验证逻辑**:
```kotlin
fun validateEmail(email: String): ValidationResult {
    return when {
        email.isBlank() -> ValidationResult(empty = true)
        !isValidEmailFormat(email) -> ValidationResult(error = "邮箱格式不正确")
        else -> ValidationResult(valid = true)
    }
}
```

## MVI 基础组件

### Intent

代表用户的意图或动作：

```kotlin
sealed class CounterIntent : Intent {
    data object Increment : CounterIntent()
    data object Reset : CounterIntent()
}
```

### UiState

代表 UI 的状态：

```kotlin
data class CounterUiState(
    val count: Int = 0
) : UiState
```

### MviViewModel

ViewModel 基类，管理状态和 Intent 处理：

```kotlin
abstract class MviViewModel<S : UiState, I : Intent>(initialState: S) :
    androidx.lifecycle.ViewModel() {

    val uiState: StateFlow<S>

    abstract fun handleIntent(intent: I)

    protected fun updateState(reducer: S.() -> S)
}
```
