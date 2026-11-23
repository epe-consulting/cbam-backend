-- ============================================================
-- pre/041: Monitoring plan ("Plan praćenja") module, phase 1 schema.
--
-- Regulatory basis (docs/cbam-sources/OJ-L-202502547.pdf):
--   Implementing Regulation (EU) 2025/2547, Art. 5(5)-(6) (p. 8): the operator designs and implements a
--   monitoring plan containing at least the elements of point A.5 of Annex II; the plan is submitted in English.
--   Annex II point A.5 (pp. 31-33): the 22 minimum elements; element 1 = date and version number;
--   element 22(h) = keeping records and documentation including the management of document versions.
--
-- Design rules (user brief, approved 2026-11-23):
--   * A plan belongs to exactly one company and one installation (Settings). Prefill never reads another
--     company's data and never another installation's data without a documented link
--     (monitoring_plan_calc_link).
--   * Plan data is a copy: editing a plan never changes calculator answers, results, installations or companies.
--   * "Internally confirmed" (INTERNALLY_CONFIRMED) is an internal status only; it is NOT independent
--     verification. A confirmation stores an immutable snapshot (monitoring_plan_version).
-- JSON is stored as TEXT (same convention as calculation_answer.value_text).
-- ============================================================

CREATE TABLE IF NOT EXISTS monitoring_plan (
    id                    BIGSERIAL PRIMARY KEY,
    company_id            BIGINT       NOT NULL REFERENCES companies(id),
    installation_id       BIGINT       NOT NULL REFERENCES installation(id),
    status                VARCHAR(32)  NOT NULL DEFAULT 'DRAFT',   -- DRAFT | INTERNALLY_CONFIRMED
    version_no            INTEGER      NOT NULL DEFAULT 1,         -- version being edited / last confirmed
    rule_version          VARCHAR(64)  NOT NULL,                   -- MonitoringPlanRules.RULE_VERSION
    profile_json          TEXT         NULL,                       -- sector / route facts driving the questions
    created_by_user_id    BIGINT       NULL REFERENCES users(id),
    modified_by_user_id   BIGINT       NULL REFERENCES users(id),
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    modified_at           TIMESTAMPTZ  NOT NULL DEFAULT now()
);
-- One plan per installation (versions are kept in monitoring_plan_version); guards against a double "Kreiraj plan".
CREATE UNIQUE INDEX IF NOT EXISTS ux_monitoring_plan_installation ON monitoring_plan(installation_id);
CREATE INDEX IF NOT EXISTS ix_monitoring_plan_company ON monitoring_plan(company_id);

-- One row per plan field (working copy of the draft). origin: APP = "Preuzeto iz aplikacije",
-- SUGGESTION = "Prijedlog za potvrdu", USER = entered or changed by the user.
CREATE TABLE IF NOT EXISTS monitoring_plan_field (
    id                    BIGSERIAL PRIMARY KEY,
    plan_id               BIGINT       NOT NULL REFERENCES monitoring_plan(id) ON DELETE CASCADE,
    field_key             VARCHAR(128) NOT NULL,
    element_no            INTEGER      NOT NULL,                   -- 1..22, 2025/2547 Annex II A.5
    value_json            TEXT         NULL,
    origin                VARCHAR(16)  NOT NULL,                   -- APP | SUGGESTION | USER
    sources_json          TEXT         NULL,                       -- list of source references
    confirmed             BOOLEAN      NOT NULL DEFAULT FALSE,
    conflict              BOOLEAN      NOT NULL DEFAULT FALSE,
    conflict_json         TEXT         NULL,                       -- competing values with their sources
    modified_at           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ux_monitoring_plan_field UNIQUE (plan_id, field_key)
);

-- Process links (precursor, internal flow, heat, waste gas, electricity, CO2 transfer).
-- The diagram (element 13) is built only from confirmed links.
CREATE TABLE IF NOT EXISTS monitoring_plan_process_link (
    id                    BIGSERIAL PRIMARY KEY,
    plan_id               BIGINT       NOT NULL REFERENCES monitoring_plan(id) ON DELETE CASCADE,
    link_key              VARCHAR(128) NOT NULL,
    from_node             VARCHAR(255) NOT NULL,
    to_node               VARCHAR(255) NOT NULL,
    flow_type             VARCHAR(32)  NOT NULL,
    material              VARCHAR(255) NULL,
    cn_code               VARCHAR(32)  NULL,
    origin                VARCHAR(16)  NOT NULL,
    sources_json          TEXT         NULL,
    confirmed             BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT ux_monitoring_plan_link UNIQUE (plan_id, link_key)
);

-- Documented link from a plan to a calculation that has no installation answer (e.g. old ALU_* category)
-- or whose installation answer is missing. Without such a row the calculation is never used for prefill.
CREATE TABLE IF NOT EXISTS monitoring_plan_calc_link (
    id                    BIGSERIAL PRIMARY KEY,
    plan_id               BIGINT       NOT NULL REFERENCES monitoring_plan(id) ON DELETE CASCADE,
    calculation_id        BIGINT       NOT NULL REFERENCES calculation(id) ON DELETE CASCADE,
    note                  TEXT         NULL,
    linked_by_user_id     BIGINT       NULL REFERENCES users(id),
    linked_at             TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ux_monitoring_plan_calc_link UNIQUE (plan_id, calculation_id)
);

-- Immutable snapshot per internally confirmed version (fields, links, diagram, rule version).
CREATE TABLE IF NOT EXISTS monitoring_plan_version (
    id                    BIGSERIAL PRIMARY KEY,
    plan_id               BIGINT       NOT NULL REFERENCES monitoring_plan(id) ON DELETE CASCADE,
    version_no            INTEGER      NOT NULL,
    rule_version          VARCHAR(64)  NOT NULL,
    snapshot_json         TEXT         NOT NULL,
    confirmed_by_user_id  BIGINT       NULL REFERENCES users(id),
    confirmed_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ux_monitoring_plan_version UNIQUE (plan_id, version_no)
);
