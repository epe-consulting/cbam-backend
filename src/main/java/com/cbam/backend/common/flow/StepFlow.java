package com.cbam.backend.common.flow;

import java.util.List;
import java.util.Set;

public enum StepFlow {

    PRODUCT_INFO(
            "PRODUCT_INFO",
            List.of(
                    "PRODUCT_INFO",
                    "ALU_PRODUCT_TYPE",
                    "ALU_DATA",
                    "FUEL_INPUT"
            )
    ),

    PRODUCT_NON_INFO(
            "PRODUCT_NON_INFO",
            List.of(
                    "ALU_PRODUCT_TYPE",
                    "ALU_DATA",
                    "FUEL_INPUT",
                    "FUEL_INPUT"
            )
    );


    private final String flowCode;
    private final List<String> steps;
    private final Set<String> stepSet;

    StepFlow(String flowCode, List<String> steps) {
        this.flowCode = flowCode;
        this.steps = List.copyOf(steps);
        this.stepSet = Set.copyOf(this.steps);
    }

    public String flowCode() {
        return flowCode;
    }

    /** Ordered steps for the flow */
    public List<String> steps() {
        return steps;
    }

    /** Fast membership check */
    public boolean containsStep(String stepCode) {
        if (stepCode == null) return false;
        return stepSet.contains(stepCode.trim().toUpperCase());
    }

    /** Optional: get next step in this flow (linear) */
    public String nextAfter(String stepCode) {
        if (stepCode == null || stepCode.isBlank()) {
            throw new IllegalArgumentException("stepCode is required");
        }
        String normalized = stepCode.trim().toUpperCase();
        int idx = steps.indexOf(normalized);
        if (idx < 0) {
            throw new IllegalArgumentException("Step not in flow " + flowCode + ": " + stepCode);
        }
        if (idx + 1 >= steps.size()) {
            return null; // end of flow
        }
        return steps.get(idx + 1);
    }
}