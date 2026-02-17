-- ============================================================
-- 012: Seed anode_effect_overvoltage
--      PFC emission factors per smelting technology
--      (Overvoltage method)
--
--  Source: EU CBAM Regulation — Table of default technology
--          factors for the Overvoltage approach
--
--  Unit for SEF_CF4: [(kg CF4/t Al) / mV]
--  Unit for FC2F6:   [t C2F6 / t CF4]
-- ============================================================

INSERT INTO anode_effect_overvoltage
    (technology_name, technology_code, sef_cf4, fc2f6, description)
VALUES
    ('Centre Worked Prebake',
     'CWPB', 1.16, 0.121,
     'Centre Worked Prebake (CWPB)'),

    ('Side Worked Prebake',
     'SWPB', 3.65, 0.252,
     'Side Worked Prebake (SWPB)');
