package com.example.explainablehci.ai;

import com.example.explainablehci.core.ControlDecision;
import com.example.explainablehci.core.TelemetryFrame;
import com.example.explainablehci.explain.Explanation;

/** Optional non-real-time layer. It must never decide or block control actions. */
public interface ExternalAiEnhancer {
    String enhance(TelemetryFrame frame, ControlDecision decision, Explanation explanation);
}
