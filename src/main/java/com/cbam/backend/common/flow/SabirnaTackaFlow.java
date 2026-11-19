package com.cbam.backend.common.flow;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Defines routing flows at SABIRNA_TACKA (collection / convergence point).
 *
 * Each enum value represents a specific path through the wizard. When the user
 * reaches SABIRNA_TACKA, the backend evaluates each flow's {@link #conditions()}
 * against saved calculation answers (question_code → expected value).
 * The first flow whose conditions ALL match determines the destination step.
 *
 * <p>Condition values:
 * <ul>
 *   <li>{@code "!"} ({@link #NONE}) — no answer exists (user has NOT been through that step yet)</li>
 *   <li>{@code "*"} ({@link #ANY})  — any answer exists (user HAS been through that step)</li>
 *   <li>Any other string — the saved answer must match this exact option code</li>
 * </ul>
 *
 * <p>Evaluation order matters: more specific (multi-condition) checks must come first.
 * If no flow matches, the fallback is default_next_step → COMPLETE.
 */
public enum SabirnaTackaFlow {

    // ── Products flow: after remaining-fuel step go to additional questions ──

    /**
     * Products path after remaining fuel entry (and, since post-025, the flue gas step).
     *   ALU_DECLARATION_PRODUCT       = ALU_PRODUCTS
     *   ALU_PRODUCTS_REMAINING_FUEL_ENTRY = * (has answer)
     *   ALU_SCRAP_TONNES              = ! (additional section not completed yet)
     * → ALU_UNWROUGHT_ADDITIONAL
     */
    ALU_PRODUCTS_AFTER_REMAINING_FUEL(
            "ALU_PRODUCTS_AFTER_REMAINING_FUEL",
            "ALU_UNWROUGHT_ADDITIONAL",
            List.of("ALU_DECLARATION", "ALU_PRODUCTS_REMAINING_FUEL_INPUT", "ALU_FLUE_GAS_TREATMENT", "SABIRNA_TACKA"),
            Map.of(
                    "ALU_DECLARATION_PRODUCT", "ALU_PRODUCTS",
                    "ALU_PRODUCTS_REMAINING_FUEL_ENTRY", "*",
                    "ALU_SCRAP_TONNES", "!"
            )
    ),

    // ── Products flow: vlastita proizvodnja → NE → OBA (BOTH) ──────────────

    /**
     * BOTH – second pass (after secondary is done, before precursors).
     *   ALU_OWN_EMBEDDED_EMISSIONS       = NO
     *   ALU_UNWROUGHT_PRODUCTION_METHOD  = BOTH
     *   ALU_SECONDARY_UNWROUGHT_SOURCES  = * (has answer → secondary done)
     *   ALU_PRECURSOR_ENTRY              = ! (no answer → precursors not done yet)
     * → ALU_PRODUCTS_PRECURSORS
     */
    ALU_PRODUCTS_OWN_BOTH_SECOND_PASS(
            "ALU_PRODUCTS_OWN_BOTH_SECOND_PASS",
            "ALU_PRODUCTS_PRECURSORS",
            List.of("ALU_OWN_EMBEDDED_EMISSIONS", "ALU_UNWROUGHT", "ALU_SECONDARY_UNWROUGHT_SOURCES",
                    "ALU_ELECTRICITY_SOURCE"),
            Map.of(
                    "ALU_OWN_EMBEDDED_EMISSIONS", "NO",
                    "ALU_UNWROUGHT_PRODUCTION_METHOD", "BOTH",
                    "ALU_SECONDARY_UNWROUGHT_SOURCES", "*",
                    "ALU_PRECURSOR_ENTRY", "!"
            )
    ),

    /**
     * BOTH – first pass (primary done, secondary NOT done yet).
     *   ALU_OWN_EMBEDDED_EMISSIONS       = NO
     *   ALU_UNWROUGHT_PRODUCTION_METHOD  = BOTH
     *   ALU_SECONDARY_UNWROUGHT_SOURCES  = ! (no answer → secondary not started)
     * → ALU_SECONDARY_UNWROUGHT_SOURCES (start secondary flow)
     */
    ALU_PRODUCTS_OWN_BOTH_FIRST_PASS(
            "ALU_PRODUCTS_OWN_BOTH_FIRST_PASS",
            "ALU_SECONDARY_UNWROUGHT_SOURCES",
            List.of("ALU_OWN_EMBEDDED_EMISSIONS", "ALU_UNWROUGHT", "ALU_ELECTRICITY_SOURCE"),
            Map.of(
                    "ALU_OWN_EMBEDDED_EMISSIONS", "NO",
                    "ALU_UNWROUGHT_PRODUCTION_METHOD", "BOTH",
                    "ALU_SECONDARY_UNWROUGHT_SOURCES", "!"
            )
    ),

    // ── Products flow: vlastita proizvodnja → NE → PRIMARY ─────────────────

    /**
     * PRIMARY (precursors not done yet).
     *   ALU_OWN_EMBEDDED_EMISSIONS       = NO
     *   ALU_UNWROUGHT_PRODUCTION_METHOD  = PRIMARY
     *   ALU_PRECURSOR_ENTRY              = ! (no answer → precursors not done yet)
     * → ALU_PRODUCTS_PRECURSORS
     */
    ALU_PRODUCTS_OWN_PRIMARY(
            "ALU_PRODUCTS_OWN_PRIMARY",
            "ALU_PRODUCTS_PRECURSORS",
            List.of("ALU_OWN_EMBEDDED_EMISSIONS", "ALU_UNWROUGHT", "ALU_ELECTRICITY_SOURCE"),
            Map.of(
                    "ALU_OWN_EMBEDDED_EMISSIONS", "NO",
                    "ALU_UNWROUGHT_PRODUCTION_METHOD", "PRIMARY",
                    "ALU_PRECURSOR_ENTRY", "!"
            )
    ),

    // ── Products flow: vlastita proizvodnja → NE → SECONDARY ───────────────

    /**
     * SECONDARY (precursors not done yet).
     *   ALU_OWN_EMBEDDED_EMISSIONS       = NO
     *   ALU_UNWROUGHT_PRODUCTION_METHOD  = SECONDARY
     *   ALU_PRECURSOR_ENTRY              = ! (no answer → precursors not done yet)
     * → ALU_PRODUCTS_PRECURSORS
     */
    ALU_PRODUCTS_OWN_SECONDARY(
            "ALU_PRODUCTS_OWN_SECONDARY",
            "ALU_PRODUCTS_PRECURSORS",
            List.of("ALU_OWN_EMBEDDED_EMISSIONS", "ALU_UNWROUGHT", "ALU_ELECTRICITY_SOURCE"),
            Map.of(
                    "ALU_OWN_EMBEDDED_EMISSIONS", "NO",
                    "ALU_UNWROUGHT_PRODUCTION_METHOD", "SECONDARY",
                    "ALU_PRECURSOR_ENTRY", "!"
            )
    ),

    // ── Products flow: after precursors + second electricity → additional questions ──

    /**
     * Products – second SABIRNA_TACKA visit (precursors done, second electricity done).
     *   ALU_OWN_EMBEDDED_EMISSIONS  = NO
     *   ALU_PRECURSOR_ENTRY         = * (has answer → precursors finished)
     * → ALU_UNWROUGHT_ADDITIONAL (scrap / pre-consumer / other-elements questions)
     *
     * On first SABIRNA_TACKA: ALU_PRECURSOR_ENTRY = ! → matches PRIMARY/SECONDARY/BOTH flows above.
     * On second SABIRNA_TACKA: ALU_PRECURSOR_ENTRY = * → matches THIS flow → additional questions.
     */
    ALU_PRODUCTS_ADDITIONAL(
            "ALU_PRODUCTS_ADDITIONAL",
            "ALU_UNWROUGHT_ADDITIONAL",
            List.of("ALU_OWN_EMBEDDED_EMISSIONS", "ALU_UNWROUGHT", "ALU_ELECTRICITY_SOURCE"),
            Map.of(
                    "ALU_OWN_EMBEDDED_EMISSIONS", "NO",
                    "ALU_PRECURSOR_ENTRY", "*"
            )
    ),

    // ── Regular unwrought flow ─────────────────────────────────────────────

    /**
     * Unwrought Aluminium (CN 7601) – BOTH, first pass (primary done, secondary NOT done yet).
     *   ALU_DECLARATION_PRODUCT          = UNWROUGHT_CN7601
     *   ALU_UNWROUGHT_PRODUCTION_METHOD  = BOTH
     *   ALU_SECONDARY_UNWROUGHT_SOURCES  = ! (no answer → secondary not started)
     * → ALU_SECONDARY_UNWROUGHT_SOURCES (start secondary flow)
     *
     * Second pass (secondary answered) no longer matches → falls through to ALU_UNWROUGHT_DIRECT
     * → ALU_UNWROUGHT_ADDITIONAL. Must stay BEFORE ALU_UNWROUGHT_DIRECT (first match wins).
     */
    ALU_UNWROUGHT_BOTH_FIRST_PASS(
            "ALU_UNWROUGHT_BOTH_FIRST_PASS",
            "ALU_SECONDARY_UNWROUGHT_SOURCES",
            List.of("ALU_DECLARATION", "ALU_UNWROUGHT", "ALU_DATA", "FUEL_INPUT", "ALU_EMISSIONS_INPUT"),
            Map.of(
                    "ALU_DECLARATION_PRODUCT", "UNWROUGHT_CN7601",
                    "ALU_UNWROUGHT_PRODUCTION_METHOD", "BOTH",
                    "ALU_SECONDARY_UNWROUGHT_SOURCES", "!"
            )
    ),

    /**
     * Unwrought Aluminium (CN 7601) – any production method.
     *   ALU_DECLARATION_PRODUCT = UNWROUGHT_CN7601
     * → ALU_UNWROUGHT_ADDITIONAL (scrap / pre-consumer / other-elements questions)
     */
    ALU_UNWROUGHT_DIRECT(
            "ALU_UNWROUGHT_DIRECT",
            "ALU_UNWROUGHT_ADDITIONAL",
            List.of("ALU_DECLARATION", "ALU_UNWROUGHT", "ALU_DATA", "FUEL_INPUT", "ALU_ELECTRICITY_SOURCE"),
            Map.of(
                    "ALU_DECLARATION_PRODUCT", "UNWROUGHT_CN7601"
            )
    );

    // ── If nothing matches → default_next_step → COMPLETE ──────────────────

    /** Condition: no answer exists for this question (user has NOT been through that step). */
    public static final String NONE = "!";

    /** Condition: any answer exists for this question (user HAS been through that step). */
    public static final String ANY = "*";

    private final String flowCode;
    private final String toStepCode;
    private final List<String> steps;
    private final Set<String> stepSet;
    private final Map<String, String> conditions;

    SabirnaTackaFlow(String flowCode, String toStepCode, List<String> steps, Map<String, String> conditions) {
        this.flowCode = flowCode;
        this.toStepCode = toStepCode;
        this.steps = List.copyOf(steps);
        this.stepSet = Set.copyOf(this.steps);
        this.conditions = Map.copyOf(conditions);
    }

    public String flowCode() { return flowCode; }
    public String toStepCode() { return toStepCode; }
    public List<String> steps() { return steps; }
    public Map<String, String> conditions() { return conditions; }

    /** Read access to the saved answers of one calculation, used by {@link #firstMatch}. */
    public interface AnswerLookup {
        /** False when no question with this code exists (the condition then never matches). */
        boolean questionExists(String questionCode);

        /** True when the calculation has a saved answer for this question. */
        boolean hasAnswer(String questionCode);

        /** True when the latest saved answer equals the given option code. */
        boolean answerMatches(String questionCode, String optionCode);
    }

    /**
     * First flow (in declaration order) whose conditions all match, or null.
     * {@code "!"} = no answer, {@code "*"} = any answer, otherwise the option code must match.
     */
    public static SabirnaTackaFlow firstMatch(AnswerLookup lookup) {
        for (SabirnaTackaFlow flow : values()) {
            if (flow.matches(lookup)) {
                return flow;
            }
        }
        return null;
    }

    private boolean matches(AnswerLookup lookup) {
        for (Map.Entry<String, String> condition : conditions.entrySet()) {
            String questionCode = condition.getKey();
            String expected = condition.getValue();
            if (!lookup.questionExists(questionCode)) {
                return false;
            }
            boolean hasAnswer = lookup.hasAnswer(questionCode);
            if (NONE.equals(expected)) {
                if (hasAnswer) {
                    return false;
                }
                continue;
            }
            if (!hasAnswer) {
                return false;
            }
            if (ANY.equals(expected)) {
                continue;
            }
            if (!lookup.answerMatches(questionCode, expected)) {
                return false;
            }
        }
        return true;
    }

    /** Fast membership check: does this flow contain the given step code? */
    public boolean containsStep(String stepCode) {
        if (stepCode == null) return false;
        return stepSet.contains(stepCode.trim().toUpperCase());
    }
}
