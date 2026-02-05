-- Söderberg anodes: anode paste quantity (tonnes), has carbon % (Yes/No), carbon % (if Yes). Formulas: Da -> amount*(percent/100)*(44/12), Ne -> amount*(44/12)*85%
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_SODERBERG_PASTE_QTY',
        'Količina anodne paste (tonnes)',
        'Unesite količinu anodne paste u tonama. Jedinica: tonnes',
        'ALU_ANODES_SODERBERG',
        'VALUE',
        1
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_SODERBERG_HAS_CARBON_PERCENT',
        'Da li imaš podatke o procentu ugljika?',
        'Odaberite Da ili Ne. Ako Da, unesite procenat ugljika.',
        'ALU_ANODES_SODERBERG',
        'SINGLE_CHOICE',
        2
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES', 'Da', 1
FROM question q WHERE q.code = 'ALU_SODERBERG_HAS_CARBON_PERCENT'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NO', 'Ne', 2
FROM question q WHERE q.code = 'ALU_SODERBERG_HAS_CARBON_PERCENT'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_SODERBERG_CARBON_PERCENT',
        'Procenat ugljika (%)',
        'Unesite procenat ugljika u anodnoj pasti. Formula: amount × (percent/100) × (44/12)',
        'ALU_ANODES_SODERBERG',
        'VALUE',
        3
    )
ON CONFLICT (code) DO NOTHING;
