-- Add optional FK to emission_factors so fuel-step answers can reference the selected emission factor
ALTER TABLE calculation_answer
    ADD COLUMN emission_factor_id BIGINT NULL;

ALTER TABLE calculation_answer
    ADD CONSTRAINT fk_calculation_answer_emission_factor_id
        FOREIGN KEY (emission_factor_id) REFERENCES emission_factors(id) ON DELETE SET NULL;

CREATE INDEX ix_calculation_answer_emission_factor_id ON calculation_answer(emission_factor_id);
