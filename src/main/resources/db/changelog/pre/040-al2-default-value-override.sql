-- ============================================================
-- pre/040: Aluminium II-only corrections of the default values (docs/aluminium2-implementation-spec.md
-- §2.3.2, BQ-1 option B, user decision 2026-11-23: "B: separate table").
-- Implementing Regulation (EU) 2026/1740 (docs/cbam-sources/OJ-L-202601740.pdf) replaces Annexes I and IV
-- of 2025/2621 from 1.1.2026 (Art. 1-2, p. 3). The shared cbam_default_value rows (seeded from 2025/2621,
-- used by the old Aluminium category) are NOT changed; Aluminium II reads this table first.
-- total NULL = only the route indicator is corrected (value from cbam_default_value).
-- ============================================================

CREATE TABLE IF NOT EXISTS al2_default_value_override (
    id             BIGSERIAL PRIMARY KEY,
    country        VARCHAR(255)  NOT NULL,   -- same spelling as cbam_default_value.country
    cn_code        VARCHAR(32)   NOT NULL,   -- as printed in 2026/1740
    cn_code_digits VARCHAR(16)   NOT NULL,
    description    TEXT          NULL,
    total          NUMERIC(12,4) NULL,
    bm_route       VARCHAR(32)   NULL,
    source         TEXT          NOT NULL,
    reason         TEXT          NOT NULL,
    CONSTRAINT ux_al2_dv_override UNIQUE (country, cn_code_digits)
);
