-- ============================================================
-- 047: the 30 Aluminium II default value corrections of Implementing Regulation (EU) 2026/1740
-- (docs/aluminium2-implementation-spec.md §2.3.1/§2.3.2, BQ-1 option B, user decision 2026-11-23).
-- Values and route indicators exactly as printed in docs/cbam-sources/OJ-L-202601740.pdf (decimal
-- comma -> dot), page cited per row (OJ page "n/1913"):
--   * Annex II (= new Annex IV of 2025/2621), 7616 99 10 / 7616 99 90, p. 1889 (recital 13);
--   * Annex I, Tunisia, the four 7616 rows, p. 1527-1528 (recital 11);
--   * Annex I, Kuwait, route (L) on all 24 rows, p. 868-870 (total NULL = route only).
-- Only this table is written; cbam_default_value (shared with the old Aluminium category) is unchanged.
-- ============================================================

INSERT INTO al2_default_value_override (country, cn_code, cn_code_digits, description, total, bm_route, source, reason)
VALUES
    ('Unknown country of production', '7616 99 10', '76169910', 'Cast', 4.542, '(K)', 'Implementing Regulation (EU) 2026/1740, Annex II (replacing Annex IV to 2025/2621), p. 1889; recital 13', '2025/2621 Annex IV printed 3,080'),
    ('Unknown country of production', '7616 99 90', '76169990', 'Other', 5.559, '(K)', 'Implementing Regulation (EU) 2026/1740, Annex II (replacing Annex IV to 2025/2621), p. 1889; recital 13', '2025/2621 Annex IV printed 3,770'),
    ('Tunisia', '7616 10 00', '76161000', 'Nails, tacks, staples (other than those of heading 8305), screws, bolts, nuts, screw hooks, rivets, cotters, cotter pins, washers and similar articles', 1.440, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Tunisia, p. 1527; recital 11', 'seed (2025/2621 transcription) has 7615 codes instead of this 7616 row'),
    ('Tunisia', '7616 91 00', '76169100', 'Cloth, grill, netting and fencing, of aluminium wire', 1.440, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Tunisia, p. 1527; recital 11', 'seed (2025/2621 transcription) has 7615 codes instead of this 7616 row'),
    ('Tunisia', '7616 99 10', '76169910', 'Cast', 0.760, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Tunisia, p. 1528; recital 11', 'seed (2025/2621 transcription) has 7615 codes instead of this 7616 row'),
    ('Tunisia', '7616 99 90', '76169990', 'Other', 1.440, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Tunisia, p. 1528; recital 11', 'seed (2025/2621 transcription) has 7615 codes instead of this 7616 row'),
    ('Kuwait', '7601', '7601', 'Unwrought aluminium', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 868', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7603', '7603', 'Aluminium powders and flakes', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 868', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7604 10 10', '76041010', 'Bars and rods', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 868', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7604 10 90', '76041090', 'Profiles', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 868', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7604 21 00', '76042100', 'Hollow profiles', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 868', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7604 29 10', '76042910', 'Bars and rods', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 868', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7604 29 90', '76042990', 'Profiles', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 868', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7605', '7605', 'Aluminium wire', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 868', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7606', '7606', 'Aluminium plates, sheets and strip, of a thickness exceeding 0,2 mm', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 869', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7607', '7607', 'Aluminium foil (whether or not printed or backed with paper, paperboard, plastics or similar backing materials) of a thickness (excluding any backing) not exceeding 0,2 mm', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 869', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7608', '7608', 'Aluminium tubes and pipes', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 869', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7609 00 00', '76090000', 'Aluminium tube or pipe fittings (for example, couplings, elbows, sleeves)', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 869', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7610 10 00', '76101000', 'Doors, windows and their frames and thresholds for doors', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 869', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7610 90', '761090', 'Other', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 869', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7610 90 10', '76109010', 'Bridges and bridge-sections, towers and lattice masts', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 869', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7610 90 90', '76109090', 'Other', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 869', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7611 00 00', '76110000', 'Aluminium reservoirs, tanks, vats and similar containers, for any material (other than compressed or liquefied gas), of a capacity exceeding 300 litres, whether or not lined or heat-insulated, but not fitted with mechanical or thermal equipment', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 869', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7612', '7612', 'Aluminium casks, drums, cans, boxes and similar containers (including rigid or collapsible tubular containers), for any material (other than compressed or liquefied gas), of a capacity not exceeding 300 litres, whether or not lined or heat-insulated, but not fitted with mechanical or thermal equipment', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 870', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7613 00 00', '76130000', 'Aluminium containers for compressed or liquefied gas', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 870', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7614', '7614', 'Stranded wire, cables, plaited bands and the like, of aluminium, not electrically insulated', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 870', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7616 10 00', '76161000', 'Nails, tacks, staples (other than those of heading 8305), screws, bolts, nuts, screw hooks, rivets, cotters, cotter pins, washers and similar articles', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 870', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7616 91 00', '76169100', 'Cloth, grill, netting and fencing, of aluminium wire', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 870', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7616 99 10', '76169910', 'Cast', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 870', 'route indicator (L) missing in the seed (display only); values identical'),
    ('Kuwait', '7616 99 90', '76169990', 'Other', NULL, '(L)', 'Implementing Regulation (EU) 2026/1740, Annex I, Kuwait, p. 870', 'route indicator (L) missing in the seed (display only); values identical')
ON CONFLICT (country, cn_code_digits) DO UPDATE
SET cn_code = EXCLUDED.cn_code, description = EXCLUDED.description, total = EXCLUDED.total,
    bm_route = EXCLUDED.bm_route, source = EXCLUDED.source, reason = EXCLUDED.reason;

DO $$
DECLARE
    n INT;
BEGIN
    SELECT count(*) INTO n FROM al2_default_value_override;
    IF n < 30 THEN
        RAISE EXCEPTION 'post-047: expected 30 Aluminium II override rows, found %', n;
    END IF;
END $$;
