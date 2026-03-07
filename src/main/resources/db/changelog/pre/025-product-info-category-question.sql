-- Product category in PRODUCT_INFO, persisted in calculation_answer
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'CBAM_PRODUCT_CATEGORY',
        'Product category',
        'Odaberite kategoriju proizvoda.',
        'PRODUCT_INFO',
        'VALUE',
        0
    )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;
