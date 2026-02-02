-- Q1: šta importer prijavljuje
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_DECLARATION_PRODUCT',
           'Šta uvoznik/importer prijavljuje? (koji CBAM proizvod)',
           'Odaberite jednu opciju:',
           'ALU_DECLARATION',
           'SINGLE_CHOICE',
           1
       )
    ON CONFLICT (code) DO UPDATE
                              SET label = EXCLUDED.label,
                              help_text = EXCLUDED.help_text,
                              step_code = EXCLUDED.step_code,
                              question_type = EXCLUDED.question_type,
                              sort_order = EXCLUDED.sort_order;

-- Opcije za Q1
INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'UNWROUGHT_CN7601', 'Unwrought aluminium (CN 7601...) – ingoti, blokovi, gredice', 1
FROM question q
WHERE q.code = 'ALU_DECLARATION_PRODUCT'
    ON CONFLICT (question_id, code) DO UPDATE
                                           SET label = EXCLUDED.label,
                                           sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'ALU_PRODUCTS', 'Aluminium products (žica, limovi, folije, profili, cijevi itd.)', 2
FROM question q
WHERE q.code = 'ALU_DECLARATION_PRODUCT'
    ON CONFLICT (question_id, code) DO UPDATE
                                           SET label = EXCLUDED.label,
                                           sort_order = EXCLUDED.sort_order;


-- Q2: proizvodni metod (unwrought)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_UNWROUGHT_PRODUCTION_METHOD',
           'Kako je proizveden taj unwrought aluminij (većina emisija se tu dešava)?',
           'Odaberite jednu opciju:',
           'ALU_UNWROUGHT',
           'SINGLE_CHOICE',
           1
       )
    ON CONFLICT (code) DO UPDATE
                              SET label = EXCLUDED.label,
                              help_text = EXCLUDED.help_text,
                              step_code = EXCLUDED.step_code,
                              question_type = EXCLUDED.question_type,
                              sort_order = EXCLUDED.sort_order;

-- Opcije za Q2
INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'PRIMARY', 'Primarni aluminij (elektroliza alumine)', 1
FROM question q
WHERE q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD'
    ON CONFLICT (question_id, code) DO UPDATE
                                           SET label = EXCLUDED.label,
                                           sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'SECONDARY', 'Sekundarni aluminij (topenje/reciklaža otpada/scrap)', 2
FROM question q
WHERE q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD'
    ON CONFLICT (question_id, code) DO UPDATE
                                           SET label = EXCLUDED.label,
                                           sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'UNKNOWN_MIXED', 'Ne znam / miješano', 3
FROM question q
WHERE q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD'
    ON CONFLICT (question_id, code) DO UPDATE
                                           SET label = EXCLUDED.label,
                                           sort_order = EXCLUDED.sort_order;