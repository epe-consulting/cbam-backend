-- ============================================================
-- 015: anode_effect_frequency — PFC emission factors by
--      smelting technology (Anode Effect frequency method)
-- ============================================================

CREATE TABLE anode_effect_frequency (
    id              BIGSERIAL PRIMARY KEY,
    technology_name VARCHAR(255)    NOT NULL,
    technology_code VARCHAR(32)     NOT NULL UNIQUE,
    sef_cf4         DECIMAL(20, 8)  NULL,       -- Slope emission factor for CF4 [(kg CF4/t Al) / (AE-min/cell-day)]
    fc2f6           DECIMAL(20, 8)  NULL,       -- Weight fraction of C2F6 [t C2F6 / t CF4]
    description     TEXT            NULL,
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
    modified_at     TIMESTAMPTZ     NOT NULL DEFAULT now()
);

CREATE INDEX ix_anode_effect_freq_code   ON anode_effect_frequency(technology_code);
CREATE INDEX ix_anode_effect_freq_active ON anode_effect_frequency(is_active);
