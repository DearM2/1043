package com.example.explainablehci.core;

/**
 * One compact, normalized sensor snapshot. Values are 0..1 unless documented.
 * This keeps the control core independent from MediaPipe, Android, or cameras.
 */
public record TelemetryFrame(
        double eyeStability,
        double headStability,
        double gestureConfidence,
        double falseTouchRate,
        double eyeDrift,
        double headJitter,
        double lightChange,
        long sessionMinutes,
        InputModality preferredModality
) {
    public TelemetryFrame {
        eyeStability = clamp01(eyeStability);
        headStability = clamp01(headStability);
        gestureConfidence = clamp01(gestureConfidence);
        falseTouchRate = clamp01(falseTouchRate);
        eyeDrift = clamp01(eyeDrift);
        headJitter = clamp01(headJitter);
        lightChange = clamp01(lightChange);
        sessionMinutes = Math.max(0, sessionMinutes);
        if (preferredModality == null) {
            preferredModality = InputModality.EYE;
        }
    }

    private static double clamp01(double value) {
        if (Double.isNaN(value)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }
}
