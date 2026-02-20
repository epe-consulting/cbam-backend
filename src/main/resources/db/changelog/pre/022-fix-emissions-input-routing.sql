-- ============================================================
-- 022: Fix routing for "nemam detalje" (HAS_EMISSIONS_ONLY) path
--
-- After the user enters total direct/indirect emissions in
-- ALU_EMISSIONS_INPUT, route to ALU_UNWROUGHT_ADDITIONAL
-- (scrap tonnes, pre-consumer %, other elements %) instead of
-- ALU_ANODE_TYPE (prebaked/soderberg).
-- ============================================================

UPDATE default_next_step
SET to_step_code = 'ALU_UNWROUGHT_ADDITIONAL'
WHERE from_step_code = 'ALU_EMISSIONS_INPUT';
