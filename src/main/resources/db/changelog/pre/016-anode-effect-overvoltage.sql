-- ============================================================
-- 016: anode_effect_overvoltage — PFC emission factors by
--      smelting technology (Overvoltage method)
-- ============================================================

CREATE TABLE anode_effect_overvoltage (
    id              BIGSERIAL PRIMARY KEY,
    technology_name VARCHAR(255)    NOT NULL,
    technology_code VARCHAR(32)     NOT NULL UNIQUE,
    sef_cf4         DECIMAL(20, 8)  NULL,       -- Slope emission factor for CF4 [(kg CF4/t Al) / mV]
    fc2f6           DECIMAL(20, 8)  NULL,       -- Weight fraction of C2F6 [t C2F6 / t CF4]
    description     TEXT            NULL,
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
    modified_at     TIMESTAMPTZ     NOT NULL DEFAULT now()
);

CREATE INDEX ix_anode_effect_ov_code   ON anode_effect_overvoltage(technology_code);
CREATE INDEX ix_anode_effect_ov_active ON anode_effect_overvoltage(is_active);
