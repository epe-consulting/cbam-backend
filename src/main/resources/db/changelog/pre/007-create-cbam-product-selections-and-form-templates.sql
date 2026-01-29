CREATE TABLE cbam_product_selections (
                                         id BIGSERIAL PRIMARY KEY,
                                         calculation_id BIGINT NOT NULL,

                                         category_code VARCHAR(10) NOT NULL,         -- e.g. "AL"
                                         product_group VARCHAR(100) NOT NULL,        -- e.g. "al-products"
                                         cn_code VARCHAR(20) NULL,                   -- e.g. "7606" or "7601..."
                                         cn_description_snapshot TEXT NULL,          -- snapshot label shown in UI
                                         selection_path JSONB NOT NULL,              -- e.g. ["aluminium","al-products","limovi"]

                                         created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),

                                         CONSTRAINT fk_cbam_product_selections_calculation_id
                                             FOREIGN KEY (calculation_id) REFERENCES cbam_calculations(id)
                                                 ON DELETE CASCADE
);

CREATE INDEX idx_cbam_product_selections_calculation_id
    ON cbam_product_selections(calculation_id);

-- helps if you query by CN often
CREATE INDEX idx_cbam_product_selections_cn_code
    ON cbam_product_selections(cn_code);

-- JSONB query performance if you filter by path
CREATE INDEX idx_cbam_product_selections_selection_path_gin
    ON cbam_product_selections USING GIN (selection_path);

ALTER TABLE cbam_product_selections
    ADD CONSTRAINT uk_cbam_product_selections_calculation UNIQUE (calculation_id);

CREATE TABLE cbam_form_templates (
                                     id BIGSERIAL PRIMARY KEY,

                                     product_category VARCHAR(50) NOT NULL,      -- cement, iron_steel, aluminium...
                                     name VARCHAR(255) NOT NULL,                 -- e.g. "Aluminium PFC Wizard"
                                     is_active BOOLEAN NOT NULL DEFAULT TRUE,

                                     created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
                                     modified_at TIMESTAMP(6) NULL,

                                     CONSTRAINT ck_cbam_form_templates_product_category
                                         CHECK (product_category IN (
                                                                     'cement',
                                                                     'iron_steel',
                                                                     'aluminium',
                                                                     'fertilizers',
                                                                     'electricity',
                                                                     'hydrogen'
                                             ))
);

CREATE INDEX idx_cbam_form_templates_product_category
    ON cbam_form_templates(product_category);

CREATE INDEX idx_cbam_form_templates_is_active
    ON cbam_form_templates(is_active);


ALTER TABLE cbam_form_templates
    ADD CONSTRAINT uk_cbam_form_templates_category_name UNIQUE (product_category, name);

CREATE TABLE cbam_form_template_versions (
                                             id BIGSERIAL PRIMARY KEY,

                                             template_id BIGINT NOT NULL,
                                             version INT NOT NULL,
                                             changelog TEXT NULL,

                                             schema JSONB NOT NULL,                      -- full wizard definition (steps/rules/validations/defaults)

                                             created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),

                                             CONSTRAINT fk_cbam_form_template_versions_template_id
                                                 FOREIGN KEY (template_id) REFERENCES cbam_form_templates(id)
                                                     ON DELETE CASCADE,

                                             CONSTRAINT ck_cbam_form_template_versions_version
                                                 CHECK (version > 0)
);

-- one version number per template
CREATE UNIQUE INDEX uk_cbam_form_template_versions_template_version
    ON cbam_form_template_versions(template_id, version);

CREATE INDEX idx_cbam_form_template_versions_template_created_at
    ON cbam_form_template_versions(template_id, created_at DESC);

CREATE INDEX idx_cbam_form_template_versions_schema_gin
    ON cbam_form_template_versions USING GIN (schema);

ALTER TABLE cbam_calculations
    ADD COLUMN form_template_version_id BIGINT NULL;

ALTER TABLE cbam_calculations
    ADD CONSTRAINT fk_cbam_calculations_form_template_version_id
        FOREIGN KEY (form_template_version_id) REFERENCES cbam_form_template_versions(id);

CREATE INDEX idx_cbam_calculations_form_template_version_id
    ON cbam_calculations(form_template_version_id);

