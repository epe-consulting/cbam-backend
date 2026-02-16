-- ============================================================
-- 017: Add country column to companies table
-- ============================================================

ALTER TABLE companies
    ADD COLUMN country VARCHAR(255) NULL;
