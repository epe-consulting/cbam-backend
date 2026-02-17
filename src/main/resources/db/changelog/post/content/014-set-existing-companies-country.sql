-- ============================================================
-- 014: Set country for all existing companies that have no country set
-- ============================================================
UPDATE companies
SET country = 'Bosnia and Herzegovina'
WHERE country IS NULL;
