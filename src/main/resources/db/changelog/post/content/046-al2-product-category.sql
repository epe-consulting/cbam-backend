-- ============================================================
-- 046: product category "Aluminium II" (docs/aluminium2-implementation-spec.md §2.2).
-- product_category.name 'Aluminium II' is the value stored in CBAM_PRODUCT_CATEGORY and routes the
-- wizard (post/content/048); it is never translated. English = base name. Bosnian / Turkish names
-- are working translations (OQ-AL2-23), same tables as post/034 and post/044 (pre/039).
-- The existing 'ALUMINIUM' row is NOT changed.
-- ============================================================

INSERT INTO product_category (code, name, sort_order) VALUES ('ALUMINIUM_II', 'Aluminium II', 35)
ON CONFLICT (code) DO NOTHING;

INSERT INTO product_category_translation (category_id, lang, name)
SELECT c.id, v.lang, v.name
FROM product_category c
JOIN (VALUES
    ('ALUMINIUM_II', 'bs', 'Aluminij II'),
    ('ALUMINIUM_II', 'tr', 'Alüminyum II')
) AS v (code, lang, name) ON v.code = c.code
ON CONFLICT (category_id, lang) DO UPDATE SET name = EXCLUDED.name;

-- Guard: the new category has its bs and tr names.
DO $$
DECLARE
    missing TEXT;
BEGIN
    SELECT string_agg(l.lang, ', ') INTO missing
    FROM product_category c
    CROSS JOIN (VALUES ('bs'), ('tr')) AS l(lang)
    WHERE c.code = 'ALUMINIUM_II'
      AND NOT EXISTS (SELECT 1 FROM product_category_translation t
                      WHERE t.category_id = c.id AND t.lang = l.lang);
    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'post-046: ALUMINIUM_II without translation for: %', missing;
    END IF;
END $$;
