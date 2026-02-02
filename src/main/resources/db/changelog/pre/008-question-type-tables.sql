CREATE TABLE question_option (
                                 id BIGSERIAL PRIMARY KEY,
                                 question_id BIGINT NOT NULL REFERENCES question(id) ON DELETE CASCADE,

                                 code VARCHAR(128) NOT NULL,
                                 label TEXT NOT NULL,

                                 sort_order INT NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX ux_question_option_code
    ON question_option(question_id, code);

CREATE INDEX ix_question_option_sort
    ON question_option(question_id, sort_order);


ALTER TABLE calculation_answer
    ADD COLUMN selected_option_id BIGINT NULL REFERENCES question_option(id);

ALTER TABLE calculation_answer
    ALTER COLUMN value_text DROP NOT NULL;

ALTER TABLE calculation_answer
    ADD CONSTRAINT ck_answer_has_value
        CHECK (
            (value_text IS NOT NULL AND selected_option_id IS NULL)
                OR
            (value_text IS NULL AND selected_option_id IS NOT NULL)
            );

CREATE TABLE IF NOT EXISTS fuel_type (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(128) NOT NULL UNIQUE,
    label TEXT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
    );

CREATE INDEX IF NOT EXISTS ix_fuel_type_sort ON fuel_type(sort_order);