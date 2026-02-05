-- Flue gas treatment: soda ash / limestone / nothing; if soda ash or limestone, prompt for quantity (tonnes)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_FLUE_GAS_TREATMENT',
        'Does your aluminium production process use soda ash or limestone for flue gas treatment?',
        'Odaberite jednu opciju. Ako odaberete Soda ash ili Limestone, unesite količinu u tonama.',
        'ALU_FLUE_GAS_TREATMENT',
        'SINGLE_CHOICE',
        1
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'SODA_ASH', 'Soda ash', 1
FROM question q WHERE q.code = 'ALU_FLUE_GAS_TREATMENT'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'LIMESTONE', 'Limestone', 2
FROM question q WHERE q.code = 'ALU_FLUE_GAS_TREATMENT'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NOTHING', 'Nothing', 3
FROM question q WHERE q.code = 'ALU_FLUE_GAS_TREATMENT'
ON CONFLICT (question_id, code) DO NOTHING;

-- Quantity in tonnes (shown when user selects Soda ash or Limestone)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_FLUE_GAS_QTY',
        'Količina (tonnes)',
        'Unesite količinu u tonama.',
        'ALU_FLUE_GAS_TREATMENT',
        'VALUE',
        2
    )
ON CONFLICT (code) DO NOTHING;
