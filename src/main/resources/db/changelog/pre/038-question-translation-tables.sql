-- Translations of questionnaire texts (more languages will follow, user decision 2026-11-17).
--
-- question.label / question.help_text and question_option.label stay the canonical Bosnian text
-- (default and fallback language 'bs'). These tables hold the other languages, one row per language.
-- The API returns COALESCE(translation, base text), so a missing translation falls back to Bosnian.
-- lang = lower-case ISO 639-1 code, e.g. 'en'.

CREATE TABLE IF NOT EXISTS question_translation (
    question_id BIGINT      NOT NULL REFERENCES question (id) ON DELETE CASCADE,
    lang        VARCHAR(8)  NOT NULL,
    label       TEXT        NOT NULL,
    help_text   TEXT,
    CONSTRAINT pk_question_translation PRIMARY KEY (question_id, lang),
    CONSTRAINT ck_question_translation_lang CHECK (lang ~ '^[a-z]{2}$')
);

CREATE TABLE IF NOT EXISTS question_option_translation (
    option_id BIGINT     NOT NULL REFERENCES question_option (id) ON DELETE CASCADE,
    lang      VARCHAR(8) NOT NULL,
    label     TEXT       NOT NULL,
    CONSTRAINT pk_question_option_translation PRIMARY KEY (option_id, lang),
    CONSTRAINT ck_question_option_translation_lang CHECK (lang ~ '^[a-z]{2}$')
);
