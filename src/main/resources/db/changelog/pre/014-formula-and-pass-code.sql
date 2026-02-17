-- ============================================================
-- 014: calculation_formula, calculation_formula_input,
--      pass_code on calculation + calculation_answer
-- ============================================================

-- 1. Add pass tracking
ALTER TABLE calculation
    ADD COLUMN current_pass_code VARCHAR(128) NULL;

ALTER TABLE calculation_answer
    ADD COLUMN pass_code VARCHAR(128) NULL;

CREATE INDEX ix_calc_answer_pass
    ON calculation_answer(calculation_id, question_id, pass_code);

-- 2. Formula table
CREATE TABLE calculation_formula (
    id            BIGSERIAL PRIMARY KEY,
    code          VARCHAR(128) NOT NULL UNIQUE,
    output_code   VARCHAR(128) NULL,
    expression    TEXT NOT NULL,
    flow_code     VARCHAR(128) NULL,
    step_code     VARCHAR(128) NULL,
    description   TEXT NULL,
    is_active     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    modified_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_calc_formula_active ON calculation_formula(is_active);
CREATE INDEX ix_calc_formula_flow   ON calculation_formula(flow_code);
CREATE INDEX ix_calc_formula_step   ON calculation_formula(step_code);

-- 3. Formula inputs — maps variables in expression to question codes
CREATE TABLE calculation_formula_input (
    id              BIGSERIAL PRIMARY KEY,
    formula_id      BIGINT NOT NULL REFERENCES calculation_formula(id) ON DELETE CASCADE,
    variable_name   VARCHAR(128) NOT NULL,
    question_id     BIGINT NOT NULL REFERENCES question(id),
    sort_order      INT NOT NULL DEFAULT 0,
    CONSTRAINT ux_formula_input UNIQUE (formula_id, variable_name)
);

CREATE INDEX ix_formula_input_formula ON calculation_formula_input(formula_id);
