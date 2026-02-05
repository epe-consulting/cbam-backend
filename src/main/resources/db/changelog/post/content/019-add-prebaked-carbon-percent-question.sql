-- Pre-baked anodes: carbon % question (shown when "Da" is selected on ALU_HAS_CARBON_PERCENT).
-- Same pattern as Söderberg (018): ALU_ANODES_SODERBERG has ALU_SODERBERG_CARBON_PERCENT.
-- 006 created ALU_HAS_CARBON_PERCENT with step ALU_ANODES_INPUT; 009 (commented out) would have added ALU_ANODE_CARBON_PERCENT with step ALU_ANODES.
-- Use ALU_ANODES_INPUT so this question is returned with the other Pre-baked questions when step 6 fetches ALU_ANODES_INPUT.
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_ANODE_CARBON_PERCENT',
        'Procenat ugljika (%)',
        'Unesite procenat ugljika u anodama.',
        'ALU_ANODES_INPUT',
        'VALUE',
        4
    )
ON CONFLICT (code) DO NOTHING;
