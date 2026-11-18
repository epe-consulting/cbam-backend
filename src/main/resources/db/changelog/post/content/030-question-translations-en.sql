-- English translations (lang = 'en') of every aluminium (ALU_*), generic fuel (FUEL_*),
-- iron and steel (IS_*) and shared (CBAM_*) question and option, including the electricity
-- questions that the wizard currently skips (user decision 2026-11-17: keep them translated).
--
-- Base text (Bosnian) is in question / question_option (standardised in post/content/029).
-- Missing translation -> the API falls back to the Bosnian base text.
--
-- English terminology follows the English sources in docs/cbam-sources:
--   * "unwrought aluminium", "aluminium products", ingots/billets/slabs, secondary melting,
--     "de-coating and de-oiling", "treatment of skimmings and slag recovery",
--     "flue gas treatment, from soda ash or limestone": IR 2025/2547 Annex I 3.17-3.18 (pp. 25-26)
--   * "anode effect", "number anode effects/cell-day", "anode effect minutes/occurrence",
--     "anode effect overvoltage", "current efficiency", cell technology names: IR 2025/2547 Annex II
--     B.7.1-B.7.2 and Table 1 (pp. 45-47)
--   * "Tonnes scrap used for producing 1 t of the product", "% of scrap that is pre-consumer scrap",
--     "If the total content of elements other than aluminium exceeds 1 %...": IR 2025/2547 Annex IV
--     point 2 (p. 85)
--   * "Pre-baked anodes", "Anode paste (Søderberg route)": Guidance 05e Aluminium (p. 13)
--   * "power purchase agreement (PPA)": IR 2025/2547 Annex III (p. 56)
--   * "standard method", "mass balance", "measurable heat", "waste gas", "flue gas cleaning",
--     "converter gas", "coke oven gas", "reducing agents", "accredited verifier": IR 2025/2547 Annex II
--   * "embedded emissions", "default values", "precursor", "installation", "reporting period",
--     "mark-up": Regulation (EU) 2023/956 (consolidated) and IR 2025/2547
--   * act titles: "Implementing Regulation (EU) 2025/2547" / "(EU) 2025/2621" (title pages of the OJ texts)
-- Cell technology names stay in English in both languages (user decision D7).

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Product category', 'Select the product category.'
FROM question q WHERE q.code = 'CBAM_PRODUCT_CATEGORY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Enter the product name, CN code, quantity and country of origin', 'You can add more products with the add button.'
FROM question q WHERE q.code = 'CBAM_PRODUCT_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Reporting period – from', 'Select the start date of the reporting period.'
FROM question q WHERE q.code = 'CBAM_REPORTING_PERIOD_FROM'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Reporting period – to', 'Select the end date of the reporting period.'
FROM question q WHERE q.code = 'CBAM_REPORTING_PERIOD_TO'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', '1) What is the AEO (anode effect overvoltage) value per cell?', 'AEO is expressed in mV and is the time-integrated excess voltage above the target voltage. Unit: mV'
FROM question q WHERE q.code = 'ALU_AEO_VALUE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', '2) What is the average duration of one anode effect?', 'Unit: anode effect minutes / occurrence'
FROM question q WHERE q.code = 'ALU_AE_AVG_DURATION'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', '1) What is the anode effect frequency?', 'Unit: number of anode effects / cell-day'
FROM question q WHERE q.code = 'ALU_AE_FREQUENCY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'What quantity of anodes was consumed?', 'Enter the quantity in tonnes (t).'
FROM question q WHERE q.code = 'ALU_ANODES_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Unit', NULL
FROM question q WHERE q.code = 'ALU_ANODES_UNIT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Carbon content (%)', 'Enter the carbon content of the anodes in %.'
FROM question q WHERE q.code = 'ALU_ANODE_CARBON_PERCENT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Which anode type is used in your aluminium electrolysis process?', 'Select one option.'
FROM question q WHERE q.code = 'ALU_ANODE_TYPE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', '4) Which electrolytic cell technology do you use?', 'Select one option.'
FROM question q WHERE q.code = 'ALU_CELL_TECHNOLOGY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', '4) Which electrolytic cell technology do you use?', 'Select one option (only CWPB and SWPB are available for the AEO method).'
FROM question q WHERE q.code = 'ALU_CELL_TECHNOLOGY_OVERVOLTAGE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', '2) What is the average current efficiency (CE) of aluminium production?', 'Unit: % — enter the value in percent, e.g. 95 for 95 %. The value 0.95 is read as 0.95 %, not as 95 %.'
FROM question q WHERE q.code = 'ALU_CE_CURRENT_EFFICIENCY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'What data do you have?', 'Select one option.'
FROM question q WHERE q.code = 'ALU_DATA_AVAILABILITY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Which CBAM good does the importer declare?', 'Select one option.'
FROM question q WHERE q.code = 'ALU_DECLARATION_PRODUCT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Where does the electricity come from?', 'Select one option.'
FROM question q WHERE q.code = 'ALU_ELECTRICITY_SOURCE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Do you have data on the embedded emissions of the unwrought aluminium?', 'Select one option.'
FROM question q WHERE q.code = 'ALU_EXTERNAL_EMBEDDED_DATA'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'What are the emissions?', 'Enter the value in kg CO₂e/kg.'
FROM question q WHERE q.code = 'ALU_EXTERNAL_EMBEDDED_VALUE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Enter the quantity of unwrought aluminium', 'Enter the value in kg.'
FROM question q WHERE q.code = 'ALU_EXTERNAL_PURCHASED_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Enter the type, quantity, origin and, if applicable, the embedded emissions of the unwrought aluminium', 'For each entry: country of origin, quantity (kg), whether the embedded emissions are known. Use the add button to add more entries.'
FROM question q WHERE q.code = 'ALU_EXTERNAL_UNWROUGHT_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity of limestone (t)', 'Quantity of limestone (CaCO3) consumed in the reporting period, in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_LIMESTONE_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity (t)', 'Enter the quantity in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity of soda ash (t)', 'Quantity of soda ash (Na2CO3) consumed in the reporting period, in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_SODA_ASH_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Does your aluminium production process use soda ash or limestone for flue gas treatment?', 'Select everything used in this production process (both soda ash and limestone may be selected). For each selected material, enter the quantity consumed in tonnes (t).'
FROM question q WHERE q.code = 'ALU_FLUE_GAS_TREATMENT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Electricity consumption from the grid (kWh)', 'Enter the electricity consumed from the grid in kWh.'
FROM question q WHERE q.code = 'ALU_GRID_CONSUMPTION_AMOUNT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Do you have data on the carbon content (%) of the anodes?', NULL
FROM question q WHERE q.code = 'ALU_HAS_CARBON_PERCENT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'If the total content of elements other than aluminium exceeds 1 %, the total percentage of such elements', 'Enter the value in % (leave empty or 0 if ≤ 1 %).'
FROM question q WHERE q.code = 'ALU_OTHER_ELEMENTS_PCT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Have you already calculated the embedded emissions of the unwrought aluminium?', 'Select one option.'
FROM question q WHERE q.code = 'ALU_OWN_EMBEDDED_EMISSIONS'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Enter the consumption from your own power plant (kWh)', 'Enter the electricity consumed from your own power plant in kWh.'
FROM question q WHERE q.code = 'ALU_OWN_PLANT_CONSUMPTION_AMOUNT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Fuel type in your own power plant:', 'Select the fuel type used by your own power plant.'
FROM question q WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'To select the appropriate CBAM-compliant method for calculating PFC emissions from primary aluminium production, we need to confirm which data are available from your process control system:', 'Select one option.'
FROM question q WHERE q.code = 'ALU_PFC_METHOD'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Enter the consumption (kWh)', 'Enter the electricity consumed under the PPA. Unit: kWh.'
FROM question q WHERE q.code = 'ALU_PPA_CONSUMPTION_ONLY_AMOUNT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Consumption (kWh)', 'Enter the electricity consumed under the PPA. Unit: kWh.'
FROM question q WHERE q.code = 'ALU_PPA_EF_CONSUMPTION'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Emission factor (kg CO₂/kWh)', 'Enter the emission factor from the PPA. Unit: kg CO₂/kWh.'
FROM question q WHERE q.code = 'ALU_PPA_EF_VALUE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Do you have a verified emission factor from this PPA?', 'Select Yes if you have a verified emission factor for the PPA; otherwise select No.'
FROM question q WHERE q.code = 'ALU_PPA_HAS_EMISSION_FACTOR'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Enter the type, quantity and embedded emissions of the aluminium precursors', 'For each precursor: type, quantity, embedded emissions. Use the add button to add more entries.'
FROM question q WHERE q.code = 'ALU_PRECURSOR_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', '3) What is the total quantity of primary aluminium produced in the period under consideration?', 'Enter the quantity in tonnes (t).'
FROM question q WHERE q.code = 'ALU_PRIMARY_AL_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', '3) What is the total quantity of primary aluminium produced in the period under consideration?', 'Enter the quantity in tonnes (t).'
FROM question q WHERE q.code = 'ALU_PRIMARY_AL_QTY_OVERVOLTAGE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Are alloying elements added AFTER the production of unwrought aluminium (e.g. during casting, alloy making, forming) and is their share above 5 %?', 'Select one option.'
FROM question q WHERE q.code = 'ALU_PRODUCTS_ALLOYING'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'What is the share of alloying elements added after the production of unwrought aluminium?', 'Enter the value in %.'
FROM question q WHERE q.code = 'ALU_PRODUCTS_ALLOYING_PERCENT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Please list the types and quantities of fuel used in the processing steps (heating, furnaces, heat treatment, casting, welding, finishing etc.).', 'For each fuel: fuel type, quantity, unit. Use the add button to add more fuels.'
FROM question q WHERE q.code = 'ALU_PRODUCTS_FUEL_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Please list the types and quantities of fuel used in the remaining processing steps (heating, furnaces, heat treatment, casting, welding, finishing etc.).', 'For each fuel: fuel type, quantity, unit. Use the add button to add more fuels.'
FROM question q WHERE q.code = 'ALU_PRODUCTS_REMAINING_FUEL_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Do you use unwrought aluminium as an input material for the production of aluminium products in this installation?', 'Select one option.'
FROM question q WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Percentage of scrap that is pre-consumer scrap', 'Enter the value in %.'
FROM question q WHERE q.code = 'ALU_SCRAP_PRE_CONSUMER_PCT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Tonnes of scrap used for producing 1 t of the unwrought aluminium product', 'Enter the value in tonnes (t).'
FROM question q WHERE q.code = 'ALU_SCRAP_TONNES'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Does the final product of secondary melting contain more than 5 % alloying elements?', 'Select Yes (> 5 %) or No (≤ 5 %).'
FROM question q WHERE q.code = 'ALU_SECONDARY_ALLOYING_ELEMENTS'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'What is the share of alloying elements in the final product?', 'Enter the share in percent (%).'
FROM question q WHERE q.code = 'ALU_SECONDARY_ALLOYING_PERCENT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Do you have data on the embedded emissions (CO₂e) of this unwrought aluminium?', 'Select Yes or No.'
FROM question q WHERE q.code = 'ALU_SECONDARY_EMBEDDED_EMISSIONS'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Enter the embedded emissions (CO₂e) of this unwrought aluminium', 'Enter the value. Unit: kg CO₂e/kg'
FROM question q WHERE q.code = 'ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity', NULL
FROM question q WHERE q.code = 'ALU_SECONDARY_FUEL_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity', NULL
FROM question q WHERE q.code = 'ALU_SECONDARY_FUEL_RELATED_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Please list the types and quantities of fuel used in associated activities, including treatment of skimmings and slag recovery. For each fuel, state: fuel type, quantity and unit.', NULL
FROM question q WHERE q.code = 'ALU_SECONDARY_FUEL_RELATED_STEP_LABEL'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Fuel type', NULL
FROM question q WHERE q.code = 'ALU_SECONDARY_FUEL_RELATED_TYPE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Unit', NULL
FROM question q WHERE q.code = 'ALU_SECONDARY_FUEL_RELATED_UNIT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Please list the types and quantities of fuel used for the following activities: drying and pre-heating of raw materials, melting furnaces, pre-treatment of scrap (de-coating, de-oiling), combustion of the related residues, casting of ingots, billets or slabs. For each fuel, state: fuel type, quantity and unit.', NULL
FROM question q WHERE q.code = 'ALU_SECONDARY_FUEL_STEP_LABEL'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Fuel type', NULL
FROM question q WHERE q.code = 'ALU_SECONDARY_FUEL_TYPE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Unit', NULL
FROM question q WHERE q.code = 'ALU_SECONDARY_FUEL_UNIT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'What quantity of unwrought aluminium from other sources was used in the process?', 'Unit: t'
FROM question q WHERE q.code = 'ALU_SECONDARY_UNWROUGHT_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Do you use unwrought aluminium from other sources, apart from aluminium scrap, in the secondary melting process?', 'Select Yes or No.'
FROM question q WHERE q.code = 'ALU_SECONDARY_UNWROUGHT_SOURCES'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Carbon content (%)', 'Enter the carbon content of the anode paste. Formula: quantity × (percent/100) × (44/12)'
FROM question q WHERE q.code = 'ALU_SODERBERG_CARBON_PERCENT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Do you have data on the carbon content?', 'Select Yes or No. If you select Yes, enter the carbon content.'
FROM question q WHERE q.code = 'ALU_SODERBERG_HAS_CARBON_PERCENT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity of anode paste (t)', 'Enter the quantity of anode paste in tonnes (t).'
FROM question q WHERE q.code = 'ALU_SODERBERG_PASTE_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Total direct emissions (t CO₂e)', NULL
FROM question q WHERE q.code = 'ALU_TOTAL_DIRECT_EMISSIONS'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'How was this unwrought aluminium produced (most emissions occur at this stage)?', 'Select one option.'
FROM question q WHERE q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Quantity', NULL
FROM question q WHERE q.code = 'FUEL_QTY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Enter all fuels consumed.', NULL
FROM question q WHERE q.code = 'FUEL_STEP_LABEL'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Fuel type', NULL
FROM question q WHERE q.code = 'FUEL_TYPE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Unit', NULL
FROM question q WHERE q.code = 'FUEL_UNIT'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'On which data do you base the calculation of the embedded emissions?', 'Default values are laid down in Implementing Regulation (EU) 2025/2621. Actual values require monitoring data of the installation and verification by an accredited verifier.'
FROM question q WHERE q.code = 'IS_DATA_SOURCE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Electricity consumption – agglomerated ores only (sinter/pellets)', 'Indirect emissions are counted only for CN 2601 12 00. For a joint process, enter only the consumption of the sinter/pellet plant. If electricity comes from several sources, enter the shares of the sources (weighted average, Art. 9 of Implementing Regulation (EU) 2025/2547).'
FROM question q WHERE q.code = 'IS_ELECTRICITY_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Electricity produced within the process boundaries', 'Only if electricity is produced from fuels included in this process (Emel,prod in Equation 55). EF according to Equation 38; for waste gas, at most the EF of natural gas is used.'
FROM question q WHERE q.code = 'IS_EL_PRODUCED_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Fuels (standard method – combustion)', 'Enter the fuel consumed in the process. Fuel used to produce heat that is used in several processes is not entered here but as heat (Energy flows step). Enter waste gases imported from another process in the Energy flows step.'
FROM question q WHERE q.code = 'IS_FUEL_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Measurable heat (import into the process / export from the process)', 'Net measurable heat (steam, hot water) in TJ. Heat from exothermic chemical processes and heat recovered from electrical processes has zero emissions.'
FROM question q WHERE q.code = 'IS_HEAT_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Year of import of the goods into the EU', 'Used to select the default value with the applicable mark-up (2026: 10 %, 2027: 20 %, from 2028: 30 %). For goods imported in 2026, the reporting period is 2026 (Art. 7 of Implementing Regulation (EU) 2025/2547).'
FROM question q WHERE q.code = 'IS_IMPORT_YEAR'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Installation where the goods were produced', 'Select the installation from your company settings. The country of the installation is used for the default grid emission factor (Annex II to Implementing Regulation (EU) 2025/2621) and to check the origin of the goods.'
FROM question q WHERE q.code = 'IS_INSTALLATION_REF'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Carbon mass balance (inputs and outputs)', 'Enter all carbon-containing inputs (fuels, reducing agents, scrap, alloys, electrodes, additives, purchased precursors) and outputs (product, slag, dust). Outputs are subtracted. Do not enter waste gas as an output – its export is entered in the Energy flows step. CO in unpurified waste gas is counted as CO2.'
FROM question q WHERE q.code = 'IS_MASS_BALANCE_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Precursors (input materials that are CBAM goods)', 'The mass includes the part that is cut off, combusted or becomes waste (mi includes waste). Precursors from the EU, Iceland, Liechtenstein, Norway and Switzerland have zero emissions. Actual values of a supplier may be used only with a verification report; otherwise the default value is used.'
FROM question q WHERE q.code = 'IS_PRECURSOR_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Production processes in the installation', 'Define each production process (e.g. sinter plant, blast furnace, steelworks, rolling mill) and the goods it produces. The same CN code can come from only one production process. If the precursors produced in the installation are not sold, you may define one joint production process (''bubble'').'
FROM question q WHERE q.code = 'IS_PROCESS_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Process materials (carbonates, flue gas cleaning)', 'Method A: input carbonate (e.g. limestone CaCO3). Method B: output oxide (e.g. CaO in lime/slag). Share = mass fraction of pure carbonate/oxide in the material.'
FROM question q WHERE q.code = 'IS_PROCESS_MATERIAL_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Additional parameters for the report (iron and steel sector)', 'The parameters are passed to the importer for the CBAM declaration (Annex IV, point 2 of Implementing Regulation (EU) 2025/2547).'
FROM question q WHERE q.code = 'IS_REPORTING_PARAM_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Waste gases (BFG, converter gas, coke oven gas) – import/export', 'Import: gas produced in another process and combusted in this one. Export: gas produced in this process and combusted in another one (e.g. a power plant). Gases produced and consumed in the same process are not entered here.'
FROM question q WHERE q.code = 'IS_WASTE_GAS_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'kg'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_ANODES_UNIT' AND o.code = 'KG'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 't'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_ANODES_UNIT' AND o.code = 'TONNES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Pre-baked anodes (solid anodes baked before use and periodically replaced)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_ANODE_TYPE' AND o.code = 'PRE_BAKED'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Søderberg anodes (anode paste) (anodes formed in situ from anode paste during operation)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_ANODE_TYPE' AND o.code = 'SODERBERG'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Centre Worked Prebake (CWPB)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_CELL_TECHNOLOGY' AND o.code = 'CWPB'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Horizontal Stud Søderberg (HSS)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_CELL_TECHNOLOGY' AND o.code = 'HSS'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Legacy Point Feed Pre Bake (PFPB L)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_CELL_TECHNOLOGY' AND o.code = 'PFPB_L'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Modern Point Feed Pre Bake (PFPB M)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_CELL_TECHNOLOGY' AND o.code = 'PFPB_M'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Modern Point-Fed Prebake without fully automated anode effect intervention strategies for PFC emissions (PFPB MW)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_CELL_TECHNOLOGY' AND o.code = 'PFPB_MW'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Side Worked Prebake (SWPB)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_CELL_TECHNOLOGY' AND o.code = 'SWPB'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Vertical Stud Søderberg (VSS)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_CELL_TECHNOLOGY' AND o.code = 'VSS'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Centre Worked Prebake (CWPB)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_CELL_TECHNOLOGY_OVERVOLTAGE' AND o.code = 'CWPB'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Side Worked Prebake (SWPB)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_CELL_TECHNOLOGY_OVERVOLTAGE' AND o.code = 'SWPB'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'I do not have details, but I have already calculated emissions (e.g. from a local ETS or an internal MRV scheme)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_DATA_AVAILABILITY' AND o.code = 'HAS_EMISSIONS_ONLY'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'I have actual data on fuels, anodes, electricity etc.'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_DATA_AVAILABILITY' AND o.code = 'HAS_REAL_INPUTS'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Aluminium products (wire, sheets, foils, profiles, tubes etc.)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_DECLARATION_PRODUCT' AND o.code = 'ALU_PRODUCTS'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Unwrought aluminium (CN 7601...) – ingots, blocks, billets'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_DECLARATION_PRODUCT' AND o.code = 'UNWROUGHT_CN7601'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'From the grid'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_ELECTRICITY_SOURCE' AND o.code = 'GRID'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Own power plant within the installation'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_ELECTRICITY_SOURCE' AND o.code = 'OWN_PLANT'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Separate power purchase agreement (PPA)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_ELECTRICITY_SOURCE' AND o.code = 'PPA'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'No'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_EXTERNAL_EMBEDDED_DATA' AND o.code = 'NO'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Yes'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_EXTERNAL_EMBEDDED_DATA' AND o.code = 'YES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Limestone'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_FLUE_GAS_TREATMENT' AND o.code = 'LIMESTONE'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'None'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_FLUE_GAS_TREATMENT' AND o.code = 'NOTHING'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Soda ash'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_FLUE_GAS_TREATMENT' AND o.code = 'SODA_ASH'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Soda ash and limestone'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_FLUE_GAS_TREATMENT' AND o.code = 'SODA_ASH_AND_LIMESTONE'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'No'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_HAS_CARBON_PERCENT' AND o.code = 'NO'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Yes'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_HAS_CARBON_PERCENT' AND o.code = 'YES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'No'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_OWN_EMBEDDED_EMISSIONS' AND o.code = 'NO'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Yes'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_OWN_EMBEDDED_EMISSIONS' AND o.code = 'YES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Biogas'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE' AND o.code = 'BIOGAS'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Biomass'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE' AND o.code = 'BIOMASS'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Coal'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE' AND o.code = 'COAL'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Fuel oil'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE' AND o.code = 'FUEL_OIL'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Mazut (heavy fuel oil)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE' AND o.code = 'MAZUT'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Natural gas'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE' AND o.code = 'NATURAL_GAS'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Renewable sources (solar, wind power plant, hydropower plant)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_OWN_PLANT_FUEL_TYPE' AND o.code = 'RENEWABLES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'a) Anode effect frequency (number of anode effects / cell-day) and average anode effect duration (anode effect minutes / occurrence).'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_PFC_METHOD' AND o.code = 'METHOD_A_AE_FREQ_DURATION'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'b) AEO – anode effect overvoltage per cell (expressed in mV; the time-integrated excess voltage above the target voltage) and CE – average current efficiency of aluminium production (in %).'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_PFC_METHOD' AND o.code = 'METHOD_B_AEO_CE'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'No'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_PPA_HAS_EMISSION_FACTOR' AND o.code = 'NO'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Yes'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_PPA_HAS_EMISSION_FACTOR' AND o.code = 'YES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'No'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_PRODUCTS_ALLOYING' AND o.code = 'NO'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Yes'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_PRODUCTS_ALLOYING' AND o.code = 'YES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'No (aluminium products are produced exclusively from aluminium semi-finished products or aluminium products already covered by the CN codes listed in Section 2 of Annex III.)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT' AND o.code = 'NO_SEMI_FINISHED_ONLY'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Yes, purchased from external suppliers'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT' AND o.code = 'YES_EXTERNAL_SUPPLIERS'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Yes, own production'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_PRODUCTS_UNWROUGHT_INPUT' AND o.code = 'YES_OWN_PRODUCTION'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'No (≤ 5 %)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_SECONDARY_ALLOYING_ELEMENTS' AND o.code = 'NO'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Yes (> 5 %)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_SECONDARY_ALLOYING_ELEMENTS' AND o.code = 'YES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'No'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_SECONDARY_EMBEDDED_EMISSIONS' AND o.code = 'NO'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Yes'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_SECONDARY_EMBEDDED_EMISSIONS' AND o.code = 'YES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'No'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_SECONDARY_UNWROUGHT_SOURCES' AND o.code = 'NO'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Yes'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_SECONDARY_UNWROUGHT_SOURCES' AND o.code = 'YES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'No'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_SODERBERG_HAS_CARBON_PERCENT' AND o.code = 'NO'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Yes'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_SODERBERG_HAS_CARBON_PERCENT' AND o.code = 'YES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Both'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD' AND o.code = 'BOTH'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Primary aluminium (electrolysis of alumina)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD' AND o.code = 'PRIMARY'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Secondary aluminium (melting/recycling of scrap)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD' AND o.code = 'SECONDARY'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Actual installation data (monitoring)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'IS_DATA_SOURCE' AND o.code = 'ACTUAL_VALUES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'EU default values – Implementing Regulation (EU) 2025/2621'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'IS_DATA_SOURCE' AND o.code = 'DEFAULT_VALUES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;
