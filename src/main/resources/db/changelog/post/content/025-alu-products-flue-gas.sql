-- ============================================================
-- 025: Aluminium products — add the flue gas treatment step; fix post-024 routing
--
-- 1) Aluminium products route: ALU_PRODUCTS_REMAINING_FUEL_INPUT -> ALU_FLUE_GAS_TREATMENT
--    (before: -> SABIRNA_TACKA, so flue gas emissions of aluminium products were never asked).
--    Source: IR (EU) 2025/2547 Annex I, point 3.18.2 (p. 26): for aluminium products direct
--    emissions monitoring covers "combustion of fuels and process emissions from flue gas
--    treatment", excluding cutting, welding and finishing. Quoted in Guidance 05e, p. 15-16.
--    Point 3.18.2 does not name soda ash or limestone (unlike 3.17.2.1 / 3.17.2.2); the step
--    offers only those two (Method A, Annex II B.9.1.1) — see OPEN_QUESTIONS.md.
--    ALU_FLUE_GAS_TREATMENT -> SABIRNA_TACKA is unchanged (pre-023 / pre-029); SABIRNA_TACKA
--    then matches flow ALU_PRODUCTS_AFTER_REMAINING_FUEL as before (its conditions do not
--    look at flue gas answers).
--
-- 2) Fix: post-024 routed the new option SODA_ASH_AND_LIMESTONE to ALU_ELECTRICITY_SOURCE.
--    All flue gas options go to SABIRNA_TACKA since pre-023 / pre-029.
-- ============================================================

UPDATE default_next_step
SET to_step_code = 'ALU_FLUE_GAS_TREATMENT'
WHERE from_step_code = 'ALU_PRODUCTS_REMAINING_FUEL_INPUT';

UPDATE step_route_rule
SET to_step_code = 'SABIRNA_TACKA'
WHERE from_step_code = 'ALU_FLUE_GAS_TREATMENT' AND to_step_code = 'ALU_ELECTRICITY_SOURCE';

UPDATE calculation_formula
SET description = 'Flue gas treatment emissions (Soda ash, Na2CO3): quantity (t) × 1000 × 0.415 = kg CO2. '
    || 'Factor 0,415 t CO2/t: IR (EU) 2025/2547 Annex II, Section G, Table 3 (Method A, point B.9.1.1). '
    || 'One result per soda ash quantity entered (one per visit: primary, secondary, aluminium products — '
    || 'Annex I points 3.17.2.1, 3.17.2.2, 3.18.2).'
WHERE code = 'ALU_FLUE_GAS_SODA_ASH';

UPDATE calculation_formula
SET description = 'Flue gas treatment emissions (Limestone, CaCO3): quantity (t) × 1000 × 0.44 = kg CO2. '
    || 'Factor 0,440 t CO2/t: IR (EU) 2025/2547 Annex II, Section G, Table 3 (Method A, point B.9.1.1). '
    || 'One result per limestone quantity entered (one per visit: primary, secondary, aluminium products — '
    || 'Annex I points 3.17.2.1, 3.17.2.2, 3.18.2).'
WHERE code = 'ALU_FLUE_GAS_LIMESTONE';
