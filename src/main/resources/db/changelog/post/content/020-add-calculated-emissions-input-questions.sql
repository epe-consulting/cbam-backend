-- When user selects "Nemam detalje, ali imam već izračunate emisije" at ALU_DATA, they are prompted to enter:
-- Total direct emissions (tonnes CO2e), Total indirect emissions (tonnes CO2e).
-- Step ALU_EMISSIONS_INPUT is used for step 5 when data level is calculated-emissions.
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_TOTAL_DIRECT_EMISSIONS',
        'Total direct emissions (tonnes CO2e)',
        NULL,
        'ALU_EMISSIONS_INPUT',
        'VALUE',
        1
    ),
    (
        'ALU_TOTAL_INDIRECT_EMISSIONS',
        'Total indirect emissions (tonnes CO2e)',
        NULL,
        'ALU_EMISSIONS_INPUT',
        'VALUE',
        2
    )
ON CONFLICT (code) DO NOTHING;
