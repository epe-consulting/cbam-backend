-- Bosnian spelling of ferro-alloy names: joined forms (Feromangan, Ferohrom, Feronikal), matching
-- the frontend wording ("Ferolegura", "ferosilicij"). Display text only (cn_code_translation,
-- lang 'bs'); cn_codes and the English source descriptions are unchanged. Fixes post/content/033.
UPDATE cn_code_translation t
SET description = v.description
FROM cn_codes c
JOIN (VALUES
    ('7202 1', 'Feromangan'),
    ('7202 4', 'Ferohrom'),
    ('7202 6', 'Feronikal')
) AS v (cn_code, description) ON v.cn_code = c.cn_code
WHERE t.cn_code_id = c.id AND t.lang = 'bs';
