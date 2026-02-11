CREATE TABLE calculation_step_run (
                                      id BIGSERIAL PRIMARY KEY,
                                      calculation_id BIGINT NOT NULL REFERENCES calculation(id) ON DELETE CASCADE,

    -- koji step (page)
                                      step_code VARCHAR(128) NOT NULL,

    -- redoslijed (1,2,3...) unutar jednog calculation-a
                                      seq INT NOT NULL,

                                      created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_calc_step_run_seq
    ON calculation_step_run(calculation_id, seq);

CREATE INDEX ix_calc_step_run_calc
    ON calculation_step_run(calculation_id);