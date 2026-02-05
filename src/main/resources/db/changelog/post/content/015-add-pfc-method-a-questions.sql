-- PFC Method A (after "Frekvencija anode effecta" selected): AE frequency, duration, primary Al qty, cell technology
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_AE_FREQUENCY',
        '1) Koja je frekvencija anode effecta?',
        'Jedinica: number anode effects / cell-day',
        'ALU_PFC_METHOD_A',
        'VALUE',
        1
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_AE_AVG_DURATION',
        '2) Koje je prosječno trajanje jednog anode effecta?',
        'Jedinica: anode effect minutes / occurrence',
        'ALU_PFC_METHOD_A',
        'VALUE',
        2
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_PRIMARY_AL_QTY',
        '3) Kolika je ukupna količina proizvedenog primarnog aluminija u posmatranom periodu?',
        'Unesite količinu u tonama (tonnes).',
        'ALU_PFC_METHOD_A',
        'VALUE',
        3
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_CELL_TECHNOLOGY',
        '4) Koju tehnologiju elektrolitičkih ćelija koristite?',
        'Odaberite jednu opciju:',
        'ALU_PFC_METHOD_A',
        'SINGLE_CHOICE',
        4
    )
ON CONFLICT (code) DO NOTHING;

-- Cell technology options
INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'PFPB_L', 'Legacy Point Feed Pre Bake (PFPB L)', 1
FROM question q WHERE q.code = 'ALU_CELL_TECHNOLOGY'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'PFPB_M', 'Modern Point Feed Pre Bake (PFPB M)', 2
FROM question q WHERE q.code = 'ALU_CELL_TECHNOLOGY'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'PFPB_MW', 'Modern Point-Fed Prebake without fully automated anode effect intervention strategies for PFC emissions (PFPB MW)', 3
FROM question q WHERE q.code = 'ALU_CELL_TECHNOLOGY'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'CWPB', 'Centre Worked Prebake (CWPB)', 4
FROM question q WHERE q.code = 'ALU_CELL_TECHNOLOGY'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'SWPB', 'Side Worked Prebake (SWPB)', 5
FROM question q WHERE q.code = 'ALU_CELL_TECHNOLOGY'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'VSS', 'Vertical Stud Søderberg (VSS)', 6
FROM question q WHERE q.code = 'ALU_CELL_TECHNOLOGY'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'HSS', 'Horizontal Stud Søderberg (HSS)', 7
FROM question q WHERE q.code = 'ALU_CELL_TECHNOLOGY'
ON CONFLICT (question_id, code) DO NOTHING;
