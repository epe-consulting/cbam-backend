-- 4) Anode: količina (VALUE) + ima li procenat ugljika (YES/NO) + procenat (VALUE ako YES)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_ANODES_QTY',
        'Kolika je količina potrošenih anoda?',
        'Unesite količinu u tonama (tonnes).',
        'ALU_ANODES',
        'VALUE',
        1
    )
    ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_HAS_CARBON_PERCENT',
        'Da li imaš podatak o procentu (%) ugljika u anodama?',
        NULL,
        'ALU_ANODES',
        'SINGLE_CHOICE',
        2
    )
    ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES', 'Da', 1
FROM question q
WHERE q.code = 'ALU_HAS_CARBON_PERCENT'
    ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NO', 'Ne', 2
FROM question q
WHERE q.code = 'ALU_HAS_CARBON_PERCENT'
    ON CONFLICT (question_id, code) DO NOTHING;

-- Polje koje se otvara kad je odgovor YES
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_ANODE_CARBON_PERCENT',
        'Procenat ugljika (%)',
        'Unesite procenat ugljika u anodama.',
        'ALU_ANODES',
        'VALUE',
        3
    )
    ON CONFLICT (code) DO NOTHING;


-- 5) Izbor PFC metode (a ili b)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_PFC_METHOD',
        'Kako bismo odabrali odgovarajuću CBAM-kompatibilnu metodu za izračun PFC emisija iz primarne proizvodnje aluminija, trebamo potvrditi koje podatke imate dostupne iz vašeg sistema upravljanja procesom:',
        'Odaberite jednu opciju:',
        'ALU_PFC_METHOD',
        'SINGLE_CHOICE',
        1
    )
    ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'METHOD_A_AE_FREQ_DURATION', 'a) Frekvencija anode effecta (broj anode effecta po ćeliji po danu – number of anode effects / cell-day) i prosječno trajanje anode effecta (u minutama po pojavi – anode effect minutes / occurrence).', 1
FROM question q
WHERE q.code = 'ALU_PFC_METHOD'
    ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'METHOD_B_AEO_CE', 'b) AEO – Anode Effect Overvoltage po ćeliji (izražen u mV; predstavlja vremenski integrisani višak napona iznad ciljnog napona) i CE – Current Efficiency (prosječna strujna efikasnost proizvodnje aluminija, u %).', 2
FROM question q
WHERE q.code = 'ALU_PFC_METHOD'
    ON CONFLICT (question_id, code) DO NOTHING;


-- 6) Metoda A: polja 1-4 + tehnologija ćelija (radio) + izvor električne energije (radio)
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

-- Opcije tehnologije ćelija (sa screenshota)
INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'PFPB_L', 'Legacy Point Feed Pre Bake (PFPB L)', 1
FROM question q
WHERE q.code = 'ALU_CELL_TECHNOLOGY'
    ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'PFPB_M', 'Modern Point Feed Pre Bake (PFPB M)', 2
FROM question q
WHERE q.code = 'ALU_CELL_TECHNOLOGY'
    ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'PFPB_MW', 'Modern Point-Fed Prebake without fully automated anode effect intervention strategies for PFC emissions (PFPB MW)', 3
FROM question q
WHERE q.code = 'ALU_CELL_TECHNOLOGY'
    ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'CWPB', 'Centre Worked Prebake (CWPB)', 4
FROM question q
WHERE q.code = 'ALU_CELL_TECHNOLOGY'
    ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'SWPB', 'Side Worked Prebake (SWPB)', 5
FROM question q
WHERE q.code = 'ALU_CELL_TECHNOLOGY'
    ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'VSS', 'Vertical Stud Søderberg (VSS)', 6
FROM question q
WHERE q.code = 'ALU_CELL_TECHNOLOGY'
    ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'HSS', 'Horizontal Stud Søderberg (HSS)', 7
FROM question q
WHERE q.code = 'ALU_CELL_TECHNOLOGY'
    ON CONFLICT (question_id, code) DO NOTHING;


-- Izvor električne energije (poseban ekran)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_ELECTRICITY_SOURCE',
        'Pitanje: Odakle dolazi električna energija?',
        'Odaberite jednu opciju:',
        'ALU_ELECTRICITY_SOURCE',
        'SINGLE_CHOICE',
        1
    )
    ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'GRID', 'Iz mreže', 1
FROM question q
WHERE q.code = 'ALU_ELECTRICITY_SOURCE'
    ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'OWN_PLANT', 'Sopstvena elektrana u okviru postrojenja', 2
FROM question q
WHERE q.code = 'ALU_ELECTRICITY_SOURCE'
    ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'PPA', 'Poseban PPA (Power Purchase Agreement)', 3
FROM question q
WHERE q.code = 'ALU_ELECTRICITY_SOURCE'
    ON CONFLICT (question_id, code) DO NOTHING;