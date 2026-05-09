package com.example.explainablehci.ai;

import com.example.explainablehci.core.ControlDecision;
import com.example.explainablehci.core.TelemetryFrame;
import com.example.explainablehci.explain.Explanation;

/** Deterministic placeholder for a remote LLM summary in offline MVP builds. */
public final class TemplateExternalAiEnhancer implements ExternalAiEnhancer {
    @Override
    public String enhance(TelemetryFrame frame, ControlDecision decision, Explanation explanation) {
        return "自然语言建议：" + explanation.title() + "。先按当前提示操作；控制核心不会等待外部 AI，因此实时点击不受影响。";
    }
}
