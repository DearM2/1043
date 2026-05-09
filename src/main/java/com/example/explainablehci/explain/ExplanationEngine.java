package com.example.explainablehci.explain;

import com.example.explainablehci.core.ControlDecision;
import com.example.explainablehci.core.ControlMode;
import com.example.explainablehci.core.TelemetryFrame;

import java.util.List;

/** Converts machine-readable state into a self-describing usage guide. */
public final class ExplanationEngine {
    public Explanation explain(TelemetryFrame frame, ControlDecision decision) {
        String reason = decision.reasonCodes().isEmpty() ? "NORMAL_TRACKING" : decision.reasonCodes().get(0);
        return switch (reason) {
            case "FALSE_TOUCH_HIGH" -> new Explanation(
                    "误触率升高，已进入稳定模式",
                    percent(frame.falseTouchRate()) + " 的输入被判定为可能误触；系统已增大死区并降低灵敏度。",
                    List.of("保持当前姿势 2 秒", "如果仍误触，请继续增大死区", "也可以切换到眼控稳定模式"),
                    false
            );
            case "HEAD_JITTER_HIGH" -> new Explanation(
                    "检测到头部抖动",
                    "头部抖动指数为 " + percent(frame.headJitter()) + "；系统已优先使用眼控并延长停留确认时间。",
                    List.of("将设备固定在更稳定的位置", "放慢头部移动速度", "必要时切换为眼控模式"),
                    false
            );
            case "EYE_DRIFT_HIGH" -> new Explanation(
                    "眼动漂移较大，需要重新校准",
                    "眼动漂移指数为 " + percent(frame.eyeDrift()) + "；系统临时切换到头控，避免错误点击。",
                    List.of("请注视校准点并重新校准", "校准前可以继续用头控完成基础操作"),
                    true
            );
            case "LIGHT_CHANGE_EYE_UNSTABLE" -> new Explanation(
                    "光线变化影响眼控稳定性",
                    "检测到明显光线变化，眼动稳定性降至 " + percent(frame.eyeStability()) + "；系统已降低灵敏度。",
                    List.of("调整屏幕角度", "避免强背光", "光线稳定后系统会恢复响应速度"),
                    false
            );
            case "FATIGUE_RISK" -> new Explanation(
                    "建议短暂休息",
                    "本次连续使用已达到 " + frame.sessionMinutes() + " 分钟；系统建议切换低疲劳操作或休息。",
                    List.of("休息 3-5 分钟", "改用头控以降低眼部负担", "降低点击确认频率"),
                    true
            );
            case "GESTURE_CLICK_CONFIDENT" -> new Explanation(
                    "手势点击已确认",
                    "手势置信度达到 " + percent(frame.gestureConfidence()) + "；系统执行一次点击。",
                    List.of("继续保持清晰手势", "如果误触增加，系统会自动提高确认门槛"),
                    false
            );
            default -> new Explanation(
                    decision.mode() == ControlMode.NORMAL ? "追踪稳定" : "系统已调整",
                    "当前控制稳定，系统正在使用 " + decision.activeModality() + " 模式。",
                    List.of("无需操作", "如果感觉太慢，可略微提高灵敏度"),
                    false
            );
        };
    }

    private String percent(double value) {
        return Math.round(value * 100) + "%";
    }
}
