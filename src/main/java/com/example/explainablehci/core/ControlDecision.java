package com.example.explainablehci.core;

import java.util.List;

/** Output of the deterministic core plus machine-readable reasons for explanation. */
public record ControlDecision(
        ControlMode mode,
        ActionType action,
        InputModality activeModality,
        AdaptiveParameters parameters,
        List<String> reasonCodes
) {
    public ControlDecision {
        reasonCodes = List.copyOf(reasonCodes);
    }
}
