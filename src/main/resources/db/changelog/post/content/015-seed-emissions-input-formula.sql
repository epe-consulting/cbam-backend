-- ============================================================
-- 015: Add formula for "nemam detalje" (HAS_EMISSIONS_ONLY) path
--
-- When the user enters total direct and indirect emissions
-- directly (ALU_EMISSIONS_INPUT step), this formula sums them
-- into a single result item so the calculation has a non-zero
-- total.
-- ============================================================

INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_DIRECT_INDIRECT_SUM',
    'TOTAL_EMBEDDED_EMISSIONS',
    '{DIRECT} + {INDIRECT}',
    'ALUMINIUM',
    'ALU_EMISSIONS_INPUT',
    'Total embedded emissions for HAS_EMISSIONS_ONLY path: direct + indirect (user-entered values)'
)
ON CONFLICT (code) DO UPDATE
SET output_code  = EXCLUDED.output_code,
    expression   = EXCLUDED.expression,
    flow_code    = EXCLUDED.flow_code,
    step_code    = EXCLUDED.step_code,
    description  = EXCLUDED.description;

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'DIRECT', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_DIRECT_INDIRECT_SUM' AND q.code = 'ALU_TOTAL_DIRECT_EMISSIONS'
ON CONFLICT DO NOTHING;

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'INDIRECT', q.id, 2
FROM calculation_formula f, question q
WHERE f.code = 'ALU_DIRECT_INDIRECT_SUM' AND q.code = 'ALU_TOTAL_INDIRECT_EMISSIONS'
ON CONFLICT DO NOTHING;
