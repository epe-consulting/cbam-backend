-- Reset users_id_seq so next INSERT gets MAX(id)+1 (fixes sequence after seed with explicit IDs)
SELECT setval(pg_get_serial_sequence('users', 'id'), COALESCE((SELECT MAX(id) FROM users), 1));
