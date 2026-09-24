-- ============================================================
-- 031: CN Codes reference table (aluminium product CN codes)
-- ============================================================

CREATE TABLE cn_codes (
    id          BIGSERIAL PRIMARY KEY,
    cn_code     VARCHAR(32)  NOT NULL,
    description TEXT         NOT NULL,
    sort_order  INT          NOT NULL DEFAULT 0,
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_cn_codes_cn_code ON cn_codes(cn_code);
CREATE INDEX ix_cn_codes_sort ON cn_codes(sort_order);

INSERT INTO cn_codes (cn_code, description, sort_order) VALUES
    ('7603', 'Aluminium powders and flakes', 1),
    ('7604', 'Aluminium bars, rods and profiles', 2),
    ('7605', 'Aluminium wire', 3),
    ('7606', 'Aluminium plates, sheets and strip, of a thickness exceeding 0,2 mm', 4),
    ('7607', 'Aluminium foil (whether or not printed or backed with paper, paper-board, plastics or similar backing materials) of a thickness (excluding any backing) not exceeding 0,2 mm', 5),
    ('7608', 'Aluminium tubes and pipes', 6),
    ('7609 00 00', 'Aluminium tube or pipe fittings (for example, couplings, elbows, sleeves)', 7),
    ('7610', 'Aluminium structures (excluding prefabricated buildings of heading 9406 ) and parts of structures (for example, bridges and bridge-sections, towers, lattice masts, roofs, roofing frameworks, doors and windows and their frames and thresholds for doors, balustrades, pillars and columns); aluminium plates, rods, profiles, tubes and the like, prepared for use in structures', 8),
    ('7611 00 00', 'Aluminium reservoirs, tanks, vats and similar containers, for any material (other than compressed or liquefied gas), of a capacity exceeding 300 litres, whether or not lined or heat-insulated, but not fitted with mechanical or thermal equipment', 9),
    ('7612', 'Aluminium casks, drums, cans, boxes and similar containers (including rigid or collapsible tubular containers), for any material (other than compressed or liquefied gas), of a capacity not exceeding 300 litres, whether or not lined or heat-insulated, but not fitted with mechanical or thermal equipment', 10),
    ('7613 00 00', 'Aluminium containers for compressed or liquefied gas', 11),
    ('7614', 'Stranded wire, cables, plaited bands and the like, of aluminium, not electrically insulated', 12),
    ('7616', 'Other articles of aluminium', 13)
ON CONFLICT (cn_code) DO UPDATE
SET description = EXCLUDED.description,
    sort_order = EXCLUDED.sort_order;
