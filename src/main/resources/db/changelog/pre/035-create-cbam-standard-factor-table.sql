-- ============================================================
-- 035: cbam_standard_factor - standard factors of
--      Implementing Regulation (EU) 2025/2547, Annex II, point G, Tables 1-6
--      (docs/cbam-sources/OJ-L-202502547.pdf, pp. 61-64).
-- category: FUEL | CARBONATE | OXIDE | STEEL_MATERIAL | GWP
-- Seed data: post/content/018-seed-cbam-standard-factors.sql
-- ============================================================

CREATE TABLE cbam_standard_factor (
    id               BIGSERIAL PRIMARY KEY,
    code             VARCHAR(128)  NOT NULL,
    category         VARCHAR(32)   NOT NULL,
    description      TEXT          NOT NULL,
    emission_factor  NUMERIC(14,6) NOT NULL,
    unit             VARCHAR(64)   NOT NULL,
    ncv              NUMERIC(14,6) NULL,
    ncv_unit         VARCHAR(32)   NULL,
    carbon_content   NUMERIC(14,6) NULL,
    source           TEXT          NOT NULL,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ux_cbam_standard_factor_code UNIQUE (code),
    CONSTRAINT ck_cbam_standard_factor_category
        CHECK (category IN ('FUEL', 'CARBONATE', 'OXIDE', 'STEEL_MATERIAL', 'GWP'))
);

CREATE INDEX ix_cbam_standard_factor_category ON cbam_standard_factor(category);
