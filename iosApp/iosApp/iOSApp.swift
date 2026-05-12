import SwiftUI
import shared

@main
struct iOSApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

struct ContentView: View {
    let viewModel = CounterViewModel()

    var body: some View {
        CounterScreen(viewModel: viewModel)
    }
}

struct CounterScreen: UIViewControllerRepresentable {
    let viewModel: CounterViewModel

    func makeUIViewController(context: Context) -> UIViewController {
        // 对于完整的 Compose iOS 支持，需要使用 Compose iOS 插件
        // 这里创建一个简单的 placeholder 视图控制器
        let viewController = UIViewController()
        viewController.view.backgroundColor = UIColor.systemBackground

        // 添加标题
        let label = UILabel()
        label.text = "KMP MVI Demo\niOS Platform"
        label.textAlignment = .center
        label.numberOfLines = 0
        label.font = UIFont.systemFont(ofSize: 24, weight: .bold)
        label.translatesAutoresizingMaskIntoConstraints = false

        // 添加计数显示
        let countLabel = UILabel()
        countLabel.text = "Count: 0"
        countLabel.textAlignment = .center
        countLabel.font = UIFont.systemFont(ofSize: 48, weight: .bold)
        countLabel.translatesAutoresizingMaskIntoConstraints = false
        countLabel.tag = 100

        // 添加增加按钮
        let incrementButton = UIButton(type: .system)
        incrementButton.setTitle("+ Increment", for: .normal)
        incrementButton.titleLabel?.font = UIFont.systemFont(ofSize: 20, weight: .medium)
        incrementButton.addTarget(context.coordinator, action: #selector(Coordinator.increment), for: .touchUpInside)
        incrementButton.translatesAutoresizingMaskIntoConstraints = false

        // 添加重置按钮
        let resetButton = UIButton(type: .system)
        resetButton.setTitle("Reset", for: .normal)
        resetButton.titleLabel?.font = UIFont.systemFont(ofSize: 18)
        resetButton.addTarget(context.coordinator, action: #selector(Coordinator.reset), for: .touchUpInside)
        resetButton.translatesAutoresizingMaskIntoConstraints = false

        viewController.view.addSubview(label)
        viewController.view.addSubview(countLabel)
        viewController.view.addSubview(incrementButton)
        viewController.view.addSubview(resetButton)

        // 布局约束
        NSLayoutConstraint.activate([
            label.centerXAnchor.constraint(equalTo: viewController.view.centerXAnchor),
            label.topAnchor.constraint(equalTo: viewController.view.safeAreaLayoutGuide.topAnchor, constant: 60),

            countLabel.centerXAnchor.constraint(equalTo: viewController.view.centerXAnchor),
            countLabel.centerYAnchor.constraint(equalTo: viewController.view.centerYAnchor, constant: -40),

            incrementButton.centerXAnchor.constraint(equalTo: viewController.view.centerXAnchor),
            incrementButton.topAnchor.constraint(equalTo: countLabel.bottomAnchor, constant: 40),

            resetButton.centerXAnchor.constraint(equalTo: viewController.view.centerXAnchor),
            resetButton.topAnchor.constraint(equalTo: incrementButton.bottomAnchor, constant: 20)
        ])

        // 保存视图控制器引用
        context.coordinator.viewController = viewController
        context.coordinator.viewModel = viewModel
        context.coordinator.countLabel = countLabel

        return viewController
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {
        // 更新视图
    }

    func makeCoordinator() -> Coordinator {
        Coordinator()
    }

    class Coordinator: NSObject {
        weak var viewController: UIViewController?
        var viewModel: CounterViewModel?
        weak var countLabel: UILabel?

        @objc func increment() {
            viewModel?.handleIntent(intent: CounterIntentIncrement())
            updateCount()
        }

        @objc func reset() {
            viewModel?.handleIntent(intent: CounterIntentReset())
            updateCount()
        }

        private func updateCount() {
            // 获取当前状态并更新 UI
            if let countLabel = countLabel {
                countLabel.text = "Count: \(viewModel?.uiStateValue?.count ?? 0)"
            }
        }
    }
}
