INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_ANODES_QTY',
           'Kolika je količina potrošenih anoda?',
           'Unesite količinu u tonama (tonnes)',
           'ALU_ANODES_INPUT',
           'VALUE',
           1
       );

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_ANODES_UNIT',
           'Jedinica',
           NULL,
           'ALU_ANODES_INPUT',
           'SINGLE_CHOICE',
           2
       );

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'TONNES', 'tonnes', 1
FROM question q
WHERE q.code = 'ALU_ANODES_UNIT';

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'KG', 'kg', 2
FROM question q
WHERE q.code = 'ALU_ANODES_UNIT';


INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_HAS_CARBON_PERCENT',
           'Da li imaš podatak o procentu (%) ugljika u anodama?',
           NULL,
           'ALU_ANODES_INPUT',
           'SINGLE_CHOICE',
           3
       );

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES', 'Da', 1
FROM question q
WHERE q.code = 'ALU_HAS_CARBON_PERCENT';

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NO', 'Ne', 2
FROM question q
WHERE q.code = 'ALU_HAS_CARBON_PERCENT';


INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_PRODUCT_TYPE',
           'Koji tip aluminijskog proizvoda?',
           'Odaberite jednu opciju:',
           'ALU_PRODUCT_TYPE',
           'SINGLE_CHOICE',
           1
       );


INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'WIRE_7605', 'Žica (7605)', 1
FROM question q
WHERE q.code = 'ALU_PRODUCT_TYPE';

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'PLATES_7606', 'Limovi (7606)', 2
FROM question q
WHERE q.code = 'ALU_PRODUCT_TYPE';

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'FOIL_7607', 'Folije (7607)', 3
FROM question q
WHERE q.code = 'ALU_PRODUCT_TYPE';

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'PROFILES_7610', 'Profili / šine / konstrukcije (7610...)', 4
FROM question q
WHERE q.code = 'ALU_PRODUCT_TYPE';

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'TUBES_FITTINGS_7608_7609', 'Cijevi / fitinzi (7608, 7609)', 5
FROM question q
WHERE q.code = 'ALU_PRODUCT_TYPE';

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'OTHER_7616', 'Drugi aluminijski artikli (7616)', 6
FROM question q
WHERE q.code = 'ALU_PRODUCT_TYPE';