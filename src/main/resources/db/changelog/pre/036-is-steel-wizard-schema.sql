-- ============================================================
-- 036: Schema additions for the iron & steel wizard/calculation
--   * countries.is_cbam_exempt  (CBAM-R Annex III pt 1, consolidated p. 52)
--   * calculation_result.warnings_json (spec §6.1)
--   * cbam_grid_ef_default (2025/2621 Annex II, seed post/content/020)
--   * is_country_alias (app country name -> 2025/2621 Annex I / Annex II names,
--     seed post/content/021)
--   * cbam_standard_factor.wizard_code (codes used in the wizard JSON rows,
--     seed post/content/021)
-- Aluminium tables/columns are not changed (new nullable/defaulted columns only).
-- ============================================================

ALTER TABLE countries ADD COLUMN IF NOT EXISTS is_cbam_exempt BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE calculation_result ADD COLUMN IF NOT EXISTS warnings_json JSONB NULL;

CREATE TABLE IF NOT EXISTS cbam_grid_ef_default (
    id            BIGSERIAL PRIMARY KEY,
    country_name  VARCHAR(255)  NOT NULL,
    ef_t_per_mwh  NUMERIC(8,3)  NOT NULL,
    source_page   INT           NOT NULL,
    source        TEXT          NOT NULL,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ux_cbam_grid_ef_default_country UNIQUE (country_name)
);

CREATE TABLE IF NOT EXISTS is_country_alias (
    id                 BIGSERIAL PRIMARY KEY,
    app_country        VARCHAR(255) NOT NULL,
    dva_annex1_name    VARCHAR(255) NOT NULL,
    dva_annex2_name    VARCHAR(255) NOT NULL,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ux_is_country_alias_app UNIQUE (app_country)
);

ALTER TABLE cbam_standard_factor ADD COLUMN IF NOT EXISTS wizard_code VARCHAR(64) NULL;
CREATE INDEX IF NOT EXISTS ix_cbam_standard_factor_wizard ON cbam_standard_factor(category, wizard_code);
