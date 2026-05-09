package com.example.explainablehci.core;

import java.util.ArrayList;
import java.util.List;

/**
 * The lightweight stable kernel: deterministic state machine, conservative
 * adaptation, and no calls to external AI in the control path.
 */
public final class StableControlCore {
    private AdaptiveParameters parameters = AdaptiveParameters.defaults();
    private ControlMode mode = ControlMode.NORMAL;

    public ControlDecision decide(TelemetryFrame frame) {
        List<String> reasons = new ArrayList<>();
        ControlMode nextMode = ControlMode.NORMAL;
        ActionType action = ActionType.NONE;
        InputModality active = frame.preferredModality();
        AdaptiveParameters nextParameters = parameters;

        if (frame.sessionMinutes() >= 45) {
            nextMode = ControlMode.REST_RECOMMENDED;
            action = ActionType.REST;
            reasons.add("FATIGUE_RISK");
        } else if (frame.eyeDrift() >= 0.72) {
            nextMode = ControlMode.RECALIBRATION_REQUIRED;
            action = ActionType.RECALIBRATE;
            active = InputModality.HEAD;
            nextParameters = parameters.stabilize();
            reasons.add("EYE_DRIFT_HIGH");
        } else if (frame.falseTouchRate() >= 0.35) {
            nextMode = ControlMode.STABLE;
            nextParameters = parameters.increaseDeadZone();
            reasons.add("FALSE_TOUCH_HIGH");
        } else if (frame.headJitter() >= 0.62) {
            nextMode = ControlMode.STABLE;
            active = InputModality.EYE;
            nextParameters = parameters.stabilize();
            reasons.add("HEAD_JITTER_HIGH");
        } else if (frame.lightChange() >= 0.60 && frame.eyeStability() < 0.55) {
            nextMode = ControlMode.STABLE;
            active = InputModality.HEAD;
            nextParameters = parameters.stabilize();
            reasons.add("LIGHT_CHANGE_EYE_UNSTABLE");
        } else if (frame.gestureConfidence() >= 0.82) {
            action = ActionType.CLICK;
            active = InputModality.GESTURE;
            reasons.add("GESTURE_CLICK_CONFIDENT");
        } else {
            nextParameters = parameters.restoreResponsiveness();
            reasons.add("NORMAL_TRACKING");
        }

        parameters = nextParameters;
        mode = nextMode;
        return new ControlDecision(mode, action, active, parameters, reasons);
    }
}
