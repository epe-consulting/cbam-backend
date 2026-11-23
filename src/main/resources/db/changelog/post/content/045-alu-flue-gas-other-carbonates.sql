-- ============================================================
-- 045: Aluminium flue gas treatment — the other carbonates of Table 3 (Method A)
--
-- Before: only soda ash (Na2CO3) and limestone (CaCO3) could be entered (post-024).
-- After: also MgCO3, BaCO3, Li2CO3, K2CO3, SrCO3, NaHCO3 and FeCO3, each with its own
-- quantity question and formula, exactly like soda ash and limestone.
-- Soda ash and limestone (questions, formulas, factors, routing) are NOT changed.
--
-- Sources:
-- - IR (EU) 2025/2547 Annex II, point B.9.1.1 (p. 49): "Process CO2 emissions from the use of
--   carbonates for acid gas scrubbing from the flue gas stream shall be calculated on the basis of
--   carbonate consumed (Method A)."
-- - IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63), stoichiometric emission factors
--   [t CO2 / t carbonate]: MgCO3 0,522; BaCO3 0,223; Li2CO3 0,596; K2CO3 0,318; SrCO3 0,298;
--   NaHCO3 0,524; FeCO3 0,380.
-- - IR (EU) 2025/2547 Annex I, points 3.17.2.1, 3.17.2.2 (p. 25-26) and 3.18.2 (p. 26): flue gas
--   treatment is inside the system boundary of the aluminium processes.
-- Units: quantity in t, result in t CO2 (same as post-026 for soda ash / limestone).
-- Method B (gypsum, 0,2558 t CO2/t) is not added (user decision 2026-11-22).
-- Not in the sources: a worked example for aluminium flue gas (see OPEN_QUESTIONS.md).
--
-- Routing: new option CARBONATES on ALU_FLUE_GAS_TREATMENT (saved when anything other than
-- soda ash and/or limestone alone is ticked) -> SABIRNA_TACKA, like every other option
-- (pre-023 / pre-029, post-025).
-- ============================================================

-- Base (Bosnian) texts of the step question: it now names all carbonates.
UPDATE question
SET label = 'Koje karbonate vaš proces proizvodnje aluminija koristi za čišćenje dimnih plinova?',
    help_text = 'Označite sve karbonate koji se koriste u ovom proizvodnom procesu (može ih biti više). Za svaki odabrani karbonat unesite potrošenu količinu u tonama (t).'
WHERE code = 'ALU_FLUE_GAS_TREATMENT';

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'CARBONATES', 'Više karbonata', 5
FROM question q WHERE q.code = 'ALU_FLUE_GAS_TREATMENT'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_FLUE_GAS_TREATMENT', q.id, o.id, NULL, 'SABIRNA_TACKA', 5
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'CARBONATES'
WHERE q.code = 'ALU_FLUE_GAS_TREATMENT'
  AND NOT EXISTS (
      SELECT 1 FROM step_route_rule r
      WHERE r.from_step_code = 'ALU_FLUE_GAS_TREATMENT' AND r.selected_option_id = o.id
  );

-- Quantity questions (required only when that carbonate is ticked; checked in the wizard).
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, required)
VALUES ('ALU_FLUE_GAS_MGCO3_QTY', 'Količina magnezijevog karbonata, MgCO3 (t)',
        'Potrošena količina magnezijevog karbonata (MgCO3) u izvještajnom periodu, u tonama (t).',
        'ALU_FLUE_GAS_TREATMENT', 'VALUE', 5, FALSE)
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, required)
VALUES ('ALU_FLUE_GAS_BACO3_QTY', 'Količina barijevog karbonata, BaCO3 (t)',
        'Potrošena količina barijevog karbonata (BaCO3) u izvještajnom periodu, u tonama (t).',
        'ALU_FLUE_GAS_TREATMENT', 'VALUE', 6, FALSE)
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, required)
VALUES ('ALU_FLUE_GAS_LI2CO3_QTY', 'Količina litijevog karbonata, Li2CO3 (t)',
        'Potrošena količina litijevog karbonata (Li2CO3) u izvještajnom periodu, u tonama (t).',
        'ALU_FLUE_GAS_TREATMENT', 'VALUE', 7, FALSE)
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, required)
VALUES ('ALU_FLUE_GAS_K2CO3_QTY', 'Količina kalijevog karbonata, K2CO3 (t)',
        'Potrošena količina kalijevog karbonata (K2CO3) u izvještajnom periodu, u tonama (t).',
        'ALU_FLUE_GAS_TREATMENT', 'VALUE', 8, FALSE)
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, required)
VALUES ('ALU_FLUE_GAS_SRCO3_QTY', 'Količina stroncijevog karbonata, SrCO3 (t)',
        'Potrošena količina stroncijevog karbonata (SrCO3) u izvještajnom periodu, u tonama (t).',
        'ALU_FLUE_GAS_TREATMENT', 'VALUE', 9, FALSE)
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, required)
VALUES ('ALU_FLUE_GAS_NAHCO3_QTY', 'Količina natrijevog hidrogenkarbonata, NaHCO3 (t)',
        'Potrošena količina natrijevog hidrogenkarbonata (NaHCO3, soda bikarbona) u izvještajnom periodu, u tonama (t).',
        'ALU_FLUE_GAS_TREATMENT', 'VALUE', 10, FALSE)
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, required)
VALUES ('ALU_FLUE_GAS_FECO3_QTY', 'Količina željezovog karbonata, FeCO3 (t)',
        'Potrošena količina željezovog(II) karbonata (FeCO3) u izvještajnom periodu, u tonama (t).',
        'ALU_FLUE_GAS_TREATMENT', 'VALUE', 11, FALSE)
ON CONFLICT (code) DO NOTHING;

-- Formulas: quantity [t] × Table 3 factor [t CO2/t] = t CO2 (IR (EU) 2025/2547 Annex II,
-- Section G, Table 3, p. 63; Method A per point B.9.1.1, p. 49).
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES ('ALU_FLUE_GAS_MGCO3', 'FLUE_GAS_EMISSIONS', '{QTY} * 0.522', 'ALUMINIUM', 'ALU_FLUE_GAS_TREATMENT',
        'Flue gas treatment emissions (MgCO3) [t CO2] = quantity [t] × 0,522 t CO2/t. Factor: IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63), Method A per point B.9.1.1 (p. 49). One result per quantity entered (one per visit).')
ON CONFLICT (code) DO NOTHING;

INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES ('ALU_FLUE_GAS_BACO3', 'FLUE_GAS_EMISSIONS', '{QTY} * 0.223', 'ALUMINIUM', 'ALU_FLUE_GAS_TREATMENT',
        'Flue gas treatment emissions (BaCO3) [t CO2] = quantity [t] × 0,223 t CO2/t. Factor: IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63), Method A per point B.9.1.1 (p. 49). One result per quantity entered (one per visit).')
ON CONFLICT (code) DO NOTHING;

INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES ('ALU_FLUE_GAS_LI2CO3', 'FLUE_GAS_EMISSIONS', '{QTY} * 0.596', 'ALUMINIUM', 'ALU_FLUE_GAS_TREATMENT',
        'Flue gas treatment emissions (Li2CO3) [t CO2] = quantity [t] × 0,596 t CO2/t. Factor: IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63), Method A per point B.9.1.1 (p. 49). One result per quantity entered (one per visit).')
ON CONFLICT (code) DO NOTHING;

INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES ('ALU_FLUE_GAS_K2CO3', 'FLUE_GAS_EMISSIONS', '{QTY} * 0.318', 'ALUMINIUM', 'ALU_FLUE_GAS_TREATMENT',
        'Flue gas treatment emissions (K2CO3) [t CO2] = quantity [t] × 0,318 t CO2/t. Factor: IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63), Method A per point B.9.1.1 (p. 49). One result per quantity entered (one per visit).')
ON CONFLICT (code) DO NOTHING;

INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES ('ALU_FLUE_GAS_SRCO3', 'FLUE_GAS_EMISSIONS', '{QTY} * 0.298', 'ALUMINIUM', 'ALU_FLUE_GAS_TREATMENT',
        'Flue gas treatment emissions (SrCO3) [t CO2] = quantity [t] × 0,298 t CO2/t. Factor: IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63), Method A per point B.9.1.1 (p. 49). One result per quantity entered (one per visit).')
ON CONFLICT (code) DO NOTHING;

INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES ('ALU_FLUE_GAS_NAHCO3', 'FLUE_GAS_EMISSIONS', '{QTY} * 0.524', 'ALUMINIUM', 'ALU_FLUE_GAS_TREATMENT',
        'Flue gas treatment emissions (NaHCO3) [t CO2] = quantity [t] × 0,524 t CO2/t. Factor: IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63), Method A per point B.9.1.1 (p. 49). One result per quantity entered (one per visit).')
ON CONFLICT (code) DO NOTHING;

INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES ('ALU_FLUE_GAS_FECO3', 'FLUE_GAS_EMISSIONS', '{QTY} * 0.380', 'ALUMINIUM', 'ALU_FLUE_GAS_TREATMENT',
        'Flue gas treatment emissions (FeCO3) [t CO2] = quantity [t] × 0,380 t CO2/t. Factor: IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63), Method A per point B.9.1.1 (p. 49). One result per quantity entered (one per visit).')
ON CONFLICT (code) DO NOTHING;

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM (VALUES
    ('ALU_FLUE_GAS_MGCO3', 'ALU_FLUE_GAS_MGCO3_QTY'),
    ('ALU_FLUE_GAS_BACO3', 'ALU_FLUE_GAS_BACO3_QTY'),
    ('ALU_FLUE_GAS_LI2CO3', 'ALU_FLUE_GAS_LI2CO3_QTY'),
    ('ALU_FLUE_GAS_K2CO3', 'ALU_FLUE_GAS_K2CO3_QTY'),
    ('ALU_FLUE_GAS_SRCO3', 'ALU_FLUE_GAS_SRCO3_QTY'),
    ('ALU_FLUE_GAS_NAHCO3', 'ALU_FLUE_GAS_NAHCO3_QTY'),
    ('ALU_FLUE_GAS_FECO3', 'ALU_FLUE_GAS_FECO3_QTY')
) AS v(formula_code, question_code)
JOIN calculation_formula f ON f.code = v.formula_code
JOIN question q ON q.code = v.question_code
WHERE NOT EXISTS (
    SELECT 1 FROM calculation_formula_input i WHERE i.formula_id = f.id AND i.variable_name = 'QTY'
);

-- ---------------------------------------------------------------------------
-- English ('en') texts, same layout as post/content/030.
-- ---------------------------------------------------------------------------
INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Which carbonates does your aluminium production process use for flue gas treatment?', 'Select every carbonate used in this production process (several may be selected). For each selected carbonate, enter the quantity consumed in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_TREATMENT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity of magnesium carbonate, MgCO3 (t)', 'Quantity of magnesium carbonate (MgCO3) consumed in the reporting period, in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_MGCO3_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity of barium carbonate, BaCO3 (t)', 'Quantity of barium carbonate (BaCO3) consumed in the reporting period, in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_BACO3_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity of lithium carbonate, Li2CO3 (t)', 'Quantity of lithium carbonate (Li2CO3) consumed in the reporting period, in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_LI2CO3_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity of potassium carbonate, K2CO3 (t)', 'Quantity of potassium carbonate (K2CO3) consumed in the reporting period, in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_K2CO3_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity of strontium carbonate, SrCO3 (t)', 'Quantity of strontium carbonate (SrCO3) consumed in the reporting period, in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_SRCO3_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity of sodium bicarbonate, NaHCO3 (t)', 'Quantity of sodium bicarbonate (NaHCO3) consumed in the reporting period, in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_NAHCO3_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity of iron(II) carbonate, FeCO3 (t)', 'Quantity of iron(II) carbonate (FeCO3) consumed in the reporting period, in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_FECO3_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Several carbonates'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_FLUE_GAS_TREATMENT' AND o.code = 'CARBONATES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

-- ---------------------------------------------------------------------------
-- Turkish ('tr') texts, same layout as post/content/044 (not an official translation).
-- ---------------------------------------------------------------------------
INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'tr', v.label, v.help_text
FROM (VALUES
    ('ALU_FLUE_GAS_TREATMENT', 'Alüminyum üretim süreciniz baca gazı arıtımı için hangi karbonatları kullanıyor?', 'Bu üretim sürecinde kullanılan tüm karbonatları seçin (birden fazla seçilebilir). Seçilen her karbonat için tüketilen miktarı ton (t) olarak girin.'),
    ('ALU_FLUE_GAS_MGCO3_QTY', 'Magnezyum karbonat miktarı, MgCO3 (t)', 'Raporlama döneminde tüketilen magnezyum karbonat (MgCO3) miktarı, ton (t) olarak.'),
    ('ALU_FLUE_GAS_BACO3_QTY', 'Baryum karbonat miktarı, BaCO3 (t)', 'Raporlama döneminde tüketilen baryum karbonat (BaCO3) miktarı, ton (t) olarak.'),
    ('ALU_FLUE_GAS_LI2CO3_QTY', 'Lityum karbonat miktarı, Li2CO3 (t)', 'Raporlama döneminde tüketilen lityum karbonat (Li2CO3) miktarı, ton (t) olarak.'),
    ('ALU_FLUE_GAS_K2CO3_QTY', 'Potasyum karbonat miktarı, K2CO3 (t)', 'Raporlama döneminde tüketilen potasyum karbonat (K2CO3) miktarı, ton (t) olarak.'),
    ('ALU_FLUE_GAS_SRCO3_QTY', 'Stronsiyum karbonat miktarı, SrCO3 (t)', 'Raporlama döneminde tüketilen stronsiyum karbonat (SrCO3) miktarı, ton (t) olarak.'),
    ('ALU_FLUE_GAS_NAHCO3_QTY', 'Sodyum bikarbonat miktarı, NaHCO3 (t)', 'Raporlama döneminde tüketilen sodyum bikarbonat (NaHCO3) miktarı, ton (t) olarak.'),
    ('ALU_FLUE_GAS_FECO3_QTY', 'Demir(II) karbonat miktarı, FeCO3 (t)', 'Raporlama döneminde tüketilen demir(II) karbonat (FeCO3) miktarı, ton (t) olarak.')
) AS v(code, label, help_text)
JOIN question q ON q.code = v.code
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'tr', v.label
FROM (VALUES
    ('ALU_FLUE_GAS_TREATMENT', 'CARBONATES', 'Birden fazla karbonat')
) AS v(question_code, option_code, label)
JOIN question q ON q.code = v.question_code
JOIN question_option o ON o.question_id = q.id AND o.code = v.option_code
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

-- Guard: every new question / option has its 'en' and 'tr' rows, every formula has its input.
DO $$
DECLARE
    missing TEXT;
BEGIN
    SELECT string_agg(q.code || '/' || l.lang, ', ')
    INTO missing
    FROM question q
    CROSS JOIN (VALUES ('en'), ('tr')) AS l(lang)
    WHERE q.code LIKE 'ALU_FLUE_GAS_%'
      AND q.code <> 'ALU_FLUE_GAS_QTY'
      AND NOT EXISTS (SELECT 1 FROM question_translation t WHERE t.question_id = q.id AND t.lang = l.lang);
    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'post-045: missing flue gas question translations: %', missing;
    END IF;

    SELECT string_agg(f.code, ', ')
    INTO missing
    FROM calculation_formula f
    WHERE f.code LIKE 'ALU_FLUE_GAS_%'
      AND NOT EXISTS (SELECT 1 FROM calculation_formula_input i WHERE i.formula_id = f.id AND i.variable_name = 'QTY');
    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'post-045: flue gas formulas without QTY input: %', missing;
    END IF;
END $$;
