-- ============================================================
-- 020: Add registration_number and contact_person to companies
-- ============================================================

ALTER TABLE companies
    ADD COLUMN registration_number VARCHAR(255) NULL;

ALTER TABLE companies
    ADD COLUMN contact_person VARCHAR(255) NULL;
