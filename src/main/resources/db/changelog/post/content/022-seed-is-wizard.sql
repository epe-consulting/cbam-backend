-- ============================================================
-- 022: Iron & steel (IS_) wizard: questions, options, routing.
-- GENERATED from docs/steel-implementation-spec.md §5.2/§5.4 (labels in Bosnian).
-- Flow: CBAM_PRODUCT_DETAILS -(CBAM_PRODUCT_CATEGORY = 'Iron and Steel')-> IS_GENERAL
--       IS_GENERAL -(IS_DATA_SOURCE)-> COMPLETE | IS_INSTALLATION -> ... -> COMPLETE
-- Aluminium: default_next_step CBAM_PRODUCT_DETAILS -> ALU_DECLARATION is NOT changed;
-- the new cross-step rule only matches the steel category value.
-- ============================================================

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_IMPORT_YEAR', 'Godina uvoza robe u EU', 'Koristi se za odabir zadane vrijednosti s odgovarajućim mark-upom (2026: 10 %, 2027: 20 %, od 2028: 30 %). Za robu uvezenu 2026. izvještajni period je 2026. (čl. 7 Uredbe (EU) 2025/2547).', 'IS_GENERAL', 'VALUE', 1, FALSE, TRUE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_DATA_SOURCE', 'Na osnovu kojih podataka računate ugrađene emisije?', 'Zadane vrijednosti propisuje Uredba (EU) 2025/2621. Stvarne vrijednosti zahtijevaju podatke o monitoringu postrojenja i verifikaciju akreditovanog verifikatora.', 'IS_GENERAL', 'SINGLE_CHOICE', 2, TRUE, TRUE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_INSTALLATION_NAME', 'Naziv postrojenja', 'Naziv postrojenja u kojem je roba proizvedena.', 'IS_INSTALLATION', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_INSTALLATION_ID', 'Identifikator postrojenja (CBAM registar / UN/LOCODE)', 'Opcionalno (Prilog IV t. 1 Uredbe 2025/2547).', 'IS_INSTALLATION', 'VALUE', 2, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_INSTALLATION_COUNTRY', 'Država u kojoj se postrojenje nalazi', 'Koristi se za zadani emisioni faktor mreže (Prilog II Uredbe 2025/2621) i provjeru porijekla robe.', 'IS_INSTALLATION', 'VALUE', 3, FALSE, TRUE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_PROCESS_ENTRY', 'Proizvodni procesi u postrojenju', 'Definišite svaki proizvodni proces (npr. sinter postrojenje, visoka peć, čeličana, valjaonica) i robu koja iz njega izlazi. Isti CN kod može izlaziti samo iz jednog procesa. Ako se prekursori proizvedeni u postrojenju ne prodaju, možete definisati jedan zajednički proces (''bubble'').', 'IS_PROCESSES', 'VALUE', 1, FALSE, TRUE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_FUEL_ENTRY', 'Goriva (standardna metoda – sagorijevanje)', 'Unesite gorivo potrošeno u procesu. Gorivo za proizvodnju toplote koja se koristi u više procesa ne unosite ovdje nego kao toplotu (korak Energetski tokovi). Otpadne plinove uvezene iz drugog procesa unesite u koraku Energetski tokovi.', 'IS_DIRECT_EMISSIONS', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_PROCESS_MATERIAL_ENTRY', 'Procesni materijali (karbonati, čišćenje dimnih plinova)', 'Metoda A: ulazni karbonat (npr. krečnjak CaCO3). Metoda B: izlazni oksid (npr. CaO u kreču/šljaci). Udio = maseni udio čistog karbonata/oksida u materijalu.', 'IS_DIRECT_EMISSIONS', 'VALUE', 2, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_MASS_BALANCE_ENTRY', 'Maseni bilans ugljika (ulazi i izlazi)', 'Unesite sve ulaze koji sadrže ugljik (goriva, redukciona sredstva, otpad, legure, elektrode, aditivi, kupljeni prekursori) i izlaze (proizvod, šljaka, prašina). Izlazi se oduzimaju. Ne unosite otpadni plin kao izlaz – njegov izvoz se unosi u koraku Energetski tokovi. CO u neprečišćenom otpadnom plinu računa se kao CO2.', 'IS_DIRECT_EMISSIONS', 'VALUE', 3, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_HEAT_ENTRY', 'Mjerljiva toplota (uvoz u proces / izvoz iz procesa)', 'Neto mjerljiva toplota (para, vrela voda) u TJ. Toplota iz egzotermnih hemijskih procesa i toplota rekuperirana iz električnih procesa ima nula emisija.', 'IS_ENERGY_FLOWS', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_WASTE_GAS_ENTRY', 'Otpadni plinovi (BFG, konvertorski, koksni plin) – uvoz/izvoz', 'Uvoz: plin proizveden u drugom procesu i sagorjen u ovom. Izvoz: plin proizveden u ovom procesu i sagorjen u drugom (npr. elektrana). Plinovi proizvedeni i potrošeni u istom procesu ne unose se ovdje.', 'IS_ENERGY_FLOWS', 'VALUE', 2, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_EL_PRODUCED_ENTRY', 'Električna energija proizvedena unutar granica procesa', 'Samo ako se struja proizvodi od goriva uključenih u ovaj proces (Emel,prod u jednačini 55). EF prema jednačini 38; za otpadni plin koristi se najviše EF prirodnog plina.', 'IS_ENERGY_FLOWS', 'VALUE', 3, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_ELECTRICITY_ENTRY', 'Potrošnja električne energije – samo za aglomeriranu rudu (sinter/pelete)', 'Indirektne emisije uračunavaju se samo za CN 2601 12 00. Za zajednički proces unesite samo potrošnju sinter/pelet postrojenja. Ako se struja dobija iz više izvora, unesite udjele izvora (ponderisani prosjek, čl. 9 Uredbe 2025/2547).', 'IS_ELECTRICITY', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_PRECURSOR_ENTRY', 'Prekursori (ulazni materijali koji su CBAM roba)', 'Masa uključuje i dio koji se odsiječe, izgori ili postane otpad (mi uključuje otpad). Prekursori iz EU, Islanda, Lihtenštajna, Norveške i Švicarske imaju nula emisija. Stvarne vrijednosti dobavljača smiju se koristiti samo uz verifikacioni izvještaj; inače se koristi zadana vrijednost.', 'IS_PRECURSORS', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order, is_routing, required)
VALUES ('IS_REPORTING_PARAM_ENTRY', 'Dodatni parametri za izvještaj (sektor željezo i čelik)', 'Parametri se prenose uvozniku za CBAM deklaraciju (Prilog IV t. 2 Uredbe 2025/2547).', 'IS_REPORTING_PARAMS', 'VALUE', 1, FALSE, FALSE)
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label, help_text = EXCLUDED.help_text, step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type, sort_order = EXCLUDED.sort_order,
    is_routing = EXCLUDED.is_routing, required = EXCLUDED.required;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'DEFAULT_VALUES', 'Zadane (default) vrijednosti EU – Uredba (EU) 2025/2621', 1 FROM question q WHERE q.code = 'IS_DATA_SOURCE'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'ACTUAL_VALUES', 'Stvarni podaci postrojenja (monitoring)', 2 FROM question q WHERE q.code = 'IS_DATA_SOURCE'
ON CONFLICT (question_id, code) DO UPDATE SET label = EXCLUDED.label, sort_order = EXCLUDED.sort_order;

-- Cross-step rule: CBAM_PRODUCT_DETAILS has no routing question; for steel go to IS_GENERAL.
INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'CBAM_PRODUCT_DETAILS', q.id, NULL, 'Iron and Steel', 'IS_GENERAL', 0
FROM question q
WHERE q.code = 'CBAM_PRODUCT_CATEGORY'
  AND NOT EXISTS (SELECT 1 FROM step_route_rule r
                  WHERE r.from_step_code = 'CBAM_PRODUCT_DETAILS' AND r.question_id = q.id
                    AND r.value_text_equals = 'Iron and Steel');

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'IS_GENERAL', q.id, o.id, NULL, 'COMPLETE', 0
FROM question q JOIN question_option o ON o.question_id = q.id AND o.code = 'DEFAULT_VALUES'
WHERE q.code = 'IS_DATA_SOURCE'
  AND NOT EXISTS (SELECT 1 FROM step_route_rule r WHERE r.from_step_code = 'IS_GENERAL' AND r.selected_option_id = o.id);

INSERT INTO step_route_rule (from_step_code, question_id, selected_option_id, value_text_equals, to_step_code, priority)
SELECT 'IS_GENERAL', q.id, o.id, NULL, 'IS_INSTALLATION', 1
FROM question q JOIN question_option o ON o.question_id = q.id AND o.code = 'ACTUAL_VALUES'
WHERE q.code = 'IS_DATA_SOURCE'
  AND NOT EXISTS (SELECT 1 FROM step_route_rule r WHERE r.from_step_code = 'IS_GENERAL' AND r.selected_option_id = o.id);

INSERT INTO default_next_step (from_step_code, to_step_code) VALUES
    ('IS_GENERAL', 'IS_INSTALLATION'),
    ('IS_INSTALLATION', 'IS_PROCESSES'),
    ('IS_PROCESSES', 'IS_DIRECT_EMISSIONS'),
    ('IS_DIRECT_EMISSIONS', 'IS_ENERGY_FLOWS'),
    ('IS_ENERGY_FLOWS', 'IS_ELECTRICITY'),
    ('IS_ELECTRICITY', 'IS_PRECURSORS'),
    ('IS_PRECURSORS', 'IS_REPORTING_PARAMS'),
    ('IS_REPORTING_PARAMS', 'COMPLETE')
ON CONFLICT (from_step_code) DO UPDATE SET to_step_code = EXCLUDED.to_step_code;
