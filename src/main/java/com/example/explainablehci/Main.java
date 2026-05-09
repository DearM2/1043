package com.example.explainablehci;

import com.example.explainablehci.ai.TemplateExternalAiEnhancer;
import com.example.explainablehci.core.InputModality;
import com.example.explainablehci.core.TelemetryFrame;

import java.util.List;

/** Console demo that mirrors the Android real-time feedback cards. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        ExplainableHciAgent agent = new ExplainableHciAgent(new TemplateExternalAiEnhancer());
        List<TelemetryFrame> scenario = List.of(
                new TelemetryFrame(0.88, 0.86, 0.20, 0.04, 0.05, 0.08, 0.02, 5, InputModality.EYE),
                new TelemetryFrame(0.76, 0.72, 0.18, 0.42, 0.12, 0.18, 0.05, 12, InputModality.HEAD),
                new TelemetryFrame(0.48, 0.81, 0.10, 0.18, 0.18, 0.12, 0.74, 16, InputModality.EYE),
                new TelemetryFrame(0.62, 0.40, 0.12, 0.12, 0.20, 0.70, 0.12, 25, InputModality.HEAD),
                new TelemetryFrame(0.40, 0.78, 0.15, 0.12, 0.81, 0.08, 0.12, 30, InputModality.EYE),
                new TelemetryFrame(0.78, 0.76, 0.90, 0.05, 0.05, 0.08, 0.02, 35, InputModality.EYE),
                new TelemetryFrame(0.70, 0.72, 0.20, 0.08, 0.12, 0.10, 0.05, 50, InputModality.EYE)
        );

        for (int i = 0; i < scenario.size(); i++) {
            AgentOutput output = agent.onFrame(scenario.get(i));
            System.out.println("\n# Frame " + (i + 1));
            System.out.println("mode=" + output.decision().mode()
                    + ", action=" + output.decision().action()
                    + ", modality=" + output.decision().activeModality());
            System.out.println(output.explanation().title());
            System.out.println(output.explanation().message());
            System.out.println("建议：" + String.join("；", output.explanation().recommendations()));
            output.externalAiText().ifPresent(System.out::println);
        }
    }
}
