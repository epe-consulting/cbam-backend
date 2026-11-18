-- ============================================================
-- 037: calculation_result_item.unit
--
-- Unit of result_value for each stored result item, e.g. 't CO2e' (emissions),
-- 't CO2e/t' (specific embedded emissions), 't' (mass), '%' (shares).
-- Since post-026 every aluminium emissions item is stored in t CO2e and
-- calculation_result.total_emissions is the sum of the 't CO2e' items only.
-- Rows computed before this change keep unit = NULL (mixed kg / t values, see
-- OPEN_QUESTIONS.md "Aluminium / stored results in mixed units").
-- New nullable column only; existing columns are not changed.
-- ============================================================

ALTER TABLE calculation_result_item ADD COLUMN IF NOT EXISTS unit VARCHAR(32) NULL;
