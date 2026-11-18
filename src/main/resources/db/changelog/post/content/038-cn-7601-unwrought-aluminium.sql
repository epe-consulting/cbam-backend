-- ============================================================
-- 038: add CN 7601 "Unwrought aluminium" to cn_codes (user decision 2026-11-18).
--
-- Sources:
--  - Regulation (EU) 2023/956 Annex I, "Aluminium" table: "7601 – Unwrought aluminium",
--    greenhouse gas "Carbon dioxide and perfluorocarbons"
--    (docs/cbam-sources/CELEX-02023R0956-20251020-CBAM-Regulation-consolidated.pdf, p. 47).
--  - Implementing Regulation (EU) 2025/2547 Annex I, point 2, Table 1: CN 7601 maps to the
--    aggregated goods category "Unwrought aluminium" (docs/cbam-sources/OJ-L-202502547.pdf, p. 17).
--
-- sort_order 0 puts it before 7603 (sort_order 1, pre/031).
-- The Bosnian description reuses the term already used in the questionnaire
-- ("Neobrađeni aluminij", post/content/029); not an official translation (see OPEN_QUESTIONS.md).
-- ============================================================

INSERT INTO cn_codes (cn_code, description, sort_order, sector, aggregated_goods_category)
VALUES
    ('7601', 'Unwrought aluminium', 0, 'ALUMINIUM', 'Unwrought aluminium')
ON CONFLICT (cn_code) DO NOTHING;

INSERT INTO cn_code_translation (cn_code_id, lang, description)
SELECT c.id, 'bs', 'Neobrađeni aluminij'
FROM cn_codes c
WHERE c.cn_code = '7601'
ON CONFLICT (cn_code_id, lang) DO UPDATE SET description = EXCLUDED.description;
