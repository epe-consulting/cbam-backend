-- ============================================================
-- 043: aluminium wizard routing fixes (user decision 2026-11-18).
--
-- 1) CN 7601 + "Oba" (BOTH): after the primary module, SABIRNA_TACKA now sends the user into the
--    secondary module (enum flow ALU_UNWROUGHT_BOTH_FIRST_PASS in SabirnaTackaFlow.java). Before this,
--    only the aluminium-products path had a second pass, so 7601 + BOTH never asked the secondary part.
--    Row below follows the pattern of post/content/009 (value_text_equals = flowCode; the enum picks the
--    row, to_step_code is read from it).
--
-- 2) "Nemam detalje, ali imam već izračunate emisije" (ALU_EMISSIONS_INPUT) now goes to SABIRNA_TACKA
--    instead of straight to ALU_UNWROUGHT_ADDITIONAL, like every other end of the primary module.
--    Effect: aluminium products (own production, PRIMARY/BOTH) still get precursors, alloying, remaining
--    fuels and flue gas of the products stage; 7601 + BOTH gets the secondary module. 7601 PRIMARY is
--    unchanged (SABIRNA_TACKA → ALU_UNWROUGHT_DIRECT → ALU_UNWROUGHT_ADDITIONAL).
--
-- Routing only; no regulatory values in this file.
-- ============================================================

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'SABIRNA_TACKA', (SELECT id FROM question WHERE code = 'ALU_DECLARATION_PRODUCT' LIMIT 1), NULL,
       'ALU_UNWROUGHT_BOTH_FIRST_PASS', 'ALU_SECONDARY_UNWROUGHT_SOURCES', 6
WHERE NOT EXISTS (SELECT 1 FROM step_route_rule
                  WHERE from_step_code = 'SABIRNA_TACKA' AND value_text_equals = 'ALU_UNWROUGHT_BOTH_FIRST_PASS');

INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_EMISSIONS_INPUT', 'SABIRNA_TACKA')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;
