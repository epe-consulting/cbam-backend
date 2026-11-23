-- ============================================================
-- 049: English translations (lang = 'en') of every Aluminium II (AL2_) question and option of
-- post/content/048. Texts: docs/aluminium2-implementation-spec.md §4.4 (EN column).
-- Missing translation -> the API falls back to the Bosnian base text.
-- Guard at the end: fails the migration if an AL2_ question/option has no 'en' row.
-- ============================================================

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Year of import of the goods into the EU', 'Used to select the default value with mark-up (2026: 10 %, 2027: 20 %, from 2028: 30 %, Annex I to Implementing Regulation (EU) 2026/1740). For goods imported in 2026 the reporting period is 2026 (Art. 7 of Implementing Regulation (EU) 2025/2547).'
FROM question q WHERE q.code = 'AL2_IMPORT_YEAR'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'On which data do you calculate the embedded emissions?', 'For aluminium only direct emissions (CO2 and PFCs) are counted; indirect emissions of electricity are not included (Annex II to Regulation (EU) 2023/956). Actual values require monitoring data and verification by an accredited verifier.'
FROM question q WHERE q.code = 'AL2_DATA_SOURCE'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Installation', 'Installation from Settings where the goods were produced.'
FROM question q WHERE q.code = 'AL2_INSTALLATION_REF'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Production processes in the installation', 'Define each production process (e.g. electrolysis and cast house = unwrought aluminium; rolling, extrusion = aluminium products) and the goods leaving it. Primary and secondary production of unwrought aluminium in the same installation form one process. Products differing only in size or shape belong to the same process. The same CN code may leave only one process. Scrap is not a process output.'
FROM question q WHERE q.code = 'AL2_PROCESS_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Fuels (combustion)', 'All fuels of stationary units inside the process boundary: drying and pre-heating, heating of electrolysis cells, melting and holding furnaces, scrap pre-treatment, casting, annealing. Do not enter mobile machinery or cutting, welding and finishing. Fuel for heat used in more than one process is entered as heat.'
FROM question q WHERE q.code = 'AL2_FUEL_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Consumption of anodes / electrode paste', 'Net consumption = anode input (own + purchased) minus anode stumps returned. Emission factor = carbon content × 3,664 t CO2/t C (Equation 9 of Implementing Regulation (EU) 2025/2547). There is no standard factor for anodes – enter the analysed carbon content. Anodes and alumina have no embedded emissions; emissions of anode production are not entered.'
FROM question q WHERE q.code = 'AL2_ANODE_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Flue gas treatment and other process materials', NULL
FROM question q WHERE q.code = 'AL2_FLUE_GAS_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Perfluorocarbon (PFC) emissions from anode effects', 'Methods A and B are equivalent; choose the one you have data for. Minimum requirement: technology-specific factors of Table 2/3 of Annex II B.7 to Implementing Regulation (EU) 2025/2547; recommended: installation-specific factors (measured at least every 3 years, uncertainty ± 15 %). Total PFC emissions = duct emissions / collection efficiency (Equation 20). GWP: CF4 6 630, C2F6 11 100 t CO2e/t.'
FROM question q WHERE q.code = 'AL2_PFC_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Measurable heat (imported to / exported from the process)', 'Net measurable heat (steam, hot water) in TJ. Heat recovered from electricity-driven processes has zero emissions.'
FROM question q WHERE q.code = 'AL2_HEAT_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Electricity produced within the process boundary', 'Only if electricity is produced from fuels included in this process (Emel,prod in Equation 55). Electricity consumption is not entered for aluminium.'
FROM question q WHERE q.code = 'AL2_EL_PRODUCED_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Precursors (unwrought aluminium, aluminium products)', 'Mass includes losses (mass entering the process). Precursors from the EU, Iceland, Liechtenstein, Norway and Switzerland have zero emissions. Scrap, alumina and anodes are not precursors. Supplier actual values only with a verification report; otherwise the default value.'
FROM question q WHERE q.code = 'AL2_PRECURSOR_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'en', 'Reporting parameters (Annex IV point 2 of Implementing Regulation (EU) 2025/2547)', NULL
FROM question q WHERE q.code = 'AL2_REPORTING_PARAM_ENTRY'
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'EU default values – Implementing Regulation (EU) 2026/1740'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'AL2_DATA_SOURCE' AND o.code = 'DEFAULT_VALUES'
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'en', 'Actual installation data (monitoring)'
FROM question_option o JOIN question q ON q.id = o.question_id
WHERE q.code = 'AL2_DATA_SOURCE' AND o.code = 'ACTUAL_VALUES'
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
        WHERE q.code ~ '^AL2_' AND t.question_id IS NULL
        UNION ALL
        SELECT q.code || '/' || o.code
        FROM question_option o
        JOIN question q ON q.id = o.question_id
        LEFT JOIN question_option_translation t ON t.option_id = o.id AND t.lang = 'en'
        WHERE q.code ~ '^AL2_' AND t.option_id IS NULL
    ) m;
    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'Missing English translation for: %', missing;
    END IF;
END $$;
