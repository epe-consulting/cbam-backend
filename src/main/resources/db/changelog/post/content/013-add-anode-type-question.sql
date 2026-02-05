-- Anode type question: appears after insert fuels (step 6). Which anode type is used in aluminium electrolysis?
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_ANODE_TYPE',
        'Which anode type is used in your aluminium electrolysis process?',
        'Odaberite jednu opciju:',
        'ALU_ANODE_TYPE',
        'SINGLE_CHOICE',
        1
    )
    ON CONFLICT (code) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code, question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'PRE_BAKED', 'Pre-baked anodes (solid anodes baked before use and periodically replaced)', 1
FROM question q WHERE q.code = 'ALU_ANODE_TYPE'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'SODERBERG', 'Söderberg anodes (anode paste) (anodes formed in-situ from anode paste during operation)', 2
FROM question q WHERE q.code = 'ALU_ANODE_TYPE'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;
