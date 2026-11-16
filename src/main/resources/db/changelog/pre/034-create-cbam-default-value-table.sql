-- ============================================================
-- 034: cbam_default_value - legal default values (definitive period)
--
-- Holds rows of Implementing Regulation (EU) 2025/2621
-- (docs/cbam-sources/OJ-L-202502621-Default-values.pdf):
--   Annex I  - per country of origin, incl. 'Other countries and territories'
--   Annex IV - precursor, country of production unknown
--              (country = 'Unknown country of production').
-- Values in t CO2e per tonne of good. value_2026/2027/2028_onwards include
-- the mark-up of the respective year as printed in the regulation.
-- NULL = '–' / 'N/A' in the source (-> fall back to 'Other countries and
-- territories' per the Annex I introduction, p. 4).
-- cn_code keeps the source spelling, cn_code_digits is the same code without
-- spaces (used for prefix matching: rows exist at 4, 6 and 8 digit level).
-- Seed data: post/content/017-seed-cbam-default-values.sql
-- ============================================================

CREATE TABLE cbam_default_value (
    id                  BIGSERIAL PRIMARY KEY,
    cn_code             VARCHAR(32)   NOT NULL,
    cn_code_digits      VARCHAR(16)   NOT NULL,
    description         TEXT          NULL,
    country             VARCHAR(255)  NOT NULL,
    sector              VARCHAR(64)   NOT NULL,
    direct              NUMERIC(12,4) NULL,
    indirect            NUMERIC(12,4) NULL,
    total               NUMERIC(12,4) NULL,
    value_2026          NUMERIC(12,4) NULL,
    value_2027          NUMERIC(12,4) NULL,
    value_2028_onwards  NUMERIC(12,4) NULL,
    bm_route            VARCHAR(32)   NULL,
    source              TEXT          NOT NULL,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ux_cbam_default_value_country_cn UNIQUE (country, cn_code_digits)
);

CREATE INDEX ix_cbam_default_value_country ON cbam_default_value(country);
CREATE INDEX ix_cbam_default_value_cn_digits ON cbam_default_value(cn_code_digits);
CREATE INDEX ix_cbam_default_value_sector ON cbam_default_value(sector);
