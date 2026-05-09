# Android 实时接入说明

这个仓库当前提供的是可运行的轻量稳定内核与解释层。Android App 接入时只需要把 Camera / MediaPipe 的输出归一化为 `TelemetryFrame`，再把 `AgentOutput` 渲染为悬浮提示卡。

## 推荐线程模型

1. Camera / MediaPipe 线程：只做眼、头、手势关键点识别。
2. 控制线程：调用 `ExplainableHciAgent.onFrame(frame)`，读取 `ControlDecision` 并执行点击、滑动、长按。
3. UI 线程：把 `Explanation` 显示为实时说明卡。
4. 外部 AI 线程：只读取 `AgentOutput` 做更自然的表达，不允许阻塞控制线程。

## Android 伪代码

```kotlin
val agent = ExplainableHciAgent(optionalAiEnhancer)

fun onMediaPipeResult(result: TrackingResult) {
    val frame = TelemetryFrame(
        eyeStability = result.eyeStability,
        headStability = result.headStability,
        gestureConfidence = result.gestureConfidence,
        falseTouchRate = recentFalseTouchRate.value,
        eyeDrift = calibrationMonitor.drift,
        headJitter = result.headJitter,
        lightChange = lightMonitor.delta,
        sessionMinutes = sessionTimer.minutes,
        preferredModality = InputModality.EYE,
    )

    val output = agent.onFrame(frame)
    executor.apply(output.decision())
    overlay.render(output.explanation())
}
```

## UI 卡片建议

- 标题：`Explanation.title`
- 说明：`Explanation.message`
- 推荐操作：`Explanation.recommendations`
- 如果 `needsUserAction=true`，显示更醒目的校准或休息按钮。
