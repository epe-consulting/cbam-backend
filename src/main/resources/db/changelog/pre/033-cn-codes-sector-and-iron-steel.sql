-- ============================================================
-- 033: cn_codes - add sector + aggregated goods category,
--      backfill aluminium rows, seed iron & steel CN codes.
--
-- Source for every row: docs/cbam-sources/OJ-L-202502547.pdf,
-- Implementing Regulation (EU) 2025/2547, Annex I, point 2,
-- Table 1 "Mapping of CN codes to aggregated goods categories" (pp. 15-18).
-- Exclusions per Regulation (EU) 2023/956 Annex I (consolidated text,
-- docs/cbam-sources/CELEX-02023R0956-20251020-CBAM-Regulation-consolidated.pdf, p. 46):
-- chapter 72 except 7202 2, 7202 30 00, 7202 50 00, 7202 70 00, 7202 80 00,
-- 7202 91 00, 7202 92 00, 7202 93 00, 7202 99 and 7204 -> those are NOT seeded.
-- Aluminium rows already in cn_codes are only backfilled (sector/category);
-- their codes, descriptions and sort order are unchanged.
-- ============================================================

ALTER TABLE cn_codes ADD COLUMN IF NOT EXISTS sector VARCHAR(64) NULL;
ALTER TABLE cn_codes ADD COLUMN IF NOT EXISTS aggregated_goods_category VARCHAR(128) NULL;

CREATE INDEX IF NOT EXISTS ix_cn_codes_sector ON cn_codes(sector);

-- Aluminium backfill: 2025/2547 Annex I pt 2 Table 1, p. 17-18 ("Aluminium products")
UPDATE cn_codes
SET sector = 'ALUMINIUM',
    aggregated_goods_category = 'Aluminium products'
WHERE cn_code IN ('7603', '7604', '7605', '7606', '7607', '7608', '7609 00 00', '7610',
                  '7611 00 00', '7612', '7613 00 00', '7614', '7616');

-- 7601 would be 'Unwrought aluminium' (2025/2547 Annex I pt 2 Table 1, p. 17);
-- only backfilled if it was added to cn_codes in the meantime.
UPDATE cn_codes
SET sector = 'ALUMINIUM',
    aggregated_goods_category = 'Unwrought aluminium'
WHERE cn_code = '7601';

-- Iron and steel: 2025/2547 Annex I pt 2 Table 1, pp. 15-17
INSERT INTO cn_codes (cn_code, description, sort_order, sector, aggregated_goods_category) VALUES
    -- p. 15
    ('2601 12 00', 'Agglomerated iron ores and concentrates, other than roasted iron pyrites', 101, 'IRON_AND_STEEL', 'Sintered Ore'),
    -- p. 15 (some products under 7205 may also be covered by the pig iron category)
    ('7201', 'Pig iron and spiegeleisen in pigs, blocks, or other primary forms', 102, 'IRON_AND_STEEL', 'Pig Iron'),
    -- p. 15
    ('7202 1', 'Ferro-manganese', 103, 'IRON_AND_STEEL', 'FeMn'),
    -- p. 16
    ('7202 4', 'Ferro-chromium', 104, 'IRON_AND_STEEL', 'FeCr'),
    -- p. 16
    ('7202 6', 'Ferro-nickel', 105, 'IRON_AND_STEEL', 'FeNi'),
    -- p. 16
    ('7203', 'Ferrous products obtained by direct reduction of iron ore and other spongy ferrous products', 106, 'IRON_AND_STEEL', 'DRI'),
    -- p. 16 (crude steel)
    ('7206', 'Iron and non-alloy steel in ingots or other primary forms (excluding iron of heading 7203)', 107, 'IRON_AND_STEEL', 'Crude steel'),
    ('7207', 'Semi-finished products of iron or non-alloy steel', 108, 'IRON_AND_STEEL', 'Crude steel'),
    ('7218', 'Stainless steel in ingots or other primary forms; semi-finished products of stainless steel', 109, 'IRON_AND_STEEL', 'Crude steel'),
    ('7224', 'Other alloy steel in ingots or other primary forms; semi-finished products of other alloy steel', 110, 'IRON_AND_STEEL', 'Crude steel'),
    -- p. 16 (iron or steel products)
    ('7205', 'Granules and powders, of pig iron, spiegeleisen, iron or steel (if not covered under category pig iron)', 111, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7208', 'Flat-rolled products of iron or non-alloy steel, of a width of 600 mm or more, hot-rolled, not clad, plated or coated', 112, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7209', 'Flat-rolled products of iron or non-alloy steel, of a width of 600 mm or more, cold-rolled (cold-reduced), not clad, plated or coated', 113, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7210', 'Flat-rolled products of iron or non-alloy steel, of a width of 600 mm or more, clad, plated or coated', 114, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7211', 'Flat-rolled products of iron or non-alloy steel, of a width of less than 600 mm, not clad, plated or coated', 115, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7212', 'Flat-rolled products of iron or non-alloy steel, of a width of less than 600 mm, clad, plated or coated', 116, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7213', 'Bars and rods, hot-rolled, in irregularly wound coils, of iron or non-alloy steel', 117, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7214', 'Other bars and rods of iron or non-alloy steel, not further worked than forged, hot-rolled, hot-drawn or hot-extruded, but including those twisted after rolling', 118, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7215', 'Other bars and rods of iron or non-alloy steel', 119, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7216', 'Angles, shapes and sections of iron or non-alloy steel', 120, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7217', 'Wire of iron or non-alloy steel', 121, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7219', 'Flat-rolled products of stainless steel, of a width of 600 mm or more', 122, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7220', 'Flat-rolled products of stainless steel, of a width of less than 600 mm', 123, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7221', 'Bars and rods, hot-rolled, in irregularly wound coils, of stainless steel', 124, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7222', 'Other bars and rods of stainless steel; angles, shapes and sections of stainless steel', 125, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7223', 'Wire of stainless steel', 126, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7225', 'Flat-rolled products of other alloy steel, of a width of 600 mm or more', 127, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7226', 'Flat-rolled products of other alloy steel, of a width of less than 600 mm', 128, 'IRON_AND_STEEL', 'Iron or steel products'),
    -- p. 17 (iron or steel products)
    ('7227', 'Bars and rods, hot-rolled, in irregularly wound coils, of other alloy steel', 129, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7228', 'Other bars and rods of other alloy steel; angles, shapes and sections, of other alloy steel; hollow drill bars and rods, of alloy or non-alloy steel', 130, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7229', 'Wire of other alloy steel', 131, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7301', 'Sheet piling of iron or steel, whether or not drilled, punched or made from assembled elements; welded angles, shapes and sections, of iron or steel', 132, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7302', 'Railway or tramway track construction material of iron or steel, the following: rails, check-rails and rack rails, switch blades, crossing frogs, point rods and other crossing pieces, sleepers (cross-ties), fish-plates, chairs, chair wedges, sole plates (base plates), rail clips, bedplates, ties and other material specialised for jointing or fixing rails', 133, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7303', 'Tubes, pipes and hollow profiles, of cast iron', 134, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7304', 'Tubes, pipes and hollow profiles, seamless, of iron (other than cast iron) or steel', 135, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7305', 'Other tubes and pipes (for example, welded, riveted or similarly closed), having circular cross-sections, the external diameter of which exceeds 406,4 mm, of iron or steel', 136, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7306', 'Other tubes, pipes and hollow profiles (for example, open seam or welded, riveted or similarly closed), of iron or steel', 137, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7307', 'Tube or pipe fittings (for example, couplings, elbows, sleeves), of iron or steel', 138, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7308', 'Structures (excluding prefabricated buildings of heading 9406) and parts of structures (for example, bridges and bridge-sections, lock-gates, towers, lattice masts, roofs, roofing frameworks, doors and windows and their frames and thresholds for doors, shutters, balustrades, pillars and columns), of iron or steel; plates, rods, angles, shapes, sections, tubes and the like, prepared for use in structures, of iron or steel', 139, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7309', 'Reservoirs, tanks, vats and similar containers for any material (other than compressed or liquefied gas), of iron or steel, of a capacity exceeding 300 l, whether or not lined or heat-insulated, but not fitted with mechanical or thermal equipment', 140, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7310', 'Tanks, casks, drums, cans, boxes and similar containers, for any material (other than compressed or liquefied gas), of iron or steel, of a capacity not exceeding 300 l, whether or not lined or heat-insulated, but not fitted with mechanical or thermal equipment', 141, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7311', 'Containers for compressed or liquefied gas, of iron or steel', 142, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7318', 'Screws, bolts, nuts, coach screws, screw hooks, rivets, cotters, cotter pins, washers (including spring washers) and similar articles, of iron or steel', 143, 'IRON_AND_STEEL', 'Iron or steel products'),
    ('7326', 'Other articles of iron or steel', 144, 'IRON_AND_STEEL', 'Iron or steel products')
ON CONFLICT (cn_code) DO UPDATE
SET description = EXCLUDED.description,
    sort_order = EXCLUDED.sort_order,
    sector = EXCLUDED.sector,
    aggregated_goods_category = EXCLUDED.aggregated_goods_category;
