-- ============================================================
-- 023: Iron & steel — installation data comes from company Settings
--
-- The installation (name, CBAM registry id / UN/LOCODE, country) is already
-- maintained per company in Settings (table `installation`). The steel wizard
-- no longer asks for it: the separate IS_INSTALLATION step is removed and
-- IS_GENERAL gets one field, IS_INSTALLATION_REF, holding the id of the
-- selected `installation` row (needed only on the ACTUAL_VALUES path).
--
-- Routing after this migration:
--   IS_GENERAL -(DEFAULT_VALUES)-> COMPLETE
--   IS_GENERAL -(ACTUAL_VALUES)-> IS_PROCESSES -> ... -> COMPLETE
-- ============================================================

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_INSTALLATION_REF',
        'Postrojenje u kojem je roba proizvedena',
        'Odaberite postrojenje iz postavki firme (Settings → Installations). Država postrojenja koristi se za zadani emisioni faktor mreže (Prilog II Uredbe 2025/2621) i provjeru porijekla robe.',
        'IS_GENERAL', 'VALUE', 3, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

-- ACTUAL_VALUES now goes straight to IS_PROCESSES
UPDATE step_route_rule
SET to_step_code = 'IS_PROCESSES'
WHERE from_step_code = 'IS_GENERAL' AND to_step_code = 'IS_INSTALLATION';

UPDATE default_next_step
SET to_step_code = 'IS_PROCESSES'
WHERE from_step_code = 'IS_GENERAL' AND to_step_code = 'IS_INSTALLATION';

DELETE FROM default_next_step WHERE from_step_code = 'IS_INSTALLATION';

-- Calculations that were left on the removed step continue at IS_PROCESSES
UPDATE calculation SET current_step = 'IS_PROCESSES' WHERE current_step = 'IS_INSTALLATION';

-- Remove the old installation questions (their answers are deleted by ON DELETE CASCADE)
DELETE FROM question
WHERE code IN ('IS_INSTALLATION_NAME', 'IS_INSTALLATION_ID', 'IS_INSTALLATION_COUNTRY');
