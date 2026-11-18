-- Guard after post/content/033-035:
--  * every CN code, product category and standard factor (fixed seed data) must have a Bosnian
--    name, otherwise the migration fails and lists what is missing;
--  * emission factor texts (sector, subsector, subsubsector, emission_factor_name) can also come
--    from admin imports, so missing Bosnian names only raise a WARNING (they fall back to the
--    original English text). The seeded texts are checked strictly by
--    NameTranslationCompletenessTest.
DO $$
DECLARE
    missing TEXT;
    missing_ef TEXT;
BEGIN
    SELECT string_agg(item, ', ' ORDER BY item) INTO missing
    FROM (
        SELECT 'cn:' || c.cn_code AS item
        FROM cn_codes c
        LEFT JOIN cn_code_translation t ON t.cn_code_id = c.id AND t.lang = 'bs'
        WHERE t.cn_code_id IS NULL
        UNION ALL
        SELECT 'category:' || c.code
        FROM product_category c
        LEFT JOIN product_category_translation t ON t.category_id = c.id AND t.lang = 'bs'
        WHERE t.category_id IS NULL
        UNION ALL
        SELECT 'factor:' || f.code
        FROM cbam_standard_factor f
        LEFT JOIN cbam_standard_factor_translation t ON t.factor_id = f.id AND t.lang = 'bs'
        WHERE t.factor_id IS NULL
    ) m;
    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'Missing Bosnian translation for: %', missing;
    END IF;

    SELECT string_agg(n.txt, ', ' ORDER BY n.txt) INTO missing_ef
    FROM (
        SELECT sector AS txt FROM emission_factors
        UNION SELECT subsector FROM emission_factors
        UNION SELECT subsubsector FROM emission_factors
        UNION SELECT emission_factor_name FROM emission_factors
    ) n
    LEFT JOIN emission_factor_name_translation t ON t.source_name = n.txt AND t.lang = 'bs'
    WHERE n.txt IS NOT NULL AND n.txt <> '' AND t.source_name IS NULL;
    IF missing_ef IS NOT NULL THEN
        RAISE WARNING 'Emission factor texts without Bosnian name (shown in English): %', missing_ef;
    END IF;
END $$;
