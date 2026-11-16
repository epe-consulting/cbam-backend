-- ============================================================
-- 021: Iron & steel reference extras
-- ============================================================

-- CBAM-R (consolidated) Annex III pt 1, p. 52: countries outside the scope of CBAM.
-- (The territories Büsingen, Heligoland, Livigno, Ceuta and Melilla are handled in code
--  as extra precursor-origin options and are not inserted into countries.)
UPDATE countries SET is_cbam_exempt = TRUE
WHERE country IN ('Iceland', 'Liechtenstein', 'Norway', 'Switzerland');

-- App country name -> name printed in 2025/2621 Annex I / Annex II (spec §4.1.6).
-- Annex I names: country table headings; Annex II names: pp. 2350-2353.
INSERT INTO is_country_alias (app_country, dva_annex1_name, dva_annex2_name) VALUES
    ('Turkey', 'Türkiye', 'Türkiye'),                                                     -- Annex I p. 1906; Annex II p. 2353
    ('Myanmar', 'Myanmar/Burma', 'Myanmar'),                                              -- Annex I heading; Annex II p. 2352
    ('South Korea', 'South Korea', 'Korea, Republic of (South Korea)'),                   -- Annex II p. 2351
    ('North Korea', 'North Korea', 'North Korea (Democratic People’s Republic of Korea)'),-- Annex II p. 2352
    ('Russia', 'Russia', 'Russian Federation'),                                           -- Annex II p. 2352
    ('Moldova', 'Moldova', 'Moldova, Republic of'),                                       -- Annex II p. 2352
    ('Iran', 'Iran', 'Iran, Islamic Republic of'),                                        -- Annex II p. 2351
    ('Vietnam', 'Vietnam', 'Viet Nam'),                                                   -- Annex II p. 2353
    ('Tanzania', 'Tanzania', 'Tanzania, United Republic of'),                             -- Annex II p. 2353
    ('Democratic Republic of the Congo', 'Democratic Republic of the Congo', 'Congo, Democratic Republic of'), -- Annex II p. 2350
    ('Côte d''Ivoire', 'Côte d''Ivoire', 'Ivory Coast')                                   -- Annex II p. 2351
ON CONFLICT (app_country) DO UPDATE
SET dva_annex1_name = EXCLUDED.dva_annex1_name,
    dva_annex2_name = EXCLUDED.dva_annex2_name;

-- Wizard codes (spec §4.2 / §5.4) for the factors of 2025/2547 Annex II G (post/content/018).
-- Table 1 (fuels): spec §4.2(a) codes.
UPDATE cbam_standard_factor SET wizard_code = v.wc
FROM (VALUES
    ('FUEL_CRUDE_OIL', 'CRUDE_OIL'), ('FUEL_ORIMULSION', 'ORIMULSION'),
    ('FUEL_NATURAL_GAS_LIQUIDS', 'NGL'), ('FUEL_MOTOR_GASOLINE', 'MOTOR_GASOLINE'),
    ('FUEL_KEROSENE', 'KEROSENE'), ('FUEL_SHALE_OIL', 'SHALE_OIL'),
    ('FUEL_GAS_DIESEL_OIL', 'GAS_DIESEL_OIL'), ('FUEL_RESIDUAL_FUEL_OIL', 'RESIDUAL_FUEL_OIL'),
    ('FUEL_LIQUEFIED_PETROLEUM_GASES', 'LPG'), ('FUEL_ETHANE', 'ETHANE'),
    ('FUEL_NAPHTHA', 'NAPHTHA'), ('FUEL_BITUMEN', 'BITUMEN'), ('FUEL_LUBRICANTS', 'LUBRICANTS'),
    ('FUEL_PETROLEUM_COKE', 'PETROLEUM_COKE'), ('FUEL_REFINERY_FEEDSTOCKS', 'REFINERY_FEEDSTOCKS'),
    ('FUEL_REFINERY_GAS', 'REFINERY_GAS'), ('FUEL_PARAFFIN_WAXES', 'PARAFFIN_WAXES'),
    ('FUEL_WHITE_SPIRIT_AND_SBP', 'WHITE_SPIRIT_SBP'), ('FUEL_OTHER_PETROLEUM_PRODUCTS', 'OTHER_PETROLEUM'),
    ('FUEL_ANTHRACITE', 'ANTHRACITE'), ('FUEL_COKING_COAL', 'COKING_COAL'),
    ('FUEL_OTHER_BITUMINOUS_COAL', 'OTHER_BITUMINOUS_COAL'), ('FUEL_SUB_BITUMINOUS_COAL', 'SUB_BITUMINOUS_COAL'),
    ('FUEL_LIGNITE', 'LIGNITE'), ('FUEL_OIL_SHALE_AND_TAR_SANDS', 'OIL_SHALE_TAR_SANDS'),
    ('FUEL_PATENT_FUEL', 'PATENT_FUEL'), ('FUEL_COKE_OVEN_COKE_AND_LIGNITE_COKE', 'COKE_OVEN_COKE'),
    ('FUEL_GAS_COKE', 'GAS_COKE'), ('FUEL_COAL_TAR', 'COAL_TAR'), ('FUEL_GAS_WORKS_GAS', 'GAS_WORKS_GAS'),
    ('FUEL_COKE_OVEN_GAS', 'COKE_OVEN_GAS'), ('FUEL_BLAST_FURNACE_GAS', 'BLAST_FURNACE_GAS'),
    ('FUEL_OXYGEN_STEEL_FURNACE_GAS', 'OXYGEN_STEEL_FURNACE_GAS'), ('FUEL_NATURAL_GAS', 'NATURAL_GAS'),
    ('FUEL_INDUSTRIAL_WASTES', 'INDUSTRIAL_WASTES'), ('FUEL_WASTE_OILS', 'WASTE_OILS'),
    ('FUEL_PEAT', 'PEAT'), ('FUEL_WASTE_TYRES', 'WASTE_TYRES'),
    ('FUEL_CARBON_MONOXIDE', 'CARBON_MONOXIDE'), ('FUEL_METHANE', 'METHANE')
) AS v(code, wc)
WHERE cbam_standard_factor.code = v.code;

-- Table 2 (biomass): wizard code = factor code (BIO_*).
UPDATE cbam_standard_factor SET wizard_code = code WHERE code LIKE 'BIO\_%';

-- Table 3 / Table 4: chemical formula as printed (CaCO3 ..., CaO ...).
UPDATE cbam_standard_factor SET wizard_code = description WHERE category IN ('CARBONATE', 'OXIDE');

-- Table 5 (iron/steel process materials).
UPDATE cbam_standard_factor SET wizard_code = v.wc
FROM (VALUES
    ('STEEL_DIRECT_REDUCED_IRON', 'DRI'), ('STEEL_EAF_CARBON_ELECTRODES', 'EAF_CARBON_ELECTRODES'),
    ('STEEL_EAF_CHARGE_CARBON', 'EAF_CHARGE_CARBON'), ('STEEL_HOT_BRIQUETTED_IRON', 'HBI'),
    ('STEEL_OXYGEN_STEEL_FURNACE_GAS', 'OXYGEN_STEEL_FURNACE_GAS'), ('STEEL_PETROLEUM_COKE', 'PETROLEUM_COKE'),
    ('STEEL_PIG_IRON', 'PIG_IRON'), ('STEEL_IRON_SCRAP', 'IRON_SCRAP'), ('STEEL_STEEL_SCRAP', 'STEEL_SCRAP')
) AS v(code, wc)
WHERE cbam_standard_factor.code = v.code;

-- Table 6 (GWP): wizard code = gas.
UPDATE cbam_standard_factor SET wizard_code = description WHERE category = 'GWP';
