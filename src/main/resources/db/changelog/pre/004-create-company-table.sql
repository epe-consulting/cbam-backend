CREATE TABLE companies (
                           id BIGSERIAL PRIMARY KEY,
                           name VARCHAR(255) NOT NULL,
                           created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
                           modified_at TIMESTAMP(6) NULL,
                           CONSTRAINT uk_companies_name UNIQUE (name)
);

ALTER TABLE users
    ADD COLUMN company_id BIGINT NULL;

CREATE INDEX idx_users_company_id ON users(company_id);

ALTER TABLE admin
    ADD COLUMN company_id BIGINT NULL;

CREATE INDEX idx_admin_company_id ON admin(company_id);

ALTER TABLE users
    ADD CONSTRAINT fk_users_company_id
        FOREIGN KEY (company_id) REFERENCES companies(id);

ALTER TABLE admin
    ADD CONSTRAINT fk_admin_company_id
        FOREIGN KEY (company_id) REFERENCES companies(id);

INSERT INTO companies (name)
SELECT DISTINCT TRIM(company_name)
FROM users
WHERE company_name IS NOT NULL
  AND TRIM(company_name) <> ''
    ON CONFLICT (name) DO NOTHING;

UPDATE users u
SET company_id = c.id
    FROM companies c
WHERE u.company_id IS NULL
  AND u.company_name IS NOT NULL
  AND TRIM(u.company_name) <> ''
  AND c.name = TRIM(u.company_name);

