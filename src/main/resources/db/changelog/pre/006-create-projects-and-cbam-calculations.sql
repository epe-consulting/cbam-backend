CREATE TABLE projects (
                          id BIGSERIAL PRIMARY KEY,
                          company_id BIGINT NOT NULL,
                          name VARCHAR(255) NOT NULL,
                          description TEXT NULL,
                          created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
                          modified_at TIMESTAMP(6) NULL,
                          CONSTRAINT fk_projects_company_id
                              FOREIGN KEY (company_id) REFERENCES companies(id)
);

CREATE INDEX idx_projects_company_id ON projects(company_id);
CREATE INDEX idx_projects_created_at ON projects(created_at);


ALTER TABLE projects
    ADD CONSTRAINT uk_projects_company_name UNIQUE (company_id, name);

CREATE TABLE cbam_calculations (
                                   id BIGSERIAL PRIMARY KEY,
                                   company_id BIGINT NOT NULL,
                                   project_id BIGINT NULL,
                                   created_by_user_id BIGINT NOT NULL,

                                   name VARCHAR(255) NOT NULL,

                                   product_category VARCHAR(50) NOT NULL,
                                   status VARCHAR(50) NOT NULL,

                                   methodology_version_id BIGINT NULL, -- keep nullable until you create methodology tables

                                   currency VARCHAR(10) NULL,

                                   reporting_period_start DATE NULL,
                                   reporting_period_end DATE NULL,

                                   created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
                                   updated_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
                                   locked_at TIMESTAMP(6) NULL,

                                   CONSTRAINT fk_cbam_calculations_company_id
                                       FOREIGN KEY (company_id) REFERENCES companies(id),

                                   CONSTRAINT fk_cbam_calculations_project_id
                                       FOREIGN KEY (project_id) REFERENCES projects(id),

                                   CONSTRAINT fk_cbam_calculations_created_by_user_id
                                       FOREIGN KEY (created_by_user_id) REFERENCES users(id),

                                   CONSTRAINT ck_cbam_calculations_product_category
                                       CHECK (product_category IN (
                                                                   'cement',
                                                                   'iron_steel',
                                                                   'aluminium',
                                                                   'fertilizers',
                                                                   'electricity',
                                                                   'hydrogen'
                                           )),

                                   CONSTRAINT ck_cbam_calculations_status
                                       CHECK (status IN (
                                                         'draft',
                                                         'in_progress',
                                                         'ready_for_review',
                                                         'submitted',
                                                         'locked',
                                                         'archived'
                                           )),

    -- Optional, but prevents nonsense periods if both dates are provided
                                   CONSTRAINT ck_cbam_calculations_reporting_period
                                       CHECK (
                                           reporting_period_start IS NULL
                                               OR reporting_period_end IS NULL
                                               OR reporting_period_start <= reporting_period_end
                                           )
);

CREATE INDEX idx_cbam_calculations_company_id ON cbam_calculations(company_id);
CREATE INDEX idx_cbam_calculations_project_id ON cbam_calculations(project_id);
CREATE INDEX idx_cbam_calculations_created_by_user_id ON cbam_calculations(created_by_user_id);
CREATE INDEX idx_cbam_calculations_status ON cbam_calculations(status);
CREATE INDEX idx_cbam_calculations_created_at ON cbam_calculations(created_at);


CREATE OR REPLACE FUNCTION set_updated_at_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_cbam_calculations_set_updated_at ON cbam_calculations;

CREATE TRIGGER trg_cbam_calculations_set_updated_at
    BEFORE UPDATE ON cbam_calculations
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at_timestamp();
