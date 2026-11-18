-- ============================================================
-- 026: Aluminium / generic formulas: every result in t CO2e (unit normalisation)
--
-- Before: some formulas returned kg CO2e (fuel, electricity, flue gas, embedded emissions,
-- PFC) and others t CO2 (anodes, Söderberg paste, user-entered direct/indirect totals).
-- CalculationResultService summed them all and the UI called the total "tonnes".
-- Example: 1000 kWh × 0.20 kgCO2e/kWh = 200 kg was shown as 200 t (correct: 0.2 t CO2e).
--
-- After: every emissions item and the total are in t CO2e. Inputs entered in kWh / kg keep
-- the unit the user entered; the factor 1/1000 (1 t = 1000 kg) is applied in the expression.
-- (kgCO2e/kWh = tCO2e/MWh and kgCO2e/kg = tCO2e/t numerically.)
--
-- Formulas NOT changed here (already in t): ALU_ANODE_PREBAKED_* and ALU_ANODE_SODERBERG_*
-- (anode / paste quantity in t, result t CO2), ALU_DIRECT_INDIRECT_SUM (user enters t CO2e).
--
-- Applied changesets 010, 015, 024, 025 and pre-030 are not edited (checksums); this file
-- overrides their expression / description columns only.
-- ============================================================

-- -----------------------------------------------------------------------------
-- 1a) quantity × emission factor from table emission_factors (kgCO2e per unit) -> / 1000
--     Factor values: Defra 2025 (seed post-006) and AIB 2024 (seed post-013), both with
--     nominator 'kgCO2e'. These factor tables are not in docs/cbam-sources (OPEN_QUESTIONS.md).
--     CalculationResultService refuses an emission factor whose nominator is not 'kgCO2e'.
-- -----------------------------------------------------------------------------
UPDATE calculation_formula
SET expression = '{QTY} * {EF_VALUE} / 1000',
    description = 'Per-fuel combustion emissions [t CO2e] = quantity [unit of the emission factor] × emission factor [kgCO2e/unit] / 1000. Applied once per fuel entry.',
    modified_at = now()
WHERE code = 'FUEL_COMBUSTION_EMISSIONS';

UPDATE calculation_formula
SET expression = '{QTY} * {EF_VALUE} / 1000',
    description = 'Secondary aluminium fuel combustion emissions [t CO2e] = quantity × emission factor [kgCO2e/unit] / 1000. Applied once per fuel entry.',
    modified_at = now()
WHERE code = 'ALU_SECONDARY_FUEL_COMBUSTION';

UPDATE calculation_formula
SET expression = '{QTY} * {EF_VALUE} / 1000',
    description = 'Secondary aluminium related activities fuel combustion emissions [t CO2e] = quantity × emission factor [kgCO2e/unit] / 1000. Applied once per fuel entry (skimmings, slag, etc.).',
    modified_at = now()
WHERE code = 'ALU_SECONDARY_FUEL_RELATED_COMBUSTION';

UPDATE calculation_formula
SET expression = '{QTY} * {EF_VALUE} / 1000',
    description = 'AL products remaining fuel combustion emissions [t CO2e] = quantity × emission factor [kgCO2e/unit] / 1000. Applied once per fuel entry.',
    modified_at = now()
WHERE code = 'ALU_PRODUCTS_REMAINING_FUEL_COMBUSTION';

UPDATE calculation_formula
SET expression = '{QTY} * {EF_VALUE} / 1000',
    description = 'Grid electricity emissions [t CO2e] = consumption [kWh] × grid emission factor [kgCO2e/kWh] / 1000 (AIB seed post-013, company country). Factor source is outside docs/cbam-sources, see OPEN_QUESTIONS.md.',
    modified_at = now()
WHERE code = 'ALU_GRID_ELECTRICITY_EMISSIONS';

UPDATE calculation_formula
SET expression = '{QTY} * {EF_VALUE} / 1000',
    description = 'Own power plant electricity emissions [t CO2e] = consumption [kWh] × fuel emission factor [kgCO2e/kWh] / 1000. RENEWABLES -> EF = 0. Use of a fuel-input factor per kWh electricity: see OPEN_QUESTIONS.md.',
    modified_at = now()
WHERE code = 'ALU_OWN_PLANT_ELECTRICITY_EMISSIONS';

-- User-entered PPA factor: question ALU_PPA_EF_VALUE asks for kgCO2/kWh (seed post-006).
UPDATE calculation_formula
SET expression = '{QTY} * {EF} / 1000',
    description = 'PPA electricity emissions [t CO2e] = consumption [kWh] × user-provided emission factor [kgCO2/kWh] / 1000.',
    modified_at = now()
WHERE code = 'ALU_PPA_ELECTRICITY_EMISSIONS';

UPDATE calculation_formula
SET expression = '{QTY} * {EF_VALUE} / 1000',
    description = 'PPA electricity emissions without verified EF [t CO2e] = consumption [kWh] × grid emission factor [kgCO2e/kWh] / 1000 (company country).',
    modified_at = now()
WHERE code = 'ALU_PPA_ELECTRICITY_EMISSIONS_NO_EF';

-- -----------------------------------------------------------------------------
-- 1b) Flue gas treatment, Method A (IR (EU) 2025/2547 Annex II, point B.9.1.1, p. 49).
--     Factors: IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63):
--     Na2CO3 0,415 and CaCO3 0,440 t CO2 / t carbonate. Quantity is entered in t.
-- -----------------------------------------------------------------------------
UPDATE calculation_formula
SET expression = '{QTY} * 0.415',
    description = 'Flue gas treatment emissions (Soda ash, Na2CO3) [t CO2] = quantity [t] × 0,415 t CO2/t. '
        || 'Factor: IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63), Method A per point B.9.1.1 (p. 49). '
        || 'One result per soda ash quantity entered (one per visit: primary, secondary, aluminium products — '
        || 'Annex I points 3.17.2.1, 3.17.2.2, 3.18.2).',
    modified_at = now()
WHERE code = 'ALU_FLUE_GAS_SODA_ASH';

UPDATE calculation_formula
SET expression = '{QTY} * 0.440',
    description = 'Flue gas treatment emissions (Limestone, CaCO3) [t CO2] = quantity [t] × 0,440 t CO2/t. '
        || 'Factor: IR (EU) 2025/2547 Annex II, Section G, Table 3 (p. 63), Method A per point B.9.1.1 (p. 49). '
        || 'One result per limestone quantity entered (one per visit: primary, secondary, aluminium products — '
        || 'Annex I points 3.17.2.1, 3.17.2.2, 3.18.2).',
    modified_at = now()
WHERE code = 'ALU_FLUE_GAS_LIMESTONE';

-- -----------------------------------------------------------------------------
-- 1c) PFC emissions, IR (EU) 2025/2547 Annex II point B.7 (pp. 45-48).
--     Method A (B.7.1, p. 46): CF4 [t] = AEM × (SEF_CF4 / 1 000) × PrAl (Eq. 21),
--       C2F6 [t] = CF4 × FC2F6 (Eq. 22), AEM = frequency × average duration (Eq. 23).
--       SEF_CF4 in (kg CF4/t Al)/(AE-min/cell-day), Table 2 (pp. 46-47), seed post-011.
--     Method B (B.7.2, p. 47): CF4 [t] = OVC × (AEO / CE) × PrAl × 0,001 (Eq. 24),
--       C2F6 [t] = CF4 × FC2F6 (Eq. 25). OVC in (kg CF4/t Al)/mV, CE in %,
--       Table 3 of B.7.2 (p. 47), seed post-012.
--     CO2e (B.7.3, p. 48): PFC [t CO2e] = CF4 × GWP_CF4 + C2F6 × GWP_C2F6 (Eq. 26)
--       = CF4 × (6630 + 11100 × FC2F6).
--     GWP: IR (EU) 2025/2547 Annex II, Section G, Table 6 (p. 64): CF4 6 630, C2F6 11 100
--       t CO2e/t.
-- -----------------------------------------------------------------------------
UPDATE calculation_formula
SET expression = '{FREQ} * {DURATION} * ({SEF_CF4} / 1000) * {QTY_ALU} * (6630 + 11100 * {FC2F6})',
    description = 'PFC emissions (Method A – slope method) [t CO2e]: CF4 [t] = frequency × duration × (SEF_CF4 / 1000) × PrAl [t] '
        || '(IR 2025/2547 Annex II B.7.1, Eq. 21-23, p. 46), C2F6 = CF4 × FC2F6 (Eq. 22), '
        || 'CO2e = CF4 × 6630 + C2F6 × 11100 (B.7.3 Eq. 26, p. 48; GWP Section G Table 6, p. 64). '
        || 'SEF_CF4 and FC2F6 from anode_effect_frequency (Table 2 of B.7.1) by the selected cell technology.',
    modified_at = now()
WHERE code = 'ALU_PFC_ANODE_EFFECT_FREQUENCY';

UPDATE calculation_formula
SET expression = '{SEF_CF4} * ({AEO} / {CE}) * {QTY_ALU} * 0.001 * (6630 + 11100 * {FC2F6})',
    description = 'PFC emissions (Method B – overvoltage method) [t CO2e]: CF4 [t] = OVC × (AEO [mV] / CE [%]) × PrAl [t] × 0,001 '
        || '(IR 2025/2547 Annex II B.7.2, Eq. 24, p. 47), C2F6 = CF4 × FC2F6 (Eq. 25), '
        || 'CO2e = CF4 × 6630 + C2F6 × 11100 (B.7.3 Eq. 26, p. 48; GWP Section G Table 6, p. 64). '
        || 'OVC (SEF_CF4) and FC2F6 from anode_effect_overvoltage (Table 3 of B.7.2) for CWPB or SWPB.',
    modified_at = now()
WHERE code = 'ALU_PFC_ANODE_EFFECT_OVERVOLTAGE';

-- -----------------------------------------------------------------------------
-- 1d) Secondary aluminium embedded emissions. Quantity ALU_SECONDARY_UNWROUGHT_QTY is in t
--     ("Jedinica: tonne"), the user-entered value ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE is in
--     kgCO2e/kg (= tCO2e/t), so t × t/t = t CO2e (no × 1000).
--     10.49 is the existing default; it is NOT found in docs/cbam-sources (OPEN_QUESTIONS.md).
-- -----------------------------------------------------------------------------
UPDATE calculation_formula
SET expression = '{QTY} * {EMBEDDED_EF}',
    description = 'Secondary aluminium embedded emissions (user has data) [t CO2e] = quantity [t] × embedded emissions [kgCO2e/kg = tCO2e/t].',
    modified_at = now()
WHERE code = 'ALU_SECONDARY_EMBEDDED_WITH_VALUE';

UPDATE calculation_formula
SET expression = '{QTY} * 10.49',
    description = 'Secondary aluminium embedded emissions (no data) [t CO2e] = quantity [t] × 10.49 tCO2e/t (existing default, source not found in docs/cbam-sources — see OPEN_QUESTIONS.md).',
    modified_at = now()
WHERE code = 'ALU_SECONDARY_EMBEDDED_DEFAULT';

-- -----------------------------------------------------------------------------
-- 1e) External / precursor embedded emissions: quantity in kg (ALU_EXTERNAL_PURCHASED_QTY
--     "u kg"; JSON field kolicina labelled "Količina (kg)"), embedded factor in kgCO2e/kg.
--     kg × kgCO2e/kg = kg CO2e -> / 1000 = t CO2e.
-- -----------------------------------------------------------------------------
UPDATE calculation_formula
SET expression = '{QTY} * {EMBEDDED_EF} / 1000',
    description = 'External suppliers embedded emissions (user has data) [t CO2e] = quantity [kg] × embedded emissions [kgCO2e/kg] / 1000.',
    modified_at = now()
WHERE code = 'ALU_EXTERNAL_EMBEDDED_WITH_VALUE';

UPDATE calculation_formula
SET expression = '{QTY} * 10.49 / 1000',
    description = 'External suppliers embedded emissions (no data) [t CO2e] = quantity [kg] × 10.49 kgCO2e/kg / 1000 (existing default, source not found in docs/cbam-sources — see OPEN_QUESTIONS.md).',
    modified_at = now()
WHERE code = 'ALU_EXTERNAL_EMBEDDED_DEFAULT';

UPDATE calculation_formula
SET expression = '{QTY} * {EMBEDDED_EF} / 1000',
    description = 'Precursor embedded emissions [t CO2e] = quantity [kg] × embedded emissions [kgCO2e/kg] / 1000. Applied once per precursor entry (JSON value_text of ALU_PRECURSOR_ENTRY). Default 10.49 kgCO2e/kg when not known (source not found in docs/cbam-sources).',
    modified_at = now()
WHERE code = 'ALU_PRECURSOR_EMBEDDED_EMISSIONS';

UPDATE calculation_formula
SET expression = '{QTY} * {EMBEDDED_EF} / 1000',
    description = 'External purchased unwrought [t CO2e] = quantity [kg] × embedded emissions [kgCO2e/kg] / 1000. Per JSON row of ALU_EXTERNAL_UNWROUGHT_ENTRY. Default 10.49 kgCO2e/kg when not known (source not found in docs/cbam-sources).',
    modified_at = now()
WHERE code = 'ALU_EXTERNAL_UNWROUGHT_EMBEDDED_EMISSIONS';
