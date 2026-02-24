-- ============================================================
-- 023: Add indexes for common filters and lookups
-- ============================================================

-- emission_factors lookup indexes
CREATE INDEX IF NOT EXISTS ix_emission_factors_sector
    ON emission_factors(sector);

CREATE INDEX IF NOT EXISTS ix_emission_factors_sector_subsector
    ON emission_factors(sector, subsector);

CREATE INDEX IF NOT EXISTS ix_emission_factors_sector_subsector_subsubsector
    ON emission_factors(sector, subsector, subsubsector);

CREATE INDEX IF NOT EXISTS ix_emission_factors_name
    ON emission_factors(emission_factor_name);

CREATE INDEX IF NOT EXISTS ix_emission_factors_created_by_user
    ON emission_factors(created_by_user_id);

CREATE INDEX IF NOT EXISTS ix_emission_factors_type
    ON emission_factors(emission_factor_type_id);

CREATE INDEX IF NOT EXISTS ix_emission_factors_denominator
    ON emission_factors(denominator_id);

CREATE INDEX IF NOT EXISTS ix_emission_factors_value
    ON emission_factors(emission_factor_value_id);

-- emission_factor_values lookup indexes
CREATE INDEX IF NOT EXISTS ix_emission_factor_values_year
    ON emission_factor_values(year);

CREATE INDEX IF NOT EXISTS ix_emission_factor_values_source_name
    ON emission_factor_values(source_name);

CREATE INDEX IF NOT EXISTS ix_emission_factor_values_location
    ON emission_factor_values(location);

CREATE INDEX IF NOT EXISTS ix_emission_factor_values_created_by_user
    ON emission_factor_values(created_by_user_id);

-- calculation lookup indexes
CREATE INDEX IF NOT EXISTS ix_calculation_company_status
    ON calculation(company_id, status);

-- calculation_answer lookup indexes
CREATE INDEX IF NOT EXISTS ix_calc_answer_question
    ON calculation_answer(question_id);

CREATE INDEX IF NOT EXISTS ix_calc_answer_calc_pass
    ON calculation_answer(calculation_id, pass_code);

-- step_route_rule lookup indexes
CREATE INDEX IF NOT EXISTS ix_step_route_from_option
    ON step_route_rule(from_step_code, selected_option_id);

CREATE INDEX IF NOT EXISTS ix_step_route_from_value
    ON step_route_rule(from_step_code, value_text_equals);

-- product_category lookup indexes
CREATE INDEX IF NOT EXISTS ix_product_category_active_sort
    ON product_category(is_active, sort_order);
