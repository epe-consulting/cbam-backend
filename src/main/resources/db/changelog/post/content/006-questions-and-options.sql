-- ========== Consolidated migration: 006–020 ==========
--
-- =============================================================================
-- FROM: 006-question-data.sql
-- =============================================================================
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
--
-- =============================================================================
-- FROM: 007-question-data-1.sql
-- =============================================================================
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
SELECT q.id, 'BOTH', 'Oba', 3
FROM question q
WHERE q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD'
    ON CONFLICT (question_id, code) DO UPDATE
                                           SET label = EXCLUDED.label,
                                           sort_order = EXCLUDED.sort_order;

-- When "Sekundarni aluminij" is selected: Do you use unwrought aluminium from other sources besides scrap in secondary melting?
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_SECONDARY_UNWROUGHT_SOURCES',
        'Da li u procesu sekundarnog topljenja koristite neobrađeni aluminij (unwrought aluminium) iz drugih izvora, osim aluminijskog otpada (scrap)?',
        'Odaberite Da ili Ne.',
        'ALU_SECONDARY_UNWROUGHT_SOURCES',
        'SINGLE_CHOICE',
        1
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES', 'Da', 1
FROM question q WHERE q.code = 'ALU_SECONDARY_UNWROUGHT_SOURCES'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NO', 'Ne', 2
FROM question q WHERE q.code = 'ALU_SECONDARY_UNWROUGHT_SOURCES'
ON CONFLICT (question_id, code) DO NOTHING;

-- When "Da" on secondary unwrought sources: quantity of unwrought aluminium from other sources (tonnes)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_SECONDARY_UNWROUGHT_QTY',
        'Kolika je količina neobrađenog aluminija iz drugih izvora korištena u procesu?',
        'Jedinica: tonne',
        'ALU_SECONDARY_UNWROUGHT_QTY',
        'VALUE',
        1
    )
ON CONFLICT (code) DO NOTHING;

-- After quantity: Do you have data on embedded CO2e emissions for that unwrought aluminium?
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_SECONDARY_EMBEDDED_EMISSIONS',
        'Da li imate podatak o ugrađenim (embedded) emisijama CO₂e tog neobrađenog aluminija?',
        'Odaberite Da ili Ne.',
        'ALU_SECONDARY_EMBEDDED_EMISSIONS',
        'SINGLE_CHOICE',
        1
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES', 'Da', 1
FROM question q WHERE q.code = 'ALU_SECONDARY_EMBEDDED_EMISSIONS'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NO', 'Ne', 2
FROM question q WHERE q.code = 'ALU_SECONDARY_EMBEDDED_EMISSIONS'
ON CONFLICT (question_id, code) DO NOTHING;

-- When "Da" on embedded emissions: enter value of embedded CO2e (kgCO2e/kg)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE',
        'Navesti vrijednost ugrađenih emisija (embedded) CO2e, spomenutog neobrađenog aluminija',
        'Unesite vrijednost. Jedinica: kgCO2e/kg',
        'ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE',
        'VALUE',
        1
    )
ON CONFLICT (code) DO NOTHING;

-- After embedded emissions value: Does final product of secondary melting contain >5% alloying elements?
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_SECONDARY_ALLOYING_ELEMENTS',
        'Da li krajnji proizvod sekundarnog topljenja sadrži više od 5% legirajućih elemenata (alloying elements)?',
        'Odaberite Da (>5%) ili Ne (≤5%).',
        'ALU_SECONDARY_ALLOYING_ELEMENTS',
        'SINGLE_CHOICE',
        1
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES', 'Da (> 5 %)', 1
FROM question q WHERE q.code = 'ALU_SECONDARY_ALLOYING_ELEMENTS'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NO', 'Ne (≤ 5 %)', 2
FROM question q WHERE q.code = 'ALU_SECONDARY_ALLOYING_ELEMENTS'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

-- When "Da (> 5 %)" on alloying: What is the proportion of alloying elements in the final product?
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_SECONDARY_ALLOYING_PERCENT',
        'Koliki je udio legirajućih elemenata u konačnom proizvodu?',
        'Unesite udio u postotku (%).',
        'ALU_SECONDARY_ALLOYING_PERCENT',
        'VALUE',
        1
    )
ON CONFLICT (code) DO NOTHING;

-- Secondary melting fuel input: list activities and collect fuel type, quantity, unit (same pattern as FUEL_INPUT)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_SECONDARY_FUEL_STEP_LABEL',
        'Molimo navedite vrste goriva i količine goriva korištene za sljedeće aktivnosti: sušenje i predgrijavanje sirovina, topljenje u pećima, predtretman otpada (de-coating, de-oiling), sagorijevanje povezanih ostataka, livenje ingota, billeta ili slabova. Na sljedeći način: Vrsta goriva. Količina. Jedinica.',
        NULL,
        'ALU_SECONDARY_FUEL_INPUT',
        'VALUE',
        0
    )
ON CONFLICT (code) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('ALU_SECONDARY_FUEL_TYPE', 'Vrsta goriva', NULL, 'ALU_SECONDARY_FUEL_INPUT', 'SINGLE_CHOICE', 1)
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('ALU_SECONDARY_FUEL_QTY', 'Količina', NULL, 'ALU_SECONDARY_FUEL_INPUT', 'VALUE', 2)
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('ALU_SECONDARY_FUEL_UNIT', 'Jedinica', NULL, 'ALU_SECONDARY_FUEL_INPUT', 'VALUE', 3)
ON CONFLICT (code) DO NOTHING;

-- Secondary fuel – related activities (skimmings, slag): same format (vrsta goriva, količina, jedinica)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_SECONDARY_FUEL_RELATED_STEP_LABEL',
        'Molimo navedite vrste goriva i količine goriva korištene u povezanim aktivnostima, uključujući: obradu skimmings-a; obradu i oporabu šljake. Na sljedeći način: Vrsta goriva. Količina. Jedinica.',
        NULL,
        'ALU_SECONDARY_FUEL_RELATED',
        'VALUE',
        0
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('ALU_SECONDARY_FUEL_RELATED_TYPE', 'Vrsta goriva', NULL, 'ALU_SECONDARY_FUEL_RELATED', 'SINGLE_CHOICE', 1)
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('ALU_SECONDARY_FUEL_RELATED_QTY', 'Količina', NULL, 'ALU_SECONDARY_FUEL_RELATED', 'VALUE', 2)
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('ALU_SECONDARY_FUEL_RELATED_UNIT', 'Jedinica', NULL, 'ALU_SECONDARY_FUEL_RELATED', 'VALUE', 3)
ON CONFLICT (code) DO NOTHING;

--
-- =============================================================================
-- FROM: 008-question-data-2.sql
-- =============================================================================
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('ALU_DATA_AVAILABILITY', 'Kakve podatke korisnik ima?', 'Odaberite jednu opciju:', 'ALU_DATA', 'SINGLE_CHOICE', 1)
    ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, v.code, v.label, v.sort_order
FROM question q
         JOIN (VALUES
                   ('HAS_REAL_INPUTS', 'Imam stvarne podatke o gorivima, anoda, električnoj energiji itd.', 1),
                   ('HAS_EMISSIONS_ONLY', 'Nemam detalje, ali imam već izračunate emisije (npr. iz lokalnog ETS-a ili interne MRV šeme)', 2)
) AS v(code, label, sort_order)
              ON TRUE
WHERE q.code = 'ALU_DATA_AVAILABILITY'
    ON CONFLICT (question_id, code) DO NOTHING;


-- Fuel step heading (displayed above the fuel form; label only, no answer collected)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('FUEL_STEP_LABEL', 'Unesite sva goriva potrošena.', NULL, 'FUEL_INPUT', 'VALUE', 0)
    ON CONFLICT (code) DO NOTHING;

-- Vrsta goriva (dropdown)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('FUEL_TYPE', 'Vrsta goriva', NULL, 'FUEL_INPUT', 'SINGLE_CHOICE', 1)
    ON CONFLICT (code) DO NOTHING;
-- Options for fuel type come from emission_factors lookups (sector/subsector/name/denominator), not question_option.

-- Količina (unos vrijednosti)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('FUEL_QTY', 'Količina', NULL, 'FUEL_INPUT', 'VALUE', 2)
    ON CONFLICT (code) DO NOTHING;


-- Jedinica
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('FUEL_UNIT', 'Jedinica', NULL, 'FUEL_INPUT', 'VALUE', 3)
    ON CONFLICT (code) DO NOTHING;
--
-- =============================================================================
-- FROM: 009-question-data-3.sql
-- =============================================================================
-- 4) Anode: ALU_ANODES_QTY already inserted above with step ALU_ANODES_INPUT; skip duplicate with ALU_ANODES.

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

-- Grid consumption (when user chose "Iz mreže"): amount + unit (kWh / MWh)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_GRID_CONSUMPTION_AMOUNT',
        'Unos potrošnje iz mreže (kWh)',
        'Unesite potrošnju električne energije iz mreže u kWh.',
        'ALU_GRID_CONSUMPTION',
        'VALUE',
        1
    )
ON CONFLICT (code) DO NOTHING;

-- Own power plant fuel type (when user chose "Sopstvena elektrana u okviru postrojenja")
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_OWN_PLANT_FUEL_TYPE',
        'Tip goriva u sopstvenoj elektrani:',
        'Odaberite vrstu goriva koje koristi vaša sopstvena elektrana.',
        'ALU_OWN_PLANT_FUEL_TYPE',
        'SINGLE_CHOICE',
        1
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'COAL', 'Ugalj', 1
FROM question q WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NATURAL_GAS', 'Prirodni gas', 2
FROM question q WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'FUEL_OIL', 'Loz ulje', 3
FROM question q WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'MAZUT', 'Mazut', 4
FROM question q WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'BIOMASS', 'Biomasa', 5
FROM question q WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'BIOGAS', 'Biogas', 6
FROM question q WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'RENEWABLES', 'Obnovljivi izvori (solari, vjetrnoelektrana, hidroelektrana)', 7
FROM question q WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE'
ON CONFLICT (question_id, code) DO NOTHING;

-- Own power plant consumption (after "Tip goriva"): potrošnja u kWh
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_OWN_PLANT_CONSUMPTION_AMOUNT',
        'Unesi potrošnju iz sopstvene elektrane (kWh)',
        'Unesite potrošnju električne energije iz sopstvene elektrane u kWh.',
        'ALU_OWN_PLANT_CONSUMPTION',
        'VALUE',
        1
    )
ON CONFLICT (code) DO NOTHING;

-- PPA: Do you have a verified emission factor from that PPA? (when user chose "Poseban PPA")
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_PPA_HAS_EMISSION_FACTOR',
        'Da li imaš emision faktor iz tog PPA (verifikovan)?',
        'Odaberite Da ako imate verifikovani emision faktor za PPA; inače Ne.',
        'ALU_PPA_EMISSION_FACTOR',
        'SINGLE_CHOICE',
        1
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'YES', 'Da', 1
FROM question q WHERE q.code = 'ALU_PPA_HAS_EMISSION_FACTOR'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'NO', 'Ne', 2
FROM question q WHERE q.code = 'ALU_PPA_HAS_EMISSION_FACTOR'
ON CONFLICT (question_id, code) DO NOTHING;

-- PPA "Da": Unos emision faktora i potrošnja (emission factor kgCO2/kWh + consumption kWh)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_PPA_EF_VALUE',
        'Emisioni faktor (kgCO2/kWh)',
        'Unesite emisioni faktor iz PPA. Jedinica: kgCO2/kWh.',
        'ALU_PPA_EMISSION_FACTOR_AND_CONSUMPTION',
        'VALUE',
        1
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_PPA_EF_CONSUMPTION',
        'Potrošnja (kWh)',
        'Unesite potrošnju električne energije iz PPA. Jedinica: kWh.',
        'ALU_PPA_EMISSION_FACTOR_AND_CONSUMPTION',
        'VALUE',
        2
    )
ON CONFLICT (code) DO NOTHING;

-- PPA "Ne": Unesi potrošnju (consumption kWh only)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_PPA_CONSUMPTION_ONLY_AMOUNT',
        'Unesi potrošnju (kWh)',
        'Unesite potrošnju električne energije iz PPA. Jedinica: kWh.',
        'ALU_PPA_CONSUMPTION_ONLY',
        'VALUE',
        1
    )
ON CONFLICT (code) DO NOTHING;

--
-- =============================================================================
-- FROM: 010-defra-emission-factors-2025.sql
-- =============================================================================
-- Defra UK Conversion factors 2025: load raw data into temp table, then insert into normalized tables via JOINs.
-- 1) Temp table with flat data
CREATE TEMP TABLE defra_raw (
  sector VARCHAR(255),
  subsector VARCHAR(255),
  subsubsector VARCHAR(255),
  emission_factor_name VARCHAR(255),
  emission_factor_type VARCHAR(255),
  nominator VARCHAR(255),
  denominator VARCHAR(255),
  value DECIMAL(20, 8),
  co2 DECIMAL(20, 8),
  ch4 DECIMAL(20, 8),
  n2o DECIMAL(20, 8),
  hfcs DECIMAL(20, 8),
  pfcs DECIMAL(20, 8),
  sf6 DECIMAL(20, 8),
  nf3 DECIMAL(20, 8),
  description TEXT,
  year INT,
  location VARCHAR(255),
  source_name VARCHAR(255),
  source_url TEXT,
  source_author VARCHAR(255),
  tag1 VARCHAR(255),
  tag2 VARCHAR(255),
  tag3 VARCHAR(255),
  tag4 VARCHAR(255)
);

INSERT INTO defra_raw (sector, subsector, subsubsector, emission_factor_name, emission_factor_type, nominator, denominator, value, co2, ch4, n2o, hfcs, pfcs, sf6, nf3, description, year, location, source_name, source_url, source_author, tag1, tag2, tag3, tag4) VALUES
('Fuels', 'Gaseous fuels', 'Butane', 'Butane', 'Main', 'kgCO2e', 't', 3033.38067, 3029.26, 2.52, 1.60067, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Butane', 'Butane', 'Main', 'kgCO2e', 'L', 1.74533, 1.74296, 0.00144, 0.00092, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Butane', 'Butane', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.24107, 0.24074, 0.0002, 0.00012, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Butane', 'Butane', 'Main', 'kgCO2e', 'kWh', 0.22241, 0.2221, 0.00019, 0.00012, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'CNG', 'CNG', 'Main', 'kgCO2e', 't', 2575.46441, 2570.42, 3.8528, 1.19161, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'CNG', 'CNG', 'Main', 'kgCO2e', 'L', 0.4507, 0.44982, 0.00067, 0.0002, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'CNG', 'CNG', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.2027, 0.20229, 0.00031, 0.0001, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'CNG', 'CNG', 'Main', 'kgCO2e', 'kWh', 0.18296, 0.18259, 0.00028, 0.00009, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'LNG', 'LNG', 'Main', 'kgCO2e', 't', 2603.30441, 2598.26, 3.8528, 1.19161, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'LNG', 'LNG', 'Main', 'kgCO2e', 'L', 1.17797, 1.17568, 0.00175, 0.00054, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'LNG', 'LNG', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.20489, 0.20448, 0.00031, 0.0001, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'LNG', 'LNG', 'Main', 'kgCO2e', 'kWh', 0.18494, 0.18457, 0.00028, 0.00009, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'LPG', 'LPG', 'Main', 'kgCO2e', 't', 2939.36095, 2935.18, 2.5536, 1.62735, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'LPG', 'LPG', 'Main', 'kgCO2e', 'L', 1.55713, 1.55491, 0.00136, 0.00086, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'LPG', 'LPG', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.23032, 0.22999, 0.0002, 0.00012, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'LPG', 'LPG', 'Main', 'kgCO2e', 'kWh', 0.2145, 0.21419, 0.00019, 0.00012, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas', 'Natural gas', 'Main', 'kgCO2e', 't', 2575.46441, 2570.42, 3.8528, 1.19161, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas', 'Natural gas', 'Main', 'kgCO2e', 'm^3', 2.06672, 2.0627, 0.00307, 0.00095, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas', 'Natural gas', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.2027, 0.20229, 0.00031, 0.0001, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas', 'Natural gas', 'Main', 'kgCO2e', 'kWh', 0.18296, 0.18259, 0.00028, 0.00009, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas (100% mineral blend)', 'Natural gas (100% mineral blend)', 'Main', 'kgCO2e', 't', 2603.30441, 2598.26, 3.8528, 1.19161, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas (100% mineral blend)', 'Natural gas (100% mineral blend)', 'Main', 'kgCO2e', 'm^3', 2.08906, 2.08504, 0.00307, 0.00095, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas (100% mineral blend)', 'Natural gas (100% mineral blend)', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.20489, 0.20448, 0.00031, 0.0001, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas (100% mineral blend)', 'Natural gas (100% mineral blend)', 'Main', 'kgCO2e', 'kWh', 0.18494, 0.18457, 0.00028, 0.00009, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'natural gas', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Other petroleum gas', 'Other petroleum gas', 'Main', 'kgCO2e', 't', 2578.24647, 2575.7, 1.3104, 1.23607, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Other petroleum gas', 'Other petroleum gas', 'Main', 'kgCO2e', 'L', 0.94442, 0.94348, 0.00048, 0.00045, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Other petroleum gas', 'Other petroleum gas', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.19917, 0.19897, 0.0001, 0.0001, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Other petroleum gas', 'Other petroleum gas', 'Main', 'kgCO2e', 'kWh', 0.18323, 0.18305, 0.00009, 0.00009, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Propane', 'Propane', 'Main', 'kgCO2e', 't', 2997.63233, 2993.4, 2.5872, 1.64513, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Propane', 'Propane', 'Main', 'kgCO2e', 'L', 1.54358, 1.5414, 0.00133, 0.00084, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Propane', 'Propane', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.23258, 0.23225, 0.0002, 0.00012, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Gaseous fuels', 'Propane', 'Propane', 'Main', 'kgCO2e', 'kWh', 0.2141, 0.21381, 0.00018, 0.00012, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation spirit', 'Aviation spirit', 'Main', 'kgCO2e', 't', 3193.6948, 3127.67, 39.5248, 26.5, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation spirit', 'Aviation spirit', 'Main', 'kgCO2e', 'L', 2.33116, 2.28297, 0.02885, 0.01934, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation spirit', 'Aviation spirit', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.25666, 0.25135, 0.00318, 0.00213, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation spirit', 'Aviation spirit', 'Main', 'kgCO2e', 'kWh', 0.24382, 0.23878, 0.00301, 0.00203, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation turbine fuel', 'Aviation turbine fuel', 'Main', 'kgCO2e', 't', 3178.3652, 3149.67, 2.1952, 26.5, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation turbine fuel', 'Aviation turbine fuel', 'Main', 'kgCO2e', 'L', 2.54269, 2.51973, 0.00176, 0.0212, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation turbine fuel', 'Aviation turbine fuel', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.26061, 0.25826, 0.00018, 0.00217, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation turbine fuel', 'Aviation turbine fuel', 'Main', 'kgCO2e', 'kWh', 0.24758, 0.24535, 0.00017, 0.00206, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Burning oil', 'Burning oil', 'Main', 'kgCO2e', 't', 3165.04181, 3149.67, 8.4, 6.97181, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Burning oil', 'Burning oil', 'Main', 'kgCO2e', 'L', 2.54016, 2.52782, 0.00674, 0.00559, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Burning oil', 'Burning oil', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.25975, 0.25849, 0.00069, 0.00057, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Burning oil', 'Burning oil', 'Main', 'kgCO2e', 'kWh', 0.24677, 0.24557, 0.00066, 0.00054, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'Main', 'kgCO2e', 't', 3087.94462, 3048.71, 0.3472, 38.88742, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'Main', 'kgCO2e', 'L', 2.57082, 2.53763, 0.00029, 0.0329, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.25953, 0.2562, 0.00003, 0.0033, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'Main', 'kgCO2e', 'kWh', 0.24411, 0.24098, 0.00002, 0.0031, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel (100% mineral diesel)', 'Diesel (100% mineral diesel)', 'Main', 'kgCO2e', 't', 3203.91143, 3164.33, 0.3472, 39.23423, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel (100% mineral diesel)', 'Diesel (100% mineral diesel)', 'Main', 'kgCO2e', 'L', 2.66155, 2.62818, 0.00029, 0.03308, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel (100% mineral diesel)', 'Diesel (100% mineral diesel)', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.26808, 0.26475, 0.00003, 0.0033, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel (100% mineral diesel)', 'Diesel (100% mineral diesel)', 'Main', 'kgCO2e', 'kWh', 0.25199, 0.24887, 0.00002, 0.00309, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Fuel oil', 'Fuel oil', 'Main', 'kgCO2e', 't', 3228.89019, 3216.38, 5.3872, 7.12299, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Fuel oil', 'Fuel oil', 'Main', 'kgCO2e', 'L', 3.17492, 3.16262, 0.0053, 0.00701, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Fuel oil', 'Fuel oil', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.28523, 0.28413, 0.00047, 0.00063, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Fuel oil', 'Fuel oil', 'Main', 'kgCO2e', 'kWh', 0.26813, 0.26709, 0.00045, 0.0006, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Gas oil', 'Gas oil', 'Main', 'kgCO2e', 't', 3226.57859, 3190, 3.6848, 32.89379, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Gas oil', 'Gas oil', 'Main', 'kgCO2e', 'L', 2.75541, 2.72417, 0.00315, 0.02809, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Gas oil', 'Gas oil', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.27288, 0.26978, 0.00031, 0.00278, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Gas oil', 'Gas oil', 'Main', 'kgCO2e', 'kWh', 0.2565, 0.25359, 0.00029, 0.00261, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Lubricants', 'Lubricants', 'Main', 'kgCO2e', 't', 3180.99992, 3171.09, 3.4272, 6.48272, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Lubricants', 'Lubricants', 'Main', 'kgCO2e', 'L', 2.74934, 2.74078, 0.00296, 0.0056, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Lubricants', 'Lubricants', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.281, 0.28013, 0.0003, 0.00057, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Lubricants', 'Lubricants', 'Main', 'kgCO2e', 'kWh', 0.26414, 0.26332, 0.00028, 0.00054, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Naphtha', 'Naphtha', 'Main', 'kgCO2e', 't', 3142.3789, 3131.33, 3.8192, 7.2297, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Naphtha', 'Naphtha', 'Main', 'kgCO2e', 'L', 2.11894, 2.11149, 0.00258, 0.00487, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Naphtha', 'Naphtha', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.24891, 0.24804, 0.0003, 0.00057, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Naphtha', 'Naphtha', 'Main', 'kgCO2e', 'kWh', 0.23647, 0.23564, 0.00029, 0.00054, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'Main', 'kgCO2e', 't', 2772.97935, 2754.25, 10.8416, 7.88775, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'Main', 'kgCO2e', 'L', 2.06916, 2.05523, 0.00806, 0.00587, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.23181, 0.23026, 0.0009, 0.00065, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'Main', 'kgCO2e', 'kWh', 0.21956, 0.21811, 0.00084, 0.00061, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol (100% mineral petrol)', 'Petrol (100% mineral petrol)', 'Main', 'kgCO2e', 't', 3154.08213, 3135, 11.0432, 8.03893, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol (100% mineral petrol)', 'Petrol (100% mineral petrol)', 'Main', 'kgCO2e', 'L', 2.33984, 2.32567, 0.0082, 0.00597, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol (100% mineral petrol)', 'Petrol (100% mineral petrol)', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.25431, 0.25276, 0.0009, 0.00065, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol (100% mineral petrol)', 'Petrol (100% mineral petrol)', 'Main', 'kgCO2e', 'kWh', 0.24159, 0.24013, 0.00085, 0.00061, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - residual oil', 'Processed fuel oils - residual oil', 'Main', 'kgCO2e', 't', 3228.89019, 3216.38, 5.3872, 7.12299, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - residual oil', 'Processed fuel oils - residual oil', 'Main', 'kgCO2e', 'L', 3.17492, 3.16262, 0.0053, 0.00701, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - residual oil', 'Processed fuel oils - residual oil', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.28523, 0.28413, 0.00047, 0.00063, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - residual oil', 'Processed fuel oils - residual oil', 'Main', 'kgCO2e', 'kWh', 0.26813, 0.26709, 0.00045, 0.0006, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - distillate oil', 'Processed fuel oils - distillate oil', 'Main', 'kgCO2e', 't', 3226.57859, 3190, 3.6848, 32.89379, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - distillate oil', 'Processed fuel oils - distillate oil', 'Main', 'kgCO2e', 'L', 2.75541, 2.72417, 0.00315, 0.02809, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - distillate oil', 'Processed fuel oils - distillate oil', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.27288, 0.26978, 0.00031, 0.00278, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - distillate oil', 'Processed fuel oils - distillate oil', 'Main', 'kgCO2e', 'kWh', 0.2565, 0.25359, 0.00029, 0.00261, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Refinery miscellaneous', 'Refinery miscellaneous', 'Main', 'kgCO2e', 't', 2944.32093, 2933.33, 3.7968, 7.19413, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Refinery miscellaneous', 'Refinery miscellaneous', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.25961, 0.25864, 0.00034, 0.00063, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Refinery miscellaneous', 'Refinery miscellaneous', 'Main', 'kgCO2e', 'kWh', 0.24663, 0.24571, 0.00031, 0.0006, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Waste oils', 'Waste oils', 'Main', 'kgCO2e', 't', 3219.37916, 3171.09, 3.5504, 44.73876, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Waste oils', 'Waste oils', 'Main', 'kgCO2e', 'L', 2.74924, 2.70801, 0.00302, 0.0382, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Waste oils', 'Waste oils', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.27459, 0.27047, 0.0003, 0.00381, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Waste oils', 'Waste oils', 'Main', 'kgCO2e', 'kWh', 0.25641, 0.25256, 0.00028, 0.00357, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine gas oil', 'Marine gas oil', 'Main', 'kgCO2e', 't', 3245.30441, 3205.99, 0.9072, 38.40721, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine gas oil', 'Marine gas oil', 'Main', 'kgCO2e', 'L', 2.77139, 2.73782, 0.00077, 0.0328, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine gas oil', 'Marine gas oil', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.27445, 0.27113, 0.00008, 0.00325, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine gas oil', 'Marine gas oil', 'Main', 'kgCO2e', 'kWh', 0.25798, 0.25486, 0.00007, 0.00305, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine fuel oil', 'Marine fuel oil', 'Main', 'kgCO2e', 't', 3154.75334, 3113.99, 1.4224, 39.34094, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine fuel oil', 'Marine fuel oil', 'Main', 'kgCO2e', 'L', 3.10202, 3.06194, 0.0014, 0.03868, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine fuel oil', 'Marine fuel oil', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.27869, 0.27509, 0.00012, 0.00348, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine fuel oil', 'Marine fuel oil', 'Main', 'kgCO2e', 'kWh', 0.26197, 0.25858, 0.00012, 0.00326, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'crude oil and petroleum products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (industrial)', 'Coal (industrial)', 'Main', 'kgCO2e', 't', 2395.28994, 2370.72, 7.6384, 16.93154, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (industrial)', 'Coal (industrial)', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.33944, 0.33595, 0.00109, 0.0024, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (industrial)', 'Coal (industrial)', 'Main', 'kgCO2e', 'kWh', 0.32246, 0.31915, 0.00103, 0.00228, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation)', 'Coal (electricity generation)', 'Main', 'kgCO2e', 't', 2225.22448, 2213.33, 0.672, 11.22248, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation)', 'Coal (electricity generation)', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.33621, 0.33443, 0.0001, 0.00168, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation)', 'Coal (electricity generation)', 'Main', 'kgCO2e', 'kWh', 0.31939, 0.3177, 0.0001, 0.00159, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (domestic)', 'Coal (domestic)', 'Main', 'kgCO2e', 't', 2904.95234, 2632, 240.352, 32.60034, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (domestic)', 'Coal (domestic)', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.36549, 0.33115, 0.03024, 0.0041, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (domestic)', 'Coal (domestic)', 'Main', 'kgCO2e', 'kWh', 0.34721, 0.31459, 0.02873, 0.00389, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coking coal', 'Coking coal', 'Main', 'kgCO2e', 't', 3164.65002, 3144.16, 8.4672, 12.02282, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coking coal', 'Coking coal', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.37675, 0.37431, 0.00101, 0.00143, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coking coal', 'Coking coal', 'Main', 'kgCO2e', 'kWh', 0.3579, 0.35559, 0.00095, 0.00136, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Petroleum coke', 'Petroleum coke', 'Main', 'kgCO2e', 't', 3386.57168, 3377.05, 3.8304, 5.69128, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Petroleum coke', 'Petroleum coke', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.35887, 0.35786, 0.0004, 0.0006, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Petroleum coke', 'Petroleum coke', 'Main', 'kgCO2e', 'kWh', 0.34092, 0.33997, 0.00038, 0.00057, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation - home produced coal only)', 'Coal (electricity generation - home produced coal only)', 'Main', 'kgCO2e', 't', 2221.7467, 2209.87, 0.672, 11.2047, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation - home produced coal only)', 'Coal (electricity generation - home produced coal only)', 'Main', 'kgCO2e', 'kWh (Net CV)', 0.33621, 0.33443, 0.0001, 0.00168, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation - home produced coal only)', 'Coal (electricity generation - home produced coal only)', 'Main', 'kgCO2e', 'kWh', 0.31939, 0.3177, 0.0001, 0.00159, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'fossil fuel', 'coal and coal products', NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'Main', 'kgCO2e', 'L', 0.00901, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'Main', 'kgCO2e', 'GJ', 0.42339, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'Main', 'kgCO2e', 'kg', 0.01135, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'Main', 'kgCO2e', 'L', 0.16751, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'Main', 'kgCO2e', 'GJ', 5.05961, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'Main', 'kgCO2e', 'kg', 0.18822, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (compressed)', 'Biomethane (compressed)', 'Main', 'kgCO2e', 'GJ', 0.10625, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (compressed)', 'Biomethane (compressed)', 'Main', 'kgCO2e', 'kg', 0.00521, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'Main', 'kgCO2e', 'L', 0.16751, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'Main', 'kgCO2e', 'GJ', 5.05961, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'Main', 'kgCO2e', 'kg', 0.18822, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from tallow)', 'Biodiesel ME (from tallow)', 'Main', 'kgCO2e', 'L', 0.16751, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from tallow)', 'Biodiesel ME (from tallow)', 'Main', 'kgCO2e', 'GJ', 5.05961, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from tallow)', 'Biodiesel ME (from tallow)', 'Main', 'kgCO2e', 'kg', 0.18822, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'Main', 'kgCO2e', 'L', 0.03558, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'Main', 'kgCO2e', 'GJ', 1.03677, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'Main', 'kgCO2e', 'kg', 0.04562, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biopropane', 'Biopropane', 'Main', 'kgCO2e', 'L', 0.00213, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biopropane', 'Biopropane', 'Main', 'kgCO2e', 'GJ', 0.08952, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biopropane', 'Biopropane', 'Main', 'kgCO2e', 'kg', 0.00415, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development diesel', 'Development diesel', 'Main', 'kgCO2e', 'L', 0.03705, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development diesel', 'Development diesel', 'Main', 'kgCO2e', 'GJ', 1.03677, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development diesel', 'Development diesel', 'Main', 'kgCO2e', 'kg', 0.04461, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development petrol', 'Development petrol', 'Main', 'kgCO2e', 'L', 0.01402, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development petrol', 'Development petrol', 'Main', 'kgCO2e', 'GJ', 0.42339, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development petrol', 'Development petrol', 'Main', 'kgCO2e', 'kg', 0.0189, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Off road biodiesel', 'Off road biodiesel', 'Main', 'kgCO2e', 'L', 0.16751, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Off road biodiesel', 'Off road biodiesel', 'Main', 'kgCO2e', 'GJ', 5.05961, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Off road biodiesel', 'Off road biodiesel', 'Main', 'kgCO2e', 'kg', 0.18822, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (liquified)', 'Biomethane (liquified)', 'Main', 'kgCO2e', 'GJ', 0.10625, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (liquified)', 'Biomethane (liquified)', 'Main', 'kgCO2e', 'kg', 0.00521, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Methanol (bio)', 'Methanol (bio)', 'Main', 'kgCO2e', 'L', 0.00669, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Methanol (bio)', 'Methanol (bio)', 'Main', 'kgCO2e', 'GJ', 0.42339, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Methanol (bio)', 'Methanol (bio)', 'Main', 'kgCO2e', 'kg', 0.00844, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Avtur (renewable)', 'Avtur (renewable)', 'Main', 'kgCO2e', 'L', 0.02531, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Avtur (renewable)', 'Avtur (renewable)', 'Main', 'kgCO2e', 'GJ', 0.7234, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Avtur (renewable)', 'Avtur (renewable)', 'Main', 'kgCO2e', 'kg', 0.03179, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood logs', 'Wood logs', 'Main', 'kgCO2e', 't', 46.98508, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood logs', 'Wood logs', 'Main', 'kgCO2e', 'kWh', 0.0115, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood chips', 'Wood chips', 'Main', 'kgCO2e', 't', 43.43964, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood chips', 'Wood chips', 'Main', 'kgCO2e', 'kWh', 0.0115, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood pellets', 'Wood pellets', 'Main', 'kgCO2e', 't', 55.19389, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood pellets', 'Wood pellets', 'Main', 'kgCO2e', 'kWh', 0.0115, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biomass', 'Grass/straw', 'Grass/straw', 'Main', 'kgCO2e', 't', 47.35709, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biomass', 'Grass/straw', 'Grass/straw', 'Main', 'kgCO2e', 'kWh', 0.01273, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biogas', 'Biogas', 'Biogas', 'Main', 'kgCO2e', 't', 1.24314, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biogas', 'Biogas', 'Biogas', 'Main', 'kgCO2e', 'kWh', 0.00022, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biogas', 'Landfill gas', 'Landfill gas', 'Main', 'kgCO2e', 't', 0.69696, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Biogas', 'Landfill gas', 'Landfill gas', 'Main', 'kgCO2e', 'kWh', 0.0002, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Combustion emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', 'renewables', NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'Biogenic', 'kgCO2e', 't', 163.17, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'Biogenic', 'kgCO2e', 'L', 0.14, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'Biogenic', 'kgCO2e', 'kWh', 0.01, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'Biogenic', 'kgCO2e', 't', 177.88, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'Biogenic', 'kgCO2e', 'L', 0.13, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'Biogenic', 'kgCO2e', 'kWh', 0.01, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'Biogenic', 'kgCO2e', 'L', 1.52, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'Biogenic', 'kgCO2e', 'GJ', 71.37, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'Biogenic', 'kgCO2e', 'kg', 1.91, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'Biogenic', 'kgCO2e', 'L', 2.39, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'Biogenic', 'kgCO2e', 'GJ', 72.16, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'Biogenic', 'kgCO2e', 'kg', 2.68, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (compressed)', 'Biomethane (compressed)', 'Biogenic', 'kgCO2e', 'GJ', 55.28, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (compressed)', 'Biomethane (compressed)', 'Biogenic', 'kgCO2e', 'kg', 2.71, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'Biogenic', 'kgCO2e', 'L', 2.39, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'Biogenic', 'kgCO2e', 'GJ', 72.16, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'Biogenic', 'kgCO2e', 'kg', 2.68, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from Tallow)', 'Biodiesel ME (from Tallow)', 'Biogenic', 'kgCO2e', 'L', 2.39, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from Tallow)', 'Biodiesel ME (from Tallow)', 'Biogenic', 'kgCO2e', 'GJ', 72.16, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from Tallow)', 'Biodiesel ME (from Tallow)', 'Biogenic', 'kgCO2e', 'kg', 2.68, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'Biogenic', 'kgCO2e', 'L', 2.43, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'Biogenic', 'kgCO2e', 'GJ', 70.83, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'Biogenic', 'kgCO2e', 'kg', 3.12, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biopropane', 'Biopropane', 'Biogenic', 'kgCO2e', 'L', 1.54, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biopropane', 'Biopropane', 'Biogenic', 'kgCO2e', 'GJ', 64.51, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biopropane', 'Biopropane', 'Biogenic', 'kgCO2e', 'kg', 2.99, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development diesel', 'Development diesel', 'Biogenic', 'kgCO2e', 'L', 2.63, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development diesel', 'Development diesel', 'Biogenic', 'kgCO2e', 'GJ', 73.54, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development diesel', 'Development diesel', 'Biogenic', 'kgCO2e', 'kg', 3.16, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development petrol', 'Development petrol', 'Biogenic', 'kgCO2e', 'L', 2.33, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development petrol', 'Development petrol', 'Biogenic', 'kgCO2e', 'GJ', 70.21, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development petrol', 'Development petrol', 'Biogenic', 'kgCO2e', 'kg', 3.13, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Off road biodiesel', 'Off road biodiesel', 'Biogenic', 'kgCO2e', 'L', 2.39, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Off road biodiesel', 'Off road biodiesel', 'Biogenic', 'kgCO2e', 'GJ', 72.16, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Off road biodiesel', 'Off road biodiesel', 'Biogenic', 'kgCO2e', 'kg', 2.68, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (liquified)', 'Biomethane (liquified)', 'Biogenic', 'kgCO2e', 'GJ', 56.8, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (liquified)', 'Biomethane (liquified)', 'Biogenic', 'kgCO2e', 'kg', 2.78, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Methanol (bio)', 'Methanol (bio)', 'Biogenic', 'kgCO2e', 'L', 1.09, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Methanol (bio)', 'Methanol (bio)', 'Biogenic', 'kgCO2e', 'GJ', 68.92, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Methanol (bio)', 'Methanol (bio)', 'Biogenic', 'kgCO2e', 'kg', 1.37, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Avtur (renewable)', 'Avtur (renewable)', 'Biogenic', 'kgCO2e', 'L', 2.51, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Avtur (renewable)', 'Avtur (renewable)', 'Biogenic', 'kgCO2e', 'GJ', 71.74, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Avtur (renewable)', 'Avtur (renewable)', 'Biogenic', 'kgCO2e', 'kg', 3.15, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood logs', 'Wood logs', 'Biogenic', 'kgCO2e', 't', 1436.23, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood logs', 'Wood logs', 'Biogenic', 'kgCO2e', 'kWh', 0.35, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood chips', 'Wood chips', 'Biogenic', 'kgCO2e', 't', 1335.71, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood chips', 'Wood chips', 'Biogenic', 'kgCO2e', 'kWh', 0.35, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood pellets', 'Wood pellets', 'Biogenic', 'kgCO2e', 't', 1677.18, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood pellets', 'Wood pellets', 'Biogenic', 'kgCO2e', 'kWh', 0.35, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Grass/straw', 'Grass/straw', 'Biogenic', 'kgCO2e', 't', 1287.25, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Grass/straw', 'Grass/straw', 'Biogenic', 'kgCO2e', 'kWh', 0.35, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biogas', 'Biogas', 'Biogas', 'Biogenic', 'kgCO2e', 't', 1105.6695, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biogas', 'Biogas', 'Biogas', 'Biogenic', 'kgCO2e', 'kWh', 0.19902, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biogas', 'Landfill gas', 'Landfill gas', 'Biogenic', 'kgCO2e', 't', 679.98674, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biogas', 'Landfill gas', 'Landfill gas', 'Biogenic', 'kgCO2e', 'kWh', 0.19902, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Biogenic emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Butane', 'Butane', 'WTT', 'kgCO2e', 't', 344.30947, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Butane', 'Butane', 'WTT', 'kgCO2e', 'L', 0.19765, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Butane', 'Butane', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.02736, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Butane', 'Butane', 'WTT', 'kgCO2e', 'kWh', 0.02524, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'CNG', 'CNG', 'WTT', 'kgCO2e', 't', 530.77887, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'CNG', 'CNG', 'WTT', 'kgCO2e', 'L', 0.09289, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'CNG', 'CNG', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.04198, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'CNG', 'CNG', 'WTT', 'kgCO2e', 'kWh', 0.03789, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LNG', 'LNG', 'WTT', 'kgCO2e', 't', 912.22817, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LNG', 'LNG', 'WTT', 'kgCO2e', 'L', 0.41277, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LNG', 'LNG', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.07214, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LNG', 'LNG', 'WTT', 'kgCO2e', 'kWh', 0.06512, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LPG', 'LPG', 'WTT', 'kgCO2e', 't', 349.29282, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LPG', 'LPG', 'WTT', 'kgCO2e', 'L', 0.18551, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LPG', 'LPG', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.02736, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LPG', 'LPG', 'WTT', 'kgCO2e', 'kWh', 0.02548, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas', 'Natural gas', 'WTT', 'kgCO2e', 't', 423.16368, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas', 'Natural gas', 'WTT', 'kgCO2e', 'm^3', 0.3366, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas', 'Natural gas', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.03347, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas', 'Natural gas', 'WTT', 'kgCO2e', 'kWh', 0.03021, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas (100% mineral blend)', 'Natural gas (100% mineral blend)', 'WTT', 'kgCO2e', 't', 423.16368, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas (100% mineral blend)', 'Natural gas (100% mineral blend)', 'WTT', 'kgCO2e', 'm^3', 0.3366, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas (100% mineral blend)', 'Natural gas (100% mineral blend)', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.03347, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas (100% mineral blend)', 'Natural gas (100% mineral blend)', 'WTT', 'kgCO2e', 'kWh', 0.03021, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Other petroleum gas', 'Other petroleum gas', 'WTT', 'kgCO2e', 't', 302.95197, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Other petroleum gas', 'Other petroleum gas', 'WTT', 'kgCO2e', 'L', 0.11097, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Other petroleum gas', 'Other petroleum gas', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.0234, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Other petroleum gas', 'Other petroleum gas', 'WTT', 'kgCO2e', 'kWh', 0.02153, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Propane', 'Propane', 'WTT', 'kgCO2e', 't', 352.67018, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Propane', 'Propane', 'WTT', 'kgCO2e', 'L', 0.1817, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Propane', 'Propane', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.02736, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Propane', 'Propane', 'WTT', 'kgCO2e', 'kWh', 0.02519, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation spirit', 'Aviation spirit', 'WTT', 'kgCO2e', 't', 813.26357, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation spirit', 'Aviation spirit', 'WTT', 'kgCO2e', 'L', 0.61425, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation spirit', 'Aviation spirit', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.06582, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation spirit', 'Aviation spirit', 'WTT', 'kgCO2e', 'kWh', 0.06253, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation turbine fuel', 'Aviation turbine fuel', 'WTT', 'kgCO2e', 't', 661.79468, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation turbine fuel', 'Aviation turbine fuel', 'WTT', 'kgCO2e', 'L', 0.52817, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation turbine fuel', 'Aviation turbine fuel', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.05424, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation turbine fuel', 'Aviation turbine fuel', 'WTT', 'kgCO2e', 'kWh', 0.05153, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Burning oil', 'Burning oil', 'WTT', 'kgCO2e', 't', 660.82605, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Burning oil', 'Burning oil', 'WTT', 'kgCO2e', 'L', 0.53078, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Burning oil', 'Burning oil', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.05424, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Burning oil', 'Burning oil', 'WTT', 'kgCO2e', 'kWh', 0.05153, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'WTT', 'kgCO2e', 't', 733.64436, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'WTT', 'kgCO2e', 'L', 0.61101, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.06181, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'WTT', 'kgCO2e', 'kWh', 0.05816, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel (100% mineral diesel)', 'Diesel (100% mineral diesel)', 'WTT', 'kgCO2e', 't', 752.0276, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel (100% mineral diesel)', 'Diesel (100% mineral diesel)', 'WTT', 'kgCO2e', 'L', 0.62409, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel (100% mineral diesel)', 'Diesel (100% mineral diesel)', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.06291, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel (100% mineral diesel)', 'Diesel (100% mineral diesel)', 'WTT', 'kgCO2e', 'kWh', 0.05913, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Fuel oil', 'Fuel oil', 'WTT', 'kgCO2e', 't', 714.86545, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Fuel oil', 'Fuel oil', 'WTT', 'kgCO2e', 'L', 0.69539, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Fuel oil', 'Fuel oil', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.06291, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Fuel oil', 'Fuel oil', 'WTT', 'kgCO2e', 'kWh', 0.05913, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Gas oil', 'Gas oil', 'WTT', 'kgCO2e', 't', 743.83524, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Gas oil', 'Gas oil', 'WTT', 'kgCO2e', 'L', 0.62665, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Gas oil', 'Gas oil', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.06291, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Gas oil', 'Gas oil', 'WTT', 'kgCO2e', 'kWh', 0.05913, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Lubricants', 'Lubricants', 'WTT', 'kgCO2e', 't', 1116.83712, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Lubricants', 'Lubricants', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.09828, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Lubricants', 'Lubricants', 'WTT', 'kgCO2e', 'kWh', 0.09238, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Naphtha', 'Naphtha', 'WTT', 'kgCO2e', 't', 640.41464, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Naphtha', 'Naphtha', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.05076, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Naphtha', 'Naphtha', 'WTT', 'kgCO2e', 'kWh', 0.04822, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'WTT', 'kgCO2e', 't', 777.33392, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'WTT', 'kgCO2e', 'L', 0.58094, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.0648, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'WTT', 'kgCO2e', 'kWh', 0.0614, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol (100% mineral petrol)', 'Petrol (100% mineral petrol)', 'WTT', 'kgCO2e', 't', 815.93523, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol (100% mineral petrol)', 'Petrol (100% mineral petrol)', 'WTT', 'kgCO2e', 'L', 0.60664, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol (100% mineral petrol)', 'Petrol (100% mineral petrol)', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.06582, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol (100% mineral petrol)', 'Petrol (100% mineral petrol)', 'WTT', 'kgCO2e', 'kWh', 0.06253, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - residual oil', 'Processed fuel oils - residual oil', 'WTT', 'kgCO2e', 't', 1132.08149, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - residual oil', 'Processed fuel oils - residual oil', 'WTT', 'kgCO2e', 'L', 1.10125, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - residual oil', 'Processed fuel oils - residual oil', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.09962, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - residual oil', 'Processed fuel oils - residual oil', 'WTT', 'kgCO2e', 'kWh', 0.09364, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - distillate oil', 'Processed fuel oils - distillate oil', 'WTT', 'kgCO2e', 't', 1123.49881, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - distillate oil', 'Processed fuel oils - distillate oil', 'WTT', 'kgCO2e', 'L', 0.9465, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - distillate oil', 'Processed fuel oils - distillate oil', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.09501, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - distillate oil', 'Processed fuel oils - distillate oil', 'WTT', 'kgCO2e', 'kWh', 0.08931, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Refinery miscellaneous', 'Refinery miscellaneous', 'WTT', 'kgCO2e', 't', 348.98258, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Refinery miscellaneous', 'Refinery miscellaneous', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.03077, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Refinery miscellaneous', 'Refinery miscellaneous', 'WTT', 'kgCO2e', 'kWh', 0.02923, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Waste oils', 'Waste oils', 'WTT', 'kgCO2e', 't', 1116.83712, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Waste oils', 'Waste oils', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.09526, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Waste oils', 'Waste oils', 'WTT', 'kgCO2e', 'kWh', 0.08895, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine gas oil', 'Marine gas oil', 'WTT', 'kgCO2e', 't', 743.83524, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine gas oil', 'Marine gas oil', 'WTT', 'kgCO2e', 'L', 0.62665, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine gas oil', 'Marine gas oil', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.06291, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine gas oil', 'Marine gas oil', 'WTT', 'kgCO2e', 'kWh', 0.05913, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine fuel oil', 'Marine fuel oil', 'WTT', 'kgCO2e', 't', 714.86545, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine fuel oil', 'Marine fuel oil', 'WTT', 'kgCO2e', 'L', 0.69539, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine fuel oil', 'Marine fuel oil', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.06291, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine fuel oil', 'Marine fuel oil', 'WTT', 'kgCO2e', 'kWh', 0.05913, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (industrial)', 'Coal (industrial)', 'WTT', 'kgCO2e', 't', 418.14964, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (industrial)', 'Coal (industrial)', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.05925, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (industrial)', 'Coal (industrial)', 'WTT', 'kgCO2e', 'kWh', 0.05629, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation)', 'Coal (electricity generation)', 'WTT', 'kgCO2e', 't', 390.06647, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation)', 'Coal (electricity generation)', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.05925, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation)', 'Coal (electricity generation)', 'WTT', 'kgCO2e', 'kWh', 0.05629, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (domestic)', 'Coal (domestic)', 'WTT', 'kgCO2e', 't', 470.95724, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (domestic)', 'Coal (domestic)', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.05925, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (domestic)', 'Coal (domestic)', 'WTT', 'kgCO2e', 'kWh', 0.05629, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coking coal', 'Coking coal', 'WTT', 'kgCO2e', 't', 497.73658, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coking coal', 'Coking coal', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.05925, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coking coal', 'Coking coal', 'WTT', 'kgCO2e', 'kWh', 0.05629, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Petroleum coke', 'Petroleum coke', 'WTT', 'kgCO2e', 't', 402.62468, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Petroleum coke', 'Petroleum coke', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.04267, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Petroleum coke', 'Petroleum coke', 'WTT', 'kgCO2e', 'kWh', 0.04053, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation - home produced coal only)', 'Coal (electricity generation - home produced coal only)', 'WTT', 'kgCO2e', 't', 389.45704, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation - home produced coal only)', 'Coal (electricity generation - home produced coal only)', 'WTT', 'kgCO2e', 'kWh (Net CV)', 0.05925, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation - home produced coal only)', 'Coal (electricity generation - home produced coal only)', 'WTT', 'kgCO2e', 'kWh', 0.05629, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'WTT', 'kgCO2e', 'L', 0.61516, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'WTT', 'kgCO2e', 'GJ', 28.909, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'WTT', 'kgCO2e', 'kg', 0.77476, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'WTT', 'kgCO2e', 'L', 0.39508, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'WTT', 'kgCO2e', 'GJ', 11.933, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'WTT', 'kgCO2e', 'kg', 0.44391, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (compressed)', 'Biomethane (compressed)', 'WTT', 'kgCO2e', 'GJ', 15.797, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (compressed)', 'Biomethane (compressed)', 'WTT', 'kgCO2e', 'kg', 0.77405, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'WTT', 'kgCO2e', 'L', 0.3534, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'WTT', 'kgCO2e', 'GJ', 10.6742, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'WTT', 'kgCO2e', 'kg', 0.39708, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from Tallow)', 'Biodiesel ME (from Tallow)', 'WTT', 'kgCO2e', 'L', 0.53232, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from Tallow)', 'Biodiesel ME (from Tallow)', 'WTT', 'kgCO2e', 'GJ', 16.07836, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from Tallow)', 'Biodiesel ME (from Tallow)', 'WTT', 'kgCO2e', 'kg', 0.59812, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'WTT', 'kgCO2e', 'L', 0.56439, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'WTT', 'kgCO2e', 'GJ', 16.445, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'WTT', 'kgCO2e', 'kg', 0.72358, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biopropane', 'Biopropane', 'WTT', 'kgCO2e', 'L', 0.15752, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biopropane', 'Biopropane', 'WTT', 'kgCO2e', 'GJ', 6.613, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biopropane', 'Biopropane', 'WTT', 'kgCO2e', 'kg', 0.30684, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development diesel', 'Development diesel', 'WTT', 'kgCO2e', 'L', 0.83338, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development diesel', 'Development diesel', 'WTT', 'kgCO2e', 'GJ', 23.32, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development diesel', 'Development diesel', 'WTT', 'kgCO2e', 'kg', 1.0034, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development petrol', 'Development petrol', 'WTT', 'kgCO2e', 'L', 0.76505, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development petrol', 'Development petrol', 'WTT', 'kgCO2e', 'GJ', 23.097, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development petrol', 'Development petrol', 'WTT', 'kgCO2e', 'kg', 1.03129, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Off road biodiesel', 'Off road biodiesel', 'WTT', 'kgCO2e', 'L', 0.39508, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Off road biodiesel', 'Off road biodiesel', 'WTT', 'kgCO2e', 'GJ', 11.933, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Off road biodiesel', 'Off road biodiesel', 'WTT', 'kgCO2e', 'kg', 0.44391, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (liquified)', 'Biomethane (liquified)', 'WTT', 'kgCO2e', 'GJ', 23.903, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (liquified)', 'Biomethane (liquified)', 'WTT', 'kgCO2e', 'kg', 1.17125, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Methanol (bio)', 'Methanol (bio)', 'WTT', 'kgCO2e', 'L', 0.59414, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Methanol (bio)', 'Methanol (bio)', 'WTT', 'kgCO2e', 'GJ', 37.597, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Methanol (bio)', 'Methanol (bio)', 'WTT', 'kgCO2e', 'kg', 0.74923, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Avtur (renewable)', 'Avtur (renewable)', 'WTT', 'kgCO2e', 'L', 0.53386, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Avtur (renewable)', 'Avtur (renewable)', 'WTT', 'kgCO2e', 'GJ', 15.256, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Avtur (renewable)', 'Avtur (renewable)', 'WTT', 'kgCO2e', 'kg', 0.67052, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood logs', 'Wood logs', 'WTT', 'kgCO2e', 't', 52.14, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood logs', 'Wood logs', 'WTT', 'kgCO2e', 'kWh', 0.01277, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood chips', 'Wood chips', 'WTT', 'kgCO2e', 't', 30.4, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood chips', 'Wood chips', 'WTT', 'kgCO2e', 'kWh', 0.00792, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood pellets', 'Wood pellets', 'WTT', 'kgCO2e', 't', 177, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood pellets', 'Wood pellets', 'WTT', 'kgCO2e', 'kWh', 0.03744, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Grass/straw', 'Grass/straw', 'WTT', 'kgCO2e', 't', 68.65, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Grass/straw', 'Grass/straw', 'WTT', 'kgCO2e', 'kWh', 0.01604, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biogas', 'Biogas', 'Biogas', 'WTT', 'kgCO2e', 't', 102.85714, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biogas', 'Biogas', 'Biogas', 'WTT', 'kgCO2e', 'kWh', 0.01851, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'WTT emission factor', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Butane', 'Butane', 'Energy consumption', 'kWh', 't', 12583, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Butane', 'Butane', 'Energy consumption', 'kWh', 'L', 7.24, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'CNG', 'CNG', 'Energy consumption', 'kWh', 't', 12707, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'CNG', 'CNG', 'Energy consumption', 'kWh', 'L', 2.224, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LNG', 'LNG', 'Energy consumption', 'kWh', 't', 12707, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LNG', 'LNG', 'Energy consumption', 'kWh', 'L', 5.75, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LPG', 'LPG', 'Energy consumption', 'kWh', 't', 12762, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'LPG', 'LPG', 'Energy consumption', 'kWh', 'L', 6.761, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas', 'Natural gas', 'Energy consumption', 'kWh', 't', 12707, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas', 'Natural gas', 'Energy consumption', 'kWh', 'm^3', 10, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas (100% mineral blend)', 'Natural gas (100% mineral blend)', 'Energy consumption', 'kWh', 't', 12707, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Natural gas (100% mineral blend)', 'Natural gas (100% mineral blend)', 'Energy consumption', 'kWh', 'm^3', 10, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Other petroleum gas', 'Other petroleum gas', 'Energy consumption', 'kWh', 't', 12945, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Other petroleum gas', 'Other petroleum gas', 'Energy consumption', 'kWh', 'L', 4.742, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Propane', 'Propane', 'Energy consumption', 'kWh', 't', 12889, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Gaseous fuels', 'Propane', 'Propane', 'Energy consumption', 'kWh', 'L', 6.637, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation spirit', 'Aviation spirit', 'Energy consumption', 'kWh', 't', 12444, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation spirit', 'Aviation spirit', 'Energy consumption', 'kWh', 'L', 9.083, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation turbine fuel', 'Aviation turbine fuel', 'Energy consumption', 'kWh', 't', 12196, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Aviation turbine fuel', 'Aviation turbine fuel', 'Energy consumption', 'kWh', 'L', 9.757, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Burning oil', 'Burning oil', 'Energy consumption', 'kWh', 't', 12185, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Burning oil', 'Burning oil', 'Energy consumption', 'kWh', 'L', 9.779, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'Energy consumption', 'kWh', 't', 11900, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel', 'Diesel', 'Energy consumption', 'kWh', 'L', 9.905, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel (100% mineral diesel)', 'Diesel (100% mineral diesel)', 'Energy consumption', 'kWh', 't', 11952, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Diesel (100% mineral diesel)', 'Diesel (100% mineral diesel)', 'Energy consumption', 'kWh', 'L', 9.927, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Fuel oil', 'Fuel oil', 'Energy consumption', 'kWh', 't', 11320, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Fuel oil', 'Fuel oil', 'Energy consumption', 'kWh', 'L', 11.131, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Gas oil', 'Gas oil', 'Energy consumption', 'kWh', 't', 11825, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Gas oil', 'Gas oil', 'Energy consumption', 'kWh', 'L', 10.098, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Lubricants', 'Lubricants', 'Energy consumption', 'kWh', 't', 11320, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Lubricants', 'Lubricants', 'Energy consumption', 'kWh', 'L', 9.784, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Naphtha', 'Naphtha', 'Energy consumption', 'kWh', 't', 12624, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Naphtha', 'Naphtha', 'Energy consumption', 'kWh', 'L', 8.513, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'Energy consumption', 'kWh', 't', 11961, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol', 'Petrol', 'Energy consumption', 'kWh', 'L', 8.926, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol (100% mineral petrol)', 'Petrol (100% mineral petrol)', 'Energy consumption', 'kWh', 't', 12403, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Petrol (100% mineral petrol)', 'Petrol (100% mineral petrol)', 'Energy consumption', 'kWh', 'L', 9.201, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - residual oil', 'Processed fuel oils - residual oil', 'Energy consumption', 'kWh', 't', 11320, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - residual oil', 'Processed fuel oils - residual oil', 'Energy consumption', 'kWh', 'L', 11.131, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - distillate oil', 'Processed fuel oils - distillate oil', 'Energy consumption', 'kWh', 't', 11320, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Processed fuel oils - distillate oil', 'Processed fuel oils - distillate oil', 'Energy consumption', 'kWh', 'L', 11.131, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Waste oils', 'Waste oils', 'Energy consumption', 'kWh', 't', 11724, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Waste oils', 'Waste oils', 'Energy consumption', 'kWh', 'L', 10.012, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine gas oil', 'Marine gas oil', 'Energy consumption', 'kWh', 't', 11825, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine gas oil', 'Marine gas oil', 'Energy consumption', 'kWh', 'L', 10.098, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine fuel oil', 'Marine fuel oil', 'Energy consumption', 'kWh', 't', 11320, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Liquid fuels', 'Marine fuel oil', 'Marine fuel oil', 'Energy consumption', 'kWh', 'L', 11.131, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (industrial)', 'Coal (industrial)', 'Energy consumption', 'kWh', 't', 7057, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation)', 'Coal (electricity generation)', 'Energy consumption', 'kWh', 't', 6618, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (domestic)', 'Coal (domestic)', 'Energy consumption', 'kWh', 't', 7948, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coking coal', 'Coking coal', 'Energy consumption', 'kWh', 't', 8400, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Petroleum coke', 'Petroleum coke', 'Energy consumption', 'kWh', 't', 9437, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Solid fuels', 'Coal (electricity generation - home produced coal only)', 'Coal (electricity generation - home produced coal only)', 'Energy consumption', 'kWh', 't', 6608, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'Energy consumption', 'kWh', 'L', 5.911, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Bioethanol', 'Bioethanol', 'Energy consumption', 'kWh', 'kg', 7.444, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'Energy consumption', 'kWh', 'L', 9.197, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME', 'Biodiesel ME', 'Energy consumption', 'kWh', 'kg', 10.333, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (compressed)', 'Biomethane (compressed)', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'Energy consumption', 'kWh', 'L', 9.197, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from used cooking oil)', 'Biodiesel ME (from used cooking oil)', 'Energy consumption', 'kWh', 'kg', 10.333, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from tallow)', 'Biodiesel ME (from tallow)', 'Energy consumption', 'kWh', 'L', 9.197, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from tallow)', 'Biodiesel ME (from tallow)', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel ME (from tallow)', 'Biodiesel ME (from tallow)', 'Energy consumption', 'kWh', 'kg', 10.333, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'Energy consumption', 'kWh', 'L', 9.533, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biodiesel HVO', 'Biodiesel HVO', 'Energy consumption', 'kWh', 'kg', 12.222, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biopropane', 'Biopropane', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development diesel', 'Development diesel', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Development petrol', 'Development petrol', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Off road biodiesel', 'Off road biodiesel', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (liquified)', 'Biomethane (liquified)', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Biomethane (liquified)', 'Biomethane (liquified)', 'Energy consumption', 'kWh', 'kg', 13.611, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Methanol (bio)', 'Methanol (bio)', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biofuels', 'Avtur (renewable)', 'Avtur (renewable)', 'Energy consumption', 'kWh', 'GJ', 277.77778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood logs', 'Wood logs', 'Energy consumption', 'kWh', 't', 4086, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood chips', 'Wood chips', 'Energy consumption', 'kWh', 't', 3778, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Wood pellets', 'Wood pellets', 'Energy consumption', 'kWh', 't', 4800, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biomass', 'Grass/straw', 'Grass/straw', 'Energy consumption', 'kWh', 't', 3741, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biogas', 'Biogas', 'Biogas', 'Energy consumption', 'kWh', 't', 5556, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL),
('Fuels', 'Biogas', 'Landfill gas', 'Landfill gas', 'Energy consumption', 'kWh', 't', 3417, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Energy consumption parameter', 2025, 'UK', 'Conversion factors 2025: full set (for advanced users)', 'https://assets.publishing.service.gov.uk/media/6846a4f55e92539572806125/ghg-conversion-factors-2025-full-set.xlsx', 'Defra', NULL, NULL, NULL, NULL);
-- 2) Populate lookup tables from distinct values in raw data
INSERT INTO emission_factor_types (emission_factor_type)
SELECT DISTINCT emission_factor_type FROM defra_raw
ON CONFLICT (emission_factor_type) DO NOTHING;

INSERT INTO nominator (nominator)
SELECT DISTINCT nominator FROM defra_raw
ON CONFLICT (nominator) DO NOTHING;

INSERT INTO denominator (denominator)
SELECT DISTINCT denominator FROM defra_raw
ON CONFLICT (denominator) DO NOTHING;

-- 3) Insert emission_factor_values from raw data, then insert emission_factors by joining lookups and new value ids
WITH raw_numbered AS (
  SELECT row_number() OVER (ORDER BY (SELECT NULL)) AS rn,
         sector, subsector, subsubsector, emission_factor_name, emission_factor_type, nominator, denominator,
         value, co2, ch4, n2o, hfcs, pfcs, sf6, nf3, description, year, location, source_name, source_url, source_author,
         tag1, tag2, tag3, tag4
  FROM defra_raw
),
inserted_vals AS (
  INSERT INTO emission_factor_values (value, co2, ch4, n2o, hfcs, pfcs, sf6, nf3, description, year, location, source_name, source_url, source_author)
  SELECT value, co2, ch4, n2o, hfcs, pfcs, sf6, nf3, description, year, location, source_name, source_url, source_author
  FROM raw_numbered
  ORDER BY rn
  RETURNING id
),
vals_with_rn AS (
  SELECT row_number() OVER (ORDER BY (SELECT NULL)) AS rn, id FROM inserted_vals
)
INSERT INTO emission_factors (sector, subsector, subsubsector, emission_factor_name, emission_factor_type_id, nominator_id, denominator_id, emission_factor_value_id)
SELECT r.sector, r.subsector, r.subsubsector, r.emission_factor_name, t.id, n.id, d.id, v.id
FROM raw_numbered r
JOIN vals_with_rn v ON v.rn = r.rn
JOIN emission_factor_types t ON t.emission_factor_type = r.emission_factor_type
JOIN nominator n ON n.nominator = r.nominator
JOIN denominator d ON d.denominator = r.denominator;

-- 4) Insert tags: join raw data to emission_factors and unpivot tag1..tag4
INSERT INTO emission_factor_value_tags (emission_factor_value_id, tag)
SELECT ef.emission_factor_value_id, tag_row.tag
FROM defra_raw r
JOIN emission_factor_types t ON t.emission_factor_type = r.emission_factor_type
JOIN nominator n ON n.nominator = r.nominator
JOIN denominator d ON d.denominator = r.denominator
JOIN emission_factors ef ON ef.sector = r.sector AND ef.subsector = r.subsector
  AND (ef.subsubsector IS NOT DISTINCT FROM r.subsubsector)
  AND ef.emission_factor_name = r.emission_factor_name
  AND ef.emission_factor_type_id = t.id AND ef.nominator_id = n.id AND ef.denominator_id = d.id
CROSS JOIN LATERAL (
  SELECT tag FROM (VALUES (r.tag1), (r.tag2), (r.tag3), (r.tag4)) AS v(tag) WHERE v.tag IS NOT NULL
) AS tag_row(tag);

--
-- =============================================================================
-- FROM: 011-add-emission-factor-id-to-calculation-answer.sql
-- =============================================================================
-- Add optional FK to emission_factors so fuel-step answers can reference the selected emission factor
ALTER TABLE calculation_answer
    ADD COLUMN emission_factor_id BIGINT NULL;

ALTER TABLE calculation_answer
    ADD CONSTRAINT fk_calculation_answer_emission_factor_id
        FOREIGN KEY (emission_factor_id) REFERENCES emission_factors(id) ON DELETE SET NULL;

CREATE INDEX ix_calculation_answer_emission_factor_id ON calculation_answer(emission_factor_id);

--
-- =============================================================================
-- FROM: 012-remove-calculation-answer-uniqueness.sql
-- =============================================================================
-- Allow multiple calculation_answer rows per (calculation_id, question_id) so we can store multiple fuel entries for the fuel step.
DROP INDEX IF EXISTS ux_calc_answer_once;
DROP INDEX IF EXISTS ux_calc_answer_once_value;

--
-- =============================================================================
-- FROM: 013-add-anode-type-question.sql
-- =============================================================================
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

--
-- =============================================================================
-- FROM: 014-add-pfc-method-question.sql
-- =============================================================================
-- PFC method question (after anodes): which data do you have for PFC calculation?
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
SELECT q.id, 'METHOD_A_AE_FREQ_DURATION', 'Frekvencija anode effecta (broj anode effecta po ćeliji po danu - number of anode effects / cell-day) i prosječno trajanje anode effecta (u minutama po pojavi - anode effect minutes / occurrence).', 1
FROM question q WHERE q.code = 'ALU_PFC_METHOD'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'METHOD_B_AEO_CE', 'AEO – Anode Effect Overvoltage po ćeliji (izražen u mV; predstavlja vremenski integrisani višak napona iznad ciljnog napona) i CE – Current Efficiency (prosječna strujna efikasnost proizvodnje aluminija, u %).', 2
FROM question q WHERE q.code = 'ALU_PFC_METHOD'
ON CONFLICT (question_id, code) DO NOTHING;

--
-- =============================================================================
-- FROM: 015-add-pfc-method-a-questions.sql
-- =============================================================================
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

--
-- =============================================================================
-- FROM: 016-add-flue-gas-treatment-question.sql
-- =============================================================================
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

--
-- =============================================================================
-- FROM: 017-add-pfc-method-b-questions.sql
-- =============================================================================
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

--
-- =============================================================================
-- FROM: 018-add-soderberg-anode-questions.sql
-- =============================================================================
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

--
-- =============================================================================
-- FROM: 019-add-prebaked-carbon-percent-question.sql
-- =============================================================================
-- Pre-baked anodes: carbon % question (shown when "Da" is selected on ALU_HAS_CARBON_PERCENT).
-- Same pattern as Söderberg: ALU_ANODES_SODERBERG has ALU_SODERBERG_CARBON_PERCENT.
-- step_code ALU_ANODES_INPUT so this question is returned with the other Pre-baked questions when step 6 fetches ALU_ANODES_INPUT.
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_ANODE_CARBON_PERCENT',
        'Procenat ugljika (%)',
        'Unesite procenat ugljika u anodama.',
        'ALU_ANODES_INPUT',
        'VALUE',
        4
    )
ON CONFLICT (code) DO NOTHING;

--
-- =============================================================================
-- FROM: 020-add-calculated-emissions-input-questions.sql
-- =============================================================================
-- When user selects "Nemam detalje, ali imam već izračunate emisije" at ALU_DATA, they are prompted to enter:
-- Total direct emissions (tonnes CO2e), Total indirect emissions (tonnes CO2e).
-- Step ALU_EMISSIONS_INPUT is used for step 5 when data level is calculated-emissions.
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_TOTAL_DIRECT_EMISSIONS',
        'Total direct emissions (tonnes CO2e)',
        NULL,
        'ALU_EMISSIONS_INPUT',
        'VALUE',
        1
    ),
    (
        'ALU_TOTAL_INDIRECT_EMISSIONS',
        'Total indirect emissions (tonnes CO2e)',
        NULL,
        'ALU_EMISSIONS_INPUT',
        'VALUE',
        2
    )
ON CONFLICT (code) DO NOTHING;
