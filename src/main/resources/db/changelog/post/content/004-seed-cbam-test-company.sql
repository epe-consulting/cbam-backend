-- Insert CbamTestCompany without explicit id so companies_id_seq is used and stays correct (no sequence fix needed).
INSERT INTO companies (name, created_at, modified_at)
VALUES ('CbamTestCompany', NOW(), NOW())
ON CONFLICT (name) DO NOTHING;

-- Assign CbamTestCompany to user ids 1, 2, 3, 4, 5.
UPDATE users
SET company_id = (SELECT id FROM companies WHERE name = 'CbamTestCompany')
WHERE id IN (1, 2, 3, 4, 5);
