DROP INDEX IF EXISTS ux_calc_answer_once;

CREATE UNIQUE INDEX ux_calc_answer_once
    ON calculation_answer(calculation_id, question_id, selected_option_id)
    WHERE selected_option_id IS NOT NULL;

CREATE UNIQUE INDEX ux_calc_answer_once_value
    ON calculation_answer(calculation_id, question_id)
    WHERE value_text IS NOT NULL;


CREATE TABLE step_route_rule (
                                 id BIGSERIAL PRIMARY KEY,

    -- trenutni step (gdje se nalazi routing pitanje)
                                 from_step_code VARCHAR(128) NOT NULL,

    -- pitanje koje odlučuje (možeš referencirati preko question.id ili preko code)
                                 question_id BIGINT NOT NULL REFERENCES question(id) ON DELETE CASCADE,

    -- uslov: ili je izabrana opcija...
                                 selected_option_id BIGINT NULL REFERENCES question_option(id) ON DELETE CASCADE,

    -- ... ili value_text (za VALUE pitanja). Možeš držati exact match.
                                 value_text_equals TEXT NULL,

    -- rezultat: koji step prikazati nakon from_step_code
                                 to_step_code VARCHAR(128) NOT NULL,

    -- prioritet ako se više pravila poklopi (manji broj = jači)
                                 priority INT NOT NULL DEFAULT 0
);

CREATE INDEX ix_step_route_from ON step_route_rule(from_step_code, priority);
CREATE INDEX ix_step_route_question ON step_route_rule(question_id);


ALTER TABLE step_route_rule
    ADD CONSTRAINT ck_step_route_rule_condition
        CHECK (
            (selected_option_id IS NOT NULL AND value_text_equals IS NULL)
                OR
            (selected_option_id IS NULL AND value_text_equals IS NOT NULL)
            );

ALTER TABLE question
    ADD COLUMN is_routing BOOLEAN NOT NULL DEFAULT FALSE;