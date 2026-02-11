-- =============================================================================
-- Aluminium products flow: next steps after "Koji tip aluminijskog proizvoda?"
-- (Unwrought input question + precursors step for "Ne". More steps can be added here.)
-- =============================================================================

-- After "Koji tip aluminijskog proizvoda?" (ALU_PRODUCT_TYPE), ask whether unwrought aluminium
-- is used as input in this installation. Then continue to FUEL_INPUT or precursors step.

-- New step: question + options
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_PRODUCTS_UNWROUGHT_INPUT',
           'Da li u ovoj instalaciji koristite neobrađeni aluminij (unwrought aluminium) kao ulazni materijal za proizvodnju aluminijskih proizvoda?',
           'Odaberite jednu opciju:',
           'ALU_PRODUCTS_UNWROUGHT_INPUT',
           'SINGLE_CHOICE',
           1
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NO_SEMI_FINISHED_ONLY', 'Ne (Aluminijski proizvodi se proizvode isključivo iz poluproizvoda od aluminija ili aluminijskih proizvoda koji već spadaju pod CN kodove navedene u Odjeljku 2 Priloga III.)', 1
FROM question q
WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES_OWN_PRODUCTION', 'Da, vlastita proizvodnja', 2
FROM question q
WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES_EXTERNAL_SUPPLIERS', 'Da, kupljen od eksternih dobavljača', 3
FROM question q
WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

-- Mark as routing question
UPDATE question SET is_routing = true WHERE code = 'ALU_PRODUCTS_UNWROUGHT_INPUT';

-- Reroute ALU_PRODUCT_TYPE: all product-type options -> ALU_PRODUCTS_UNWROUGHT_INPUT (instead of FUEL_INPUT)
UPDATE step_route_rule
SET to_step_code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
WHERE from_step_code = 'ALU_PRODUCT_TYPE';

-- From unwrought step: "Ne" -> ALU_PRODUCTS_PRECURSORS; "Da" options -> FUEL_INPUT
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCTS_UNWROUGHT_INPUT', q.id, o.id, NULL, 'ALU_PRODUCTS_PRECURSORS', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'NO_SEMI_FINISHED_ONLY'
WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT';

-- "Da, vlastita proizvodnja" -> step: do you already have calculated embedded emissions?
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCTS_UNWROUGHT_INPUT', q.id, o.id, NULL, 'ALU_OWN_EMBEDDED_EMISSIONS', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'YES_OWN_PRODUCTION'
WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT';

-- "Da, kupljen od eksternih dobavljača" -> step: do you have data on embedded emissions?
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCTS_UNWROUGHT_INPUT', q.id, o.id, NULL, 'ALU_EXTERNAL_EMBEDDED_DATA', 2
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'YES_EXTERNAL_SUPPLIERS'
WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT';

-- Default next step: after product type -> unwrought step; after unwrought -> FUEL_INPUT (fallback)
INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_PRODUCT_TYPE', 'ALU_PRODUCTS_UNWROUGHT_INPUT'),
    ('ALU_PRODUCTS_UNWROUGHT_INPUT', 'FUEL_INPUT')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- =============================================================================
-- "Da, vlastita proizvodnja" path: do you already have calculated embedded emissions?
-- =============================================================================
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_OWN_EMBEDDED_EMISSIONS',
           'Da li imate već izračunate ugrađene emisije neobrađenog aluminija?',
           'Odaberite jednu opciju:',
           'ALU_OWN_EMBEDDED_EMISSIONS',
           'SINGLE_CHOICE',
           1
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES', 'DA', 1
FROM question q
WHERE q.code = 'ALU_OWN_EMBEDDED_EMISSIONS'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NO', 'NE', 2
FROM question q
WHERE q.code = 'ALU_OWN_EMBEDDED_EMISSIONS'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

UPDATE question SET is_routing = true WHERE code = 'ALU_OWN_EMBEDDED_EMISSIONS';

-- DA (have calculated emissions) -> shared "Kolike su emisije?" then Unesi količinu (kg); NE -> Kako je proizveden?
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_OWN_EMBEDDED_EMISSIONS', q.id, o.id, NULL, 'ALU_EXTERNAL_EMBEDDED_VALUE', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'YES'
WHERE q.code = 'ALU_OWN_EMBEDDED_EMISSIONS';

-- NE (no calculated emissions) -> Kako je proizveden taj unwrought aluminij? (Primarni/Sekundarni/Oba)
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_OWN_EMBEDDED_EMISSIONS', q.id, o.id, NULL, 'ALU_UNWROUGHT', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'NO'
WHERE q.code = 'ALU_OWN_EMBEDDED_EMISSIONS';

INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_OWN_EMBEDDED_EMISSIONS', 'FUEL_INPUT')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- Osiguraj da ALU_UNWROUGHT NIKAD ne vodi direktno u ALU_PRODUCTS_PRECURSORS.
-- (Products flow: NE + Primary ide ALU_UNWROUGHT -> ALU_DATA -> ... -> elektrika -> SABIRNA_TACKA -> tek onda prekursori.)
DELETE FROM step_route_rule
WHERE from_step_code = 'ALU_UNWROUGHT' AND to_step_code = 'ALU_PRODUCTS_PRECURSORS';

-- =============================================================================
-- "Da, kupljen od eksternih dobavljača" path: do you have data on embedded emissions?
-- =============================================================================
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_EXTERNAL_EMBEDDED_DATA',
           'Da li imate podatke o ugrađenim emisijama neobrađenog aluminija?',
           'Odaberite jednu opciju:',
           'ALU_EXTERNAL_EMBEDDED_DATA',
           'SINGLE_CHOICE',
           1
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES', 'DA', 1
FROM question q
WHERE q.code = 'ALU_EXTERNAL_EMBEDDED_DATA'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NO', 'NE', 2
FROM question q
WHERE q.code = 'ALU_EXTERNAL_EMBEDDED_DATA'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

UPDATE question SET is_routing = true WHERE code = 'ALU_EXTERNAL_EMBEDDED_DATA';

-- DA (have data) -> step to enter emissions value (kgCO2e/kg); NE (no data) -> precursors step
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_EXTERNAL_EMBEDDED_DATA', q.id, o.id, NULL, 'ALU_EXTERNAL_EMBEDDED_VALUE', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'YES'
WHERE q.code = 'ALU_EXTERNAL_EMBEDDED_DATA';

-- NE (no data) -> enter quantity of purchased unwrought aluminum (kg), then precursors
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_EXTERNAL_EMBEDDED_DATA', q.id, o.id, NULL, 'ALU_EXTERNAL_PURCHASED_QTY', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'NO'
WHERE q.code = 'ALU_EXTERNAL_EMBEDDED_DATA';

INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_EXTERNAL_EMBEDDED_DATA', 'FUEL_INPUT')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- =============================================================================
-- JEDAN korak "Kolike su emisije?" za OBA puta (nema duplikata):
--   Imate već izračunate ugrađene emisije? DA -> ovdje
--   Imate podatke o ugrađenim emisijama? DA -> ovdje
-- Zatim: Unesi količinu neobrađenog aluminija (kg) -> Prekursori -> COMPLETE
-- =============================================================================
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_EXTERNAL_EMBEDDED_VALUE',
           'Kolike su emisije?',
           'Unesite vrijednost u kgCO2e/kg',
           'ALU_EXTERNAL_EMBEDDED_VALUE',
           'VALUE',
           1
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

-- Nakon unosa emisija -> Unesi količinu neobrađenog aluminija (kg)
INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_EXTERNAL_EMBEDDED_VALUE', 'ALU_EXTERNAL_PURCHASED_QTY')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- =============================================================================
-- Enter quantity of purchased unwrought aluminum (kg)
-- =============================================================================
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_EXTERNAL_PURCHASED_QTY',
           'Unesi količinu neobrađenog aluminija',
           'Unesite vrijednost u kg',
           'ALU_EXTERNAL_PURCHASED_QTY',
           'VALUE',
           1
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

-- After quantity (kg) -> precursors step to enter type, quantity, embedded emissions per precursor
INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_EXTERNAL_PURCHASED_QTY', 'ALU_PRODUCTS_PRECURSORS')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- =============================================================================
-- Precursors step: when user selects "Ne" (NO_SEMI_FINISHED_ONLY)
-- =============================================================================
-- Each entry stored as one calculation_answer row, value_text = JSON:
-- {"vrsta":"...","kolicina":"...","ugradjene_emisije":"..."}. Multiple rows allowed.

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_PRECURSOR_ENTRY',
           'Unesite vrstu, količinu, ugrađene emisije aluminijskih prekursora',
           'Za svaki prekursor: vrsta, količina, ugrađene emisije. Koristite "+ Dodaj" za više unosa.',
           'ALU_PRODUCTS_PRECURSORS',
           'VALUE',
           1
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

-- After precursors step -> alloying elements question
INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_PRODUCTS_PRECURSORS', 'ALU_PRODUCTS_ALLOYING')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- =============================================================================
-- After precursors: are alloying elements added AFTER unwrought production (>5%)?
-- =============================================================================
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_PRODUCTS_ALLOYING',
           'Da li se legirajući elementi dodaju NAKON proizvodnje neobrađenog aluminija (npr. tokom livenja, izrade legura, forminga) i da li je njihov udio veći od 5%?',
           'Odaberite jednu opciju:',
           'ALU_PRODUCTS_ALLOYING',
           'SINGLE_CHOICE',
           1
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES', 'DA', 1
FROM question q
WHERE q.code = 'ALU_PRODUCTS_ALLOYING'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NO', 'NE', 2
FROM question q
WHERE q.code = 'ALU_PRODUCTS_ALLOYING'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

UPDATE question SET is_routing = true WHERE code = 'ALU_PRODUCTS_ALLOYING';

-- DA -> enter alloying percentage, then fuel input step
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCTS_ALLOYING', q.id, o.id, NULL, 'ALU_PRODUCTS_ALLOYING_PERCENT', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'YES'
WHERE q.code = 'ALU_PRODUCTS_ALLOYING';

-- NE -> skip percentage, go directly to fuel input step
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCTS_ALLOYING', q.id, o.id, NULL, 'ALU_PRODUCTS_FUEL_INPUT', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'NO'
WHERE q.code = 'ALU_PRODUCTS_ALLOYING';

INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_PRODUCTS_ALLOYING', 'ALU_PRODUCTS_FUEL_INPUT')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- =============================================================================
-- DA: enter alloying elements percentage
-- =============================================================================
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_PRODUCTS_ALLOYING_PERCENT',
           'Koliki je udio legirajućih elemenata dodatih nakon proizvodnje neobrađenog aluminija',
           'Unesite vrijednost u %',
           'ALU_PRODUCTS_ALLOYING_PERCENT',
           'VALUE',
           1
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

-- After percentage -> fuel input step
INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_PRODUCTS_ALLOYING_PERCENT', 'ALU_PRODUCTS_FUEL_INPUT')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- =============================================================================
-- Fuel input for aluminium products processing
-- (vrsta goriva, količina, jedinica – za zagrijavanje, peći, termička obrada, livenje, itd.)
-- =============================================================================
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_PRODUCTS_FUEL_ENTRY',
           'Molimo navedite vrste goriva i količine goriva korištene u procesima obrade (zagrijavanje, peći, termička obrada, livenje, zavarivanje, završna obrada itd).',
           'Za svako gorivo: vrsta goriva, količina, jedinica. Koristite "+ ADD ANOTHER FUEL" za više unosa.',
           'ALU_PRODUCTS_FUEL_INPUT',
           'VALUE',
           1
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

-- ALU_PRODUCTS_FUEL_INPUT ide NORMALNOM putanjom kao unwrought primary: goriva → tip anoda → anode → PFC → flue gas
-- → Odakle dolazi električna energija? → grid/own/ppa → tek onda SABIRNA_TACKA → precursors.
DELETE FROM step_route_rule WHERE from_step_code = 'ALU_PRODUCTS_FUEL_INPUT' AND to_step_code = 'SABIRNA_TACKA';
INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_PRODUCTS_FUEL_INPUT', 'ALU_ANODE_TYPE')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- =============================================================================
-- REMAINING FUEL INPUT (drugi prolaz, nakon precursors + alloying)
-- Zaseban korak da se NE brišu goriva iz prvog prolaza.
-- =============================================================================
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_PRODUCTS_REMAINING_FUEL_ENTRY',
           'Molimo navedite vrste goriva i količine goriva korištene u preostalim procesima obrade (zagrijavanje, peći, termička obrada, livenje, zavarivanje, završna obrada itd).',
           'Za svako gorivo: vrsta goriva, količina, jedinica. Koristite "+ ADD ANOTHER FUEL" za više unosa.',
           'ALU_PRODUCTS_REMAINING_FUEL_INPUT',
           'VALUE',
           1
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

-- Alloying → remaining fuel input (umjesto ALU_PRODUCTS_FUEL_INPUT)
UPDATE step_route_rule SET to_step_code = 'ALU_PRODUCTS_REMAINING_FUEL_INPUT'
WHERE from_step_code = 'ALU_PRODUCTS_ALLOYING' AND to_step_code = 'ALU_PRODUCTS_FUEL_INPUT';

-- Alloying percent → remaining fuel input
INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_PRODUCTS_ALLOYING_PERCENT', 'ALU_PRODUCTS_REMAINING_FUEL_INPUT')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- Remaining fuel → electricity (direktno, bez anode/PFC/flue gas)
INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_PRODUCTS_REMAINING_FUEL_INPUT', 'ALU_ELECTRICITY_SOURCE')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- =============================================================================
-- SABIRNA TACKA (collection / convergence point)
-- NOT displayed on the frontend. Has NO questions. Acts as a routing hub that
-- checks answers from earlier steps (cross-step routing rules) to determine
-- where to send the user next.
--
-- All 4 electricity terminal steps converge here instead of going to COMPLETE.
-- =============================================================================

-- Reroute the 4 electricity terminal steps: -> SABIRNA_TACKA instead of COMPLETE
UPDATE default_next_step SET to_step_code = 'SABIRNA_TACKA' WHERE from_step_code = 'ALU_GRID_CONSUMPTION';
UPDATE default_next_step SET to_step_code = 'SABIRNA_TACKA' WHERE from_step_code = 'ALU_OWN_PLANT_CONSUMPTION';
UPDATE default_next_step SET to_step_code = 'SABIRNA_TACKA' WHERE from_step_code = 'ALU_PPA_EMISSION_FACTOR_AND_CONSUMPTION';
UPDATE default_next_step SET to_step_code = 'SABIRNA_TACKA' WHERE from_step_code = 'ALU_PPA_CONSUMPTION_ONLY';

-- Default fallback from SABIRNA_TACKA -> COMPLETE (if no routing rule matches)
INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('SABIRNA_TACKA', 'COMPLETE')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;

-- =============================================================================
-- Rutiranje na SABIRNA_TACKA: enum u Javi odabere koji red vrijedi (po value_text_equals = flowCode);
-- to_step_code se uzima iz tog reda. Bez nove kolone – koristi se value_text_equals.
-- Vidi: com.cbam.backend.common.flow.SabirnaTackaFlow
-- =============================================================================

-- value_text_equals = flowCode iz enuma (identifikator rute); enum odabere koji red, to_step_code iz reda
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'SABIRNA_TACKA', (SELECT id FROM question WHERE code = 'ALU_DECLARATION_PRODUCT' LIMIT 1), NULL, 'ALU_PRODUCTS_OWN_BOTH_SECOND_PASS', 'ALU_PRODUCTS_PRECURSORS', 0
WHERE NOT EXISTS (SELECT 1 FROM step_route_rule WHERE from_step_code = 'SABIRNA_TACKA' AND value_text_equals = 'ALU_PRODUCTS_OWN_BOTH_SECOND_PASS');

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'SABIRNA_TACKA', (SELECT id FROM question WHERE code = 'ALU_DECLARATION_PRODUCT' LIMIT 1), NULL, 'ALU_PRODUCTS_OWN_BOTH_FIRST_PASS', 'ALU_SECONDARY_UNWROUGHT_SOURCES', 1
WHERE NOT EXISTS (SELECT 1 FROM step_route_rule WHERE from_step_code = 'SABIRNA_TACKA' AND value_text_equals = 'ALU_PRODUCTS_OWN_BOTH_FIRST_PASS');

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'SABIRNA_TACKA', (SELECT id FROM question WHERE code = 'ALU_DECLARATION_PRODUCT' LIMIT 1), NULL, 'ALU_PRODUCTS_OWN_PRIMARY', 'ALU_PRODUCTS_PRECURSORS', 2
WHERE NOT EXISTS (SELECT 1 FROM step_route_rule WHERE from_step_code = 'SABIRNA_TACKA' AND value_text_equals = 'ALU_PRODUCTS_OWN_PRIMARY');

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'SABIRNA_TACKA', (SELECT id FROM question WHERE code = 'ALU_DECLARATION_PRODUCT' LIMIT 1), NULL, 'ALU_PRODUCTS_OWN_SECONDARY', 'ALU_PRODUCTS_PRECURSORS', 3
WHERE NOT EXISTS (SELECT 1 FROM step_route_rule WHERE from_step_code = 'SABIRNA_TACKA' AND value_text_equals = 'ALU_PRODUCTS_OWN_SECONDARY');

-- Products flow: drugi prolaz kroz SABIRNA_TACKA (nakon precursors + druga el. energija) → additional questions
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'SABIRNA_TACKA', (SELECT id FROM question WHERE code = 'ALU_DECLARATION_PRODUCT' LIMIT 1), NULL, 'ALU_PRODUCTS_ADDITIONAL', 'ALU_UNWROUGHT_ADDITIONAL', 4
WHERE NOT EXISTS (SELECT 1 FROM step_route_rule WHERE from_step_code = 'SABIRNA_TACKA' AND value_text_equals = 'ALU_PRODUCTS_ADDITIONAL');

-- Unwrought CN 7601: nakon jedine el. energije → additional questions
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'SABIRNA_TACKA', (SELECT id FROM question WHERE code = 'ALU_DECLARATION_PRODUCT' LIMIT 1), NULL, 'ALU_UNWROUGHT_DIRECT', 'ALU_UNWROUGHT_ADDITIONAL', 5
WHERE NOT EXISTS (SELECT 1 FROM step_route_rule WHERE from_step_code = 'SABIRNA_TACKA' AND value_text_equals = 'ALU_UNWROUGHT_DIRECT');

-- =============================================================================
-- Dodatna pitanja za neobrađeni aluminij – prikazuju se i za products (nakon
-- drugog prolaza el. energije) i za unwrought CN 7601 (nakon jednog prolaza).
-- Rutira se preko SabirnaTackaFlow.ALU_PRODUCTS_ADDITIONAL ili ALU_UNWROUGHT_DIRECT.
-- =============================================================================
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_SCRAP_TONNES',
           'Tona otpada (scrapa) korištenih za proizvodnju 1 tone neobrađenog aluminijskog proizvoda',
           'Unesite vrijednost u tonama',
           'ALU_UNWROUGHT_ADDITIONAL',
           'VALUE',
           1
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_SCRAP_PRE_CONSUMER_PCT',
           'Postotak otpada koji je pre-potrošački otpad (pre-consumer scrap)',
           'Unesite vrijednost u %',
           'ALU_UNWROUGHT_ADDITIONAL',
           'VALUE',
           2
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES (
           'ALU_OTHER_ELEMENTS_PCT',
           'Ako ukupni sadržaj elemenata osim aluminija prelazi 1%, ukupni postotak takvih elemenata',
           'Unesite vrijednost u % (ostavite prazno ili 0 ako je ≤ 1%)',
           'ALU_UNWROUGHT_ADDITIONAL',
           'VALUE',
           3
       )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

-- Nakon dodatnih pitanja -> COMPLETE
INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('ALU_UNWROUGHT_ADDITIONAL', 'COMPLETE')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;
