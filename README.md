# 可解释轻智能体 MVP（Explainable HCI Agent）

这是一个“轻量稳定内核 + 可解释主动反馈 + 外部模型增强层”的最小可运行工程。它不是让实时控制路径依赖大模型，而是把控制、解释、表达三件事分开：

- **核心控制层**：确定性状态机、克制参数自适应、低延迟控制决策。
- **状态解释层**：把内部状态翻译成用户能理解的动态使用说明。
- **外部 AI 增强层**：可选，只负责更自然的表达，不参与实时控制。

## 架构

```text
Camera / MediaPipe
       ↓
TelemetryFrame（眼/头/手势/误触/漂移/光照/疲劳）
       ↓
StableControlCore（小脑子：状态机 + 参数自适应）
       ↓
ControlDecision（小手：点击 / 滑动 / 校准 / 休息）
       ↓
ExplanationEngine（实时动态使用说明）
       ↓
ExternalAiEnhancer（可选自然语言增强，不阻塞控制）
```

## 当前已实现

- 误触升高：进入稳定模式，增大死区、降低灵敏度。
- 头部抖动：进入稳定模式，优先眼控并延长停留确认。
- 眼动漂移：要求重新校准，并临时切到头控。
- 光线变化：降低灵敏度并提示调整环境。
- 疲劳风险：建议休息或切换低疲劳控制。
- 高置信手势：执行点击。
- 外部 AI：提供可替换接口，默认模板实现用于离线 MVP。

## 运行

```bash
gradle run
```

## 验证

```bash
gradle check
```

## Android 接入

详见 [`docs/android-integration.md`](docs/android-integration.md)。Android 侧只需将 MediaPipe 结果归一化为 `TelemetryFrame`，将 `ControlDecision` 交给执行器，将 `Explanation` 渲染到悬浮说明 UI。
