-- ============================================================
-- 010: Seed calculation formulas
-- ============================================================

-- =============================================================================
-- FUEL EMISSIONS: quantity × emission factor (type = Main)
-- Applied per fuel entry. BE loops through all fuel answers for the step.
-- BE resolves: answer.emission_factor → emission_factor_value.value (where type = 'Main')
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'FUEL_COMBUSTION_EMISSIONS',
    'FUEL_EMISSIONS',
    '{QTY} * {EF_VALUE}',
    NULL,
    'FUEL_INPUT',
    'Per-fuel combustion emissions: quantity × emission factor (type = Main). Applied once per fuel entry.'
);

-- =============================================================================
-- PRE-BAKED ANODES: with carbon %  →  amount × (percent / 100) × (44 / 12)
-- Used when user answers DA on ALU_HAS_CARBON_PERCENT
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_ANODE_PREBAKED_WITH_CARBON',
    'ANODE_EMISSIONS',
    '{QTY} * ({CARBON_PCT} / 100) * (44 / 12)',
    'ALUMINIUM',
    'ALU_ANODES_INPUT',
    'Pre-baked anode emissions when carbon % is known: amount × (percent / 100) × (44 / 12)'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_ANODE_PREBAKED_WITH_CARBON' AND q.code = 'ALU_ANODES_QTY';

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'CARBON_PCT', q.id, 2
FROM calculation_formula f, question q
WHERE f.code = 'ALU_ANODE_PREBAKED_WITH_CARBON' AND q.code = 'ALU_ANODE_CARBON_PERCENT';

-- =============================================================================
-- PRE-BAKED ANODES: no carbon %  →  amount × (44 / 12) × 0.99
-- Used when user answers NE on ALU_HAS_CARBON_PERCENT
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_ANODE_PREBAKED_DEFAULT',
    'ANODE_EMISSIONS',
    '{QTY} * (44 / 12) * 0.99',
    'ALUMINIUM',
    'ALU_ANODES_INPUT',
    'Pre-baked anode emissions using default 99% carbon content: amount × (44 / 12) × 0.99'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_ANODE_PREBAKED_DEFAULT' AND q.code = 'ALU_ANODES_QTY';

-- =============================================================================
-- SÖDERBERG ANODES: with carbon %  →  amount × (percent / 100) × (44 / 12)
-- Used when user answers DA on ALU_SODERBERG_HAS_CARBON_PERCENT
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_ANODE_SODERBERG_WITH_CARBON',
    'ANODE_EMISSIONS',
    '{QTY} * ({CARBON_PCT} / 100) * (44 / 12)',
    'ALUMINIUM',
    'ALU_ANODES_SODERBERG',
    'Söderberg anode emissions when carbon % is known: amount × (percent / 100) × (44 / 12)'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_ANODE_SODERBERG_WITH_CARBON' AND q.code = 'ALU_SODERBERG_PASTE_QTY';

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'CARBON_PCT', q.id, 2
FROM calculation_formula f, question q
WHERE f.code = 'ALU_ANODE_SODERBERG_WITH_CARBON' AND q.code = 'ALU_SODERBERG_CARBON_PERCENT';

-- =============================================================================
-- SÖDERBERG ANODES: no carbon %  →  amount × (44 / 12) × 0.85
-- Used when user answers NE on ALU_SODERBERG_HAS_CARBON_PERCENT
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_ANODE_SODERBERG_DEFAULT',
    'ANODE_EMISSIONS',
    '{QTY} * (44 / 12) * 0.85',
    'ALUMINIUM',
    'ALU_ANODES_SODERBERG',
    'Söderberg anode emissions using default 85% carbon content: amount × (44 / 12) × 0.85'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_ANODE_SODERBERG_DEFAULT' AND q.code = 'ALU_SODERBERG_PASTE_QTY';

-- =============================================================================
-- PFC EMISSIONS — METHOD A: Anode Effect Frequency (Frekvencija anode effecta)
--
-- Formula:
--   frekvencija × trajanje × SEF_CF4 × proizvodnja × (11100 × FC2F6 + 6630)
--
-- Where:
--   FREQ      = ALU_AE_FREQUENCY      (number anode effects / cell-day)
--   DURATION  = ALU_AE_AVG_DURATION   (anode effect minutes / occurrence)
--   QTY_ALU   = ALU_PRIMARY_AL_QTY    (tonnes of primary aluminium)
--   SEF_CF4   = anode_effect_frequency.sef_cf4  (looked up by ALU_CELL_TECHNOLOGY answer)
--   FC2F6     = anode_effect_frequency.fc2f6    (looked up by ALU_CELL_TECHNOLOGY answer)
--
-- BE resolves SEF_CF4 and FC2F6 from the anode_effect_frequency table
-- using the technology_code that matches the selected ALU_CELL_TECHNOLOGY option.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_PFC_ANODE_EFFECT_FREQUENCY',
    'PFC_EMISSIONS',
    '{FREQ} * {DURATION} * {SEF_CF4} * {QTY_ALU} * (11100 * {FC2F6} + 6630)',
    'ALUMINIUM',
    'ALU_PFC_METHOD_A',
    'PFC emissions (Method A – Anode Effect Frequency): frekvencija × trajanje × SEF_CF4 × proizvodnja × (11100 × FC2F6 + 6630). SEF_CF4 and FC2F6 are resolved from anode_effect_frequency table by the selected cell technology.'
);

-- Direct user inputs
INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'FREQ', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PFC_ANODE_EFFECT_FREQUENCY' AND q.code = 'ALU_AE_FREQUENCY';

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'DURATION', q.id, 2
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PFC_ANODE_EFFECT_FREQUENCY' AND q.code = 'ALU_AE_AVG_DURATION';

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY_ALU', q.id, 3
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PFC_ANODE_EFFECT_FREQUENCY' AND q.code = 'ALU_PRIMARY_AL_QTY';

-- Lookup inputs: BE resolves actual values from anode_effect_frequency table
-- using the technology_code that matches the selected option
INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'SEF_CF4', q.id, 4
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PFC_ANODE_EFFECT_FREQUENCY' AND q.code = 'ALU_CELL_TECHNOLOGY';

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'FC2F6', q.id, 5
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PFC_ANODE_EFFECT_FREQUENCY' AND q.code = 'ALU_CELL_TECHNOLOGY';

-- =============================================================================
-- PFC EMISSIONS — METHOD B: Anode Effect Overvoltage
--
-- Formula:
--   (AEO / CE) × production × SEF_CF4 × (11100 × FC2F6 + 6630)
--
-- Where:
--   AEO       = ALU_AEO_VALUE                    (mV)
--   CE        = ALU_CE_CURRENT_EFFICIENCY         (%)
--   QTY_ALU   = ALU_PRIMARY_AL_QTY_OVERVOLTAGE   (tonnes of primary aluminium)
--   SEF_CF4   = anode_effect_overvoltage.sef_cf4  (looked up by ALU_CELL_TECHNOLOGY_OVERVOLTAGE answer)
--   FC2F6     = anode_effect_overvoltage.fc2f6    (looked up by ALU_CELL_TECHNOLOGY_OVERVOLTAGE answer)
--
-- BE resolves SEF_CF4 and FC2F6 from the anode_effect_overvoltage table
-- using the technology_code that matches the selected ALU_CELL_TECHNOLOGY_OVERVOLTAGE option.
-- Only CWPB and SWPB are available for this method.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_PFC_ANODE_EFFECT_OVERVOLTAGE',
    'PFC_EMISSIONS',
    '({AEO} / {CE}) * {QTY_ALU} * {SEF_CF4} * (11100 * {FC2F6} + 6630)',
    'ALUMINIUM',
    'ALU_PFC_METHOD_B',
    'PFC emissions (Method B – Anode Effect Overvoltage): (AEO / CE) × production × SEF_CF4 × (11100 × FC2F6 + 6630). SEF_CF4 and FC2F6 are resolved from anode_effect_overvoltage table by the selected cell technology (CWPB or SWPB).'
);

-- Direct user inputs
INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'AEO', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PFC_ANODE_EFFECT_OVERVOLTAGE' AND q.code = 'ALU_AEO_VALUE';

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'CE', q.id, 2
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PFC_ANODE_EFFECT_OVERVOLTAGE' AND q.code = 'ALU_CE_CURRENT_EFFICIENCY';

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY_ALU', q.id, 3
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PFC_ANODE_EFFECT_OVERVOLTAGE' AND q.code = 'ALU_PRIMARY_AL_QTY_OVERVOLTAGE';

-- Lookup inputs: BE resolves actual values from anode_effect_overvoltage table
-- using the technology_code that matches the selected option (CWPB or SWPB)
INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'SEF_CF4', q.id, 4
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PFC_ANODE_EFFECT_OVERVOLTAGE' AND q.code = 'ALU_CELL_TECHNOLOGY_OVERVOLTAGE';

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'FC2F6', q.id, 5
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PFC_ANODE_EFFECT_OVERVOLTAGE' AND q.code = 'ALU_CELL_TECHNOLOGY_OVERVOLTAGE';

-- =============================================================================
-- FLUE GAS TREATMENT — SODA ASH
--
-- Formula:  quantity (tonnes) × 1000 × 0.415 (kgCO2e/kg)
--
-- Applied when the user selects SODA_ASH on ALU_FLUE_GAS_TREATMENT.
-- This step can be traversed with different pass_codes:
--   - 'PRIMARY'   (unwrought primary aluminium path)
--   - 'SECONDARY' (secondary / scrap aluminium path)
-- When both primary and secondary need flue gas treatment, the step is
-- traversed TWICE (once per pass_code), each with its own answers.
-- Do NOT use a single 'BOTH' pass — that would merge the quantities
-- and lose the ability to attribute emissions to each path.
-- The BE should apply the formula once per pass, using the pass-specific
-- answer for ALU_FLUE_GAS_QTY. Aluminium products do NOT pass through this step.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_FLUE_GAS_SODA_ASH',
    'FLUE_GAS_EMISSIONS',
    '{QTY} * 1000 * 0.415',
    'ALUMINIUM',
    'ALU_FLUE_GAS_TREATMENT',
    'Flue gas treatment emissions (Soda ash): quantity (tonnes) × 1000 × 0.415 kgCO2e/kg. Applied when SODA_ASH is selected. Step traversed per pass_code (PRIMARY / SECONDARY). AL products do NOT pass through.'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_FLUE_GAS_SODA_ASH' AND q.code = 'ALU_FLUE_GAS_QTY';

-- =============================================================================
-- FLUE GAS TREATMENT — LIMESTONE
--
-- Formula:  quantity (tonnes) × 1000 × 0.44 (kgCO2e/kg)
--
-- Applied when the user selects LIMESTONE on ALU_FLUE_GAS_TREATMENT.
-- Same pass_code logic as Soda Ash: traversed per pass (PRIMARY / SECONDARY),
-- never with a single 'BOTH' pass. AL products do NOT pass through.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_FLUE_GAS_LIMESTONE',
    'FLUE_GAS_EMISSIONS',
    '{QTY} * 1000 * 0.44',
    'ALUMINIUM',
    'ALU_FLUE_GAS_TREATMENT',
    'Flue gas treatment emissions (Limestone): quantity (tonnes) × 1000 × 0.44 kgCO2e/kg. Applied when LIMESTONE is selected. Step traversed per pass_code (PRIMARY / SECONDARY). AL products do NOT pass through.'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_FLUE_GAS_LIMESTONE' AND q.code = 'ALU_FLUE_GAS_QTY';

-- =============================================================================
-- GRID ELECTRICITY EMISSIONS
--
-- Formula:  consumption (kWh) × emission factor (type = Main)
--
-- The user enters grid consumption in kWh via ALU_GRID_CONSUMPTION_AMOUNT.
-- BE resolves {EF_VALUE} via EmissionFactorRepository.findByCountryAndYear():
--   1. Get the company's country from companies.country
--   2. Query emission_factors WHERE subsubsector = country,
--      type = 'Main', year = reportYear (default 2025)
--   3. Prefers 'kWh (Net CV)', falls back to 'kWh'
--   4. Takes first result.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_GRID_ELECTRICITY_EMISSIONS',
    'GRID_ELECTRICITY_EMISSIONS',
    '{QTY} * {EF_VALUE}',
    'ALUMINIUM',
    'ALU_GRID_CONSUMPTION',
    'Grid electricity emissions: consumption (kWh) × grid emission factor for company country. BE resolves EF_VALUE via findByCountryAndYear(company.country, reportYear). Filters: subsubsector=country, type=Main, year=reportYear (default 2025), denominator preference: kWh (Net CV) > kWh.'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_GRID_ELECTRICITY_EMISSIONS' AND q.code = 'ALU_GRID_CONSUMPTION_AMOUNT';

-- =============================================================================
-- OWN POWER PLANT ELECTRICITY EMISSIONS
--
-- Formula:  consumption (kWh) × fuel emission factor (type = Main)
--
-- The user first selects fuel type (ALU_OWN_PLANT_FUEL_TYPE), then enters
-- consumption in kWh (ALU_OWN_PLANT_CONSUMPTION_AMOUNT).
--
-- BE resolves {EF_VALUE} via EmissionFactorRepository.findByFuelNameAndYear():
--   1. Get option_code from ALU_OWN_PLANT_FUEL_TYPE answer
--   2. Map option_code to emission_factor_name:
--        COAL        → 'Coal (electricity generation)'
--        NATURAL_GAS → 'Natural gas'
--        FUEL_OIL    → 'Burning oil'
--        MAZUT       → 'Fuel oil'
--        BIOMASS     → 'Wood logs'
--        BIOGAS      → 'Biogas'
--        RENEWABLES  → EF = 0 (skip query)
--   3. Query: findByFuelNameAndYear(name, reportYear)
--        Filters: type = 'Main', year = reportYear (default 2025),
--        denominator = 'kWh'
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_OWN_PLANT_ELECTRICITY_EMISSIONS',
    'OWN_PLANT_ELECTRICITY_EMISSIONS',
    '{QTY} * {EF_VALUE}',
    'ALUMINIUM',
    'ALU_OWN_PLANT_CONSUMPTION',
    'Own power plant electricity emissions: consumption (kWh) × fuel emission factor. BE resolves EF_VALUE via EmissionFactorRepository.findByFuelNameAndYear(name, reportYear). Filters: type=Main, year=reportYear (default 2025), denominator=kWh. RENEWABLES → EF=0.'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_OWN_PLANT_ELECTRICITY_EMISSIONS' AND q.code = 'ALU_OWN_PLANT_CONSUMPTION_AMOUNT';

-- FUEL_TYPE mapped so BE knows which question to read for emission factor lookup
INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'EF_VALUE', q.id, 2
FROM calculation_formula f, question q
WHERE f.code = 'ALU_OWN_PLANT_ELECTRICITY_EMISSIONS' AND q.code = 'ALU_OWN_PLANT_FUEL_TYPE';

-- =============================================================================
-- PPA ELECTRICITY EMISSIONS (user has verified emission factor)
--
-- Formula:  consumption (kWh) × emission factor (kgCO2e/kWh)
--
-- Both values are entered directly by the user on step
-- ALU_PPA_EMISSION_FACTOR_AND_CONSUMPTION (when PPA "Da" is selected).
-- No BE lookup needed — user provides their own verified EF.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_PPA_ELECTRICITY_EMISSIONS',
    'PPA_ELECTRICITY_EMISSIONS',
    '{QTY} * {EF}',
    'ALUMINIUM',
    'ALU_PPA_EMISSION_FACTOR_AND_CONSUMPTION',
    'PPA electricity emissions: consumption (kWh) × user-provided emission factor (kgCO2e/kWh). Both values entered directly by the user.'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PPA_ELECTRICITY_EMISSIONS' AND q.code = 'ALU_PPA_EF_CONSUMPTION';

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'EF', q.id, 2
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PPA_ELECTRICITY_EMISSIONS' AND q.code = 'ALU_PPA_EF_VALUE';

-- =============================================================================
-- PPA ELECTRICITY EMISSIONS (user does NOT have verified emission factor)
--
-- Formula:  consumption (kWh) × emission factor (type = Main)
--
-- The user only enters consumption (ALU_PPA_CONSUMPTION_ONLY_AMOUNT).
-- BE resolves {EF_VALUE} via EmissionFactorRepository.findByCountryAndYear():
--   1. Get the company's country from companies.country
--   2. Query emission_factors WHERE subsubsector = country,
--      type = 'Main', year = reportYear (default 2025)
--   3. Prefers 'kWh (Net CV)', falls back to 'kWh'
--   4. Takes first result.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_PPA_ELECTRICITY_EMISSIONS_NO_EF',
    'PPA_ELECTRICITY_EMISSIONS',
    '{QTY} * {EF_VALUE}',
    'ALUMINIUM',
    'ALU_PPA_CONSUMPTION_ONLY',
    'PPA electricity emissions (no verified EF): consumption (kWh) × grid emission factor. BE resolves EF_VALUE via findByCountryAndYear(company.country, reportYear). Filters: subsubsector=country, type=Main, year=reportYear (default 2025), denominator preference: kWh (Net CV) > kWh.'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_PPA_ELECTRICITY_EMISSIONS_NO_EF' AND q.code = 'ALU_PPA_CONSUMPTION_ONLY_AMOUNT';

-- =============================================================================
-- SECONDARY ALUMINIUM — EMBEDDED EMISSIONS (user has data)
--
-- Formula:  quantity (tonne) × 1000 × embedded emissions (kgCO2e/kg)
--
-- Applied when the user answers DA on ALU_SECONDARY_EMBEDDED_EMISSIONS
-- and enters the embedded CO2e value.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_SECONDARY_EMBEDDED_WITH_VALUE',
    'SECONDARY_EMBEDDED_EMISSIONS',
    '{QTY} * 1000 * {EMBEDDED_EF}',
    'ALUMINIUM',
    'ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE',
    'Secondary aluminium embedded emissions (user has data): quantity (tonne) × 1000 × embedded CO2e (kgCO2e/kg).'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_SECONDARY_EMBEDDED_WITH_VALUE' AND q.code = 'ALU_SECONDARY_UNWROUGHT_QTY';

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'EMBEDDED_EF', q.id, 2
FROM calculation_formula f, question q
WHERE f.code = 'ALU_SECONDARY_EMBEDDED_WITH_VALUE' AND q.code = 'ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE';

-- =============================================================================
-- SECONDARY ALUMINIUM — EMBEDDED EMISSIONS (user does NOT have data)
--
-- Formula:  quantity (tonne) × 1000 × 10.49 (kgCO2e/kg)
--
-- Applied when the user answers NE on ALU_SECONDARY_EMBEDDED_EMISSIONS.
-- Uses default embedded emission factor of 10.49 kgCO2e/kg.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_SECONDARY_EMBEDDED_DEFAULT',
    'SECONDARY_EMBEDDED_EMISSIONS',
    '{QTY} * 1000 * 10.49',
    'ALUMINIUM',
    'ALU_SECONDARY_EMBEDDED_EMISSIONS',
    'Secondary aluminium embedded emissions (no data): quantity (tonne) × 1000 × 10.49 kgCO2e/kg (default). Applied when user answers NE on embedded emissions question.'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_SECONDARY_EMBEDDED_DEFAULT' AND q.code = 'ALU_SECONDARY_UNWROUGHT_QTY';

-- =============================================================================
-- SECONDARY ALUMINIUM — FUEL COMBUSTION EMISSIONS
--
-- Formula:  quantity × emission factor (type = Main)
--
-- Applied per fuel entry on step ALU_SECONDARY_FUEL_INPUT.
-- BE resolves EF_VALUE from emission_factor_values (type = 'Main')
-- based on the selected fuel type.
-- Same pattern as FUEL_COMBUSTION_EMISSIONS.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_SECONDARY_FUEL_COMBUSTION',
    'SECONDARY_FUEL_EMISSIONS',
    '{QTY} * {EF_VALUE}',
    'ALUMINIUM',
    'ALU_SECONDARY_FUEL_INPUT',
    'Secondary aluminium fuel combustion emissions: quantity × emission factor (type = Main). Applied once per fuel entry.'
);

-- =============================================================================
-- SECONDARY ALUMINIUM — RELATED ACTIVITIES FUEL COMBUSTION EMISSIONS
--
-- Formula:  quantity × emission factor (type = Main)
--
-- Applied per fuel entry on step ALU_SECONDARY_FUEL_RELATED
-- (skimmings, slag processing, etc.).
-- Same pattern as above.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_SECONDARY_FUEL_RELATED_COMBUSTION',
    'SECONDARY_FUEL_RELATED_EMISSIONS',
    '{QTY} * {EF_VALUE}',
    'ALUMINIUM',
    'ALU_SECONDARY_FUEL_RELATED',
    'Secondary aluminium related activities fuel combustion emissions: quantity × emission factor (type = Main). Applied once per fuel entry (skimmings, slag, etc.).'
);

-- =============================================================================
-- EXTERNAL SUPPLIERS — EMBEDDED EMISSIONS (user has data)
--
-- Formula:  quantity (kg) × embedded emissions (kgCO2e/kg)
--
-- Applied when user answers DA on ALU_EXTERNAL_EMBEDDED_DATA
-- and enters the embedded CO2e value + purchased quantity.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_EXTERNAL_EMBEDDED_WITH_VALUE',
    'EXTERNAL_EMBEDDED_EMISSIONS',
    '{QTY} * {EMBEDDED_EF}',
    'ALUMINIUM',
    'ALU_EXTERNAL_PURCHASED_QTY',
    'External suppliers embedded emissions (user has data): quantity (kg) × embedded CO2e (kgCO2e/kg).'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_EXTERNAL_EMBEDDED_WITH_VALUE' AND q.code = 'ALU_EXTERNAL_PURCHASED_QTY';

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'EMBEDDED_EF', q.id, 2
FROM calculation_formula f, question q
WHERE f.code = 'ALU_EXTERNAL_EMBEDDED_WITH_VALUE' AND q.code = 'ALU_EXTERNAL_EMBEDDED_VALUE';

-- =============================================================================
-- EXTERNAL SUPPLIERS — EMBEDDED EMISSIONS (user does NOT have data)
--
-- Formula:  quantity (kg) × 10.49 (kgCO2e/kg)
--
-- Applied when user answers NE on ALU_EXTERNAL_EMBEDDED_DATA.
-- Uses default embedded emission factor of 10.49 kgCO2e/kg.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_EXTERNAL_EMBEDDED_DEFAULT',
    'EXTERNAL_EMBEDDED_EMISSIONS',
    '{QTY} * 10.49',
    'ALUMINIUM',
    'ALU_EXTERNAL_PURCHASED_QTY',
    'External suppliers embedded emissions (no data): quantity (kg) × 10.49 kgCO2e/kg (default). Applied when user answers NE on embedded emissions question.'
);

INSERT INTO calculation_formula_input (formula_id, variable_name, question_id, sort_order)
SELECT f.id, 'QTY', q.id, 1
FROM calculation_formula f, question q
WHERE f.code = 'ALU_EXTERNAL_EMBEDDED_DEFAULT' AND q.code = 'ALU_EXTERNAL_PURCHASED_QTY';

-- =============================================================================
-- ALUMINIUM PRECURSORS — EMBEDDED EMISSIONS
--
-- Formula:  quantity (kg) × embedded emissions (kgCO2e/kg)
--
-- Applied per precursor entry on step ALU_PRODUCTS_PRECURSORS.
-- Each entry is stored as a calculation_answer row with value_text = JSON:
--   {"vrsta":"...","kolicina":"...","ugradjene_emisije":"..."}
-- BE parses kolicina and ugradjene_emisije from each entry and applies
-- the formula once per precursor.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_PRECURSOR_EMBEDDED_EMISSIONS',
    'PRECURSOR_EMBEDDED_EMISSIONS',
    '{QTY} * {EMBEDDED_EF}',
    'ALUMINIUM',
    'ALU_PRODUCTS_PRECURSORS',
    'Precursor embedded emissions: quantity (kg) × embedded CO2e (kgCO2e/kg). Applied once per precursor entry. BE parses kolicina and ugradjene_emisije from JSON value_text of ALU_PRECURSOR_ENTRY answers.'
);

-- =============================================================================
-- AL PRODUCTS — REMAINING FUEL COMBUSTION EMISSIONS
--
-- Formula:  quantity × emission factor (type = Main)
--
-- Applied per fuel entry on step ALU_PRODUCTS_REMAINING_FUEL_INPUT.
-- This is the second-pass fuel step for AL products (after precursors +
-- alloying), covering processing activities: zagrijavanje, peći, termička
-- obrada, livenje, zavarivanje, završna obrada, etc.
-- BE resolves EF_VALUE from emission_factor_values (type = 'Main').
-- Same pattern as FUEL_COMBUSTION_EMISSIONS.
-- =============================================================================
INSERT INTO calculation_formula (code, output_code, expression, flow_code, step_code, description)
VALUES (
    'ALU_PRODUCTS_REMAINING_FUEL_COMBUSTION',
    'PRODUCTS_REMAINING_FUEL_EMISSIONS',
    '{QTY} * {EF_VALUE}',
    'ALUMINIUM',
    'ALU_PRODUCTS_REMAINING_FUEL_INPUT',
    'AL products remaining fuel combustion emissions: quantity × emission factor (type = Main). Applied once per fuel entry (zagrijavanje, peći, livenje, zavarivanje, etc.).'
);
