-- Standard Bosnian base texts for the questionnaire (aluminium, iron and steel, shared steps).
--
-- question.label / question.help_text / question_option.label stay the canonical Bosnian text and the
-- fallback for every other language (translations: pre/038, post/content/030).
-- Only rows whose text actually changes are updated. Codes, option codes, sort order, routing and
-- stored answer values are NOT touched.
--
-- Rules applied (user decisions 2026-11-17):
--   * formal address ("Vi"): Unesite / Odaberite / imate
--   * Yes/No options always "Da" / "Ne" (option codes YES / NO unchanged)
--   * one lexical variant: vlastita, plin, postotak, verifikovan, toplota
--   * units: t, kg, kWh, mV, %, CO₂e (kg CO₂e/kg)
--   * typos fixed: topljenje, Lož ulje, vjetroelektrana, anodama, emisioni faktor; "Pitanje:" prefix removed
--   * English words replaced only by Bosnian terms already used in this project's texts
--     (neobrađeni aluminij, aluminijski proizvodi, ugrađene emisije, prekursor, postrojenje,
--     izvještajni period, krečnjak, čišćenje dimnih plinova, strujna efikasnost, otpad).
--     Where no Bosnian term is established the English term is kept (soda ash, anode effect, AEO,
--     PFC, PPA, mark-up, pre-consumer scrap, skimmings, de-coating/de-oiling, billets/slabs,
--     'bubble', monitoring) - listed in OPEN_QUESTIONS.md.
--   * button names in help texts replaced by a neutral description (the buttons are translated in the
--     frontend, so a fixed button text would go stale).
--   * spelling "Søderberg" as in IR 2025/2547 Annex II B.7, Table 1 (p. 46).
-- Regulatory references inside the texts are kept as they were (not re-verified here); see OPEN_QUESTIONS.md.

UPDATE question SET label = 'Kategorija proizvoda', help_text = 'Odaberite kategoriju proizvoda.'
WHERE code = 'CBAM_PRODUCT_CATEGORY';

UPDATE question SET label = 'Unesite naziv proizvoda, CN kod, količinu i državu porijekla', help_text = 'Možete dodati više proizvoda pomoću dugmeta za dodavanje.'
WHERE code = 'CBAM_PRODUCT_ENTRY';

UPDATE question SET label = 'Izvještajni period – od', help_text = 'Odaberite početni datum izvještajnog perioda.'
WHERE code = 'CBAM_REPORTING_PERIOD_FROM';

UPDATE question SET label = 'Izvještajni period – do', help_text = 'Odaberite završni datum izvještajnog perioda.'
WHERE code = 'CBAM_REPORTING_PERIOD_TO';

UPDATE question SET label = '1) Kolika je vrijednost AEO (Anode Effect Overvoltage) po ćeliji?', help_text = 'AEO se izražava u mV i predstavlja vremenski integrisani višak napona iznad ciljnog napona. Jedinica: mV'
WHERE code = 'ALU_AEO_VALUE';

UPDATE question SET label = '2) Koliko je prosječno trajanje jednog anode effecta?', help_text = 'Jedinica: minute anode effecta po pojavi'
WHERE code = 'ALU_AE_AVG_DURATION';

UPDATE question SET label = '1) Kolika je frekvencija anode effecta?', help_text = 'Jedinica: broj anode effecta po ćeliji po danu'
WHERE code = 'ALU_AE_FREQUENCY';

UPDATE question SET label = 'Kolika je količina potrošenih anoda?', help_text = 'Unesite količinu u tonama (t).'
WHERE code = 'ALU_ANODES_QTY';

UPDATE question SET label = 'Postotak ugljika (%)', help_text = 'Unesite postotak ugljika u anodama.'
WHERE code = 'ALU_ANODE_CARBON_PERCENT';

UPDATE question SET label = 'Koja se vrsta anoda koristi u vašem procesu elektrolize aluminija?', help_text = 'Odaberite jednu opciju.'
WHERE code = 'ALU_ANODE_TYPE';

UPDATE question SET label = '4) Koju tehnologiju elektrolitičkih ćelija koristite?', help_text = 'Odaberite jednu opciju.'
WHERE code = 'ALU_CELL_TECHNOLOGY';

UPDATE question SET label = '2) Kolika je prosječna strujna efikasnost (CE) proizvodnje aluminija?', help_text = 'Jedinica: % — unesite vrijednost u postocima, npr. 95 za 95 %. Vrijednost 0.95 se računa kao 0,95 %, a ne kao 95 %.'
WHERE code = 'ALU_CE_CURRENT_EFFICIENCY';

UPDATE question SET label = 'Kakve podatke imate?', help_text = 'Odaberite jednu opciju.'
WHERE code = 'ALU_DATA_AVAILABILITY';

UPDATE question SET label = 'Koji CBAM proizvod uvoznik prijavljuje?', help_text = 'Odaberite jednu opciju.'
WHERE code = 'ALU_DECLARATION_PRODUCT';

UPDATE question SET label = 'Odakle dolazi električna energija?', help_text = 'Odaberite jednu opciju.'
WHERE code = 'ALU_ELECTRICITY_SOURCE';

UPDATE question SET label = 'Da li imate podatke o ugrađenim emisijama neobrađenog aluminija?', help_text = 'Odaberite jednu opciju.'
WHERE code = 'ALU_EXTERNAL_EMBEDDED_DATA';

UPDATE question SET label = 'Kolike su emisije?', help_text = 'Unesite vrijednost u kg CO₂e/kg.'
WHERE code = 'ALU_EXTERNAL_EMBEDDED_VALUE';

UPDATE question SET label = 'Unesite količinu neobrađenog aluminija', help_text = 'Unesite vrijednost u kg.'
WHERE code = 'ALU_EXTERNAL_PURCHASED_QTY';

UPDATE question SET label = 'Unesite vrstu, količinu, porijeklo i, ako je primjenjivo, ugrađene emisije neobrađenog aluminija', help_text = 'Za svaki unos: država porijekla, količina (kg), da li su poznate ugrađene emisije. Za više unosa koristite dugme za dodavanje novog unosa.'
WHERE code = 'ALU_EXTERNAL_UNWROUGHT_ENTRY';

UPDATE question SET label = 'Količina krečnjaka (t)', help_text = 'Potrošena količina krečnjaka (CaCO3) u izvještajnom periodu, u tonama (t).'
WHERE code = 'ALU_FLUE_GAS_LIMESTONE_QTY';

UPDATE question SET label = 'Količina (t)', help_text = 'Unesite količinu u tonama (t).'
WHERE code = 'ALU_FLUE_GAS_QTY';

UPDATE question SET label = 'Količina soda ash (t)', help_text = 'Potrošena količina soda ash (Na2CO3) u izvještajnom periodu, u tonama (t).'
WHERE code = 'ALU_FLUE_GAS_SODA_ASH_QTY';

UPDATE question SET label = 'Da li vaš proces proizvodnje aluminija koristi soda ash ili krečnjak za čišćenje dimnih plinova?', help_text = 'Označite sve što se koristi u ovom proizvodnom procesu (moguće je odabrati i soda ash i krečnjak). Za svaki odabrani materijal unesite potrošenu količinu u tonama (t).'
WHERE code = 'ALU_FLUE_GAS_TREATMENT';

UPDATE question SET label = 'Da li imate podatak o postotku (%) ugljika u anodama?', help_text = NULL
WHERE code = 'ALU_HAS_CARBON_PERCENT';

UPDATE question SET label = 'Ako ukupni sadržaj elemenata osim aluminija prelazi 1 %, ukupni postotak takvih elemenata', help_text = 'Unesite vrijednost u % (ostavite prazno ili 0 ako je ≤ 1 %).'
WHERE code = 'ALU_OTHER_ELEMENTS_PCT';

UPDATE question SET label = 'Da li imate već izračunate ugrađene emisije neobrađenog aluminija?', help_text = 'Odaberite jednu opciju.'
WHERE code = 'ALU_OWN_EMBEDDED_EMISSIONS';

UPDATE question SET label = 'Unesite potrošnju iz vlastite elektrane (kWh)', help_text = 'Unesite potrošnju električne energije iz vlastite elektrane u kWh.'
WHERE code = 'ALU_OWN_PLANT_CONSUMPTION_AMOUNT';

UPDATE question SET label = 'Vrsta goriva u vlastitoj elektrani:', help_text = 'Odaberite vrstu goriva koje koristi vaša vlastita elektrana.'
WHERE code = 'ALU_OWN_PLANT_FUEL_TYPE';

UPDATE question SET label = 'Kako bismo odabrali odgovarajuću CBAM-kompatibilnu metodu za izračun PFC emisija iz primarne proizvodnje aluminija, trebamo potvrditi koje podatke imate dostupne iz vašeg sistema upravljanja procesom:', help_text = 'Odaberite jednu opciju.'
WHERE code = 'ALU_PFC_METHOD';

UPDATE question SET label = 'Unesite potrošnju (kWh)', help_text = 'Unesite potrošnju električne energije iz PPA. Jedinica: kWh.'
WHERE code = 'ALU_PPA_CONSUMPTION_ONLY_AMOUNT';

UPDATE question SET label = 'Emisioni faktor (kg CO₂/kWh)', help_text = 'Unesite emisioni faktor iz PPA. Jedinica: kg CO₂/kWh.'
WHERE code = 'ALU_PPA_EF_VALUE';

UPDATE question SET label = 'Da li imate verifikovan emisioni faktor iz tog PPA?', help_text = 'Odaberite Da ako imate verifikovan emisioni faktor za PPA; inače odaberite Ne.'
WHERE code = 'ALU_PPA_HAS_EMISSION_FACTOR';

UPDATE question SET label = 'Unesite vrstu, količinu i ugrađene emisije aluminijskih prekursora', help_text = 'Za svaki prekursor: vrsta, količina, ugrađene emisije. Za više unosa koristite dugme za dodavanje novog unosa.'
WHERE code = 'ALU_PRECURSOR_ENTRY';

UPDATE question SET label = '3) Kolika je ukupna količina proizvedenog primarnog aluminija u posmatranom periodu?', help_text = 'Unesite količinu u tonama (t).'
WHERE code = 'ALU_PRIMARY_AL_QTY';

UPDATE question SET label = '3) Kolika je ukupna količina proizvedenog primarnog aluminija u posmatranom periodu?', help_text = 'Unesite količinu u tonama (t).'
WHERE code = 'ALU_PRIMARY_AL_QTY_OVERVOLTAGE';

UPDATE question SET label = 'Da li se legirajući elementi dodaju NAKON proizvodnje neobrađenog aluminija (npr. tokom livenja, izrade legura, oblikovanja) i da li je njihov udio veći od 5 %?', help_text = 'Odaberite jednu opciju.'
WHERE code = 'ALU_PRODUCTS_ALLOYING';

UPDATE question SET label = 'Koliki je udio legirajućih elemenata dodatih nakon proizvodnje neobrađenog aluminija?', help_text = 'Unesite vrijednost u %.'
WHERE code = 'ALU_PRODUCTS_ALLOYING_PERCENT';

UPDATE question SET label = 'Molimo navedite vrste i količine goriva korištenih u procesima obrade (zagrijavanje, peći, termička obrada, livenje, zavarivanje, završna obrada itd.).', help_text = 'Za svako gorivo: vrsta goriva, količina, jedinica. Za više unosa koristite dugme za dodavanje novog goriva.'
WHERE code = 'ALU_PRODUCTS_FUEL_ENTRY';

UPDATE question SET label = 'Molimo navedite vrste i količine goriva korištenih u preostalim procesima obrade (zagrijavanje, peći, termička obrada, livenje, zavarivanje, završna obrada itd.).', help_text = 'Za svako gorivo: vrsta goriva, količina, jedinica. Za više unosa koristite dugme za dodavanje novog goriva.'
WHERE code = 'ALU_PRODUCTS_REMAINING_FUEL_ENTRY';

UPDATE question SET label = 'Da li u ovom postrojenju koristite neobrađeni aluminij kao ulazni materijal za proizvodnju aluminijskih proizvoda?', help_text = 'Odaberite jednu opciju.'
WHERE code = 'ALU_PRODUCTS_UNWROUGHT_INPUT';

UPDATE question SET label = 'Postotak otpada koji je pre-potrošački otpad (pre-consumer scrap)', help_text = 'Unesite vrijednost u %.'
WHERE code = 'ALU_SCRAP_PRE_CONSUMER_PCT';

UPDATE question SET label = 'Tone otpada korištene za proizvodnju 1 t neobrađenog aluminijskog proizvoda', help_text = 'Unesite vrijednost u tonama (t).'
WHERE code = 'ALU_SCRAP_TONNES';

UPDATE question SET label = 'Da li krajnji proizvod sekundarnog topljenja sadrži više od 5 % legirajućih elemenata?', help_text = 'Odaberite Da (> 5 %) ili Ne (≤ 5 %).'
WHERE code = 'ALU_SECONDARY_ALLOYING_ELEMENTS';

UPDATE question SET label = 'Da li imate podatak o ugrađenim emisijama (CO₂e) tog neobrađenog aluminija?', help_text = 'Odaberite Da ili Ne.'
WHERE code = 'ALU_SECONDARY_EMBEDDED_EMISSIONS';

UPDATE question SET label = 'Unesite vrijednost ugrađenih emisija (CO₂e) navedenog neobrađenog aluminija', help_text = 'Unesite vrijednost. Jedinica: kg CO₂e/kg'
WHERE code = 'ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE';

UPDATE question SET label = 'Molimo navedite vrste i količine goriva korištenih u povezanim aktivnostima, uključujući obradu skimmings-a te obradu i iskorištavanje šljake (slag recovery). Za svako gorivo navedite: vrstu goriva, količinu i jedinicu.', help_text = NULL
WHERE code = 'ALU_SECONDARY_FUEL_RELATED_STEP_LABEL';

UPDATE question SET label = 'Molimo navedite vrste i količine goriva korištenih za sljedeće aktivnosti: sušenje i predgrijavanje sirovina, topljenje u pećima, predtretman otpada (de-coating, de-oiling), sagorijevanje povezanih ostataka, livenje ingota, gredica (billets) ili ploča (slabs). Za svako gorivo navedite: vrstu goriva, količinu i jedinicu.', help_text = NULL
WHERE code = 'ALU_SECONDARY_FUEL_STEP_LABEL';

UPDATE question SET label = 'Kolika je količina neobrađenog aluminija iz drugih izvora korištena u procesu?', help_text = 'Jedinica: t'
WHERE code = 'ALU_SECONDARY_UNWROUGHT_QTY';

UPDATE question SET label = 'Da li u procesu sekundarnog topljenja koristite neobrađeni aluminij iz drugih izvora, osim aluminijskog otpada?', help_text = 'Odaberite Da ili Ne.'
WHERE code = 'ALU_SECONDARY_UNWROUGHT_SOURCES';

UPDATE question SET label = 'Postotak ugljika (%)', help_text = 'Unesite postotak ugljika u anodnoj pasti. Formula: količina × (postotak/100) × (44/12)'
WHERE code = 'ALU_SODERBERG_CARBON_PERCENT';

UPDATE question SET label = 'Da li imate podatke o postotku ugljika?', help_text = 'Odaberite Da ili Ne. Ako odaberete Da, unesite postotak ugljika.'
WHERE code = 'ALU_SODERBERG_HAS_CARBON_PERCENT';

UPDATE question SET label = 'Količina anodne paste (t)', help_text = 'Unesite količinu anodne paste u tonama (t).'
WHERE code = 'ALU_SODERBERG_PASTE_QTY';

UPDATE question SET label = 'Ukupne direktne emisije (t CO₂e)', help_text = NULL
WHERE code = 'ALU_TOTAL_DIRECT_EMISSIONS';

UPDATE question SET label = 'Kako je proizveden taj neobrađeni aluminij (većina emisija nastaje u toj fazi)?', help_text = 'Odaberite jednu opciju.'
WHERE code = 'ALU_UNWROUGHT_PRODUCTION_METHOD';

UPDATE question SET label = 'Unesite sva potrošena goriva.', help_text = NULL
WHERE code = 'FUEL_STEP_LABEL';

UPDATE question SET label = 'Postrojenje u kojem je roba proizvedena', help_text = 'Odaberite postrojenje iz postavki firme. Država postrojenja koristi se za zadani emisioni faktor mreže (Prilog II Uredbe 2025/2621) i provjeru porijekla robe.'
WHERE code = 'IS_INSTALLATION_REF';

UPDATE question_option o SET label = 't'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_ANODES_UNIT' AND o.code = 'TONNES';

UPDATE question_option o SET label = 'Pre-baked anode (čvrste anode koje se peku prije upotrebe i povremeno mijenjaju)'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_ANODE_TYPE' AND o.code = 'PRE_BAKED';

UPDATE question_option o SET label = 'Søderberg anode (anodna pasta) (anode koje se formiraju na licu mjesta iz anodne paste tokom rada)'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_ANODE_TYPE' AND o.code = 'SODERBERG';

UPDATE question_option o SET label = 'Imam stvarne podatke o gorivima, anodama, električnoj energiji itd.'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_DATA_AVAILABILITY' AND o.code = 'HAS_REAL_INPUTS';

UPDATE question_option o SET label = 'Aluminijski proizvodi (žica, limovi, folije, profili, cijevi itd.)'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_DECLARATION_PRODUCT' AND o.code = 'ALU_PRODUCTS';

UPDATE question_option o SET label = 'Neobrađeni aluminij (CN 7601...) – ingoti, blokovi, gredice'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_DECLARATION_PRODUCT' AND o.code = 'UNWROUGHT_CN7601';

UPDATE question_option o SET label = 'Vlastita elektrana u okviru postrojenja'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_ELECTRICITY_SOURCE' AND o.code = 'OWN_PLANT';

UPDATE question_option o SET label = 'Ne'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_EXTERNAL_EMBEDDED_DATA' AND o.code = 'NO';

UPDATE question_option o SET label = 'Da'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_EXTERNAL_EMBEDDED_DATA' AND o.code = 'YES';

UPDATE question_option o SET label = 'Krečnjak'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_FLUE_GAS_TREATMENT' AND o.code = 'LIMESTONE';

UPDATE question_option o SET label = 'Ništa'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_FLUE_GAS_TREATMENT' AND o.code = 'NOTHING';

UPDATE question_option o SET label = 'Soda ash i krečnjak'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_FLUE_GAS_TREATMENT' AND o.code = 'SODA_ASH_AND_LIMESTONE';

UPDATE question_option o SET label = 'Ne'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_OWN_EMBEDDED_EMISSIONS' AND o.code = 'NO';

UPDATE question_option o SET label = 'Da'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_OWN_EMBEDDED_EMISSIONS' AND o.code = 'YES';

UPDATE question_option o SET label = 'Bioplin'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_OWN_PLANT_FUEL_TYPE' AND o.code = 'BIOGAS';

UPDATE question_option o SET label = 'Lož ulje'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_OWN_PLANT_FUEL_TYPE' AND o.code = 'FUEL_OIL';

UPDATE question_option o SET label = 'Prirodni plin'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_OWN_PLANT_FUEL_TYPE' AND o.code = 'NATURAL_GAS';

UPDATE question_option o SET label = 'Obnovljivi izvori (solari, vjetroelektrana, hidroelektrana)'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_OWN_PLANT_FUEL_TYPE' AND o.code = 'RENEWABLES';

UPDATE question_option o SET label = 'a) Frekvencija anode effecta (broj anode effecta po ćeliji po danu) i prosječno trajanje anode effecta (u minutama po pojavi).'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_PFC_METHOD' AND o.code = 'METHOD_A_AE_FREQ_DURATION';

UPDATE question_option o SET label = 'b) AEO (Anode Effect Overvoltage) po ćeliji (izražen u mV; predstavlja vremenski integrisani višak napona iznad ciljnog napona) i CE – prosječna strujna efikasnost proizvodnje aluminija (u %).'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_PFC_METHOD' AND o.code = 'METHOD_B_AEO_CE';

UPDATE question_option o SET label = 'Ne'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_PRODUCTS_ALLOYING' AND o.code = 'NO';

UPDATE question_option o SET label = 'Da'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_PRODUCTS_ALLOYING' AND o.code = 'YES';

UPDATE question_option o SET label = 'Sekundarni aluminij (topljenje/reciklaža otpada)'
FROM question q
WHERE q.id = o.question_id AND q.code = 'ALU_UNWROUGHT_PRODUCTION_METHOD' AND o.code = 'SECONDARY';

UPDATE question_option o SET label = 'Zadane vrijednosti EU – Uredba (EU) 2025/2621'
FROM question q
WHERE q.id = o.question_id AND q.code = 'IS_DATA_SOURCE' AND o.code = 'DEFAULT_VALUES';
