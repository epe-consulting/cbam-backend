CREATE TABLE question (
                          id BIGSERIAL PRIMARY KEY,

    -- stabilan ključ da se možeš pozivati iz koda i seedati deterministično
                          code VARCHAR(128) NOT NULL UNIQUE,
--                           Primjeri realnih code vrijednosti:
--                               •	ALU_DECLARATION_TYPE
--                               •	ALU_PRODUCTION_METHOD
--                               •	ALU_DATA_AVAILABILITY
--                               •	ALU_ANODES_QTY
--                               •	ALU_HAS_CARBON_PERCENT

                          question_type VARCHAR(32) NOT NULL DEFAULT 'VALUE',

    -- šta user vidi
                          label TEXT NOT NULL,
                          help_text TEXT,

    -- opcionalno: grupisanje po "stepu" bez posebne step tabele
                          step_code VARCHAR(128) NOT NULL,

                          sort_order INT NOT NULL DEFAULT 0,

                          created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_question_step_sort ON question(step_code, sort_order);


ALTER TABLE question
    ADD CONSTRAINT ck_question_type
        CHECK (question_type IN ('VALUE', 'SINGLE_CHOICE', 'MULTI_CHOICE'));


CREATE TABLE calculation_answer (
                                    id BIGSERIAL PRIMARY KEY,

                                    calculation_id BIGINT NOT NULL REFERENCES calculation(id) ON DELETE CASCADE,
                                    question_id BIGINT NOT NULL REFERENCES question(id) ON DELETE CASCADE,

    -- sve ide kao string
                                    value_text TEXT NOT NULL,

                                    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                                    modified_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_calc_answer_once ON calculation_answer(calculation_id, question_id);

CREATE INDEX ix_calc_answer_calc ON calculation_answer(calculation_id);