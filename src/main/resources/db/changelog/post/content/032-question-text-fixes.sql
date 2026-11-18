-- Question text fixes approved by the user on 2026-11-17 (Bosnian base text + English translation).
-- Only display texts change; question / option codes, stored answers and routing are unchanged.

-- 1) Aluminium products fuel questions: cutting, welding and finishing are outside the system
--    boundary. Source: IR 2025/2547 Annex I point 3.18.2 (p. 26): "...combustion of fuels and
--    process emissions from flue gas treatment, excluding the following processes: cutting, welding
--    and finishing of aluminium products."
UPDATE question
SET label = 'Molimo navedite vrste i količine goriva korištenih u procesima obrade (zagrijavanje, peći, termička obrada, livenje itd.). Ne uključujte rezanje, zavarivanje i završnu obradu.'
WHERE code = 'ALU_PRODUCTS_FUEL_ENTRY';

UPDATE question
SET label = 'Molimo navedite vrste i količine goriva korištenih u preostalim procesima obrade (zagrijavanje, peći, termička obrada, livenje itd.). Ne uključujte rezanje, zavarivanje i završnu obradu.'
WHERE code = 'ALU_PRODUCTS_REMAINING_FUEL_ENTRY';

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en',
       'Please list the types and quantities of fuel used in the processing steps (heating, furnaces, heat treatment, casting etc.). Do not include cutting, welding and finishing.',
       'For each fuel: fuel type, quantity, unit. Use the add button to add more fuels.'
FROM question q WHERE q.code = 'ALU_PRODUCTS_FUEL_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en',
       'Please list the types and quantities of fuel used in the remaining processing steps (heating, furnaces, heat treatment, casting etc.). Do not include cutting, welding and finishing.',
       'For each fuel: fuel type, quantity, unit. Use the add button to add more fuels.'
FROM question q WHERE q.code = 'ALU_PRODUCTS_REMAINING_FUEL_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

-- 2) Wrong reference "Section 2 of Annex III": Annex III of Regulation (EU) 2023/956 lists the
--    third countries and territories outside the scope (CBAM-R consolidated, Annex III). The CBAM
--    goods and their CN codes are listed in Annex I of Regulation (EU) 2023/956; IR 2025/2547
--    Annex II point 2 Table 1 assigns "each CN code listed in Annex I to Regulation (EU) 2023/956"
--    to an aggregated goods category.
UPDATE question_option o
SET label = 'Ne (Aluminijski proizvodi se proizvode isključivo iz poluproizvoda od aluminija ili aluminijskih proizvoda koji već spadaju pod CN kodove navedene u Prilogu I Uredbe (EU) 2023/956.)'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT' AND o.code = 'NO_SEMI_FINISHED_ONLY';

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'No (aluminium products are produced exclusively from aluminium semi-finished products or aluminium products already covered by the CN codes listed in Annex I to Regulation (EU) 2023/956.)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT' AND o.code = 'NO_SEMI_FINISHED_ONLY'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

-- 3) Soda ash (Na2CO3) in Bosnian: "kalcinirana soda (natrijev karbonat)" (user decision 2026-11-17).
--    English keeps "soda ash" (IR 2025/2547 Annex I 3.17.2: "from soda ash or limestone").
UPDATE question
SET label = 'Količina kalcinirane sode (natrijev karbonat) (t)',
    help_text = 'Potrošena količina kalcinirane sode (natrijev karbonat, Na2CO3) u izvještajnom periodu, u tonama (t).'
WHERE code = 'ALU_FLUE_GAS_SODA_ASH_QTY';

UPDATE question
SET label = 'Da li vaš proces proizvodnje aluminija koristi kalciniranu sodu (natrijev karbonat) ili krečnjak za čišćenje dimnih plinova?',
    help_text = 'Označite sve što se koristi u ovom proizvodnom procesu (moguće je odabrati i kalciniranu sodu i krečnjak). Za svaki odabrani materijal unesite potrošenu količinu u tonama (t).'
WHERE code = 'ALU_FLUE_GAS_TREATMENT';

UPDATE question_option o
SET label = 'Kalcinirana soda (natrijev karbonat)'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_FLUE_GAS_TREATMENT' AND o.code = 'SODA_ASH';

UPDATE question_option o
SET label = 'Kalcinirana soda (natrijev karbonat) i krečnjak'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_FLUE_GAS_TREATMENT' AND o.code = 'SODA_ASH_AND_LIMESTONE';
