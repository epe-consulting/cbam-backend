INSERT INTO fuel_type (code, label, sort_order) VALUES
                                                    ('NATURAL_GAS', 'Natural gas', 1),
                                                    ('NATURAL_GAS_MINERAL_BLEND', 'Natural gas (100% mineral blend)', 2),
                                                    ('BUTANE', 'Butane', 3),
                                                    ('CNG', 'CNG', 4),
                                                    ('LNG', 'LNG', 5),
                                                    ('LPG', 'LPG', 6),
                                                    ('OTHER_PETROLEUM_GAS', 'Other petroleum gas', 7),
                                                    ('PROPANE', 'Propane', 8),
                                                    ('DIESEL_MINERAL', 'Diesel (100% mineral diesel)', 9),
                                                    ('DIESEL_AVG_BIO_BLEND', 'Diesel (average biofuel blend)', 10),
                                                    ('GAS_OIL', 'Gas oil', 11),
                                                    ('FUEL_OIL', 'Fuel oil', 12),
                                                    ('MARINE_GAS_OIL', 'Marine gas oil', 13),
                                                    ('MARINE_FUEL_OIL', 'Marine fuel oil', 14),
                                                    ('BURNING_OIL', 'Burning oil', 15),
                                                    ('NAPHTHA', 'Naphtha (uslovno)', 16),
                                                    ('WASTE_OILS', 'Waste oils (ako se sagorijevaju)', 17),
                                                    ('COAL_INDUSTRIAL', 'Coal (industrial)', 18)
    ON CONFLICT (code) DO NOTHING;


INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('ALU_DATA_AVAILABILITY', 'Kakve podatke korisnik ima?', 'Odaberite jednu opciju:', 'ALU_DATA', 'SINGLE_CHOICE', 1)
    ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, v.code, v.label, v.sort_order
FROM question q
         JOIN (VALUES
                   ('HAS_REAL_INPUTS', 'Imam stvarne podatke o gorivima, anoda, električnoj energiji itd.', 1),
                   ('HAS_EMISSIONS_ONLY', 'Nemam detalje, ali imam već izračunate emisije (npr. iz lokalnog ETS-a ili interne MRV šeme)', 2),
                   ('NO_DATA_USE_DEFAULTS', 'Nemam ništa – trebam koristiti default vrijednosti', 3)
) AS v(code, label, sort_order)
              ON TRUE
WHERE q.code = 'ALU_DATA_AVAILABILITY'
    ON CONFLICT (question_id, code) DO NOTHING;


-- Vrsta goriva (dropdown)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('FUEL_TYPE', 'Vrsta goriva', NULL, 'FUEL_INPUT', 'SINGLE_CHOICE', 1)
    ON CONFLICT (code) DO NOTHING;

-- Opcije iz fuel_type kataloga
INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, ft.code, ft.label, ft.sort_order
FROM question q
         JOIN fuel_type ft ON TRUE
WHERE q.code = 'FUEL_TYPE'
    ON CONFLICT (question_id, code) DO NOTHING;


-- Količina (unos vrijednosti)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('FUEL_QTY', 'Količina', NULL, 'FUEL_INPUT', 'VALUE', 2)
    ON CONFLICT (code) DO NOTHING;


-- Jedinica (za sada kao VALUE; kasnije možeš napraviti unit_type + dropdown isto kao fuel_type)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    ('FUEL_UNIT', 'Jedinica', NULL, 'FUEL_INPUT', 'VALUE', 3)
    ON CONFLICT (code) DO NOTHING;