-- Add created_by_user_id to emission_factor_types, nominator, denominator, emission_factor_values.
-- NULL = admin created (all users can see; only admin can delete).
-- Non-NULL = user created (only that user and admin can see/delete).
-- Note: emission_factor_value_tags has no created_by_user_id; visibility is inherited from emission_factor_values (parent).

ALTER TABLE emission_factor_types
    ADD COLUMN IF NOT EXISTS created_by_user_id BIGINT NULL;
ALTER TABLE emission_factor_types
    ADD CONSTRAINT fk_emission_factor_type_created_by_user
    FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL;

ALTER TABLE nominator
    ADD COLUMN IF NOT EXISTS created_by_user_id BIGINT NULL;
ALTER TABLE nominator
    ADD CONSTRAINT fk_nominator_created_by_user
    FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL;

ALTER TABLE denominator
    ADD COLUMN IF NOT EXISTS created_by_user_id BIGINT NULL;
ALTER TABLE denominator
    ADD CONSTRAINT fk_denominator_created_by_user
    FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL;

ALTER TABLE emission_factor_values
    ADD COLUMN IF NOT EXISTS created_by_user_id BIGINT NULL;
ALTER TABLE emission_factor_values
    ADD CONSTRAINT fk_emission_factor_value_created_by_user
    FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL;
