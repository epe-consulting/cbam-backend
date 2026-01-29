CREATE TABLE cbam_question_routes (
                                      id BIGSERIAL PRIMARY KEY,
                                      template_version_id BIGINT NOT NULL,
                                      from_question_code VARCHAR(120) NOT NULL,
                                      when_option_code VARCHAR(120) NULL,     -- za select/radio
                                      when_boolean BOOLEAN NULL,              -- za boolean
                                      when_min NUMERIC(24,8) NULL,            -- za number range
                                      when_max NUMERIC(24,8) NULL,
                                      to_question_code VARCHAR(120) NOT NULL,
                                      priority INT NOT NULL DEFAULT 0,
                                      created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
                                      CONSTRAINT fk_routes_template_version
                                          FOREIGN KEY (template_version_id) REFERENCES cbam_form_template_versions(id) ON DELETE CASCADE
);

CREATE INDEX idx_routes_from ON cbam_question_routes(template_version_id, from_question_code);

CREATE TABLE cbam_wizard_sessions (
                                      id BIGSERIAL PRIMARY KEY,
                                      calculation_id BIGINT NOT NULL UNIQUE,
                                      user_id BIGINT NOT NULL,
                                      current_step_code VARCHAR(120) NULL,         -- ili current_question_code
                                      current_question_code VARCHAR(120) NULL,
                                      status VARCHAR(20) NOT NULL DEFAULT 'in_progress',  -- in_progress, completed, abandoned
                                      progress JSONB NULL,                          -- snapshot: visited, completed steps, errors
                                      updated_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
                                      created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
                                      CONSTRAINT fk_session_calc FOREIGN KEY (calculation_id) REFERENCES cbam_calculations(id) ON DELETE CASCADE,
                                      CONSTRAINT fk_session_user FOREIGN KEY (user_id) REFERENCES users(id),
                                      CONSTRAINT ck_session_status CHECK (status IN ('in_progress','completed','abandoned'))
);

CREATE INDEX idx_cbam_wizard_sessions_user ON cbam_wizard_sessions(user_id);


ALTER TABLE cbam_answers
    ADD COLUMN IF NOT EXISTS question_id BIGINT NULL;

ALTER TABLE cbam_answers
    ADD CONSTRAINT fk_cbam_answers_question_id
        FOREIGN KEY (question_id) REFERENCES cbam_questions(id);