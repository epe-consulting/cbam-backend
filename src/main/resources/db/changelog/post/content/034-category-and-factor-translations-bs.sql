-- Bosnian names (lang = 'bs') of product categories and of the standard factors of
-- IR 2025/2547 Annex II point G, Tables 1-6 (seeded in post/content/018).
--
-- Base columns product_category.name and cbam_standard_factor.description keep the English source
-- text and are not changed (product_category.name is a stored answer value that routes the wizard,
-- e.g. 'Iron and Steel' in post/content/022). Chemical formulas (CaCO3, CF4, ...) stay as they are.
-- Bosnian terms used elsewhere in the project are reused (sirovo željezo, direktno reducirano
-- željezo, prirodni plin, deponijski plin, ...); these are not official translations.

INSERT INTO product_category_translation (category_id, lang, name)
SELECT c.id, 'bs', v.name
FROM product_category c
JOIN (VALUES
    ('CEMENT', 'Cement'),
    ('IRON_AND_STEEL', 'Željezo i čelik'),
    ('ALUMINIUM', 'Aluminij'),
    ('FERTILIZERS', 'Gnojiva'),
    ('ELECTRICITY', 'Električna energija'),
    ('HYDROGEN', 'Vodik')
) AS v (code, name) ON v.code = c.code
ON CONFLICT (category_id, lang) DO UPDATE SET name = EXCLUDED.name;

INSERT INTO cbam_standard_factor_translation (factor_id, lang, description)
SELECT f.id, 'bs', v.description
FROM cbam_standard_factor f
JOIN (VALUES
    -- Table 1: fuels (IR 2025/2547 Annex II G Table 1)
    ('FUEL_CRUDE_OIL', 'Sirova nafta'),
    ('FUEL_ORIMULSION', 'Orimulzija'),
    ('FUEL_NATURAL_GAS_LIQUIDS', 'Tečnosti prirodnog plina (NGL)'),
    ('FUEL_MOTOR_GASOLINE', 'Motorni benzin'),
    ('FUEL_KEROSENE', 'Kerozin (osim mlaznog kerozina)'),
    ('FUEL_SHALE_OIL', 'Ulje iz škriljaca'),
    ('FUEL_GAS_DIESEL_OIL', 'Plinsko ulje / dizel'),
    ('FUEL_RESIDUAL_FUEL_OIL', 'Rezidualno lož ulje'),
    ('FUEL_LIQUEFIED_PETROLEUM_GASES', 'Ukapljeni naftni plinovi'),
    ('FUEL_ETHANE', 'Etan'),
    ('FUEL_NAPHTHA', 'Primarni benzin (naphtha)'),
    ('FUEL_BITUMEN', 'Bitumen'),
    ('FUEL_LUBRICANTS', 'Maziva'),
    ('FUEL_PETROLEUM_COKE', 'Naftni koks'),
    ('FUEL_REFINERY_FEEDSTOCKS', 'Rafinerijske sirovine'),
    ('FUEL_REFINERY_GAS', 'Rafinerijski plin'),
    ('FUEL_PARAFFIN_WAXES', 'Parafinski voskovi'),
    ('FUEL_WHITE_SPIRIT_AND_SBP', 'Lakobenzin (white spirit) i SBP'),
    ('FUEL_OTHER_PETROLEUM_PRODUCTS', 'Ostali naftni proizvodi'),
    ('FUEL_ANTHRACITE', 'Antracit'),
    ('FUEL_COKING_COAL', 'Koksni ugalj'),
    ('FUEL_OTHER_BITUMINOUS_COAL', 'Ostali bitumenski ugalj'),
    ('FUEL_SUB_BITUMINOUS_COAL', 'Subbitumenski ugalj'),
    ('FUEL_LIGNITE', 'Lignit'),
    ('FUEL_OIL_SHALE_AND_TAR_SANDS', 'Uljni škriljci i katranski pijesak'),
    ('FUEL_PATENT_FUEL', 'Briketi od kamenog uglja (patent fuel)'),
    ('FUEL_COKE_OVEN_COKE_AND_LIGNITE_COKE', 'Koks (koksni i lignitni koks)'),
    ('FUEL_GAS_COKE', 'Plinski koks'),
    ('FUEL_COAL_TAR', 'Katran kamenog uglja'),
    ('FUEL_GAS_WORKS_GAS', 'Plin iz plinara'),
    ('FUEL_COKE_OVEN_GAS', 'Koksni plin (COG)'),
    ('FUEL_BLAST_FURNACE_GAS', 'Visokopećni plin (BFG)'),
    ('FUEL_OXYGEN_STEEL_FURNACE_GAS', 'Konvertorski plin (BOFG)'),
    ('FUEL_NATURAL_GAS', 'Prirodni plin'),
    ('FUEL_INDUSTRIAL_WASTES', 'Industrijski otpad'),
    ('FUEL_WASTE_OILS', 'Otpadna ulja'),
    ('FUEL_PEAT', 'Treset'),
    ('FUEL_WASTE_TYRES', 'Otpadne gume – preliminarni emisioni faktor, tj. prije primjene udjela biomase, ako je primjenjivo (fusnota 1)'),
    ('FUEL_CARBON_MONOXIDE', 'Ugljik-monoksid – na osnovu NCV od 10,12 TJ/t (fusnota 2)'),
    ('FUEL_METHANE', 'Metan – na osnovu NCV od 50,01 TJ/t (fusnota 3)'),
    -- Biomass (IR 2025/2547 Annex II G Table 1, preliminary emission factors)
    ('BIO_WOOD_WOOD_WASTE', 'Biomasa: drvo / drvni otpad (sušen na zraku) (preliminarni EF)'),
    ('BIO_SULPHITE_LYES', 'Biomasa: sulfitne lužine (crni lug) (preliminarni EF)'),
    ('BIO_OTHER_PRIMARY_SOLID_BIOMASS', 'Biomasa: ostala primarna čvrsta biomasa (preliminarni EF)'),
    ('BIO_CHARCOAL', 'Biomasa: drveni ugalj (preliminarni EF)'),
    ('BIO_BIOGASOLINE', 'Biomasa: biobenzin (preliminarni EF)'),
    ('BIO_BIODIESELS', 'Biomasa: biodizeli (preliminarni EF)'),
    ('BIO_OTHER_LIQUID_BIOFUELS', 'Biomasa: ostala tečna biogoriva (preliminarni EF)'),
    ('BIO_LANDFILL_GAS', 'Biomasa: deponijski plin (preliminarni EF)'),
    ('BIO_SLUDGE_GAS', 'Biomasa: plin iz mulja (preliminarni EF)'),
    ('BIO_OTHER_BIOGAS', 'Biomasa: ostali bioplin (preliminarni EF)'),
    ('BIO_MUNICIPAL_WASTE', 'Biomasa: komunalni otpad (udio biomase) (preliminarni EF)'),
    -- Tables 2-3: carbonates and oxides (formulas unchanged)
    ('CARBONATE_CACO3', 'CaCO3 – kalcijev karbonat (krečnjak)'),
    ('CARBONATE_MGCO3', 'MgCO3'),
    ('CARBONATE_NA2CO3', 'Na2CO3'),
    ('CARBONATE_BACO3', 'BaCO3'),
    ('CARBONATE_LI2CO3', 'Li2CO3'),
    ('CARBONATE_K2CO3', 'K2CO3'),
    ('CARBONATE_SRCO3', 'SrCO3'),
    ('CARBONATE_NAHCO3', 'NaHCO3'),
    ('CARBONATE_FECO3', 'FeCO3'),
    ('OXIDE_CAO', 'CaO'),
    ('OXIDE_MGO', 'MgO'),
    ('OXIDE_BAO', 'BaO'),
    -- Table 5: iron and steel materials
    ('STEEL_DIRECT_REDUCED_IRON', 'Direktno reducirano željezo (DRI)'),
    ('STEEL_EAF_CARBON_ELECTRODES', 'Ugljične elektrode elektrolučne peći (EAF)'),
    ('STEEL_EAF_CHARGE_CARBON', 'Ugljik u šarži elektrolučne peći (EAF)'),
    ('STEEL_HOT_BRIQUETTED_IRON', 'Vruće briketirano željezo (HBI)'),
    ('STEEL_OXYGEN_STEEL_FURNACE_GAS', 'Konvertorski plin (BOFG)'),
    ('STEEL_PETROLEUM_COKE', 'Naftni koks'),
    ('STEEL_PIG_IRON', 'Sirovo željezo'),
    ('STEEL_IRON_SCRAP', 'Željezo / željezni otpad'),
    ('STEEL_STEEL_SCRAP', 'Čelik / čelični otpad'),
    -- Table 6: global warming potentials (formulas unchanged)
    ('GWP_N2O', 'N2O'),
    ('GWP_CF4', 'CF4'),
    ('GWP_C2F6', 'C2F6')
) AS v (code, description) ON v.code = f.code
ON CONFLICT (factor_id, lang) DO UPDATE SET description = EXCLUDED.description;

-- Wording the iron and steel wizard showed until now (frontend labels, replaced by this table on
-- 2026-11-17) is kept for these factors so nothing changes for users. Iron / steel scrap keep the
-- source wording "Iron / iron scrap", "Steel / steel scrap" (Annex II G Table 5) instead of the old
-- UI labels "Željezni otpad" / "Čelični otpad".
-- English rows only where the old UI added an abbreviation or a name to the source text
-- (otherwise English falls back to the source text in cbam_standard_factor.description).
INSERT INTO cbam_standard_factor_translation (factor_id, lang, description)
SELECT f.id, 'en', v.description
FROM cbam_standard_factor f
JOIN (VALUES
    ('FUEL_BLAST_FURNACE_GAS', 'Blast furnace gas (BFG)'),
    ('FUEL_OXYGEN_STEEL_FURNACE_GAS', 'Oxygen steel furnace gas (BOFG)'),
    ('STEEL_OXYGEN_STEEL_FURNACE_GAS', 'Oxygen steel furnace gas (BOFG)'),
    ('FUEL_COKE_OVEN_GAS', 'Coke oven gas (COG)'),
    ('CARBONATE_CACO3', 'CaCO3 – calcium carbonate (limestone)')
) AS v (code, description) ON v.code = f.code
ON CONFLICT (factor_id, lang) DO UPDATE SET description = EXCLUDED.description;
