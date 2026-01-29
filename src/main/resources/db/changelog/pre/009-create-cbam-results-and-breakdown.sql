CREATE TABLE cbam_calculation_results (
                                          id BIGSERIAL PRIMARY KEY,
                                          calculation_id BIGINT NOT NULL,

                                          status VARCHAR(20) NOT NULL,                -- preliminary, final

                                          total_co2e_kg NUMERIC(24, 8) NOT NULL,
                                          total_co2e_tonnes NUMERIC(24, 8) NOT NULL,

                                          direct_emissions_kg NUMERIC(24, 8) NULL,
                                          indirect_emissions_kg NUMERIC(24, 8) NULL,
                                          pfc_emissions_kg NUMERIC(24, 8) NULL,

                                          notes TEXT NULL,

                                          computed_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),

                                          computed_by VARCHAR(20) NOT NULL,           -- system, user
                                          computed_by_user_id BIGINT NULL,            -- if computed_by = user

                                          CONSTRAINT fk_cbam_calc_results_calculation_id
                                              FOREIGN KEY (calculation_id) REFERENCES cbam_calculations(id)
                                                  ON DELETE CASCADE,

                                          CONSTRAINT fk_cbam_calc_results_computed_by_user_id
                                              FOREIGN KEY (computed_by_user_id) REFERENCES users(id),

                                          CONSTRAINT ck_cbam_calc_results_status
                                              CHECK (status IN ('preliminary', 'final')),

                                          CONSTRAINT ck_cbam_calc_results_computed_by
                                              CHECK (computed_by IN ('system', 'user')),

    -- keep it consistent: if computed_by=user then user_id must be set
                                          CONSTRAINT ck_cbam_calc_results_computed_by_user_rule
                                              CHECK (
                                                  (computed_by = 'system' AND computed_by_user_id IS NULL)
                                                      OR
                                                  (computed_by = 'user' AND computed_by_user_id IS NOT NULL)
                                                  )
);

CREATE INDEX idx_cbam_calc_results_calculation_id
    ON cbam_calculation_results(calculation_id);

CREATE INDEX idx_cbam_calc_results_status
    ON cbam_calculation_results(status);

CREATE INDEX idx_cbam_calc_results_computed_at
    ON cbam_calculation_results(computed_at);


CREATE UNIQUE INDEX uk_cbam_calc_results_one_final_per_calc
    ON cbam_calculation_results(calculation_id)
    WHERE status = 'final';

CREATE TABLE cbam_calculation_result_items (
                                               id BIGSERIAL PRIMARY KEY,
                                               result_id BIGINT NOT NULL,

                                               component VARCHAR(30) NOT NULL,             -- anodes, electricity, pfc, transport, other
                                               co2e_kg NUMERIC(24, 8) NOT NULL,

                                               details JSONB NULL,                         -- factors, formulas, inputs snapshot

                                               CONSTRAINT fk_cbam_calc_result_items_result_id
                                                   FOREIGN KEY (result_id) REFERENCES cbam_calculation_results(id)
                                                       ON DELETE CASCADE,

                                               CONSTRAINT ck_cbam_calc_result_items_component
                                                   CHECK (component IN ('anodes', 'electricity', 'pfc', 'transport', 'other'))
);

CREATE INDEX idx_cbam_calc_result_items_result_id
    ON cbam_calculation_result_items(result_id);

CREATE INDEX idx_cbam_calc_result_items_component
    ON cbam_calculation_result_items(component);

CREATE INDEX idx_cbam_calc_result_items_details_gin
    ON cbam_calculation_result_items USING GIN (details);
