-- ============================================================
-- 042: English translations (lang = 'en') of every cement (CE_) question and option of
-- post/content/041. Texts: docs/cement-implementation-spec.md §4.4 (English in brackets).
-- Missing translation -> the API falls back to the Bosnian base text.
-- Guard at the end: fails the migration if a CE_ question/option has no 'en' row.
-- ============================================================

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Year of import of the goods into the EU', 'Used to select the default value with mark-up (2026: 10 %, 2027: 20 %, from 2028: 30 %, Annex I to Implementing Regulation (EU) 2026/1740). For goods imported in 2026 the reporting period is 2026 (Art. 7 of Implementing Regulation (EU) 2025/2547).'
FROM question q WHERE q.code = 'CE_IMPORT_YEAR'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'On which data do you calculate the embedded emissions?', 'Default values: Implementing Regulation (EU) 2025/2621 as corrected by Implementing Regulation (EU) 2026/1740. Actual values require installation monitoring data and verification by an accredited verifier.'
FROM question q WHERE q.code = 'CE_DATA_SOURCE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Installation', 'Installation from Settings where the goods were produced.'
FROM question q WHERE q.code = 'CE_INSTALLATION_REF'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Production processes in the installation', 'Define each production process (e.g. clinker kiln, cement mill, clay calcination) and the goods leaving it. The same CN/TARIC code may leave only one process. If clinker (and calcined clay) produced in the installation is neither sold nor used in other processes, you may define one joint process (''bubble'').'
FROM question q WHERE q.code = 'CE_PROCESS_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Fuels (combustion – kiln and non-kiln)', 'Enter all kiln fuels (conventional, alternative fossil, biomass/waste) and non-kiln fuels (drying, calciners). For waste fuels enter the biomass fraction. Fuel for heat used in more than one process is entered as heat (Energy flows step).'
FROM question q WHERE q.code = 'CE_FUEL_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Process materials – Method A (input based)', NULL
FROM question q WHERE q.code = 'CE_PROCESS_MATERIAL_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Clinker process emissions – Method B (clinker output based)', 'Clinker quantity by direct weighing or by the cement-deliveries balance (Equation 27). Minimum requirement: emission factor 0,525 t CO2/t clinker (Annex II B.9.2.2 of Implementing Regulation (EU) 2025/2547).'
FROM question q WHERE q.code = 'CE_CLINKER_OUTPUT_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Discarded cement kiln dust (CKD) / bypass dust', 'Only dust leaving the kiln system. Do not enter the raw material corresponding to this dust as a Method A input.'
FROM question q WHERE q.code = 'CE_CKD_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Measurable heat (import into the process / export from the process)', 'Net measurable heat (steam, hot water) in TJ, e.g. kiln heat exported to district heating. Heat from exothermic chemical processes and heat recovered from electrical processes has zero emissions.'
FROM question q WHERE q.code = 'CE_HEAT_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Electricity produced within the process boundaries', 'Only if electricity is produced from fuels included in this process (Emel,prod in Equation 55). EF according to Equation 38.'
FROM question q WHERE q.code = 'CE_EL_PRODUCED_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Electricity consumption per process', 'Indirect emissions are counted for all cement goods. Default grid factor: Annex II to Implementing Regulation (EU) 2025/2621. Actual factor only with a direct technical link or a power purchase agreement (PPA) and evidence. For a joint process enter the total consumption.'
FROM question q WHERE q.code = 'CE_ELECTRICITY_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Precursors (clinker, calcined clay)', 'Mass includes losses. Precursors from the EU, Iceland, Liechtenstein, Norway and Switzerland have zero emissions. Gypsum, slag, fly ash and other additives are not precursors.'
FROM question q WHERE q.code = 'CE_PRECURSOR_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'EU default values – Implementing Regulation (EU) 2026/1740'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'CE_DATA_SOURCE' AND o.code = 'DEFAULT_VALUES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Actual installation data (monitoring)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'CE_DATA_SOURCE' AND o.code = 'ACTUAL_VALUES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

DO $$
DECLARE
    missing TEXT;
BEGIN
    SELECT string_agg(code, ', ' ORDER BY code) INTO missing
    FROM (
        SELECT q.code
        FROM question q
        LEFT JOIN question_translation t ON t.question_id = q.id AND t.lang = 'en'
        WHERE q.code ~ '^CE_' AND t.question_id IS NULL
        UNION ALL
        SELECT q.code || '/' || o.code
        FROM question_option o
        JOIN question q ON q.id = o.question_id
        LEFT JOIN question_option_translation t ON t.option_id = o.id AND t.lang = 'en'
        WHERE q.code ~ '^CE_' AND t.option_id IS NULL
    ) m;
    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'Missing English translation for: %', missing;
    END IF;
END $$;
