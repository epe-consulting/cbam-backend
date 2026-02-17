-- ============================================================
-- 018: calculation_result + calculation_result_item
--      Stores computed emission results when a calculation
--      reaches COMPLETE.
-- ============================================================

CREATE TABLE calculation_result (
    id              BIGSERIAL PRIMARY KEY,
    calculation_id  BIGINT NOT NULL UNIQUE REFERENCES calculation(id) ON DELETE CASCADE,
    total_emissions DECIMAL(20, 8) NULL,
    status          VARCHAR(32)    NOT NULL DEFAULT 'COMPUTED',
    report_year     INT            NOT NULL DEFAULT 2025,
    computed_at     TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX ix_calc_result_calc   ON calculation_result(calculation_id);
CREATE INDEX ix_calc_result_status ON calculation_result(status);

CREATE TABLE calculation_result_item (
    id              BIGSERIAL PRIMARY KEY,
    result_id       BIGINT         NOT NULL REFERENCES calculation_result(id) ON DELETE CASCADE,
    formula_id      BIGINT         NULL REFERENCES calculation_formula(id) ON DELETE SET NULL,
    formula_code    VARCHAR(128)   NOT NULL,
    output_code     VARCHAR(128)   NULL,
    pass_code       VARCHAR(128)   NULL,
    entry_index     INT            NULL,
    expression      TEXT           NOT NULL,
    input_snapshot  JSONB          NOT NULL DEFAULT '{}',
    result_value    DECIMAL(20, 8) NOT NULL,
    computed_at     TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX ix_calc_result_item_result      ON calculation_result_item(result_id);
CREATE INDEX ix_calc_result_item_output_code ON calculation_result_item(output_code);
CREATE INDEX ix_calc_result_item_formula     ON calculation_result_item(formula_code);
