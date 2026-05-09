package com.example.explainablehci;

import com.example.explainablehci.core.ActionType;
import com.example.explainablehci.core.ControlMode;
import com.example.explainablehci.core.InputModality;
import com.example.explainablehci.core.TelemetryFrame;

public final class AgentRegressionTest {
    private AgentRegressionTest() {
    }

    public static void main(String[] args) {
        detectsFalseTouchAndExplainsDeadZone();
        eyeDriftRequestsRecalibrationWithoutAi();
        confidentGestureClicks();
        fatigueRecommendsRest();
        System.out.println("AgentRegressionTest passed");
    }

    private static void detectsFalseTouchAndExplainsDeadZone() {
        ExplainableHciAgent agent = new ExplainableHciAgent(null);
        AgentOutput output = agent.onFrame(new TelemetryFrame(0.8, 0.8, 0.1, 0.5, 0.1, 0.1, 0.1, 10, InputModality.EYE));
        assertEquals(ControlMode.STABLE, output.decision().mode(), "false touch mode");
        assertContains(output.explanation().message(), "增大死区", "false touch explanation");
        assertTrue(output.externalAiText().isEmpty(), "AI layer must be optional");
    }

    private static void eyeDriftRequestsRecalibrationWithoutAi() {
        ExplainableHciAgent agent = new ExplainableHciAgent(null);
        AgentOutput output = agent.onFrame(new TelemetryFrame(0.3, 0.9, 0.1, 0.1, 0.9, 0.1, 0.1, 10, InputModality.EYE));
        assertEquals(ControlMode.RECALIBRATION_REQUIRED, output.decision().mode(), "eye drift mode");
        assertEquals(ActionType.RECALIBRATE, output.decision().action(), "eye drift action");
        assertTrue(output.explanation().needsUserAction(), "recalibration should ask user action");
    }

    private static void confidentGestureClicks() {
        ExplainableHciAgent agent = new ExplainableHciAgent(null);
        AgentOutput output = agent.onFrame(new TelemetryFrame(0.9, 0.9, 0.9, 0.0, 0.0, 0.0, 0.0, 10, InputModality.EYE));
        assertEquals(ActionType.CLICK, output.decision().action(), "gesture action");
        assertEquals(InputModality.GESTURE, output.decision().activeModality(), "gesture modality");
    }

    private static void fatigueRecommendsRest() {
        ExplainableHciAgent agent = new ExplainableHciAgent(null);
        AgentOutput output = agent.onFrame(new TelemetryFrame(0.9, 0.9, 0.1, 0.0, 0.0, 0.0, 0.0, 60, InputModality.EYE));
        assertEquals(ControlMode.REST_RECOMMENDED, output.decision().mode(), "fatigue mode");
        assertEquals(ActionType.REST, output.decision().action(), "fatigue action");
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + ": expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertContains(String text, String needle, String label) {
        if (!text.contains(needle)) {
            throw new AssertionError(label + ": expected to contain " + needle + " in " + text);
        }
    }

    private static void assertTrue(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError(label);
        }
    }
}
