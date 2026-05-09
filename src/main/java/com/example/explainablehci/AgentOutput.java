package com.example.explainablehci;

import com.example.explainablehci.core.ControlDecision;
import com.example.explainablehci.explain.Explanation;

import java.util.Optional;

/** Complete MVP response for one frame: action + explanation + optional AI text. */
public record AgentOutput(
        ControlDecision decision,
        Explanation explanation,
        Optional<String> externalAiText
) {
}
