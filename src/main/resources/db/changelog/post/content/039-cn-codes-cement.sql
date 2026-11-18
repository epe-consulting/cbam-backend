-- ============================================================
-- 039: cn_codes - CBAM cement goods (sector CEMENT), docs/cement-implementation-spec.md §2.1.
--
-- Sources:
--  - Regulation (EU) 2023/956 Annex I, "Cement" table (ex 2507 00 80 other kaolinic clays except
--    non-calcined kaolinic clays, as amended by Reg. (EU) 2025/2083; 2523 10 00; 2523 21 00;
--    2523 29 00; 2523 30 00; 2523 90 00), greenhouse gas CO2
--    (docs/cbam-sources/CELEX-02023R0956-20251020-CBAM-Regulation-consolidated.pdf, p. 45).
--  - Implementing Regulation (EU) 2025/2547 Annex I, point 2, Table 1: aggregated goods categories
--    "Calcined clay", "Cement clinker", "Cement", "Aluminous cement"
--    (docs/cbam-sources/OJ-L-202502547.pdf, p. 15).
--  - TARIC subdivisions (2507 00 80 80, 2523 10 00 10/90, 2523 90 00 10/90) are NOT rows of this
--    table; they are code constants of CementCnService (Implementing Regulation (EU) 2026/1740,
--    recitals 5-6, p. 1; Guidance 05a Table 2-1 footnotes 3-5, p. 10).
--
-- GET /cn-codes/active without "sector" keeps returning only the ALUMINIUM rows (CnCodeService).
-- Bosnian descriptions: working translations, NOT official (existing open question
-- "Reference data BS / CN code descriptions" in OPEN_QUESTIONS.md).
-- ============================================================

INSERT INTO cn_codes (cn_code, description, sort_order, sector, aggregated_goods_category) VALUES
    ('2507 00 80', 'Other kaolinic clays – calcined only (TARIC 2507 00 80 80)', 201, 'CEMENT', 'Calcined clay'),
    ('2523 10 00', 'Cement clinkers', 202, 'CEMENT', 'Cement clinker'),
    ('2523 21 00', 'White Portland cement, whether or not artificially coloured', 203, 'CEMENT', 'Cement'),
    ('2523 29 00', 'Other Portland cement', 204, 'CEMENT', 'Cement'),
    ('2523 90 00', 'Other hydraulic cements', 205, 'CEMENT', 'Cement'),
    ('2523 30 00', 'Aluminous cement', 206, 'CEMENT', 'Aluminous cement')
ON CONFLICT (cn_code) DO NOTHING;

INSERT INTO cn_code_translation (cn_code_id, lang, description)
SELECT c.id, 'bs', v.description
FROM cn_codes c
JOIN (VALUES
    ('2507 00 80', 'Ostale kaolinske gline – samo kalcinirane (TARIC 2507 00 80 80)'),
    ('2523 10 00', 'Cementni klinker'),
    ('2523 21 00', 'Bijeli portland cement, uključujući i vještački obojen'),
    ('2523 29 00', 'Ostali portland cement'),
    ('2523 90 00', 'Ostali hidraulični cementi'),
    ('2523 30 00', 'Aluminatni cement')
) AS v(cn_code, description) ON v.cn_code = c.cn_code
ON CONFLICT (cn_code_id, lang) DO UPDATE SET description = EXCLUDED.description;
