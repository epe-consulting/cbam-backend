-- PFC method question (after anodes): which data do you have for PFC calculation?
INSERT INTO question (code, label, help_text, step_code, question_type, sort_order)
VALUES
    (
        'ALU_PFC_METHOD',
        'Kako bismo odabrali odgovarajuću CBAM-kompatibilnu metodu za izračun PFC emisija iz primarne proizvodnje aluminija, trebamo potvrditi koje podatke imate dostupne iz vašeg sistema upravljanja procesom:',
        'Odaberite jednu opciju:',
        'ALU_PFC_METHOD',
        'SINGLE_CHOICE',
        1
    )
ON CONFLICT (code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'METHOD_A_AE_FREQ_DURATION', 'Frekvencija anode effecta (broj anode effecta po ćeliji po danu - number of anode effects / cell-day) i prosječno trajanje anode effecta (u minutama po pojavi - anode effect minutes / occurrence).', 1
FROM question q WHERE q.code = 'ALU_PFC_METHOD'
ON CONFLICT (question_id, code) DO NOTHING;

INSERT INTO question_option (question_id, code, label, sort_order)
SELECT q.id, 'METHOD_B_AEO_CE', 'AEO – Anode Effect Overvoltage po ćeliji (izražen u mV; predstavlja vremenski integrisani višak napona iznad ciljnog napona) i CE – Current Efficiency (prosječna strujna efikasnost proizvodnje aluminija, u %).', 2
FROM question q WHERE q.code = 'ALU_PFC_METHOD'
ON CONFLICT (question_id, code) DO NOTHING;
