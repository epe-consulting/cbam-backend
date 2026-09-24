-- ============================================================
-- 030: External suppliers unwrought – repeatable entry step
--
-- After "Da, kupljen od eksternih dobavljača" show a multi-row form:
--   država, količina (kg), da li su poznate ugrađene emisije (YES/NO),
--   ugrađene emisije (kgCO2e/kg) when YES.
-- Replaces the old ALU_EXTERNAL_EMBEDDED_DATA yes/no wizard step.
-- ============================================================

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
    'ALU_EXTERNAL_UNWROUGHT_ENTRY',
    'Unesite vrstu, količinu, porijeklo i if applicable ugrađene emisije neobrađenog aluminija',
    'Za svaki unos: država porijekla, količina (kg), da li su poznate ugrađene emisije. Koristite "+ Add Another" za više unosa.',
    'ALU_EXTERNAL_UNWROUGHT_INPUT',
    'VALUE',
    1
)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

-- Route "Da, kupljen od eksternih dobavljača" -> new entry step (not yes/no screen)
UPDATE step_route_rule
SET to_step_code = 'ALU_EXTERNAL_UNWROUGHT_INPUT'
WHERE from_step_code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
  AND to_step_code IN ('ALU_EXTERNAL_EMBEDDED_DATA', 'ALU_EXTERNAL_UNWROUGHT_INPUT')
  AND selected_option_id = (
      SELECT o.id
      FROM question q
      JOIN question_option o ON o.question_id = q.id AND o.code = 'YES_EXTERNAL_SUPPLIERS'
      WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
      LIMIT 1
  );

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCTS_UNWROUGHT_INPUT', q.id, o.id, NULL, 'ALU_EXTERNAL_UNWROUGHT_INPUT', 2
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'YES_EXTERNAL_SUPPLIERS'
WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
  AND NOT EXISTS (
      SELECT 1
      FROM step_route_rule r
      WHERE r.from_step_code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
        AND r.to_step_code = 'ALU_EXTERNAL_UNWROUGHT_INPUT'
        AND r.selected_option_id = o.id
  );

INSERT INTO default_next_step (from_step_code, to_step_code)
VALUES ('ALU_EXTERNAL_UNWROUGHT_INPUT', 'ALU_PRODUCTS_PRECURSORS')
ON CONFLICT (from_step_code) DO UPDATE
SET to_step_code = EXCLUDED.to_step_code;

-- Per-entry embedded emissions (JSON rows on ALU_EXTERNAL_UNWROUGHT_ENTRY)
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_EXTERNAL_UNWROUGHT_EMBEDDED_EMISSIONS',
    'EXTERNAL_EMBEDDED_EMISSIONS',
    '{QTY} * {EMBEDDED_EF}',
    'ALUMINIUM',
    'ALU_EXTERNAL_UNWROUGHT_INPUT',
    'External purchased unwrought: quantity (kg) × embedded CO2e (kgCO2e/kg). Per JSON row; default 10.49 when emissions not known.'
)
ON CONFLICT (code) DO UPDATE
SET output_code = EXCLUDED.output_code,
    expression = EXCLUDED.expression,
    flow_code = EXCLUDED.flow_code,
    step_code = EXCLUDED.step_code,
    description = EXCLUDED.description;
