DROP TABLE IF EXISTS emission_factors;
DROP TABLE IF EXISTS emission_factor_value_tags;
DROP TABLE IF EXISTS emission_factor_values;
DROP TABLE IF EXISTS emission_factor_types;
DROP TABLE IF EXISTS nominator;
DROP TABLE IF EXISTS denominator;

CREATE TABLE emission_factor_types (
                       id BIGSERIAL PRIMARY KEY,
                       emission_factor_type VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE nominator (
                       id BIGSERIAL PRIMARY KEY,
                       nominator VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE denominator (
                       id BIGSERIAL PRIMARY KEY,
                       denominator VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE emission_factor_values (
                       id BIGSERIAL PRIMARY KEY,
                       value DECIMAL(20, 8) NOT NULL,
                       co2 DECIMAL(20, 8) NULL,
                       ch4 DECIMAL(20, 8) NULL,
                       n2o DECIMAL(20, 8) NULL,
                       hfcs DECIMAL(20, 8) NULL,
                       pfcs DECIMAL(20, 8) NULL,
                       sf6 DECIMAL(20, 8) NULL,
                       nf3 DECIMAL(20, 8) NULL,
                       description TEXT NULL,
                       year INT NULL,
                       location VARCHAR(255) NULL,
                       source_name VARCHAR(255) NOT NULL,
                       source_url TEXT NOT NULL,
                       source_author VARCHAR(255) NOT NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE emission_factor_value_tags (
    emission_factor_value_id BIGINT NOT NULL
        REFERENCES emission_factor_values(id) ON DELETE CASCADE,
    tag VARCHAR(255) NOT NULL,
    PRIMARY KEY (emission_factor_value_id, tag)
);

CREATE TABLE emission_factors (
                       id BIGSERIAL PRIMARY KEY,
                       sector VARCHAR(255) NOT NULL,
                       subsector VARCHAR(255) NULL,
                       subsubsector VARCHAR(255) NULL,
                       emission_factor_name VARCHAR(255) NOT NULL,
                       emission_factor_type_id BIGINT NULL,
                       nominator_id BIGINT NULL,
                       denominator_id BIGINT NULL,
                       emission_factor_value_id BIGINT NULL,
                       created_by_user_id BIGINT NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                       CONSTRAINT fk_emission_factor_type FOREIGN KEY (emission_factor_type_id) REFERENCES emission_factor_types(id) ON DELETE CASCADE,
                       CONSTRAINT fk_nominator FOREIGN KEY (nominator_id) REFERENCES nominator(id) ON DELETE CASCADE,
                       CONSTRAINT fk_denominator FOREIGN KEY (denominator_id) REFERENCES denominator(id) ON DELETE CASCADE,
                       CONSTRAINT fk_emission_factor_value FOREIGN KEY (emission_factor_value_id) REFERENCES emission_factor_values(id) ON DELETE CASCADE,
                       CONSTRAINT fk_created_by_user FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL
);
