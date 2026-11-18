-- ============================================================
-- 027: Aluminium "already calculated emissions" path (step ALU_EMISSIONS_INPUT):
--      remove the "Total indirect emissions" question; the result uses direct emissions only.
--
-- Source: Guidance Document No. 5e (Sector aluminium), "Guidance-05e-Sector-aluminium.pdf",
--   pp. 8-9: "In the definitive period, for aluminium CBAM goods which are listed in Annex II to the
--   CBAM Regulation, only direct emissions are taken into account in their embedded emissions under
--   the CBAM; indirect emissions of electricity are not included." (Article 7(1) and Annex II CBAM-R)
--   p. 26: "no indirect emissions are included for aluminium goods".
--
-- Approved by the user on 2026-11-17. The electricity steps (grid / own plant / PPA) were already
-- skipped by pre-023 / pre-029, so this was the only path adding indirect emissions to the total.
--
-- Applied changesets 006 and 015 are not edited (checksums). The formula code
-- ALU_DIRECT_INDIRECT_SUM is kept because backend and frontend refer to it.
-- Deleting the question also deletes its stored answers (calculation_answer ON DELETE CASCADE).
-- ============================================================

DELETE FROM calculation_formula_input
WHERE variable_name = 'INDIRECT'
  AND formula_id IN (SELECT id FROM calculation_formula WHERE code = 'ALU_DIRECT_INDIRECT_SUM');

DELETE FROM calculation_formula_input
WHERE question_id IN (SELECT id FROM question WHERE code = 'ALU_TOTAL_INDIRECT_EMISSIONS');

UPDATE calculation_formula
SET expression  = '{DIRECT}',
    description = 'Embedded emissions for the "already calculated emissions" path: user-entered total '
        || 'direct emissions (t CO2e) only. Indirect emissions of electricity are not included for '
        || 'aluminium goods (CBAM-R Art. 7(1), Annex II; Guidance 05e pp. 8-9, p. 26).'
WHERE code = 'ALU_DIRECT_INDIRECT_SUM';

DELETE FROM question
WHERE code = 'ALU_TOTAL_INDIRECT_EMISSIONS';
