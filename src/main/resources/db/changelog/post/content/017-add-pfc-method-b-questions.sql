-- PFC Method B (AEO – Anode Effect Overvoltage): AEO value, CE %, primary Al qty, cell technology (CWPB/SWPB only)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_AEO_VALUE',
        '1) Kolika je vrijednost AEO – Anode Effect Overvoltage po ćeliji?',
        'AEO se izražava u mV i predstavlja vremenski integrisani višak napona iznad ciljnog napona. Jedinica: mV',
        'ALU_PFC_METHOD_B',
        'VALUE',
        1
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_CE_CURRENT_EFFICIENCY',
        '2) Kolika je prosječna strujna efikasnost (CE – Current Efficiency) proizvodnje aluminija?',
        'Jedinica: %',
        'ALU_PFC_METHOD_B',
        'VALUE',
        2
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_PRIMARY_AL_QTY_OVERVOLTAGE',
        '3) Kolika je ukupna količina proizvedenog primarnog aluminija u posmatranom periodu?',
        'Unesite količinu u tonama (tonnes).',
        'ALU_PFC_METHOD_B',
        'VALUE',
        3
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_CELL_TECHNOLOGY_OVERVOLTAGE',
        '4) Koju tehnologiju elektrolitičkih ćelija koristite?',
        'Odaberite jednu opciju (za AEO metodu dostupne su samo CWPB i SWPB).',
        'ALU_PFC_METHOD_B',
        'SINGLE_CHOICE',
        4
    )
ON CONFLICT (code) DO NOTHING;

-- Cell technology options for Method B (only CWPB and SWPB)
INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'CWPB', 'Centre Worked Prebake (CWPB)', 1
FROM question q WHERE q.code = 'ALU_CELL_TECHNOLOGY_OVERVOLTAGE'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'SWPB', 'Side Worked Prebake (SWPB)', 2
FROM question q WHERE q.code = 'ALU_CELL_TECHNOLOGY_OVERVOLTAGE'
ON CONFLICT (question_id, code) DO NOTHING;
