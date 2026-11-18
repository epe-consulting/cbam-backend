-- ============================================================
-- 024: Aluminium flue gas treatment — soda ash AND limestone in one production process
--
-- Before: ALU_FLUE_GAS_TREATMENT was a single choice (Soda ash / Limestone / Nothing)
-- with one shared quantity (ALU_FLUE_GAS_QTY), so only one carbonate could be entered
-- per production process, and the backend paired "which carbonate" with "which quantity"
-- by answer order.
--
-- After: each carbonate has its own quantity question. The wizard shows checkboxes;
-- ALU_FLUE_GAS_TREATMENT stores the combined choice (new option SODA_ASH_AND_LIMESTONE)
-- and is kept for routing. Each formula reads only its own quantity question.
--
-- Sources:
-- - IR (EU) 2025/2547 Annex I, points 3.17.2.1 and 3.17.2.2 (p. 25-26): the system
--   boundary includes CO2 "from any flue gas treatment, from soda ash or limestone if relevant".
-- - IR (EU) 2025/2547 Annex II, point B.9.1.1 (p. 49): process CO2 from carbonates used for
--   acid gas scrubbing is calculated from the carbonate consumed (Method A).
-- - IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63): CaCO3 0,440 and Na2CO3 0,415
--   t CO2 / t carbonate.
-- - Guidance 05e (aluminium), p. 19: emissions of the different source streams are added
--   together. The sources do not state in so many words that both carbonates may be used in
--   one process; see OPEN_QUESTIONS.md.
-- ============================================================

UPDATE question
SET help_text = 'Označite sve što se koristi u ovom proizvodnom procesu (može i soda ash i limestone). Za svaki odabrani materijal unesite potrošenu količinu u tonama.'
WHERE code = 'ALU_FLUE_GAS_TREATMENT';

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'SODA_ASH_AND_LIMESTONE', 'Soda ash i limestone', 3
FROM question q WHERE q.code = 'ALU_FLUE_GAS_TREATMENT'
ON CONFLICT (question_id, code) DO NOTHING;

UPDATE question_option o
SET sort_order = 4
FROM question q
WHERE o.question_id = q.id AND q.code = 'ALU_FLUE_GAS_TREATMENT' AND o.code = 'NOTHING';

-- Routing: like the other options -> ALU_ELECTRICITY_SOURCE (same as post-007).
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_FLUE_GAS_TREATMENT', q.id, o.id, NULL, 'ALU_ELECTRICITY_SOURCE', 3
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'SODA_ASH_AND_LIMESTONE'
WHERE q.code = 'ALU_FLUE_GAS_TREATMENT'
  AND NOT EXISTS (
      SELECT 1 FROM step_route_rule r
      WHERE r.from_step_code = 'ALU_FLUE_GAS_TREATMENT' AND r.selected_option_id = o.id
  );

-- Separate quantity per carbonate (required only when that carbonate is ticked; checked in the wizard).
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, required)
VALUES ('ALU_FLUE_GAS_SODA_ASH_QTY', 'Količina soda ash (tonnes)',
        'Potrošena količina soda ash (Na2CO3) u izvještajnom periodu, u tonama.',
        'ALU_FLUE_GAS_TREATMENT', 'VALUE', 3, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, required)
VALUES ('ALU_FLUE_GAS_LIMESTONE_QTY', 'Količina limestone (tonnes)',
        'Potrošena količina limestone (CaCO3) u izvještajnom periodu, u tonama.',
        'ALU_FLUE_GAS_TREATMENT', 'VALUE', 4, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order, required = EXCLUDED.required;

-- The old shared quantity is no longer shown or used by the formulas. It stays in the table so
-- existing answers are not lost (see OPEN_QUESTIONS.md).
UPDATE question SET required = FALSE WHERE code = 'ALU_FLUE_GAS_QTY';

-- Point each formula at its own quantity question.
UPDATE calculation_formula_input i
SET question_id = q.id
FROM calculation_formula f, question q
WHERE i.formula_id = f.id AND i.variable_name = 'QTY'
  AND f.code = 'ALU_FLUE_GAS_SODA_ASH' AND q.code = 'ALU_FLUE_GAS_SODA_ASH_QTY';

UPDATE calculation_formula_input i
SET question_id = q.id
FROM calculation_formula f, question q
WHERE i.formula_id = f.id AND i.variable_name = 'QTY'
  AND f.code = 'ALU_FLUE_GAS_LIMESTONE' AND q.code = 'ALU_FLUE_GAS_LIMESTONE_QTY';

UPDATE calculation_formula
SET description = 'Flue gas treatment emissions (Soda ash, Na2CO3): quantity (t) × 1000 × 0.415 = kg CO2. '
    || 'Factor 0,415 t CO2/t: IR (EU) 2025/2547 Annex II, Section G, Table 3 (Method A, point B.9.1.1). '
    || 'One result per soda ash quantity entered (one per production process visit). AL products do NOT pass through.'
WHERE code = 'ALU_FLUE_GAS_SODA_ASH';

UPDATE calculation_formula
SET description = 'Flue gas treatment emissions (Limestone, CaCO3): quantity (t) × 1000 × 0.44 = kg CO2. '
    || 'Factor 0,440 t CO2/t: IR (EU) 2025/2547 Annex II, Section G, Table 3 (Method A, point B.9.1.1). '
    || 'One result per limestone quantity entered (one per production process visit). AL products do NOT pass through.'
WHERE code = 'ALU_FLUE_GAS_LIMESTONE';
