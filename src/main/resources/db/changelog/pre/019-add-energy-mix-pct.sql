-- ============================================================
-- 019: Add renewable_pct, fossil_pct, nuclear_pct to emission_factors
-- ============================================================

ALTER TABLE emission_factors
    ADD COLUMN renewable_pct DECIMAL(8, 4) NULL;

ALTER TABLE emission_factors
    ADD COLUMN fossil_pct DECIMAL(8, 4) NULL;

ALTER TABLE emission_factors
    ADD COLUMN nuclear_pct DECIMAL(8, 4) NULL;
