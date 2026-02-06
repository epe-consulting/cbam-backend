-- Mark additional routing questions so getNextStep can resolve Da/Ne (and similar) for secondary unwrought, embedded emissions, alloying, PPA.
-- Safe to run after 007; 007 was updated to include these in new installs; this fixes DBs that already ran 007 without them.
UPDATE question SET is_routing = true
WHERE code IN (
    'ALU_SECONDARY_UNWROUGHT_SOURCES',
    'ALU_SECONDARY_EMBEDDED_EMISSIONS',
    'ALU_SECONDARY_ALLOYING_ELEMENTS',
    'ALU_PPA_HAS_EMISSION_FACTOR'
);
