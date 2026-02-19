-- ============================================================
-- 021: Create installations table (FK to companies)
-- ============================================================

CREATE TABLE installation (
    id                          BIGSERIAL PRIMARY KEY,
    company_id                  BIGINT        NULL REFERENCES companies(id) ON DELETE SET NULL,
    installation_name           VARCHAR(255)  NULL,
    address                     VARCHAR(500)  NULL,
    country                     VARCHAR(255)  NULL,
    un_locode                   VARCHAR(20)   NULL,
    latitude                    DECIMAL(10,7) NULL,
    longitude                   DECIMAL(10,7) NULL,
    cbam_registry_installation_id VARCHAR(255) NULL,
    created_at                  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    modified_at                 TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX ix_installation_company_id ON installation(company_id);
