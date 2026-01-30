CREATE TABLE companies (
                           id BIGSERIAL PRIMARY KEY,
                           name VARCHAR(255) NOT NULL,
                           created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
                           modified_at TIMESTAMP(6) NULL,
                           CONSTRAINT uk_companies_name UNIQUE (name)
);

ALTER TABLE users
    ADD COLUMN company_id BIGINT NULL;

ALTER TABLE users
DROP COLUMN IF EXISTS company_name;

CREATE INDEX idx_users_company_id ON users(company_id);

ALTER TABLE users
    ADD CONSTRAINT fk_users_company_id
        FOREIGN KEY (company_id) REFERENCES companies(id);

DO $$ BEGIN
CREATE TYPE calculation_status AS ENUM ('DRAFT', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED');
EXCEPTION
    WHEN duplicate_object THEN NULL;
END $$;

CREATE TABLE calculation (
                             id BIGSERIAL PRIMARY KEY,
                             company_id BIGINT NOT NULL REFERENCES companies(id),
                             created_by_user_id BIGINT NOT NULL REFERENCES users(id),

                             status calculation_status NOT NULL DEFAULT 'DRAFT',
                             current_step VARCHAR(64) NOT NULL DEFAULT 'PRODUCT_INFO',

                             created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                             modified_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_calculation_company_id ON calculation(company_id);
CREATE INDEX ix_calculation_created_by_user_id ON calculation(created_by_user_id);
CREATE INDEX ix_calculation_status ON calculation(status);