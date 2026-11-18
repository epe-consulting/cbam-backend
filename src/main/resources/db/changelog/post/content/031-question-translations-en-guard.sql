-- Guard: every aluminium / fuel / iron and steel / shared question and option must have an English
-- translation after post/content/030. Fails the migration (and lists the missing codes) otherwise.
DO $$
DECLARE
    missing TEXT;
BEGIN
    SELECT string_agg(code, ', ' ORDER BY code) INTO missing
    FROM (
        SELECT q.code
        FROM question q
        LEFT JOIN question_translation t ON t.question_id = q.id AND t.lang = 'en'
        WHERE q.code ~ '^(ALU|FUEL|IS|CBAM)_' AND t.question_id IS NULL
        UNION ALL
        SELECT q.code || '/' || o.code
        FROM question_option o
        JOIN question q ON q.id = o.question_id
        LEFT JOIN question_option_translation t ON t.option_id = o.id AND t.lang = 'en'
        WHERE q.code ~ '^(ALU|FUEL|IS|CBAM)_' AND t.option_id IS NULL
    ) m;
    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'Missing English translation for: %', missing;
    END IF;
END $$;
