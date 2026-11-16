-- ============================================================
-- 018: Seed cbam_standard_factor
--
-- GENERATED FILE - do not edit by hand. Values transcribed from
-- docs/cbam-sources/OJ-L-202502547.pdf, Implementing Regulation (EU) 2025/2547,
-- Annex II, point G "Standard factors used in the monitoring of direct emissions
-- at installation level", Tables 1-6 (pp. 61-64). Exact page/table per row in "source".
--   Table 1: fuel EF [t CO2/TJ] and NCV [TJ/Gg]        -> category FUEL
--   Table 2: biomass preliminary EF [t CO2/TJ], NCV [GJ/t] -> category FUEL (code BIO_*)
--   Table 3: carbonates, Method A [t CO2/t carbonate]  -> category CARBONATE
--   Table 4: oxides, Method B [t CO2/t oxide]          -> category OXIDE
--   Table 5: iron/steel process materials, carbon content [t C/t] and EF [t CO2/t]
--                                                      -> category STEEL_MATERIAL
--   Table 6: global warming potentials                 -> category GWP
-- 'n.a.' in the source -> NULL.
-- ============================================================

INSERT INTO cbam_standard_factor
    (code, category, description, emission_factor, unit, ncv, ncv_unit, carbon_content, source)
VALUES
    ('FUEL_CRUDE_OIL', 'FUEL', 'Crude oil', 73.3, 't CO2/TJ', 42.3, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_ORIMULSION', 'FUEL', 'Orimulsion', 77.0, 't CO2/TJ', 27.5, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_NATURAL_GAS_LIQUIDS', 'FUEL', 'Natural gas liquids', 64.2, 't CO2/TJ', 44.2, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_MOTOR_GASOLINE', 'FUEL', 'Motor gasoline', 69.3, 't CO2/TJ', 44.3, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_KEROSENE', 'FUEL', 'Kerosene (other than jet kerosene)', 71.9, 't CO2/TJ', 43.8, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_SHALE_OIL', 'FUEL', 'Shale oil', 73.3, 't CO2/TJ', 38.1, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_GAS_DIESEL_OIL', 'FUEL', 'Gas/Diesel oil', 74.1, 't CO2/TJ', 43.0, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_RESIDUAL_FUEL_OIL', 'FUEL', 'Residual fuel oil', 77.4, 't CO2/TJ', 40.4, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_LIQUEFIED_PETROLEUM_GASES', 'FUEL', 'Liquefied petroleum gases', 63.1, 't CO2/TJ', 47.3, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_ETHANE', 'FUEL', 'Ethane', 61.6, 't CO2/TJ', 46.4, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_NAPHTHA', 'FUEL', 'Naphtha', 73.3, 't CO2/TJ', 44.5, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_BITUMEN', 'FUEL', 'Bitumen', 80.7, 't CO2/TJ', 40.2, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_LUBRICANTS', 'FUEL', 'Lubricants', 73.3, 't CO2/TJ', 40.2, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_PETROLEUM_COKE', 'FUEL', 'Petroleum coke', 97.5, 't CO2/TJ', 32.5, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_REFINERY_FEEDSTOCKS', 'FUEL', 'Refinery feedstocks', 73.3, 't CO2/TJ', 43.0, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_REFINERY_GAS', 'FUEL', 'Refinery gas', 57.6, 't CO2/TJ', 49.5, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_PARAFFIN_WAXES', 'FUEL', 'Paraffin waxes', 73.3, 't CO2/TJ', 40.2, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_WHITE_SPIRIT_AND_SBP', 'FUEL', 'White spirit and SBP', 73.3, 't CO2/TJ', 40.2, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_OTHER_PETROLEUM_PRODUCTS', 'FUEL', 'Other petroleum products', 73.3, 't CO2/TJ', 40.2, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_ANTHRACITE', 'FUEL', 'Anthracite', 98.3, 't CO2/TJ', 26.7, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_COKING_COAL', 'FUEL', 'Coking coal', 94.6, 't CO2/TJ', 28.2, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_OTHER_BITUMINOUS_COAL', 'FUEL', 'Other bituminous coal', 94.6, 't CO2/TJ', 25.8, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_SUB_BITUMINOUS_COAL', 'FUEL', 'Sub-bituminous coal', 96.1, 't CO2/TJ', 18.9, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_LIGNITE', 'FUEL', 'Lignite', 101.0, 't CO2/TJ', 11.9, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_OIL_SHALE_AND_TAR_SANDS', 'FUEL', 'Oil shale and tar sands', 107.0, 't CO2/TJ', 8.9, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_PATENT_FUEL', 'FUEL', 'Patent fuel', 97.5, 't CO2/TJ', 20.7, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_COKE_OVEN_COKE_AND_LIGNITE_COKE', 'FUEL', 'Coke oven coke and lignite coke', 107.0, 't CO2/TJ', 28.2, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 61 (IPCC 2006 GL)'),
    ('FUEL_GAS_COKE', 'FUEL', 'Gas coke', 107.0, 't CO2/TJ', 28.2, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (IPCC 2006 GL)'),
    ('FUEL_COAL_TAR', 'FUEL', 'Coal tar', 80.7, 't CO2/TJ', 28.0, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (IPCC 2006 GL)'),
    ('FUEL_GAS_WORKS_GAS', 'FUEL', 'Gas works gas', 44.4, 't CO2/TJ', 38.7, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (IPCC 2006 GL)'),
    ('FUEL_COKE_OVEN_GAS', 'FUEL', 'Coke oven gas', 44.4, 't CO2/TJ', 38.7, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (IPCC 2006 GL)'),
    ('FUEL_BLAST_FURNACE_GAS', 'FUEL', 'Blast furnace gas', 260, 't CO2/TJ', 2.47, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (IPCC 2006 GL)'),
    ('FUEL_OXYGEN_STEEL_FURNACE_GAS', 'FUEL', 'Oxygen steel furnace gas', 182, 't CO2/TJ', 7.06, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (IPCC 2006 GL)'),
    ('FUEL_NATURAL_GAS', 'FUEL', 'Natural gas', 56.1, 't CO2/TJ', 48.0, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (IPCC 2006 GL)'),
    ('FUEL_INDUSTRIAL_WASTES', 'FUEL', 'Industrial wastes', 143, 't CO2/TJ', NULL, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (IPCC 2006 GL)'),
    ('FUEL_WASTE_OILS', 'FUEL', 'Waste oils', 73.3, 't CO2/TJ', 40.2, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (IPCC 2006 GL)'),
    ('FUEL_PEAT', 'FUEL', 'Peat', 106.0, 't CO2/TJ', 9.76, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (IPCC 2006 GL)'),
    ('FUEL_WASTE_TYRES', 'FUEL', 'Waste tyres - Preliminary emission factor, i.e. before application of a biomass fraction, if applicable (footnote 1)', 85.0, 't CO2/TJ', NULL, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (WBCSD CSI)'),
    ('FUEL_CARBON_MONOXIDE', 'FUEL', 'Carbon monoxide - Based on NCV of 10,12 TJ/t (footnote 2)', 155.2, 't CO2/TJ', 10.1, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (J. Falbe and M. Regitz, Roempp Chemie Lexikon, 1995)'),
    ('FUEL_METHANE', 'FUEL', 'Methane - Based on NCV of 50,01 TJ/t (footnote 3)', 54.9, 't CO2/TJ', 50.0, 'TJ/Gg', NULL, '2025/2547 Annex II G Table 1, p. 62 (J. Falbe and M. Regitz, Roempp Chemie Lexikon, 1995)'),
    ('BIO_WOOD_WOOD_WASTE', 'FUEL', 'Biomass: Wood / Wood waste (air dry) (preliminary EF)', 112, 't CO2/TJ', 15.6, 'GJ/t', NULL, '2025/2547 Annex II G Table 2, p. 62'),
    ('BIO_SULPHITE_LYES', 'FUEL', 'Biomass: Sulphite lyes (black liquor) (preliminary EF)', 95.3, 't CO2/TJ', 11.8, 'GJ/t', NULL, '2025/2547 Annex II G Table 2, p. 62'),
    ('BIO_OTHER_PRIMARY_SOLID_BIOMASS', 'FUEL', 'Biomass: Other primary solid biomass (preliminary EF)', 100, 't CO2/TJ', 11.6, 'GJ/t', NULL, '2025/2547 Annex II G Table 2, p. 62'),
    ('BIO_CHARCOAL', 'FUEL', 'Biomass: Charcoal (preliminary EF)', 112, 't CO2/TJ', 29.5, 'GJ/t', NULL, '2025/2547 Annex II G Table 2, p. 63'),
    ('BIO_BIOGASOLINE', 'FUEL', 'Biomass: Biogasoline (preliminary EF)', 70.8, 't CO2/TJ', 27.0, 'GJ/t', NULL, '2025/2547 Annex II G Table 2, p. 63'),
    ('BIO_BIODIESELS', 'FUEL', 'Biomass: Biodiesels (preliminary EF)', 70.8, 't CO2/TJ', 37.0, 'GJ/t', NULL, '2025/2547 Annex II G Table 2, p. 63'),
    ('BIO_OTHER_LIQUID_BIOFUELS', 'FUEL', 'Biomass: Other liquid biofuels (preliminary EF)', 79.6, 't CO2/TJ', 27.4, 'GJ/t', NULL, '2025/2547 Annex II G Table 2, p. 63'),
    ('BIO_LANDFILL_GAS', 'FUEL', 'Biomass: Landfill gas (preliminary EF)', 54.6, 't CO2/TJ', 50.4, 'GJ/t', NULL, '2025/2547 Annex II G Table 2, p. 63'),
    ('BIO_SLUDGE_GAS', 'FUEL', 'Biomass: Sludge gas (preliminary EF)', 54.6, 't CO2/TJ', 50.4, 'GJ/t', NULL, '2025/2547 Annex II G Table 2, p. 63'),
    ('BIO_OTHER_BIOGAS', 'FUEL', 'Biomass: Other biogas (preliminary EF)', 54.6, 't CO2/TJ', 50.4, 'GJ/t', NULL, '2025/2547 Annex II G Table 2, p. 63'),
    ('BIO_MUNICIPAL_WASTE', 'FUEL', 'Biomass: Municipal waste (biomass fraction) (preliminary EF)', 100, 't CO2/TJ', 11.6, 'GJ/t', NULL, '2025/2547 Annex II G Table 2, p. 63'),
    ('CARBONATE_CACO3', 'CARBONATE', 'CaCO3', 0.440, 't CO2/t carbonate', NULL, NULL, NULL, '2025/2547 Annex II G Table 3 (Method A), p. 63'),
    ('CARBONATE_MGCO3', 'CARBONATE', 'MgCO3', 0.522, 't CO2/t carbonate', NULL, NULL, NULL, '2025/2547 Annex II G Table 3 (Method A), p. 63'),
    ('CARBONATE_NA2CO3', 'CARBONATE', 'Na2CO3', 0.415, 't CO2/t carbonate', NULL, NULL, NULL, '2025/2547 Annex II G Table 3 (Method A), p. 63'),
    ('CARBONATE_BACO3', 'CARBONATE', 'BaCO3', 0.223, 't CO2/t carbonate', NULL, NULL, NULL, '2025/2547 Annex II G Table 3 (Method A), p. 63'),
    ('CARBONATE_LI2CO3', 'CARBONATE', 'Li2CO3', 0.596, 't CO2/t carbonate', NULL, NULL, NULL, '2025/2547 Annex II G Table 3 (Method A), p. 63'),
    ('CARBONATE_K2CO3', 'CARBONATE', 'K2CO3', 0.318, 't CO2/t carbonate', NULL, NULL, NULL, '2025/2547 Annex II G Table 3 (Method A), p. 63'),
    ('CARBONATE_SRCO3', 'CARBONATE', 'SrCO3', 0.298, 't CO2/t carbonate', NULL, NULL, NULL, '2025/2547 Annex II G Table 3 (Method A), p. 63'),
    ('CARBONATE_NAHCO3', 'CARBONATE', 'NaHCO3', 0.524, 't CO2/t carbonate', NULL, NULL, NULL, '2025/2547 Annex II G Table 3 (Method A), p. 63'),
    ('CARBONATE_FECO3', 'CARBONATE', 'FeCO3', 0.380, 't CO2/t carbonate', NULL, NULL, NULL, '2025/2547 Annex II G Table 3 (Method A), p. 63'),
    ('OXIDE_CAO', 'OXIDE', 'CaO', 0.785, 't CO2/t oxide', NULL, NULL, NULL, '2025/2547 Annex II G Table 4 (Method B), p. 64'),
    ('OXIDE_MGO', 'OXIDE', 'MgO', 1.092, 't CO2/t oxide', NULL, NULL, NULL, '2025/2547 Annex II G Table 4 (Method B), p. 64'),
    ('OXIDE_BAO', 'OXIDE', 'BaO', 0.287, 't CO2/t oxide', NULL, NULL, NULL, '2025/2547 Annex II G Table 4 (Method B), p. 64'),
    ('STEEL_DIRECT_REDUCED_IRON', 'STEEL_MATERIAL', 'Direct reduced iron (DRI)', 0.07, 't CO2/t', NULL, NULL, 0.0191, '2025/2547 Annex II G Table 5, p. 64 (IPCC 2006 GL)'),
    ('STEEL_EAF_CARBON_ELECTRODES', 'STEEL_MATERIAL', 'EAF carbon electrodes', 3.00, 't CO2/t', NULL, NULL, 0.8188, '2025/2547 Annex II G Table 5, p. 64 (IPCC 2006 GL)'),
    ('STEEL_EAF_CHARGE_CARBON', 'STEEL_MATERIAL', 'EAF charge carbon', 3.04, 't CO2/t', NULL, NULL, 0.8297, '2025/2547 Annex II G Table 5, p. 64 (IPCC 2006 GL)'),
    ('STEEL_HOT_BRIQUETTED_IRON', 'STEEL_MATERIAL', 'Hot briquetted iron (HBI)', 0.07, 't CO2/t', NULL, NULL, 0.0191, '2025/2547 Annex II G Table 5, p. 64 (IPCC 2006 GL)'),
    ('STEEL_OXYGEN_STEEL_FURNACE_GAS', 'STEEL_MATERIAL', 'Oxygen steel furnace gas', 1.28, 't CO2/t', NULL, NULL, 0.3493, '2025/2547 Annex II G Table 5, p. 64 (IPCC 2006 GL)'),
    ('STEEL_PETROLEUM_COKE', 'STEEL_MATERIAL', 'Petroleum coke', 3.19, 't CO2/t', NULL, NULL, 0.8706, '2025/2547 Annex II G Table 5, p. 64 (IPCC 2006 GL)'),
    ('STEEL_PIG_IRON', 'STEEL_MATERIAL', 'Pig iron', 0.15, 't CO2/t', NULL, NULL, 0.0409, '2025/2547 Annex II G Table 5, p. 64 (IPCC 2006 GL)'),
    ('STEEL_IRON_SCRAP', 'STEEL_MATERIAL', 'Iron / iron scrap', 0.15, 't CO2/t', NULL, NULL, 0.0409, '2025/2547 Annex II G Table 5, p. 64 (IPCC 2006 GL)'),
    ('STEEL_STEEL_SCRAP', 'STEEL_MATERIAL', 'Steel / steel scrap', 0.04, 't CO2/t', NULL, NULL, 0.0109, '2025/2547 Annex II G Table 5, p. 64 (IPCC 2006 GL)'),
    ('GWP_N2O', 'GWP', 'N2O', 265, 't CO2e/t N2O', NULL, NULL, NULL, '2025/2547 Annex II G Table 6, p. 64'),
    ('GWP_CF4', 'GWP', 'CF4', 6630, 't CO2e/t CF4', NULL, NULL, NULL, '2025/2547 Annex II G Table 6, p. 64'),
    ('GWP_C2F6', 'GWP', 'C2F6', 11100, 't CO2e/t C2F6', NULL, NULL, NULL, '2025/2547 Annex II G Table 6, p. 64')
ON CONFLICT (code) DO UPDATE
SET category = EXCLUDED.category,
    description = EXCLUDED.description,
    emission_factor = EXCLUDED.emission_factor,
    unit = EXCLUDED.unit,
    ncv = EXCLUDED.ncv,
    ncv_unit = EXCLUDED.ncv_unit,
    carbon_content = EXCLUDED.carbon_content,
    source = EXCLUDED.source;
