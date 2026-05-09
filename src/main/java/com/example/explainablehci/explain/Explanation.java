package com.example.explainablehci.explain;

import java.util.List;

/** User-facing dynamic instruction card. */
public record Explanation(
        String title,
        String message,
        List<String> recommendations,
        boolean needsUserAction
) {
    public Explanation {
        recommendations = List.copyOf(recommendations);
    }
}
