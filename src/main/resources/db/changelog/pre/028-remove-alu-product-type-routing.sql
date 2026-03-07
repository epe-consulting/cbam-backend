-- Remove ALU_PRODUCT_TYPE from wizard routing.
-- Nothing should route TO it, and nothing should route FROM it.

-- Re-route ALU_DECLARATION "ALU_PRODUCTS" branch directly to ALU_PRODUCTS_UNWROUGHT_INPUT.
UPDATE step_route_rule
SET to_step_code = 'ALU_PRODUCTS_UNWROUGHT_INPUT'
WHERE from_step_code = 'ALU_DECLARATION'
  AND to_step_code = 'ALU_PRODUCT_TYPE';

-- Remove any remaining references from routing rules.
DELETE FROM step_route_rule
WHERE from_step_code = 'ALU_PRODUCT_TYPE'
   OR to_step_code = 'ALU_PRODUCT_TYPE';

-- Remove default fallback for removed step.
DELETE FROM default_next_step
WHERE from_step_code = 'ALU_PRODUCT_TYPE'
   OR to_step_code = 'ALU_PRODUCT_TYPE';
