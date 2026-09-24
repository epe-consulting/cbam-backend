-- ============================================================
-- 029: Sync question/routing data with current frontend wizard
--
-- Flow (Aluminium):
--   PRODUCT_INFO -> CBAM_PRODUCT_DETAILS -> ALU_DECLARATION
--   -> [unwrought | products branches] -> ... -> SABIRNA_TACKA
--   -> ALU_UNWROUGHT_ADDITIONAL -> COMPLETE
--
-- ALU_PRODUCT_TYPE step removed (028 dropped routing only).
-- Electricity steps skipped in FE (023 routes flue/remaining fuel to SABIRNA).
-- ============================================================

-- ---------------------------------------------------------------------------
-- 1) Remove orphaned ALU_PRODUCT_TYPE question (step no longer in wizard)
-- ---------------------------------------------------------------------------
DELETE FROM calculation_formula_input
WHERE question_id = (SELECT id FROM question WHERE code = 'ALU_PRODUCT_TYPE');

DELETE FROM step_route_rule
WHERE question_id = (SELECT id FROM question WHERE code = 'ALU_PRODUCT_TYPE')
   OR selected_option_id IN (
       SELECT o.id
       FROM question_option o
       JOIN question q ON q.id = o.question_id
       WHERE q.code = 'ALU_PRODUCT_TYPE'
   );

DELETE FROM calculation_answer
WHERE question_id = (SELECT id FROM question WHERE code = 'ALU_PRODUCT_TYPE');

DELETE FROM question_option
WHERE question_id = (SELECT id FROM question WHERE code = 'ALU_PRODUCT_TYPE');

DELETE FROM question
WHERE code = 'ALU_PRODUCT_TYPE';

-- ---------------------------------------------------------------------------
-- 2) PRODUCT_INFO default next (Aluminium path; non-Aluminium still routed in FE)
-- ---------------------------------------------------------------------------
INSERT INTO default_next_step (from_step_code, to_step_code)
VALUES ('PRODUCT_INFO', 'CBAM_PRODUCT_DETAILS')
ON CONFLICT (from_step_code) DO UPDATE
SET to_step_code = EXCLUDED.to_step_code;

-- ---------------------------------------------------------------------------
-- 3) ALU_DECLARATION: products branch goes directly to unwrought-input step
--    (idempotent fix for DBs where 028 already ran)
-- ---------------------------------------------------------------------------
UPDATE step_route_rule
SET to_step_code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
WHERE from_step_code = 'ALU_DECLARATION'
  AND to_step_code IN ('ALU_PRODUCT_TYPE', 'ALU_PRODUCTS_UNWROUGHT_INPUT')
  AND selected_option_id = (
      SELECT o.id
      FROM question q
      JOIN question_option o ON o.question_id = q.id AND o.code = 'ALU_PRODUCTS'
      WHERE q.code = 'ALU_DECLARATION_PRODUCT'
      LIMIT 1
  );

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_DECLARATION', q.id, o.id, NULL, 'ALU_PRODUCTS_UNWROUGHT_INPUT', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'ALU_PRODUCTS'
WHERE q.code = 'ALU_DECLARATION_PRODUCT'
  AND NOT EXISTS (
      SELECT 1
      FROM step_route_rule r
      WHERE r.from_step_code = 'ALU_DECLARATION'
        AND r.to_step_code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
        AND r.selected_option_id = o.id
  );

-- ---------------------------------------------------------------------------
-- 4) SABIRNA_TACKA: products path after remaining fuel -> additional questions
--    (SabirnaTackaFlow.ALU_PRODUCTS_AFTER_REMAINING_FUEL – first enum, highest priority)
-- ---------------------------------------------------------------------------
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'SABIRNA_TACKA',
       (SELECT id FROM question WHERE code = 'ALU_DECLARATION_PRODUCT' LIMIT 1),
       NULL,
       'ALU_PRODUCTS_AFTER_REMAINING_FUEL',
       'ALU_UNWROUGHT_ADDITIONAL',
       -1
WHERE NOT EXISTS (
    SELECT 1
    FROM step_route_rule
    WHERE from_step_code = 'SABIRNA_TACKA'
      AND value_text_equals = 'ALU_PRODUCTS_AFTER_REMAINING_FUEL'
);

-- ---------------------------------------------------------------------------
-- 5) Confirm emissions-only shortcut (022) and flue/remaining-fuel -> SABIRNA (023)
-- ---------------------------------------------------------------------------
UPDATE default_next_step
SET to_step_code = 'ALU_UNWROUGHT_ADDITIONAL'
WHERE from_step_code = 'ALU_EMISSIONS_INPUT';

UPDATE default_next_step
SET to_step_code = 'SABIRNA_TACKA'
WHERE from_step_code IN (
    'ALU_FLUE_GAS_TREATMENT',
    'ALU_PRODUCTS_REMAINING_FUEL_INPUT',
    'ALU_ELECTRICITY_SOURCE'
);

UPDATE step_route_rule
SET to_step_code = 'SABIRNA_TACKA'
WHERE from_step_code IN ('ALU_FLUE_GAS_TREATMENT', 'ALU_ELECTRICITY_SOURCE');

DELETE FROM step_route_rule
WHERE to_step_code = 'ALU_ELECTRICITY_SOURCE'
  AND from_step_code IN ('ALU_FLUE_GAS_TREATMENT', 'ALU_PRODUCTS_REMAINING_FUEL_INPUT');
