CREATE TABLE product_category (
                                  id BIGSERIAL PRIMARY KEY,
                                  code VARCHAR(64) NOT NULL,     -- npr. ALUMINIUM
                                  name VARCHAR(255) NOT NULL,    -- npr. Aluminium
                                  sort_order INT NOT NULL DEFAULT 0,
                                  is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE UNIQUE INDEX ux_product_category_code ON product_category(code);


INSERT INTO product_category (code, name, sort_order) VALUES
                                                          ('CEMENT', 'Cement', 10),
                                                          ('IRON_AND_STEEL', 'Iron and Steel', 20),
                                                          ('ALUMINIUM', 'Aluminium', 30),
                                                          ('FERTILIZERS', 'Fertilizers', 40),
                                                          ('ELECTRICITY', 'Electricity', 50),
                                                          ('HYDROGEN', 'Hydrogen', 60)
    ON CONFLICT (code) DO NOTHING;

CREATE TABLE calculation_product (
                                     calculation_id BIGINT PRIMARY KEY REFERENCES calculation(id) ON DELETE CASCADE,

                                     product_name VARCHAR(255) NOT NULL,
                                     product_category_id BIGINT NOT NULL REFERENCES product_category(id),

                                     created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                                     modified_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_calc_product_category_id ON calculation_product(product_category_id);