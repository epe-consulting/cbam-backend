-- Run AFTER questions and options exist (post-006). Pre-011 runs before post-006 so its UPDATE/INSERTs had no effect.
-- Mark routing questions (one per step that decides next step).
UPDATE question SET is_routing = true
WHERE code IN (
    'ALU_DECLARATION_PRODUCT',
    'ALU_UNWROUGHT_PRODUCTION_METHOD',
    'ALU_SECONDARY_UNWROUGHT_SOURCES',
    'ALU_SECONDARY_EMBEDDED_EMISSIONS',
    'ALU_SECONDARY_ALLOYING_ELEMENTS',
    'ALU_DATA_AVAILABILITY',
    'ALU_PRODUCT_TYPE',
    'ALU_ANODE_TYPE',
    'ALU_PFC_METHOD',
    'ALU_CELL_TECHNOLOGY',
    'ALU_CELL_TECHNOLOGY_OVERVOLTAGE',
    'ALU_FLUE_GAS_TREATMENT',
    'ALU_ELECTRICITY_SOURCE',
    'ALU_PPA_HAS_EMISSION_FACTOR'
);

-- ALU_DECLARATION: unwrought -> ALU_UNWROUGHT, products -> ALU_PRODUCT_TYPE
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_DECLARATION', q.id, o.id, NULL, 'ALU_UNWROUGHT', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'UNWROUGHT_CN7601'
WHERE q.code = 'ALU_DECLARATION_PRODUCT';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_DECLARATION', q.id, o.id, NULL, 'ALU_PRODUCT_TYPE', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'ALU_PRODUCTS'
WHERE q.code = 'ALU_DECLARATION_PRODUCT';

-- ALU_UNWROUGHT: PRIMARY/BOTH -> ALU_DATA; SECONDARY -> ALU_SECONDARY_UNWROUGHT_SOURCES (then -> ALU_DATA)
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_UNWROUGHT', q.id, o.id, NULL, 'ALU_DATA', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'PRIMARY'
WHERE q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_UNWROUGHT', q.id, o.id, NULL, 'ALU_SECONDARY_UNWROUGHT_SOURCES', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'SECONDARY'
WHERE q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_UNWROUGHT', q.id, o.id, NULL, 'ALU_DATA', 2
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'BOTH'
WHERE q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD';

-- ALU_SECONDARY_UNWROUGHT_SOURCES: Da -> quantity step (ALU_SECONDARY_UNWROUGHT_QTY); Ne -> alloying question (ALU_SECONDARY_ALLOYING_ELEMENTS)
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_SECONDARY_UNWROUGHT_SOURCES', q.id, o.id, NULL, 'ALU_SECONDARY_UNWROUGHT_QTY', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'YES'
WHERE q.code = 'ALU_SECONDARY_UNWROUGHT_SOURCES';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_SECONDARY_UNWROUGHT_SOURCES', q.id, o.id, NULL, 'ALU_SECONDARY_ALLOYING_ELEMENTS', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'NO'
WHERE q.code = 'ALU_SECONDARY_UNWROUGHT_SOURCES';

-- ALU_SECONDARY_EMBEDDED_EMISSIONS: Da -> enter value (kgCO2e/kg); Ne -> ALU_DATA
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_SECONDARY_EMBEDDED_EMISSIONS', q.id, o.id, NULL, 'ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'YES'
WHERE q.code = 'ALU_SECONDARY_EMBEDDED_EMISSIONS';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_SECONDARY_EMBEDDED_EMISSIONS', q.id, o.id, NULL, 'ALU_SECONDARY_ALLOYING_ELEMENTS', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'NO'
WHERE q.code = 'ALU_SECONDARY_EMBEDDED_EMISSIONS';

-- ALU_SECONDARY_ALLOYING_ELEMENTS: Da (> 5 %) -> enter proportion (%); Ne (≤ 5 %) -> ALU_DATA
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_SECONDARY_ALLOYING_ELEMENTS', q.id, o.id, NULL, 'ALU_SECONDARY_ALLOYING_PERCENT', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'YES'
WHERE q.code = 'ALU_SECONDARY_ALLOYING_ELEMENTS';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_SECONDARY_ALLOYING_ELEMENTS', q.id, o.id, NULL, 'ALU_SECONDARY_FUEL_INPUT', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'NO'
WHERE q.code = 'ALU_SECONDARY_ALLOYING_ELEMENTS';

-- ALU_DATA: real inputs -> FUEL_INPUT, emissions only -> ALU_EMISSIONS_INPUT
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_DATA', q.id, o.id, NULL, 'FUEL_INPUT', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'HAS_REAL_INPUTS'
WHERE q.code = 'ALU_DATA_AVAILABILITY';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_DATA', q.id, o.id, NULL, 'ALU_EMISSIONS_INPUT', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'HAS_EMISSIONS_ONLY'
WHERE q.code = 'ALU_DATA_AVAILABILITY';

-- ALU_PRODUCT_TYPE: all options -> FUEL_INPUT (products path skips ALU_DATA)
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCT_TYPE', q.id, o.id, NULL, 'FUEL_INPUT', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'WIRE_7605'
WHERE q.code = 'ALU_PRODUCT_TYPE';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCT_TYPE', q.id, o.id, NULL, 'FUEL_INPUT', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'PLATES_7606'
WHERE q.code = 'ALU_PRODUCT_TYPE';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCT_TYPE', q.id, o.id, NULL, 'FUEL_INPUT', 2
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'FOIL_7607'
WHERE q.code = 'ALU_PRODUCT_TYPE';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCT_TYPE', q.id, o.id, NULL, 'FUEL_INPUT', 3
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'PROFILES_7610'
WHERE q.code = 'ALU_PRODUCT_TYPE';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCT_TYPE', q.id, o.id, NULL, 'FUEL_INPUT', 4
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'TUBES_FITTINGS_7608_7609'
WHERE q.code = 'ALU_PRODUCT_TYPE';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PRODUCT_TYPE', q.id, o.id, NULL, 'FUEL_INPUT', 5
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'OTHER_7616'
WHERE q.code = 'ALU_PRODUCT_TYPE';

-- ALU_ANODE_TYPE: pre-baked -> ALU_ANODES_INPUT, soderberg -> ALU_ANODES_SODERBERG
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_ANODE_TYPE', q.id, o.id, NULL, 'ALU_ANODES_INPUT', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'PRE_BAKED'
WHERE q.code = 'ALU_ANODE_TYPE';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_ANODE_TYPE', q.id, o.id, NULL, 'ALU_ANODES_SODERBERG', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'SODERBERG'
WHERE q.code = 'ALU_ANODE_TYPE';

-- ALU_PFC_METHOD: method A -> ALU_PFC_METHOD_A, method B -> ALU_PFC_METHOD_B
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PFC_METHOD', q.id, o.id, NULL, 'ALU_PFC_METHOD_A', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'METHOD_A_AE_FREQ_DURATION'
WHERE q.code = 'ALU_PFC_METHOD';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PFC_METHOD', q.id, o.id, NULL, 'ALU_PFC_METHOD_B', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'METHOD_B_AEO_CE'
WHERE q.code = 'ALU_PFC_METHOD';

-- ALU_PFC_METHOD_A: cell technology (any option) -> ALU_FLUE_GAS_TREATMENT
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PFC_METHOD_A', q.id, o.id, NULL, 'ALU_FLUE_GAS_TREATMENT', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'PFPB_L'
WHERE q.code = 'ALU_CELL_TECHNOLOGY';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PFC_METHOD_A', q.id, o.id, NULL, 'ALU_FLUE_GAS_TREATMENT', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'PFPB_M'
WHERE q.code = 'ALU_CELL_TECHNOLOGY';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PFC_METHOD_A', q.id, o.id, NULL, 'ALU_FLUE_GAS_TREATMENT', 2
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'PFPB_MW'
WHERE q.code = 'ALU_CELL_TECHNOLOGY';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PFC_METHOD_A', q.id, o.id, NULL, 'ALU_FLUE_GAS_TREATMENT', 3
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'CWPB'
WHERE q.code = 'ALU_CELL_TECHNOLOGY';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PFC_METHOD_A', q.id, o.id, NULL, 'ALU_FLUE_GAS_TREATMENT', 4
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'SWPB'
WHERE q.code = 'ALU_CELL_TECHNOLOGY';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PFC_METHOD_A', q.id, o.id, NULL, 'ALU_FLUE_GAS_TREATMENT', 5
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'VSS'
WHERE q.code = 'ALU_CELL_TECHNOLOGY';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PFC_METHOD_A', q.id, o.id, NULL, 'ALU_FLUE_GAS_TREATMENT', 6
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'HSS'
WHERE q.code = 'ALU_CELL_TECHNOLOGY';

-- ALU_PFC_METHOD_B: cell technology (CWPB/SWPB) -> ALU_FLUE_GAS_TREATMENT
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PFC_METHOD_B', q.id, o.id, NULL, 'ALU_FLUE_GAS_TREATMENT', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'CWPB'
WHERE q.code = 'ALU_CELL_TECHNOLOGY_OVERVOLTAGE';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PFC_METHOD_B', q.id, o.id, NULL, 'ALU_FLUE_GAS_TREATMENT', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'SWPB'
WHERE q.code = 'ALU_CELL_TECHNOLOGY_OVERVOLTAGE';

-- ALU_FLUE_GAS_TREATMENT: any option -> ALU_ELECTRICITY_SOURCE
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_FLUE_GAS_TREATMENT', q.id, o.id, NULL, 'ALU_ELECTRICITY_SOURCE', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'SODA_ASH'
WHERE q.code = 'ALU_FLUE_GAS_TREATMENT';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_FLUE_GAS_TREATMENT', q.id, o.id, NULL, 'ALU_ELECTRICITY_SOURCE', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'LIMESTONE'
WHERE q.code = 'ALU_FLUE_GAS_TREATMENT';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_FLUE_GAS_TREATMENT', q.id, o.id, NULL, 'ALU_ELECTRICITY_SOURCE', 2
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'NOTHING'
WHERE q.code = 'ALU_FLUE_GAS_TREATMENT';

-- ALU_ELECTRICITY_SOURCE: GRID -> ALU_GRID_CONSUMPTION; OWN_PLANT -> ALU_OWN_PLANT_FUEL_TYPE; PPA -> ALU_PPA_EMISSION_FACTOR (wizard done after PPA step)
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_ELECTRICITY_SOURCE', q.id, o.id, NULL, 'ALU_GRID_CONSUMPTION', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'GRID'
WHERE q.code = 'ALU_ELECTRICITY_SOURCE';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_ELECTRICITY_SOURCE', q.id, o.id, NULL, 'ALU_OWN_PLANT_FUEL_TYPE', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'OWN_PLANT'
WHERE q.code = 'ALU_ELECTRICITY_SOURCE';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_ELECTRICITY_SOURCE', q.id, o.id, NULL, 'ALU_PPA_EMISSION_FACTOR', 2
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'PPA'
WHERE q.code = 'ALU_ELECTRICITY_SOURCE';

-- ALU_PPA_EMISSION_FACTOR: Da -> Unos emision faktora i potrošnja; Ne -> Unesi potrošnju only
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PPA_EMISSION_FACTOR', q.id, o.id, NULL, 'ALU_PPA_EMISSION_FACTOR_AND_CONSUMPTION', 0
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'YES'
WHERE q.code = 'ALU_PPA_HAS_EMISSION_FACTOR';

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'ALU_PPA_EMISSION_FACTOR', q.id, o.id, NULL, 'ALU_PPA_CONSUMPTION_ONLY', 1
FROM question q
JOIN question_option o ON o.question_id = q.id AND o.code = 'NO'
WHERE q.code = 'ALU_PPA_HAS_EMISSION_FACTOR';
