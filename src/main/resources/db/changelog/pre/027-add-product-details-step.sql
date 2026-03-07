-- Repeatable product details entry step between PRODUCT_INFO and ALU_DECLARATION
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'CBAM_PRODUCT_ENTRY',
        'Unesite Product name, CN code, Quantity i Country of Origin',
        'Možete dodati više proizvoda pomoću + Add another.',
        'CBAM_PRODUCT_DETAILS',
        'VALUE',
        1
    )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

INSERT INTO default_next_step (from_step_code, to_step_code)
VALUES ('CBAM_PRODUCT_DETAILS', 'ALU_DECLARATION')
ON CONFLICT (from_step_code) DO UPDATE
SET to_step_code = EXCLUDED.to_step_code;
