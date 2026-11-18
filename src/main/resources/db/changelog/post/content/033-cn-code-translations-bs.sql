-- Bosnian descriptions (lang = 'bs') of every CN code in cn_codes (pre/031, pre/033).
--
-- The base column cn_codes.description keeps the English CN description from the sources
-- (Regulation (EU) 2023/956 Annex I; IR 2025/2547 Annex II point 2 Table 1) and is not changed.
-- NOT an official translation: docs/cbam-sources has no Bosnian CN nomenclature. The official
-- Bosnian wording would be the Customs Tariff of Bosnia and Herzegovina (see OPEN_QUESTIONS.md).
-- Keyed by cn_code; codes that do not exist insert nothing.

INSERT INTO cn_code_translation (cn_code_id, lang, description)
SELECT c.id, 'bs', v.description
FROM cn_codes c
JOIN (VALUES
    -- Aluminium (pre/031)
    ('7603', 'Aluminijski prah i ljuspice'),
    ('7604', 'Aluminijske šipke, štapovi i profili'),
    ('7605', 'Aluminijska žica'),
    ('7606', 'Aluminijske ploče, limovi i trake, debljine veće od 0,2 mm'),
    ('7607', 'Aluminijska folija (štampana ili neštampana, sa ili bez podloge od papira, kartona, plastike ili sličnih materijala), debljine (bez podloge) do 0,2 mm'),
    ('7608', 'Aluminijske cijevi'),
    ('7609 00 00', 'Pribor za aluminijske cijevi (npr. spojnice, koljena, naglavci)'),
    ('7610', 'Aluminijske konstrukcije (osim montažnih zgrada iz tarifnog broja 9406) i dijelovi konstrukcija (npr. mostovi i dijelovi mostova, tornjevi, rešetkasti stubovi, krovovi, krovne konstrukcije, vrata i prozori i njihovi okviri i pragovi za vrata, ograde, stubovi i kolone); aluminijske ploče, šipke, profili, cijevi i slično, pripremljeni za upotrebu u konstrukcijama'),
    ('7611 00 00', 'Aluminijski rezervoari, cisterne, kace i slični kontejneri za bilo koji materijal (osim komprimiranog ili ukapljenog plina), zapremine veće od 300 litara, sa ili bez obloge ili toplotne izolacije, ali bez mehaničke ili toplotne opreme'),
    ('7612', 'Aluminijske bačve, bubnjevi, limenke, kutije i slični kontejneri (uključujući krute ili savitljive cjevaste kontejnere) za bilo koji materijal (osim komprimiranog ili ukapljenog plina), zapremine do 300 litara, sa ili bez obloge ili toplotne izolacije, ali bez mehaničke ili toplotne opreme'),
    ('7613 00 00', 'Aluminijski kontejneri za komprimirani ili ukapljeni plin'),
    ('7614', 'Užad, kablovi, pletene trake i slično, od aluminija, bez električne izolacije'),
    ('7616', 'Ostali proizvodi od aluminija'),
    -- Iron and steel (pre/033)
    ('2601 12 00', 'Aglomerirane željezne rude i koncentrati, osim prženog željeznog pirita'),
    ('7201', 'Sirovo željezo i ogledalno željezo (spiegeleisen) u blokovima, ingotima ili drugim primarnim oblicima'),
    ('7202 1', 'Fero-mangan'),
    ('7202 4', 'Fero-hrom'),
    ('7202 6', 'Fero-nikal'),
    ('7203', 'Željezni proizvodi dobiveni direktnom redukcijom željezne rude i ostali spužvasti željezni proizvodi'),
    ('7206', 'Željezo i nelegirani čelik u ingotima ili drugim primarnim oblicima (osim željeza iz tarifnog broja 7203)'),
    ('7207', 'Poluproizvodi od željeza ili nelegiranog čelika'),
    ('7218', 'Nehrđajući čelik u ingotima ili drugim primarnim oblicima; poluproizvodi od nehrđajućeg čelika'),
    ('7224', 'Ostali legirani čelik u ingotima ili drugim primarnim oblicima; poluproizvodi od ostalog legiranog čelika'),
    ('7205', 'Granule i prah od sirovog željeza, ogledalnog željeza, željeza ili čelika (ako nisu obuhvaćeni kategorijom sirovo željezo)'),
    ('7208', 'Pljosnati valjani proizvodi od željeza ili nelegiranog čelika, širine 600 mm ili više, toplo valjani, neplatirani i nepresvučeni'),
    ('7209', 'Pljosnati valjani proizvodi od željeza ili nelegiranog čelika, širine 600 mm ili više, hladno valjani (hladno redukovani), neplatirani i nepresvučeni'),
    ('7210', 'Pljosnati valjani proizvodi od željeza ili nelegiranog čelika, širine 600 mm ili više, platirani ili presvučeni'),
    ('7211', 'Pljosnati valjani proizvodi od željeza ili nelegiranog čelika, širine manje od 600 mm, neplatirani i nepresvučeni'),
    ('7212', 'Pljosnati valjani proizvodi od željeza ili nelegiranog čelika, širine manje od 600 mm, platirani ili presvučeni'),
    ('7213', 'Šipke i štapovi, toplo valjani, u nepravilno namotanim kolutovima, od željeza ili nelegiranog čelika'),
    ('7214', 'Ostale šipke i štapovi od željeza ili nelegiranog čelika, samo kovani, toplo valjani, toplo vučeni ili toplo ekstrudirani, uključujući one uvijene nakon valjanja'),
    ('7215', 'Ostale šipke i štapovi od željeza ili nelegiranog čelika'),
    ('7216', 'Kutnici, oblici i profili od željeza ili nelegiranog čelika'),
    ('7217', 'Žica od željeza ili nelegiranog čelika'),
    ('7219', 'Pljosnati valjani proizvodi od nehrđajućeg čelika, širine 600 mm ili više'),
    ('7220', 'Pljosnati valjani proizvodi od nehrđajućeg čelika, širine manje od 600 mm'),
    ('7221', 'Šipke i štapovi, toplo valjani, u nepravilno namotanim kolutovima, od nehrđajućeg čelika'),
    ('7222', 'Ostale šipke i štapovi od nehrđajućeg čelika; kutnici, oblici i profili od nehrđajućeg čelika'),
    ('7223', 'Žica od nehrđajućeg čelika'),
    ('7225', 'Pljosnati valjani proizvodi od ostalog legiranog čelika, širine 600 mm ili više'),
    ('7226', 'Pljosnati valjani proizvodi od ostalog legiranog čelika, širine manje od 600 mm'),
    ('7227', 'Šipke i štapovi, toplo valjani, u nepravilno namotanim kolutovima, od ostalog legiranog čelika'),
    ('7228', 'Ostale šipke i štapovi od ostalog legiranog čelika; kutnici, oblici i profili od ostalog legiranog čelika; šuplje šipke i štapovi za bušenje, od legiranog ili nelegiranog čelika'),
    ('7229', 'Žica od ostalog legiranog čelika'),
    ('7301', 'Talpe od željeza ili čelika, bušene, probijene ili izrađene od sastavljenih elemenata ili ne; zavareni kutnici, oblici i profili od željeza ili čelika'),
    ('7302', 'Materijal za izgradnju željezničkih ili tramvajskih kolosijeka od željeza ili čelika: šine, kontrašine i zupčaste šine, skretnički jezici, srca skretnica, skretničke poluge i ostali dijelovi za ukrštanje, pragovi, vezice, jastuci, klinovi za jastuke, podložne ploče, šinske stezaljke, ležišne ploče, spone i ostali materijal specijaliziran za spajanje ili pričvršćivanje šina'),
    ('7303', 'Cijevi i šuplji profili od livenog željeza'),
    ('7304', 'Bešavne cijevi i šuplji profili od željeza (osim livenog željeza) ili čelika'),
    ('7305', 'Ostale cijevi (npr. zavarene, zakovane ili slično zatvorene), kružnog poprečnog presjeka, vanjskog prečnika većeg od 406,4 mm, od željeza ili čelika'),
    ('7306', 'Ostale cijevi i šuplji profili (npr. s otvorenim šavom ili zavareni, zakovani ili slično zatvoreni), od željeza ili čelika'),
    ('7307', 'Pribor za cijevi (npr. spojnice, koljena, naglavci), od željeza ili čelika'),
    ('7308', 'Konstrukcije (osim montažnih zgrada iz tarifnog broja 9406) i dijelovi konstrukcija (npr. mostovi i dijelovi mostova, vrata za prevodnice, tornjevi, rešetkasti stubovi, krovovi, krovne konstrukcije, vrata i prozori i njihovi okviri i pragovi za vrata, kapci, ograde, stubovi i kolone), od željeza ili čelika; ploče, šipke, kutnici, oblici, profili, cijevi i slično, pripremljeni za upotrebu u konstrukcijama, od željeza ili čelika'),
    ('7309', 'Rezervoari, cisterne, kace i slični kontejneri za bilo koji materijal (osim komprimiranog ili ukapljenog plina), od željeza ili čelika, zapremine veće od 300 l, sa ili bez obloge ili toplotne izolacije, ali bez mehaničke ili toplotne opreme'),
    ('7310', 'Cisterne, bačve, bubnjevi, limenke, kutije i slični kontejneri za bilo koji materijal (osim komprimiranog ili ukapljenog plina), od željeza ili čelika, zapremine do 300 l, sa ili bez obloge ili toplotne izolacije, ali bez mehaničke ili toplotne opreme'),
    ('7311', 'Kontejneri za komprimirani ili ukapljeni plin, od željeza ili čelika'),
    ('7318', 'Vijci, zavrtnji, matice, vijci za drvo, kuke s navojem, zakovice, klinovi, rascjepke, podloške (uključujući opružne podloške) i slični proizvodi, od željeza ili čelika'),
    ('7326', 'Ostali proizvodi od željeza ili čelika')
) AS v (cn_code, description) ON v.cn_code = c.cn_code
ON CONFLICT (cn_code_id, lang) DO UPDATE SET description = EXCLUDED.description;
