-- Translations of reference-data names shown in the UI (user decision 2026-11-17: separate
-- translation tables, more languages will follow). Same pattern as pre/038.
--
-- Unlike the questionnaire (Bosnian base text), the base columns of these tables hold the original
-- English text from the sources (CN nomenclature / CBAM-R Annex I, IR 2025/2547 Annex II G,
-- Defra / AIB factor names). They are NEVER changed: they are stored and compared values
-- (e.g. product_category.name 'Iron and Steel' routes the wizard, emission_factor_name is a filter).
-- The API returns the translation for the requested language, otherwise the original text.
-- lang = lower-case ISO 639-1 code, e.g. 'bs'.

CREATE TABLE IF NOT EXISTS cn_code_translation (
    cn_code_id  BIGINT      NOT NULL REFERENCES cn_codes (id) ON DELETE CASCADE,
    lang        VARCHAR(8)  NOT NULL,
    description TEXT        NOT NULL,
    CONSTRAINT pk_cn_code_translation PRIMARY KEY (cn_code_id, lang),
    CONSTRAINT ck_cn_code_translation_lang CHECK (lang ~ '^[a-z]{2}$')
);

CREATE TABLE IF NOT EXISTS product_category_translation (
    category_id BIGINT       NOT NULL REFERENCES product_category (id) ON DELETE CASCADE,
    lang        VARCHAR(8)   NOT NULL,
    name        VARCHAR(255) NOT NULL,
    CONSTRAINT pk_product_category_translation PRIMARY KEY (category_id, lang),
    CONSTRAINT ck_product_category_translation_lang CHECK (lang ~ '^[a-z]{2}$')
);

CREATE TABLE IF NOT EXISTS cbam_standard_factor_translation (
    factor_id   BIGINT      NOT NULL REFERENCES cbam_standard_factor (id) ON DELETE CASCADE,
    lang        VARCHAR(8)  NOT NULL,
    description TEXT        NOT NULL,
    CONSTRAINT pk_cbam_standard_factor_translation PRIMARY KEY (factor_id, lang),
    CONSTRAINT ck_cbam_standard_factor_translation_lang CHECK (lang ~ '^[a-z]{2}$')
);

-- One table for every text of emission_factors that the fuel / electricity dropdowns show:
-- sector, subsector, subsubsector and emission_factor_name. Keyed by the original text (not by row
-- id): the same name repeats over years and units, and rows imported later by an admin with an
-- already known name are translated automatically. Unknown texts fall back to the original.
CREATE TABLE IF NOT EXISTS emission_factor_name_translation (
    source_name VARCHAR(255) NOT NULL,
    lang        VARCHAR(8)   NOT NULL,
    name        VARCHAR(255) NOT NULL,
    CONSTRAINT pk_emission_factor_name_translation PRIMARY KEY (source_name, lang),
    CONSTRAINT ck_emission_factor_name_translation_lang CHECK (lang ~ '^[a-z]{2}$')
);
