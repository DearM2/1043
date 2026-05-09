package com.example.explainablehci;

import com.example.explainablehci.ai.ExternalAiEnhancer;
import com.example.explainablehci.core.ControlDecision;
import com.example.explainablehci.core.StableControlCore;
import com.example.explainablehci.core.TelemetryFrame;
import com.example.explainablehci.explain.Explanation;
import com.example.explainablehci.explain.ExplanationEngine;

import java.util.Optional;

/** Facade that wires the stable core, self-description layer, and optional AI enhancer. */
public final class ExplainableHciAgent {
    private final StableControlCore core;
    private final ExplanationEngine explanationEngine;
    private final ExternalAiEnhancer externalAiEnhancer;

    public ExplainableHciAgent(ExternalAiEnhancer externalAiEnhancer) {
        this.core = new StableControlCore();
        this.explanationEngine = new ExplanationEngine();
        this.externalAiEnhancer = externalAiEnhancer;
    }

    public AgentOutput onFrame(TelemetryFrame frame) {
        ControlDecision decision = core.decide(frame);
        Explanation explanation = explanationEngine.explain(frame, decision);
        Optional<String> enhanced = externalAiEnhancer == null
                ? Optional.empty()
                : Optional.of(externalAiEnhancer.enhance(frame, decision, explanation));
        return new AgentOutput(decision, explanation, enhanced);
    }
}
