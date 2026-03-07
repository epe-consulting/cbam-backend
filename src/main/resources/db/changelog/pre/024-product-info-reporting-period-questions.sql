-- Product info reporting-period questions (persisted in calculation_answer)
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'CBAM_REPORTING_PERIOD_FROM',
        'Reporting period - od',
        'Odaberite početni datum reporting perioda.',
        'PRODUCT_INFO',
        'VALUE',
        1
    )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;

INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'CBAM_REPORTING_PERIOD_TO',
        'Reporting period - do',
        'Odaberite završni datum reporting perioda.',
        'PRODUCT_INFO',
        'VALUE',
        2
    )
ON CONFLICT (code) DO UPDATE
SET label = EXCLUDED.label,
    help_text = EXCLUDED.help_text,
    step_code = EXCLUDED.step_code,
    question_type = EXCLUDED.question_type,
    sort_order = EXCLUDED.sort_order;
