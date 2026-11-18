-- ============================================================
-- 041: Cement (CE_) wizard: questions, options, routing (docs/cement-implementation-spec.md §4).
-- Labels/help in Bosnian (base text) exactly as spec §4.4; English in post/content/042.
-- Flow: CBAM_PRODUCT_DETAILS -(CBAM_PRODUCT_CATEGORY = 'Cement')-> CE_GENERAL
--       CE_GENERAL -(CE_DATA_SOURCE = DEFAULT_VALUES)-> COMPLETE
--       CE_GENERAL -(CE_DATA_SOURCE = ACTUAL_VALUES)-> CE_PROCESSES -> CE_DIRECT_EMISSIONS
--         -> CE_ENERGY_FLOWS -> CE_ELECTRICITY -> CE_PRECURSORS -> COMPLETE
-- Aluminium: default_next_step CBAM_PRODUCT_DETAILS -> ALU_DECLARATION is NOT changed; the steel
-- rule ('Iron and Steel' -> IS_GENERAL) is not touched. The new cross-step rule only matches 'Cement'.
-- Help texts quote regulatory values with their source: mark-up 10/20/30 % (2026/1740 Annex I
-- introduction, p. 4), 0,525 t CO2/t clinker (2025/2547 Annex II B.9.2.2, p. 50).
-- ============================================================

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_IMPORT_YEAR', 'Godina uvoza robe u EU', 'Koristi se za odabir zadane vrijednosti s mark-upom (2026: 10 %, 2027: 20 %, od 2028: 30 %, Prilog I Uredbe (EU) 2026/1740). Za robu uvezenu 2026. izvještajni period je 2026. (čl. 7 Uredbe (EU) 2025/2547).', 'CE_GENERAL', 'VALUE', 1, FALSE, TRUE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_DATA_SOURCE', 'Na osnovu kojih podataka računate ugrađene emisije?', 'Zadane vrijednosti: Uredba (EU) 2025/2621 kako je ispravljena Uredbom (EU) 2026/1740. Stvarne vrijednosti zahtijevaju podatke o monitoringu postrojenja i verifikaciju akreditovanog verifikatora.', 'CE_GENERAL', 'SINGLE_CHOICE', 2, TRUE, TRUE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_INSTALLATION_REF', 'Postrojenje', 'Postrojenje iz Postavki u kojem je roba proizvedena.', 'CE_GENERAL', 'VALUE', 3, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_PROCESS_ENTRY', 'Proizvodni procesi u postrojenju', 'Definišite svaki proizvodni proces (npr. peć za klinker, cementni mlin, kalcinacija gline) i robu koja iz njega izlazi. Isti CN/TARIC kod može izlaziti samo iz jednog procesa. Ako se klinker (i kalcinirana glina) proizvedeni u postrojenju ne prodaju niti koriste u drugim procesima, možete definisati jedan zajednički proces (''bubble'').', 'CE_PROCESSES', 'VALUE', 1, FALSE, TRUE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_FUEL_ENTRY', 'Goriva (sagorijevanje – peć i ostala goriva)', 'Unesite sva goriva peći (konvencionalna, alternativna fosilna, biomasa/otpad) i goriva izvan peći (sušenje, kalcinatori). Za otpadna goriva unesite udio biomase. Gorivo za toplotu koja se koristi u više procesa unosite kao toplotu (korak Energetski tokovi).', 'CE_DIRECT_EMISSIONS', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_PROCESS_MATERIAL_ENTRY', 'Procesni materijali – metoda A (ulaz)', NULL, 'CE_DIRECT_EMISSIONS', 'VALUE', 2, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_CLINKER_OUTPUT_ENTRY', 'Procesne emisije klinkera – metoda B (izlaz klinkera)', 'Količina klinkera direktnim vaganjem ili bilansom isporuka cementa (jednačina 27). Minimalni zahtjev: emisioni faktor 0,525 t CO2/t klinkera (Prilog II B.9.2.2 Uredbe 2025/2547).', 'CE_DIRECT_EMISSIONS', 'VALUE', 3, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_CKD_ENTRY', 'Odbačena prašina iz peći (CKD) / bypass prašina', 'Samo prašina koja napušta sistem peći. Sirovinu koja odgovara toj prašini ne unosite kao ulaz metode A.', 'CE_DIRECT_EMISSIONS', 'VALUE', 4, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_HEAT_ENTRY', 'Mjerljiva toplota (uvoz u proces / izvoz iz procesa)', 'Neto mjerljiva toplota (para, vrela voda) u TJ, npr. toplota iz peći za daljinsko grijanje. Toplota iz egzotermnih hemijskih procesa i toplota rekuperirana iz električnih procesa ima nula emisija.', 'CE_ENERGY_FLOWS', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_EL_PRODUCED_ENTRY', 'Električna energija proizvedena unutar granica procesa', 'Samo ako se struja proizvodi od goriva uključenih u ovaj proces (Emel,prod u jednačini 55). EF prema jednačini 38.', 'CE_ENERGY_FLOWS', 'VALUE', 2, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_ELECTRICITY_ENTRY', 'Potrošnja električne energije po procesu', 'Indirektne emisije uračunavaju se za sve cementne proizvode. Zadani faktor mreže: Prilog II Uredbe (EU) 2025/2621. Stvarni faktor samo uz direktnu tehničku vezu ili ugovor o kupovini električne energije (PPA) i dokaze. Za zajednički proces unesite ukupnu potrošnju.', 'CE_ELECTRICITY', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('CE_PRECURSOR_ENTRY', 'Prekursori (klinker, kalcinirana glina)', 'Masa uključuje i gubitke. Prekursori iz EU, Islanda, Lihtenštajna, Norveške i Švicarske imaju nula emisija. Gips, zgura, leteći pepeo i ostali dodaci nisu prekursori.', 'CE_PRECURSORS', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'DEFAULT_VALUES', 'Zadane (default) vrijednosti EU – Uredba (EU) 2026/1740', 1 FROM question q WHERE q.code = 'CE_DATA_SOURCE'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'ACTUAL_VALUES', 'Stvarni podaci postrojenja (monitoring)', 2 FROM question q WHERE q.code = 'CE_DATA_SOURCE'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

-- Cross-step rule: CBAM_PRODUCT_DETAILS has no routing question; for cement go to CE_GENERAL.
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'CBAM_PRODUCT_DETAILS', q.id, NULL, 'Cement', 'CE_GENERAL', 0
FROM question q
WHERE q.code = 'CBAM_PRODUCT_CATEGORY'
  AND NOT EXISTS (SELECT 1 FROM step_route_rule r
                  WHERE r.from_step_code = 'CBAM_PRODUCT_DETAILS' AND r.question_id = q.id
                    AND r.value_text_equals = 'Cement');

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'CE_GENERAL', q.id, o.id, NULL, 'COMPLETE', 0
FROM question q JOIN question_option o ON o.question_id = q.id AND o.code = 'DEFAULT_VALUES'
WHERE q.code = 'CE_DATA_SOURCE'
  AND NOT EXISTS (SELECT 1 FROM step_route_rule r WHERE r.from_step_code = 'CE_GENERAL' AND r.selected_option_id = o.id);

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'CE_GENERAL', q.id, o.id, NULL, 'CE_PROCESSES', 1
FROM question q JOIN question_option o ON o.question_id = q.id AND o.code = 'ACTUAL_VALUES'
WHERE q.code = 'CE_DATA_SOURCE'
  AND NOT EXISTS (SELECT 1 FROM step_route_rule r WHERE r.from_step_code = 'CE_GENERAL' AND r.selected_option_id = o.id);

INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('CE_GENERAL', 'CE_PROCESSES'),
    ('CE_PROCESSES', 'CE_DIRECT_EMISSIONS'),
    ('CE_DIRECT_EMISSIONS', 'CE_ENERGY_FLOWS'),
    ('CE_ENERGY_FLOWS', 'CE_ELECTRICITY'),
    ('CE_ELECTRICITY', 'CE_PRECURSORS'),
    ('CE_PRECURSORS', 'COMPLETE')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;
