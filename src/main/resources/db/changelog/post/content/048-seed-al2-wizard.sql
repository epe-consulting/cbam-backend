-- ============================================================
-- 048: Aluminium II (AL2_) wizard: questions, options, routing
-- (docs/aluminium2-implementation-spec.md §4). Labels/help in Bosnian (base text) exactly as spec
-- §4.4; English in post/content/049, Turkish in post/content/050 (working translations, OQ-AL2-23).
-- Flow: CBAM_PRODUCT_DETAILS -(CBAM_PRODUCT_CATEGORY = 'Aluminium II')-> AL2_GENERAL
--       AL2_GENERAL -(AL2_DATA_SOURCE = DEFAULT_VALUES)-> COMPLETE
--       AL2_GENERAL -(AL2_DATA_SOURCE = ACTUAL_VALUES)-> AL2_PROCESSES -> AL2_DIRECT_EMISSIONS
--         -> AL2_PFC -> AL2_ENERGY_FLOWS -> AL2_PRECURSORS -> AL2_REPORTING_PARAMS -> COMPLETE
-- The old aluminium flow is not touched: default_next_step CBAM_PRODUCT_DETAILS -> ALU_DECLARATION is
-- NOT changed, no ALU_* question is reused. The new cross-step rule matches only 'Aluminium II'
-- (QuestionService compares value_text_equals with equals, so 'Aluminium' never matches it).
-- No electricity step: aluminium goods are in CBAM-R Annex II (direct emissions only, Art. 7(1)).
-- Help texts quote regulatory values with their source: mark-up 10/20/30 % (2026/1740 Annex I
-- introduction, p. 4), 3,664 t CO2/t C (2025/2547 Annex II B.3.1.1 Eq. 9, p. 35), GWP CF4 6 630 /
-- C2F6 11 100 (2025/2547 Annex II G Table 6, p. 64), Equation 20 (B.7, p. 45).
-- ============================================================

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_IMPORT_YEAR', 'Godina uvoza robe u EU', 'Koristi se za odabir zadane vrijednosti s mark-upom (2026: 10 %, 2027: 20 %, od 2028: 30 %, Prilog I Uredbe (EU) 2026/1740). Za robu uvezenu 2026. izvještajni period je 2026. (čl. 7 Uredbe (EU) 2025/2547).', 'AL2_GENERAL', 'VALUE', 1, FALSE, TRUE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_DATA_SOURCE', 'Na osnovu kojih podataka računate ugrađene emisije?', 'Za aluminij se računaju samo direktne emisije (CO2 i PFC); indirektne emisije električne energije se ne uračunavaju (Prilog II Uredbe (EU) 2023/956). Stvarne vrijednosti zahtijevaju podatke o monitoringu i verifikaciju akreditovanog verifikatora.', 'AL2_GENERAL', 'SINGLE_CHOICE', 2, TRUE, TRUE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_INSTALLATION_REF', 'Postrojenje', 'Postrojenje iz Postavki u kojem je roba proizvedena.', 'AL2_GENERAL', 'VALUE', 3, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_PROCESS_ENTRY', 'Proizvodni procesi u postrojenju', 'Definišite svaki proizvodni proces (npr. elektroliza i livnica = neobrađeni aluminij; valjanje, ekstruzija = aluminijski proizvodi) i robu koja iz njega izlazi. Primarna i sekundarna proizvodnja neobrađenog aluminija u istom postrojenju čine jedan proces. Proizvodi koji se razlikuju samo po veličini ili obliku idu u isti proces. Isti CN kod može izlaziti samo iz jednog procesa. Otpad (scrap) nije izlaz procesa.', 'AL2_PROCESSES', 'VALUE', 1, FALSE, TRUE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_FUEL_ENTRY', 'Goriva (sagorijevanje)', 'Sva goriva stacionarnih postrojenja unutar granica procesa: sušenje i predgrijavanje, zagrijavanje elektroliznih ćelija, peći za pretapanje i držanje, predtretman otpada, livenje, žarenje. Ne unosite mobilne mašine niti rezanje, zavarivanje i završnu obradu. Gorivo za toplotu koja se koristi u više procesa unosite kao toplotu.', 'AL2_DIRECT_EMISSIONS', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_ANODE_ENTRY', 'Potrošnja anoda / elektrodne paste', 'Neto potrošnja = ulaz anoda (vlastite + kupljene) minus vraćeni ostaci anoda (stubs). Emisioni faktor = udio ugljika × 3,664 t CO2/t C (jednačina 9 Uredbe (EU) 2025/2547). Za anode ne postoji standardni faktor – unesite analizirani udio ugljika. Anode i glinica nemaju ugrađene emisije; emisije proizvodnje anoda se ne unose.', 'AL2_DIRECT_EMISSIONS', 'VALUE', 2, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_FLUE_GAS_ENTRY', 'Prečišćavanje dimnih gasova i ostali procesni materijali', NULL, 'AL2_DIRECT_EMISSIONS', 'VALUE', 3, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_PFC_ENTRY', 'Emisije perfluorougljika (PFC) od anodnog efekta', 'Metode A i B su jednakovrijedne; izaberite onu za koju imate podatke. Minimalni zahtjev: tehnološki faktori iz Tabele 2/3 Priloga II B.7 Uredbe (EU) 2025/2547; preporučeno: faktori specifični za postrojenje (mjerenja najmanje svake 3 godine, nesigurnost ± 15 %). Ukupne PFC emisije = emisije kroz kanal / efikasnost sakupljanja (jednačina 20). GWP: CF4 6 630, C2F6 11 100 t CO2e/t.', 'AL2_PFC', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_HEAT_ENTRY', 'Mjerljiva toplota (uvoz u proces / izvoz iz procesa)', 'Neto mjerljiva toplota (para, vrela voda) u TJ. Toplota rekuperirana iz procesa pogonjenih električnom energijom ima nula emisija.', 'AL2_ENERGY_FLOWS', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_EL_PRODUCED_ENTRY', 'Električna energija proizvedena unutar granica procesa', 'Samo ako se struja proizvodi od goriva uključenih u ovaj proces (Emel,prod u jednačini 55). Potrošnja struje se za aluminij ne unosi.', 'AL2_ENERGY_FLOWS', 'VALUE', 2, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_PRECURSOR_ENTRY', 'Prekursori (neobrađeni aluminij, aluminijski proizvodi)', 'Masa uključuje i gubitke (masa koja ulazi u proces). Prekursori iz EU, Islanda, Lihtenštajna, Norveške i Švicarske imaju nula emisija. Otpad (scrap), glinica i anode nisu prekursori. Stvarne vrijednosti dobavljača samo uz verifikacijski izvještaj; inače zadana vrijednost.', 'AL2_PRECURSORS', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('AL2_REPORTING_PARAM_ENTRY', 'Parametri za izvještaj (Prilog IV t. 2 Uredbe (EU) 2025/2547)', NULL, 'AL2_REPORTING_PARAMS', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'DEFAULT_VALUES', 'Zadane (default) vrijednosti EU – Uredba (EU) 2026/1740', 1 FROM question q WHERE q.code = 'AL2_DATA_SOURCE'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'ACTUAL_VALUES', 'Stvarni podaci postrojenja (monitoring)', 2 FROM question q WHERE q.code = 'AL2_DATA_SOURCE'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

-- Cross-step rule: CBAM_PRODUCT_DETAILS has no routing question; for Aluminium II go to AL2_GENERAL.
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'CBAM_PRODUCT_DETAILS', q.id, NULL, 'Aluminium II', 'AL2_GENERAL', 0
FROM question q
WHERE q.code = 'CBAM_PRODUCT_CATEGORY'
  AND NOT EXISTS (SELECT 1 FROM step_route_rule r
                  WHERE r.from_step_code = 'CBAM_PRODUCT_DETAILS' AND r.question_id = q.id
                    AND r.value_text_equals = 'Aluminium II');

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'AL2_GENERAL', q.id, o.id, NULL, 'COMPLETE', 0
FROM question q JOIN question_option o ON o.question_id = q.id AND o.code = 'DEFAULT_VALUES'
WHERE q.code = 'AL2_DATA_SOURCE'
  AND NOT EXISTS (SELECT 1 FROM step_route_rule r WHERE r.from_step_code = 'AL2_GENERAL' AND r.selected_option_id = o.id);

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'AL2_GENERAL', q.id, o.id, NULL, 'AL2_PROCESSES', 1
FROM question q JOIN question_option o ON o.question_id = q.id AND o.code = 'ACTUAL_VALUES'
WHERE q.code = 'AL2_DATA_SOURCE'
  AND NOT EXISTS (SELECT 1 FROM step_route_rule r WHERE r.from_step_code = 'AL2_GENERAL' AND r.selected_option_id = o.id);

INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('AL2_GENERAL', 'AL2_PROCESSES'),
    ('AL2_PROCESSES', 'AL2_DIRECT_EMISSIONS'),
    ('AL2_DIRECT_EMISSIONS', 'AL2_PFC'),
    ('AL2_PFC', 'AL2_ENERGY_FLOWS'),
    ('AL2_ENERGY_FLOWS', 'AL2_PRECURSORS'),
    ('AL2_PRECURSORS', 'AL2_REPORTING_PARAMS'),
    ('AL2_REPORTING_PARAMS', 'COMPLETE')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;
