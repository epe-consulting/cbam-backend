-- Hard block electricity-source branch for these flows:
-- 1) ALU_FLUE_GAS_TREATMENT -> SABIRNA_TACKA (all options)
-- 2) ALU_PRODUCTS_REMAINING_FUEL_INPUT -> SABIRNA_TACKA
-- 3) If ALU_ELECTRICITY_SOURCE is ever reached (legacy/in-flight), route directly to SABIRNA_TACKA

-- Default next-step fallbacks
UPDATE default_next_step
SET to_step_code = 'SABIRNA_TACKA'
WHERE from_step_code IN (
    'ALU_FLUE_GAS_TREATMENT',
    'ALU_PRODUCTS_REMAINING_FUEL_INPUT',
    'ALU_ELECTRICITY_SOURCE'
);

-- Routing rules: flue gas options now converge to SABIRNA_TACKA
UPDATE step_route_rule
SET to_step_code = 'SABIRNA_TACKA'
WHERE from_step_code = 'ALU_FLUE_GAS_TREATMENT';

-- Routing rules: electricity source options (if encountered) also converge to SABIRNA_TACKA
UPDATE step_route_rule
SET to_step_code = 'SABIRNA_TACKA'
WHERE from_step_code = 'ALU_ELECTRICITY_SOURCE';

-- Remove any direct/legacy routing toward ALU_ELECTRICITY_SOURCE from guarded steps.
DELETE FROM step_route_rule
WHERE to_step_code = 'ALU_ELECTRICITY_SOURCE'
  AND from_step_code IN ('ALU_FLUE_GAS_TREATMENT', 'ALU_PRODUCTS_REMAINING_FUEL_INPUT');
