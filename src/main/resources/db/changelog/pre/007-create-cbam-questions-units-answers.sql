CREATE TABLE cbam_unit_groups (
                                  id BIGSERIAL PRIMARY KEY,
                                  code VARCHAR(50) NOT NULL,          -- MASS, ENERGY, TIME...
                                  base_unit VARCHAR(20) NOT NULL,     -- kg, kWh, min...
                                  created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
                                  CONSTRAINT uk_cbam_unit_groups_code UNIQUE (code)
);

CREATE TABLE cbam_units (
                            id BIGSERIAL PRIMARY KEY,
                            unit_group_id BIGINT NOT NULL,
                            code VARCHAR(20) NOT NULL,                 -- tonnes, kg, g, kWh, MWh, min...
                            multiplier_to_base NUMERIC(24, 12) NOT NULL,
                            created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),

                            CONSTRAINT fk_cbam_units_unit_group_id
                                FOREIGN KEY (unit_group_id) REFERENCES cbam_unit_groups(id)
                                    ON DELETE CASCADE,

                            CONSTRAINT uk_cbam_units_group_code UNIQUE (unit_group_id, code),

                            CONSTRAINT ck_cbam_units_multiplier_positive
                                CHECK (multiplier_to_base > 0)
);

CREATE INDEX idx_cbam_units_unit_group_id ON cbam_units(unit_group_id);

CREATE TABLE cbam_questions (
                                id BIGSERIAL PRIMARY KEY,
                                code VARCHAR(120) NOT NULL,                 -- e.g. AL_PFC_AE_FREQ
                                type VARCHAR(30) NOT NULL,                  -- number, select, radio, boolean, text
                                label_bs TEXT NOT NULL,
                                help_bs TEXT NULL,
                                unit_group_id BIGINT NULL,
                                created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),

                                CONSTRAINT uk_cbam_questions_code UNIQUE (code),

                                CONSTRAINT fk_cbam_questions_unit_group_id
                                    FOREIGN KEY (unit_group_id) REFERENCES cbam_unit_groups(id),

                                CONSTRAINT ck_cbam_questions_type
                                    CHECK (type IN ('number', 'select', 'radio', 'boolean', 'text'))
);

CREATE INDEX idx_cbam_questions_unit_group_id ON cbam_questions(unit_group_id);
CREATE INDEX idx_cbam_questions_type ON cbam_questions(type);

CREATE TABLE cbam_question_options (
                                       id BIGSERIAL PRIMARY KEY,
                                       question_id BIGINT NOT NULL,
                                       value_code VARCHAR(120) NOT NULL,           -- e.g. PFPB_L, GRID, PPA...
                                       label_bs TEXT NOT NULL,
                                       sort_order INT NOT NULL DEFAULT 0,
                                       created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),

                                       CONSTRAINT fk_cbam_question_options_question_id
                                           FOREIGN KEY (question_id) REFERENCES cbam_questions(id)
                                               ON DELETE CASCADE,

                                       CONSTRAINT uk_cbam_question_options_question_value UNIQUE (question_id, value_code)
);

CREATE INDEX idx_cbam_question_options_question_id ON cbam_question_options(question_id);
CREATE INDEX idx_cbam_question_options_sort_order ON cbam_question_options(question_id, sort_order);

CREATE TABLE cbam_answers (
                              id BIGSERIAL PRIMARY KEY,
                              calculation_id BIGINT NOT NULL,

    -- Keep question_code for stability even if question rows change
                              question_code VARCHAR(120) NOT NULL,

                              value_number NUMERIC(24, 8) NULL,
                              value_text TEXT NULL,
                              value_boolean BOOLEAN NULL,
                              value_option_code VARCHAR(120) NULL,        -- for select/radio (matches cbam_question_options.value_code)
                              unit_code VARCHAR(20) NULL,                 -- tonnes, min, etc.
                              value_raw JSONB NULL,                       -- complex cases / future-proofing

                              source VARCHAR(30) NOT NULL DEFAULT 'manual', -- manual, imported, default, estimated
                              is_final BOOLEAN NOT NULL DEFAULT FALSE,

                              updated_by_user_id BIGINT NOT NULL,
                              updated_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),

                              CONSTRAINT fk_cbam_answers_calculation_id
                                  FOREIGN KEY (calculation_id) REFERENCES cbam_calculations(id)
                                      ON DELETE CASCADE,

                              CONSTRAINT fk_cbam_answers_updated_by_user_id
                                  FOREIGN KEY (updated_by_user_id) REFERENCES users(id),

                              CONSTRAINT ck_cbam_answers_source
                                  CHECK (source IN ('manual', 'imported', 'default', 'estimated')),

    -- Enforce one answer per question per calculation
                              CONSTRAINT uk_cbam_answers_calc_question UNIQUE (calculation_id, question_code)
);

CREATE INDEX idx_cbam_answers_calculation_id ON cbam_answers(calculation_id);
CREATE INDEX idx_cbam_answers_question_code ON cbam_answers(question_code);
CREATE INDEX idx_cbam_answers_updated_at ON cbam_answers(updated_at);
CREATE INDEX idx_cbam_answers_is_final ON cbam_answers(is_final);