-- ============================================================
-- 028: PFC Method B — make clear that current efficiency (CE) is entered in percent.
--
-- Source: IR (EU) 2025/2547, Annex II, B.7.2, Equation 24 (OJ p. 47/86):
--   "CE is the average current efficiency of aluminium production [%]".
-- The value is used as entered (95 = 95 %). 0.95 is read as 0.95 %, not 95 %.
-- Approved by the user on 2026-11-17. Applied changeset 006 is not edited (checksums).
-- ============================================================

UPDATE question
SET help_text = 'Jedinica: % — unesite vrijednost u procentima, npr. 95 za 95 %. '
    || 'Vrijednost 0.95 se računa kao 0,95 %, a ne kao 95 %.'
WHERE code = 'ALU_CE_CURRENT_EFFICIENCY';
