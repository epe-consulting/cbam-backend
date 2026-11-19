package com.cbam.backend.common.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Routing at SABIRNA_TACKA (aluminium collection point). Routing only, no regulatory values:
 * each case is the set of answers saved when the user reaches the collection point on one path.
 * Answer value = option code; free-text answers (quantities, JSON rows) use "x".
 */
class SabirnaTackaFlowTest {

    private static final String DECL = "ALU_DECLARATION_PRODUCT";
    private static final String METHOD = "ALU_UNWROUGHT_PRODUCTION_METHOD";
    private static final String DATA = "ALU_DATA_AVAILABILITY";
    private static final String OWN = "ALU_OWN_EMBEDDED_EMISSIONS";
    private static final String SEC_SOURCES = "ALU_SECONDARY_UNWROUGHT_SOURCES";
    private static final String PRECURSORS = "ALU_PRECURSOR_ENTRY";
    private static final String REMAINING_FUEL = "ALU_PRODUCTS_REMAINING_FUEL_ENTRY";
    private static final String FLUE = "ALU_FLUE_GAS_TREATMENT";
    private static final String TOTAL_DIRECT = "ALU_TOTAL_DIRECT_EMISSIONS";

    /** Lookup over an in-memory answer map; every question exists. */
    private static SabirnaTackaFlow.AnswerLookup answers(Map<String, String> saved) {
        return new SabirnaTackaFlow.AnswerLookup() {
            @Override
            public boolean questionExists(String questionCode) {
                return true;
            }

            @Override
            public boolean hasAnswer(String questionCode) {
                return saved.containsKey(questionCode);
            }

            @Override
            public boolean answerMatches(String questionCode, String optionCode) {
                return optionCode.equals(saved.get(questionCode));
            }
        };
    }

    private static Map<String, String> map(String... kv) {
        Map<String, String> m = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put(kv[i], kv[i + 1]);
        }
        return m;
    }

    private static SabirnaTackaFlow route(Map<String, String> saved) {
        return SabirnaTackaFlow.firstMatch(answers(saved));
    }

    // ── CN 7601 ──────────────────────────────────────────────────────────────

    @Test
    void unwroughtPrimaryGoesToAdditional() {
        SabirnaTackaFlow f = route(map(DECL, "UNWROUGHT_CN7601", METHOD, "PRIMARY", DATA, "HAS_REAL_INPUTS", FLUE, "NOTHING"));
        assertEquals(SabirnaTackaFlow.ALU_UNWROUGHT_DIRECT, f);
        assertEquals("ALU_UNWROUGHT_ADDITIONAL", f.toStepCode());
    }

    @Test
    void unwroughtSecondaryGoesToAdditional() {
        assertEquals(SabirnaTackaFlow.ALU_UNWROUGHT_DIRECT,
                route(map(DECL, "UNWROUGHT_CN7601", METHOD, "SECONDARY", SEC_SOURCES, "NO", FLUE, "LIMESTONE")));
    }

    @Test
    void unwroughtBothFirstPassGoesToSecondaryModule() {
        SabirnaTackaFlow f = route(map(DECL, "UNWROUGHT_CN7601", METHOD, "BOTH", DATA, "HAS_REAL_INPUTS", FLUE, "SODA_ASH"));
        assertEquals(SabirnaTackaFlow.ALU_UNWROUGHT_BOTH_FIRST_PASS, f);
        assertEquals("ALU_SECONDARY_UNWROUGHT_SOURCES", f.toStepCode());
    }

    @Test
    void unwroughtBothSecondPassGoesToAdditional() {
        assertEquals(SabirnaTackaFlow.ALU_UNWROUGHT_DIRECT,
                route(map(DECL, "UNWROUGHT_CN7601", METHOD, "BOTH", DATA, "HAS_REAL_INPUTS", FLUE, "SODA_ASH",
                        SEC_SOURCES, "NO")));
    }

    @Test
    void unwroughtBothWithAlreadyCalculatedEmissionsStillAsksSecondary() {
        assertEquals(SabirnaTackaFlow.ALU_UNWROUGHT_BOTH_FIRST_PASS,
                route(map(DECL, "UNWROUGHT_CN7601", METHOD, "BOTH", DATA, "HAS_EMISSIONS_ONLY", TOTAL_DIRECT, "x")));
    }

    @Test
    void unwroughtPrimaryWithAlreadyCalculatedEmissionsGoesToAdditional() {
        assertEquals(SabirnaTackaFlow.ALU_UNWROUGHT_DIRECT,
                route(map(DECL, "UNWROUGHT_CN7601", METHOD, "PRIMARY", DATA, "HAS_EMISSIONS_ONLY", TOTAL_DIRECT, "x")));
    }

    @Test
    void bothFirstPassRuleIsCheckedBeforeUnwroughtDirect() {
        List<SabirnaTackaFlow> order = List.of(SabirnaTackaFlow.values());
        assertTrue(order.indexOf(SabirnaTackaFlow.ALU_UNWROUGHT_BOTH_FIRST_PASS)
                < order.indexOf(SabirnaTackaFlow.ALU_UNWROUGHT_DIRECT));
    }

    // ── Aluminium products (unchanged behaviour) ─────────────────────────────

    @Test
    void productsOwnPrimaryGoesToPrecursors() {
        SabirnaTackaFlow f = route(map(DECL, "ALU_PRODUCTS", OWN, "NO", METHOD, "PRIMARY", DATA, "HAS_REAL_INPUTS", FLUE, "NOTHING"));
        assertEquals(SabirnaTackaFlow.ALU_PRODUCTS_OWN_PRIMARY, f);
        assertEquals("ALU_PRODUCTS_PRECURSORS", f.toStepCode());
    }

    @Test
    void productsOwnPrimaryWithAlreadyCalculatedEmissionsGoesToPrecursors() {
        assertEquals(SabirnaTackaFlow.ALU_PRODUCTS_OWN_PRIMARY,
                route(map(DECL, "ALU_PRODUCTS", OWN, "NO", METHOD, "PRIMARY", DATA, "HAS_EMISSIONS_ONLY", TOTAL_DIRECT, "x")));
    }

    @Test
    void productsOwnSecondaryGoesToPrecursors() {
        assertEquals(SabirnaTackaFlow.ALU_PRODUCTS_OWN_SECONDARY,
                route(map(DECL, "ALU_PRODUCTS", OWN, "NO", METHOD, "SECONDARY", SEC_SOURCES, "NO", FLUE, "NOTHING")));
    }

    @Test
    void productsOwnBothVisitsSecondaryThenPrecursors() {
        Map<String, String> saved = map(DECL, "ALU_PRODUCTS", OWN, "NO", METHOD, "BOTH", DATA, "HAS_REAL_INPUTS", FLUE, "NOTHING");
        assertEquals(SabirnaTackaFlow.ALU_PRODUCTS_OWN_BOTH_FIRST_PASS, route(saved));
        saved.put(SEC_SOURCES, "NO");
        assertEquals(SabirnaTackaFlow.ALU_PRODUCTS_OWN_BOTH_SECOND_PASS, route(saved));
    }

    @Test
    void productsAfterRemainingFuelGoesToAdditional() {
        assertEquals(SabirnaTackaFlow.ALU_PRODUCTS_AFTER_REMAINING_FUEL,
                route(map(DECL, "ALU_PRODUCTS", OWN, "NO", METHOD, "BOTH", SEC_SOURCES, "NO",
                        PRECURSORS, "x", REMAINING_FUEL, "x", FLUE, "NOTHING")));
        assertEquals(SabirnaTackaFlow.ALU_PRODUCTS_AFTER_REMAINING_FUEL,
                route(map(DECL, "ALU_PRODUCTS", PRECURSORS, "x", REMAINING_FUEL, "x", FLUE, "NOTHING")));
    }

    @Test
    void unknownQuestionNeverMatches() {
        SabirnaTackaFlow.AnswerLookup none = new SabirnaTackaFlow.AnswerLookup() {
            @Override
            public boolean questionExists(String questionCode) {
                return false;
            }

            @Override
            public boolean hasAnswer(String questionCode) {
                return false;
            }

            @Override
            public boolean answerMatches(String questionCode, String optionCode) {
                return false;
            }
        };
        assertNull(SabirnaTackaFlow.firstMatch(none));
    }
}
