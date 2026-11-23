-- ============================================================
-- 050: Turkish translations (lang = 'tr') of every Aluminium II (AL2_) question and option of
-- post/content/048, same layout as post/content/044. Texts: docs/aluminium2-implementation-spec.md
-- §4.4 (TR column). Not an official translation (OQ-AL2-23); regulatory numbers and references are
-- copied unchanged. Guard at the end: fails if an AL2_ question/option has no 'tr' row.
-- ============================================================

INSERT INTO question_translation (question_id, lang, label, help_text)
SELECT q.id, 'tr', v.label, v.help_text
FROM (VALUES
    ('AL2_IMPORT_YEAR', 'Malların AB''ye ithalat yılı', 'İşaretleme payı eklenmiş varsayılan değerin seçiminde kullanılır (2026: %10, 2027: %20, 2028''den itibaren: %30, Uygulama Tüzüğü (AB) 2026/1740 Ek I). 2026''da ithal edilen mallar için raporlama dönemi 2026''dır (Uygulama Tüzüğü (AB) 2025/2547 md. 7).'),
    ('AL2_DATA_SOURCE', 'Gömülü emisyonları hangi verilere göre hesaplıyorsunuz?', 'Alüminyum için yalnızca doğrudan emisyonlar (CO2 ve PFC) dikkate alınır; elektriğin dolaylı emisyonları dahil edilmez (Tüzük (AB) 2023/956 Ek II). Gerçek değerler izleme verileri ve akredite bir doğrulayıcının doğrulamasını gerektirir.'),
    ('AL2_INSTALLATION_REF', 'Tesis', 'Malların üretildiği, Ayarlar''daki tesis.'),
    ('AL2_PROCESS_ENTRY', 'Tesisteki üretim prosesleri', 'Her üretim prosesini (ör. elektroliz ve döküm = işlenmemiş alüminyum; haddeleme, ekstrüzyon = alüminyum ürünleri) ve prosesten çıkan malları tanımlayın. Aynı tesiste birincil ve ikincil işlenmemiş alüminyum üretimi tek bir proses oluşturur. Yalnızca boyut veya şekil bakımından farklı ürünler aynı prosese aittir. Aynı GTİP kodu yalnızca bir prosesten çıkabilir. Hurda proses çıktısı değildir.'),
    ('AL2_FUEL_ENTRY', 'Yakıtlar (yanma)', 'Proses sınırı içindeki sabit tesislerin tüm yakıtları: kurutma ve ön ısıtma, elektroliz hücrelerinin ısıtılması, ergitme ve bekletme fırınları, hurda ön işlemi, döküm, tavlama. Mobil makineleri ve kesme, kaynak ve son işlemleri girmeyin. Birden fazla proseste kullanılan ısı için yakıt, ısı olarak girilir.'),
    ('AL2_ANODE_ENTRY', 'Anot / elektrot pastası tüketimi', 'Net tüketim = anot girişi (kendi + satın alınan) eksi geri dönen anot artıkları. Emisyon faktörü = karbon içeriği × 3,664 t CO2/t C (Uygulama Tüzüğü (AB) 2025/2547 Denklem 9). Anotlar için standart faktör yoktur – analiz edilmiş karbon içeriğini girin. Anotlar ve alüminanın gömülü emisyonu yoktur; anot üretiminin emisyonları girilmez.'),
    ('AL2_FLUE_GAS_ENTRY', 'Baca gazı arıtımı ve diğer proses malzemeleri', NULL),
    ('AL2_PFC_ENTRY', 'Anot etkisinden kaynaklanan perflorokarbon (PFC) emisyonları', 'A ve B yöntemleri eşdeğerdir; verisine sahip olduğunuzu seçin. Asgari gereklilik: Uygulama Tüzüğü (AB) 2025/2547 Ek II B.7 Tablo 2/3 teknolojiye özgü faktörler; önerilen: tesise özgü faktörler (en az 3 yılda bir ölçüm, belirsizlik ± %15). Toplam PFC emisyonu = kanal emisyonu / toplama verimi (Denklem 20). GWP: CF4 6 630, C2F6 11 100 t CO2e/t.'),
    ('AL2_HEAT_ENTRY', 'Ölçülebilir ısı (prosese giren / prosesten çıkan)', 'TJ cinsinden net ölçülebilir ısı (buhar, sıcak su). Elektrikle çalışan proseslerden geri kazanılan ısı sıfır emisyonludur.'),
    ('AL2_EL_PRODUCED_ENTRY', 'Proses sınırı içinde üretilen elektrik', 'Yalnızca elektrik bu prosese dahil yakıtlardan üretiliyorsa (Denklem 55''te Emel,prod). Alüminyum için elektrik tüketimi girilmez.'),
    ('AL2_PRECURSOR_ENTRY', 'Öncüller (işlenmemiş alüminyum, alüminyum ürünleri)', 'Kütle kayıpları da içerir (prosese giren kütle). AB, İzlanda, Lihtenştayn, Norveç ve İsviçre kaynaklı öncüllerin emisyonu sıfırdır. Hurda, alümina ve anotlar öncül değildir. Tedarikçinin gerçek değerleri yalnızca doğrulama raporu ile; aksi halde varsayılan değer.'),
    ('AL2_REPORTING_PARAM_ENTRY', 'Rapor parametreleri (Uygulama Tüzüğü (AB) 2025/2547 Ek IV madde 2)', NULL)
) AS v(code, label, help_text)
JOIN question q ON q.code = v.code
ON CONFLICT (question_id, lang) DO UPDATE SET label = EXCLUDED.label, help_text = EXCLUDED.help_text;

INSERT INTO question_option_translation (option_id, lang, label)
SELECT o.id, 'tr', v.label
FROM (VALUES
    ('AL2_DATA_SOURCE', 'DEFAULT_VALUES', 'AB varsayılan değerleri – Uygulama Tüzüğü (AB) 2026/1740'),
    ('AL2_DATA_SOURCE', 'ACTUAL_VALUES', 'Tesisin gerçek verileri (izleme)')
) AS v(question_code, option_code, label)
JOIN question q ON q.code = v.question_code
JOIN question_option o ON o.question_id = q.id AND o.code = v.option_code
ON CONFLICT (option_id, lang) DO UPDATE SET label = EXCLUDED.label;

DO $$
DECLARE
    missing TEXT;
BEGIN
    SELECT string_agg(code, ', ' ORDER BY code) INTO missing
    FROM (
        SELECT q.code
        FROM question q
        LEFT JOIN question_translation t ON t.question_id = q.id AND t.lang = 'tr'
        WHERE q.code ~ '^AL2_' AND t.question_id IS NULL
        UNION ALL
        SELECT q.code || '/' || o.code
        FROM question_option o
        JOIN question q ON q.id = o.question_id
        LEFT JOIN question_option_translation t ON t.option_id = o.id AND t.lang = 'tr'
        WHERE q.code ~ '^AL2_' AND t.option_id IS NULL
    ) m;
    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'Missing Turkish translation for: %', missing;
    END IF;
END $$;
