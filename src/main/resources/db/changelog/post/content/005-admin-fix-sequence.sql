-- Reset admin_id_seq so next INSERT gets MAX(id)+1 (fixes sequence after seed with explicit IDs)
SELECT setval(pg_get_serial_sequence('admin', 'id'), COALESCE((SELECT MAX(id) FROM admin), 1));
