-- ============================================================
-- 032: Countries reference table (country name + EU membership)
-- ============================================================

CREATE TABLE countries (
    id          BIGSERIAL PRIMARY KEY,
    country     VARCHAR(255) NOT NULL,
    is_eu       BOOLEAN      NOT NULL DEFAULT FALSE,
    sort_order  INT          NOT NULL DEFAULT 0,
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_countries_country ON countries(country);
CREATE INDEX ix_countries_sort ON countries(sort_order);
CREATE INDEX ix_countries_is_eu ON countries(is_eu);

ALTER TABLE countries
    ADD CONSTRAINT uq_countries_country UNIQUE (country);
