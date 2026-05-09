package com.example.explainablehci.core;

/** Conservative adaptive parameters controlled only by deterministic rules. */
public record AdaptiveParameters(
        double deadZone,
        double sensitivity,
        int dwellMillis
) {
    public static AdaptiveParameters defaults() {
        return new AdaptiveParameters(0.18, 0.72, 420);
    }

    public AdaptiveParameters {
        deadZone = clamp(deadZone, 0.08, 0.45);
        sensitivity = clamp(sensitivity, 0.30, 1.00);
        dwellMillis = Math.max(250, Math.min(900, dwellMillis));
    }

    public AdaptiveParameters increaseDeadZone() {
        return new AdaptiveParameters(deadZone + 0.04, sensitivity - 0.03, dwellMillis + 40);
    }

    public AdaptiveParameters stabilize() {
        return new AdaptiveParameters(deadZone + 0.03, sensitivity - 0.08, dwellMillis + 80);
    }

    public AdaptiveParameters restoreResponsiveness() {
        return new AdaptiveParameters(deadZone - 0.02, sensitivity + 0.04, dwellMillis - 30);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
