-- ============================================================
-- 011: Seed anode_effect_frequency
--      PFC emission factors per smelting technology
--      (Anode Effect frequency method)
--
--  Source: EU CBAM Regulation — Table of default technology
--          factors for the Anode Effect frequency approach
--
--  (*) PFPB_MW has no default factors — values must be
--      measured / reported by the operator.
-- ============================================================

INSERT INTO anode_effect_frequency
    (technology_name, technology_code, sef_cf4, fc2f6, description)
VALUES
    ('Legacy Point Feed Pre Bake',
     'PFPB_L',  0.122, 0.097,
     'Legacy Point Feed Pre Bake (PFPB L)'),

    ('Modern Point Feed Pre Bake',
     'PFPB_M',  0.104, 0.057,
     'Modern Point Feed Pre Bake (PFPB M)'),

    ('Modern Point-Fed Prebake without fully automated anode effect intervention strategies for PFC emissions',
     'PFPB_MW', NULL,  NULL,
     'Modern Point-Fed Prebake without fully automated anode effect intervention strategies for PFC emissions (PFPB MW). No default factors — values must be measured by the operator.'),

    ('Centre Worked Prebake',
     'CWPB',    0.143, 0.121,
     'Centre Worked Prebake (CWPB)'),

    ('Side Worked Prebake',
     'SWPB',    0.233, 0.280,
     'Side Worked Prebake (SWPB)'),

    ('Vertical Stud Søderberg',
     'VSS',     0.058, 0.086,
     'Vertical Stud Søderberg (VSS)'),

    ('Horizontal Stud Søderberg',
     'HSS',     0.165, 0.077,
     'Horizontal Stud Søderberg (HSS)');
